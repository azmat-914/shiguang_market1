<script setup lang="ts">
// 订单页：模拟收银台、确认支付与取消订单。AI 辅助生成，作者已阅读理解并对代码负责。
import { onMounted, ref } from 'vue'
import { PackageCheck, CreditCard, QrCode, Wallet } from 'lucide-vue-next'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAppStore } from '../stores/app'
import type { Order } from '../types'

const store = useAppStore()
const labels: Record<string,string> = { PENDING_PAYMENT:'待付款', PAID:'已付款', SHIPPED:'已发货', COMPLETED:'已完成', CANCELLED:'已取消' }

const dialogVisible = ref(false)
const payTarget = ref<Order | null>(null)
const payMethod = ref<'wechat' | 'alipay'>('wechat')
const submitting = ref(false)

function openPay(order: Order) {
  payTarget.value = order
  payMethod.value = 'wechat'
  dialogVisible.value = true
}

async function confirmPay() {
  if (!payTarget.value) return
  submitting.value = true
  try {
    await store.pay(payTarget.value.id)
    ElMessage.success('模拟支付成功，订单确认通知已生成')
    payTarget.value = null
    dialogVisible.value = false
    await store.loadOrders()
  } catch (e:any) {
    ElMessage.error(e.message)
  } finally {
    submitting.value = false
  }
}

async function cancelOrderById(id: number) {
  await store.cancelOrder(id)
}

async function cancelFromDialog() {
  if (!payTarget.value) return
  try {
    await ElMessageBox.confirm('确定要取消该订单吗？取消后库存将回滚。', '取消订单', {
      type: 'warning', confirmButtonText: '确定取消', cancelButtonText: '再想想'
    })
  } catch { return }
  try {
    await cancelOrderById(payTarget.value.id)
    ElMessage.success('订单已取消')
    payTarget.value = null
    dialogVisible.value = false
    await store.loadOrders()
  } catch (e:any) { ElMessage.error(e.message) }
}

async function cancelFromCard(order: Order) {
  try {
    await ElMessageBox.confirm('确定要取消该订单吗？取消后库存将回滚。', '取消订单', {
      type: 'warning', confirmButtonText: '确定取消', cancelButtonText: '再想想'
    })
  } catch { return }
  try {
    await cancelOrderById(order.id)
    ElMessage.success('订单已取消')
    await store.loadOrders()
  } catch (e:any) { ElMessage.error(e.message) }
}

onMounted(store.loadOrders)
</script>

<template>
  <section class="page-wrap orders-page">
    <div class="page-title"><span class="eyebrow">ORDER HISTORY</span><h1>我的订单</h1><p>每一件认真挑选的物品，都有迹可循。</p></div>
    <div v-if="!store.orders.length" class="empty-state large"><PackageCheck :size="38" /><h2>暂无订单</h2><RouterLink to="/" class="primary-button">去逛逛</RouterLink></div>
    <article v-for="order in store.orders" :key="order.id" class="order-card">
      <header><div><span>订单号</span><b>{{ order.orderNo }}</b></div><div><span>下单时间</span><b>{{ new Date(order.createdAt).toLocaleString() }}</b></div><em :class="order.status.toLowerCase()">{{ labels[order.status] }}</em></header>
      <div class="order-items"><div v-for="item in order.items" :key="item.productId"><img :src="item.imageUrl" /><p><b>{{ item.productName }}</b><span>¥{{ item.unitPrice }} × {{ item.quantity }}</span></p></div></div>
      <footer>
        <p>收货至 {{ order.address }}</p>
        <div class="order-actions">
          <span class="order-total">订单金额 <b>¥{{ order.totalAmount.toFixed(2) }}</b></span>
          <button v-if="order.status==='PENDING_PAYMENT'" class="primary-button" @click="openPay(order)"><CreditCard :size="17" />立即支付</button>
          <button v-if="order.status==='PENDING_PAYMENT'" class="ghost-button" @click="cancelFromCard(order)">取消订单</button>
        </div>
      </footer>
    </article>

    <el-dialog v-model="dialogVisible" title="收银台 · 模拟支付" width="min(520px, 92vw)" align-center>
      <div v-if="payTarget" class="pay-dialog">
        <div class="pay-summary">
          <div class="pay-row" v-for="item in payTarget.items" :key="item.productId">
            <img :src="item.imageUrl" :alt="item.productName" />
            <div class="pay-row-info"><b>{{ item.productName }}</b><span>¥{{ item.unitPrice }} × {{ item.quantity }}</span></div>
            <em>¥{{ item.subtotal.toFixed(2) }}</em>
          </div>
          <hr>
          <div class="pay-total"><span>订单金额</span><b>¥{{ payTarget.totalAmount.toFixed(2) }}</b></div>
        </div>

        <div class="pay-methods">
          <label class="pay-method" :class="{ active: payMethod === 'wechat' }">
            <input type="radio" v-model="payMethod" value="wechat" />
            <Wallet :size="20" /><span>微信支付（模拟）</span>
          </label>
          <label class="pay-method" :class="{ active: payMethod === 'alipay' }">
            <input type="radio" v-model="payMethod" value="alipay" />
            <Wallet :size="20" /><span>支付宝（模拟）</span>
          </label>
        </div>

        <div class="pay-qr">
          <QrCode :size="56" />
          <p>请使用{{ payMethod === 'wechat' ? '微信' : '支付宝' }}扫码，或点击下方按钮完成模拟支付</p>
        </div>
      </div>
      <template #footer>
        <button class="ghost-button" @click="cancelFromDialog">取消订单</button>
        <button class="primary-button" :disabled="submitting" @click="confirmPay">{{ submitting ? '支付中...' : '确认支付' }}</button>
      </template>
    </el-dialog>
  </section>
</template>

<style scoped>
.order-actions { display: flex; align-items: center; gap: 12px; }
.order-total { margin-right: auto; }
.ghost-button { border: 1px solid #d8cfc0; background: #fff; color: #5b5347; border-radius: 8px; padding: 9px 16px; cursor: pointer; font-size: 14px; }
.ghost-button:hover { background: #f4efe6; }

.pay-dialog { display: flex; flex-direction: column; gap: 18px; }
.pay-summary .pay-row { display: flex; align-items: center; gap: 12px; padding: 8px 0; }
.pay-summary .pay-row img { width: 48px; height: 48px; object-fit: cover; border-radius: 8px; }
.pay-row-info { flex: 1; display: flex; flex-direction: column; gap: 2px; }
.pay-row-info span { color: #8a8172; font-size: 13px; }
.pay-row em { font-style: normal; font-weight: 600; }
.pay-total { display: flex; justify-content: space-between; padding-top: 12px; font-size: 16px; }

.pay-methods { display: flex; gap: 12px; }
.pay-method { flex: 1; display: flex; align-items: center; gap: 10px; border: 1px solid #e2dacd; border-radius: 10px; padding: 14px; cursor: pointer; }
.pay-method.active { border-color: #8a6d3b; background: #faf5ec; }
.pay-method input { accent-color: #8a6d3b; }

.pay-qr { display: flex; flex-direction: column; align-items: center; gap: 8px; padding: 18px; background: #f7f3ea; border-radius: 12px; color: #6b6255; }
.pay-qr p { margin: 0; font-size: 13px; }
</style>
