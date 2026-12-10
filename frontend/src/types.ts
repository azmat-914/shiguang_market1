export interface Product {
  id: number; name: string; categoryId: number; price: number; stock: number
  description: string; imageUrl: string; images?: string; active: boolean
}
export interface Category { id: number; name: string; sortOrder?: number }
export interface User { id: number; email: string; nickname: string; role: 'customer' | 'admin'; phone?: string }
export interface CartItem { cartId?: number; product: Product; quantity: number; subtotal: number; available: boolean }
export interface OrderLine { productId: number; productName: string; imageUrl: string; unitPrice: number; quantity: number; subtotal: number }
export interface Order {
  id: number; orderNo: string; receiverName: string; phone: string; address: string
  totalAmount: number; status: string; paidAt?: string; createdAt: string; items: OrderLine[]
}
export interface PageResult<T> { records: T[]; total: number; current: number; size: number }
export interface StatsSummary { orderCount: number; revenue: number; units: number }
export interface StatsTrend { date: string; orderCount: number; revenue: number }
export interface TopProduct { name: string; units: number; revenue: number }
export interface Stats { summary: StatsSummary; trend: StatsTrend[]; topProducts: TopProduct[] }

export const ORDER_STATUS: Record<string, string> = {
  PENDING_PAYMENT: '待付款', PAID: '已付款', SHIPPED: '已发货', COMPLETED: '已完成', CANCELLED: '已取消'
}
