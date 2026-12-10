// 全局状态与接口封装。AI 辅助生成，作者已阅读理解并对代码负责。
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { Order, Product, User, Category, CartItem, Stats } from '../types'
import { adminUser, demoUser, initialOrders, products, categories } from '../mock'
import { api } from '../api'

export const useAppStore = defineStore('app', () => {
  const demo = import.meta.env.VITE_DEMO_MODE === 'true'
  const user = ref<User | null>(JSON.parse(localStorage.getItem('sg_user') || 'null'))
  const cart = ref<CartItem[]>(JSON.parse(localStorage.getItem('sg_cart') || '[]'))
  const orders = ref<Order[]>(JSON.parse(localStorage.getItem('sg_orders') || JSON.stringify(initialOrders)))
  const catalog = ref<Product[]>(products)
  const categoryList = ref<Category[]>(categories)
  const total = ref(0)
  const adminProducts = ref<Product[]>([])
  const adminOrders = ref<Order[]>([])
  const stats = ref<Stats | null>(null)

  const cartCount = computed(() => cart.value.reduce((n, x) => n + x.quantity, 0))
  const cartTotal = computed(() => cart.value.reduce((n, x) => n + x.product.price * x.quantity, 0))

  function persist() {
    localStorage.setItem('sg_user', JSON.stringify(user.value))
    localStorage.setItem('sg_cart', JSON.stringify(cart.value))
    localStorage.setItem('sg_orders', JSON.stringify(orders.value))
  }

  async function loadCategories() {
    if (demo) return
    categoryList.value = await api.get('/categories') as any
  }

  async function loadProducts(params: Record<string, unknown> = {}) {
    if (demo) return catalog.value
    const page: any = await api.get('/products', { params })
    catalog.value = page.records
    total.value = page.total
    return catalog.value
  }

  async function productDetail(id: number) {
    return await api.get(`/products/${id}`) as any
  }

  async function register(email: string, password: string, nickname: string) {
    return await api.post('/auth/register', { email, password, nickname }) as any
  }

  async function login(email: string, password: string) {
    if (demo) user.value = email.startsWith('admin') ? adminUser : demoUser
    else {
      const result: any = await api.post('/auth/login', { email, password })
      user.value = result.user
      localStorage.setItem('token', result.token)
    }
    persist()
  }

  function logout() {
    user.value = null
    localStorage.removeItem('token')
    persist()
  }

  async function loadCart() {
    if (demo) return cart.value
    const result: any = await api.get('/cart')
    cart.value = result.items.map((x: any) => ({
      cartId: x.id, quantity: x.quantity, available: x.available,
      product: { id: x.productId, name: x.name, imageUrl: x.imageUrl, price: x.price, stock: x.stock, description: '', categoryId: 0, active: x.available }
    }))
    return cart.value
  }

  async function add(product: Product, quantity = 1) {
    if (!demo) await api.post('/cart', { productId: product.id, quantity })
    const line = cart.value.find(x => x.product.id === product.id)
    if (line) line.quantity = Math.min(product.stock, line.quantity + quantity)
    else cart.value.push({ cartId: undefined, product, quantity, subtotal: product.price * quantity, available: true })
    persist()
  }

  async function setQuantity(id: number, quantity: number) {
    const line = cart.value.find(x => x.product.id === id)
    if (!line) return
    if (!demo && line.cartId) await api.put(`/cart/${line.cartId}`, { quantity })
    line.quantity = quantity
    line.subtotal = line.product.price * quantity
    persist()
  }

  async function remove(id: number) {
    const line = cart.value.find(x => x.product.id === id)
    if (!demo && line?.cartId) await api.delete(`/cart/${line.cartId}`)
    cart.value = cart.value.filter(x => x.product.id !== id)
    persist()
  }

  async function checkout(form: { receiverName: string; phone: string; address: string }) {
    if (!demo) {
      const order: any = await api.post('/orders', form)
      await loadOrders(); cart.value = []; persist(); return order
    }
    const order: Order = {
      id: Date.now(), orderNo: `SG${Date.now()}`, ...form, totalAmount: cartTotal.value,
      status: 'PENDING_PAYMENT', createdAt: new Date().toISOString(),
      items: cart.value.map(x => ({ productId: x.product.id, productName: x.product.name,
        imageUrl: x.product.imageUrl, unitPrice: x.product.price, quantity: x.quantity, subtotal: x.product.price * x.quantity }))
    }
    orders.value.unshift(order); cart.value = []; persist(); return order
  }

  async function loadOrders() {
    if (!demo) orders.value = await api.get('/orders') as any
    return orders.value
  }

  async function pay(id: number) {
    if (!demo) await api.post(`/orders/${id}/pay`)
    const o = orders.value.find(x => x.id === id); if (o) o.status = 'PAID'; persist()
  }

  async function cancelOrder(id: number) {
    if (!demo) await api.post(`/orders/${id}/cancel`)
    const o = orders.value.find(x => x.id === id); if (o) o.status = 'CANCELLED'; persist()
  }

  // 后台：商品
  async function loadAdminProducts() {
    adminProducts.value = await api.get('/admin/products') as any
  }
  async function createProduct(payload: Partial<Product>) {
    const p = await api.post('/admin/products', payload) as any
    await loadAdminProducts()
    return p
  }
  async function updateProduct(id: number, payload: Partial<Product>) {
    const p = await api.put(`/admin/products/${id}`, payload) as any
    await loadAdminProducts()
    return p
  }
  async function deleteProduct(id: number) {
    await api.delete(`/admin/products/${id}`)
    await loadAdminProducts()
  }

  // 后台：订单
  async function loadAdminOrders(params: Record<string, unknown> = {}) {
    const page: any = await api.get('/admin/orders', { params })
    adminOrders.value = page.records
  }
  async function adminOrderDetail(id: number) {
    return await api.get(`/admin/orders/${id}`) as any
  }
  async function updateOrderStatus(id: number, status: string) {
    const o = await api.put(`/admin/orders/${id}/status`, { status }) as any
    await loadAdminOrders()
    return o
  }

  // 后台：统计
  async function loadStats(days = 30) {
    stats.value = await api.get('/admin/stats', { params: { days } }) as any
    return stats.value
  }

  return {
    user, cart, orders, catalog, categoryList, total, adminProducts, adminOrders, stats, demo,
    cartCount, cartTotal,
    loadCategories, loadProducts, productDetail, register, login, logout,
    loadCart, add, setQuantity, remove, checkout, loadOrders, pay, cancelOrder,
    loadAdminProducts, createProduct, updateProduct, deleteProduct,
    loadAdminOrders, adminOrderDetail, updateOrderStatus, loadStats
  }
})
