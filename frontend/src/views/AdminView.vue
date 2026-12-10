<script setup lang="ts">
import { onMounted, onBeforeUnmount, ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { TrendingUp, ShoppingCart, Package, Plus, Pencil, Trash2, Eye } from 'lucide-vue-next'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAppStore } from '../stores/app'
import type { Product, Order } from '../types'
import { ORDER_STATUS } from '../types'

const store = useAppStore()
const router = useRouter()
const tab = ref('overview')
const chartEl = ref<HTMLElement>()
let chart: echarts.ECharts | undefined

// 商品表单
const productDialog = ref(false)
const editing = ref<Product | null>(null)
const productForm = reactive({ name: '', categoryId: 0, price: 0, stock: 0, description: '', imageUrl: '', active: true })

// 订单
const orderFilter = reactive({ status: '', keyword: '' })
const orderDetail = ref<Order | null>(null)
const orderStatus = ref('')

const summary = computed(() => store.stats?.summary)
const trend = computed(() => store.stats?.trend ?? [])
const topProducts = computed(() => store.stats?.topProducts ?? [])

function categoryName(id: number) { return store.categoryList.find(c => c.id === id)?.name ?? '-' }

async function loadAll() {
  await Promise.all([store.loadCategories(), store.loadAdminProducts(), store.loadAdminOrders(), store.loadStats(7)])
  renderChart()
}

