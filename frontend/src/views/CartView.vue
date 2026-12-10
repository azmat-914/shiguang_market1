<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Minus, Plus, Trash2, ArrowRight, ShoppingBag } from 'lucide-vue-next'
import { ElMessage } from 'element-plus'
import { useAppStore } from '../stores/app'

const store = useAppStore()
const router = useRouter()
const showCheckout = ref(false)
const form = reactive({ receiverName: '陈拾光', phone: '13800000002', address: '上海市静安区常德路88号' })
async function quantity(line:any, delta:number) {
  const target = Math.max(1, Math.min(line.product.stock, line.quantity + delta))
  try { await store.setQuantity(line.product.id, target) } catch(e:any) { ElMessage.error(e.message) }
}
async function checkout() {
  if (!store.user) return router.push('/login')
  try {
    const order = await store.checkout(form)
    ElMessage.success('订单创建成功')
    router.push('/orders')
    return order
  } catch (e:any) { ElMessage.error(e.message) }
}
onMounted(() => { if (store.user) store.loadCart() })
</script>

<template>
  <section class="page-wrap cart-page">
    <div class="page-title"><span class="eyebrow">YOUR SELECTION</span><h1>购物袋</h1><p>{{ store.cartCount }} 件好物，等待与你见面。</p></div>
    <div v-if="!store.cart.length" class="empty-state large"><ShoppingBag :size="38" /><h2>购物袋还是空的</h2><p>去选一些能陪你很久的东西吧。</p><RouterLink to="/" class="primary-button">开始逛逛</RouterLink></div>
    <div v-else class="cart-layout">
      <div class="cart-lines">
        <article v-for="line in store.cart" :key="line.product.id">
          <img :src="line.product.imageUrl" :alt="line.product.name" />
          <div class="line-copy"><span>SHIGUANG SELECT</span><h3>{{ line.product.name }}</h3><p>¥{{ line.product.price.toFixed(2) }}</p></div>
          <div class="quantity"><button @click="quantity(line,-1)"><Minus :size="15" /></button><b>{{ line.quantity }}</b><button @click="quantity(line,1)"><Plus :size="15" /></button></div>
          <b class="subtotal">¥{{ (line.product.price * line.quantity).toFixed(2) }}</b>
          <button class="remove" title="移除" @click="store.remove(line.product.id)"><Trash2 :size="18" /></button>
        </article>
      </div>
      <aside class="summary">
        <h2>订单小计</h2><div><span>商品金额</span><b>¥{{ store.cartTotal.toFixed(2) }}</b></div><div><span>配送费</span><b>免运费</b></div>
        <hr><div class="summary-total"><span>合计</span><b>¥{{ store.cartTotal.toFixed(2) }}</b></div>
        <button class="primary-button" @click="showCheckout=true">去结算 <ArrowRight :size="18" /></button>
        <p>提交订单即表示你同意服务条款与隐私政策。</p>
      </aside>
    </div>
    <el-dialog v-model="showCheckout" title="确认收货信息" width="min(520px, 92vw)">
      <div class="checkout-form"><label>收货人<input v-model="form.receiverName" /></label><label>手机号<input v-model="form.phone" /></label><label>详细地址<textarea v-model="form.address"></textarea></label></div>
      <template #footer><button class="primary-button" @click="checkout">提交订单</button></template>
    </el-dialog>
  </section>
</template>