function renderChart() {
  if (!chartEl.value) return
  chart = echarts.init(chartEl.value)
  chart.setOption({
    grid: { left: 38, right: 20, top: 28, bottom: 32 },
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: trend.value.map(x => x.date), axisLine: { lineStyle: { color: '#d9d5cc' } }, axisTick: { show: false } },
    yAxis: { type: 'value', splitLine: { lineStyle: { color: '#eeeae2' } } },
    series: [{ type: 'line', data: trend.value.map(x => x.revenue), smooth: true, symbolSize: 7,
      lineStyle: { width: 3, color: '#b54a2a' }, itemStyle: { color: '#b54a2a' },
      areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(181,74,42,.22)' }, { offset: 1, color: 'rgba(181,74,42,0)' }]) } }]
  })
}

// 商品操作
function openCreate() {
  editing.value = null
  Object.assign(productForm, { name: '', categoryId: 0, price: 0, stock: 0, description: '', imageUrl: '', active: true })
  productDialog.value = true
}
function openEdit(p: Product) {
  editing.value = p
  Object.assign(productForm, { name: p.name, categoryId: p.categoryId, price: p.price, stock: p.stock, description: p.description, imageUrl: p.imageUrl, active: p.active })
  productDialog.value = true
}
async function saveProduct() {
  if (!productForm.name || !productForm.categoryId) { ElMessage.error('请填写商品名称并选择分类'); return }
  try {
    if (editing.value) { await store.updateProduct(editing.value.id, { ...productForm }); ElMessage.success('商品已更新') }
    else { await store.createProduct({ ...productForm }); ElMessage.success('商品已新增') }
    productDialog.value = false
  } catch (e: any) { ElMessage.error(e.message) }
}
async function removeProduct(p: Product) {
  try {
    await ElMessageBox.confirm(`确定删除商品「${p.name}」吗？`, '确认删除', { type: 'warning' })
    await store.deleteProduct(p.id)
    ElMessage.success('已删除')
  } catch (e: any) { if (e !== 'cancel') ElMessage.error(e.message) }
}

// 订单操作
async function searchOrders() {
  await store.loadAdminOrders({ status: orderFilter.status || undefined, keyword: orderFilter.keyword || undefined })
}
async function viewOrder(o: Order) {
  const detail = await store.adminOrderDetail(o.id) as Order
  orderDetail.value = detail
  orderStatus.value = detail.status
}
async function changeStatus() {
  const current = orderDetail.value
  if (!current) return
  try {
    await store.updateOrderStatus(current.id, orderStatus.value)
    ElMessage.success('状态已更新')
    orderDetail.value = await store.adminOrderDetail(current.id) as Order
  } catch (e: any) { ElMessage.error(e.message) }
}

onMounted(() => {
  if (store.user?.role !== 'admin') { router.push('/login'); return }
  loadAll()
})
onBeforeUnmount(() => chart?.dispose())
</script>

<template>
  <section class="admin-shell">
    <aside class="admin-nav">
      <div><span class="eyebrow">SALES DESK</span><h1>销售工作台</h1></div>
      <button :class="{active:tab==='overview'}" @click="tab='overview'">经营概览</button>
      <button :class="{active:tab==='products'}" @click="tab='products'">商品目录</button>
      <button :class="{active:tab==='orders'}" @click="tab='orders'">订单管理</button>
      <p>数据更新时间<br><b>{{ new Date().toLocaleString() }}</b></p>
    </aside>

    <div class="admin-content">
      <header><div><span class="eyebrow">DASHBOARD</span><h2>{{ tab==='overview'?'经营概览':tab==='products'?'商品目录':'订单管理' }}</h2></div></header>

      <template v-if="tab==='overview'">
        <div class="metrics">
          <article><span><TrendingUp :size="18" />累计销售额</span><b>¥{{ Number(summary?.revenue ?? 0).toLocaleString() }}</b><small>已支付/已发货/已完成</small></article>
          <article><span><ShoppingCart :size="18" />订单总数</span><b>{{ summary?.orderCount ?? 0 }}</b><small>成交订单数</small></article>
          <article><span><Package :size="18" />累计销量</span><b>{{ summary?.units ?? 0 }}</b><small>成交商品件数</small></article>
        </div>
        <div class="chart-panel"><div><h3>近 7 天销售趋势</h3><p>按已支付、已发货和已完成订单聚合</p></div><div ref="chartEl" class="chart"></div></div>
        <div class="rank-panel">
          <h3>热销商品排行</h3>
          <div v-if="!topProducts.length" class="empty-state">暂无销售数据</div>
          <div v-for="(p,index) in topProducts" :key="p.name">
            <span>0{{ index+1 }}</span><b>{{ p.name }}</b><em>{{ p.units }} 件</em><strong>¥{{ Number(p.revenue).toLocaleString() }}</strong>
          </div>
        </div>
      </template>

      <div v-if="tab==='products'" class="data-table">
        <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:16px">
          <span style="color:var(--muted);font-size:12px">共 {{ store.adminProducts.length }} 件商品</span>
          <button class="primary-button" @click="openCreate"><Plus :size="16" /> 新增商品</button>
        </div>
        <div class="table-head" style="grid-template-columns:2fr .8fr .8fr .7fr .8fr 1fr">
          <span>商品</span><span>分类</span><span>价格</span><span>库存</span><span>状态</span><span>操作</span>
        </div>
        <div v-for="p in store.adminProducts" :key="p.id" class="table-row" style="grid-template-columns:2fr .8fr .8fr .7fr .8fr 1fr">
          <span class="product-cell"><img :src="p.imageUrl" /><b>{{ p.name }}</b></span>
          <span>{{ categoryName(p.categoryId) }}</span>
          <span>¥{{ p.price }}</span>
          <span>{{ p.stock }}</span>
          <span><i class="status-dot" :style="{background: p.active ? '#4c8a60' : '#b0acA2'}"></i>{{ p.active ? '销售中' : '已下架' }}</span>
          <span class="row-actions">
            <button class="outline-button" @click="openEdit(p)"><Pencil :size="14" /> 编辑</button>
            <button class="remove" @click="removeProduct(p)"><Trash2 :size="15" /></button>
          </span>
        </div>
      </div>

      <div v-if="tab==='orders'" class="data-table">
        <div class="order-filter">
          <select v-model="orderFilter.status">
            <option value="">全部状态</option>
            <option v-for="(label,key) in ORDER_STATUS" :key="key" :value="key">{{ label }}</option>
          </select>
          <input v-model="orderFilter.keyword" placeholder="订单号 / 收货人" />
          <button class="outline-button" @click="searchOrders">查询</button>
        </div>
        <div class="table-head orders" style="grid-template-columns:1.5fr .8fr .7fr .8fr .9fr .8fr">
          <span>订单号</span><span>收货人</span><span>金额</span><span>状态</span><span>下单时间</span><span>操作</span>
        </div>
        <div v-for="o in store.adminOrders" :key="o.id" class="table-row orders" style="grid-template-columns:1.5fr .8fr .7fr .8fr .9fr .8fr">
          <span><b>{{ o.orderNo }}</b></span>
          <span>{{ o.receiverName }}</span>
          <span>¥{{ o.totalAmount.toFixed(2) }}</span>
          <span>{{ ORDER_STATUS[o.status] ?? o.status }}</span>
          <span>{{ new Date(o.createdAt).toLocaleDateString() }}</span>
          <span><button class="outline-button" @click="viewOrder(o)"><Eye :size="14" /> 详情</button></span>
        </div>
        <div v-if="!store.adminOrders.length" class="empty-state">暂无订单</div>
      </div>
    </div>

    <el-dialog v-model="productDialog" :title="editing ? '编辑商品' : '新增商品'" width="min(560px, 92vw)">
      <div class="checkout-form">
        <label>商品名称<input v-model="productForm.name" maxlength="120" /></label>
        <label>分类
          <select v-model.number="productForm.categoryId">
            <option :value="0" disabled>请选择分类</option>
            <option v-for="c in store.categoryList" :key="c.id" :value="c.id">{{ c.name }}</option>
          </select>
        </label>
        <label>价格（元）<input v-model.number="productForm.price" type="number" min="0" step="0.01" /></label>
        <label>库存<input v-model.number="productForm.stock" type="number" min="0" /></label>
        <label>图片链接<input v-model="productForm.imageUrl" /></label>
        <label>简介<textarea v-model="productForm.description" rows="3"></textarea></label>
        <label class="switch-label"><input type="checkbox" v-model="productForm.active" /> 上架销售</label>
      </div>
      <template #footer>
        <button class="outline-button" @click="productDialog=false">取消</button>
        <button class="primary-button" @click="saveProduct">保存</button>
      </template>
    </el-dialog>

    <el-dialog v-model="orderDetail" title="订单详情" width="min(620px, 92vw)">
      <div v-if="orderDetail">
        <p>订单号：<b>{{ orderDetail.orderNo }}</b></p>
        <p>收货人：{{ orderDetail.receiverName }} · {{ orderDetail.phone }}</p>
        <p>地址：{{ orderDetail.address }}</p>
        <div class="order-items">
          <div v-for="item in orderDetail.items" :key="item.productId">
            <img :src="item.imageUrl" />
            <p><b>{{ item.productName }}</b><span>¥{{ item.unitPrice }} × {{ item.quantity }}</span></p>
          </div>
        </div>
        <p>订单金额：<b>¥{{ orderDetail.totalAmount.toFixed(2) }}</b></p>
        <div class="status-change">
          <label>更新状态
            <select v-model="orderStatus">
              <option v-for="(label,key) in ORDER_STATUS" :key="key" :value="key">{{ label }}</option>
            </select>
          </label>
          <button class="primary-button" @click="changeStatus">保存状态</button>
        </div>
      </div>
    </el-dialog>
  </section>
</template>
