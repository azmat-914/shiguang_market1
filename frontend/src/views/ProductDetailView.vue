<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Minus, Plus, ShoppingBag, ArrowLeft } from 'lucide-vue-next'
import { ElMessage } from 'element-plus'
import { useAppStore } from '../stores/app'
import type { Product } from '../types'

const route = useRoute()
const router = useRouter()
const store = useAppStore()
const product = ref<Product | null>(null)
const loading = ref(false)
const quantity = ref(1)

async function load() {
  const id = Number(route.params.id)
  if (!id) return
  loading.value = true
  try {
    product.value = await store.productDetail(id) as Product
  } catch (e: any) { ElMessage.error(e.message) }
  finally { loading.value = false }
}

function changeQty(delta: number) {
  if (!product.value) return
  quantity.value = Math.max(1, Math.min(product.value.stock, quantity.value + delta))
}

async function addToCart() {
  if (!store.user) return router.push('/login')
  if (!product.value) return
  try {
    await store.add(product.value, quantity.value)
    ElMessage.success('已放入购物袋')
  } catch (e: any) { ElMessage.error(e.message) }
}

async function buyNow() {
  if (!store.user) return router.push('/login')
  if (!product.value) return
  try {
    await store.add(product.value, quantity.value)
    router.push('/cart')
  } catch (e: any) { ElMessage.error(e.message) }
}

onMounted(load)
</script>

<template>
  <section class="page-wrap detail-page">
    <button class="back-link" @click="router.push('/')"><ArrowLeft :size="16" /> 返回选物</button>
    <div v-if="loading" class="loading">正在加载商品...</div>
    <div v-else-if="!product" class="empty-state large"><h2>商品不存在或已下架</h2></div>
    <div v-else class="detail-layout">
      <div class="detail-image"><img :src="product.imageUrl" :alt="product.name" /></div>
      <div class="detail-info">
        <h1>{{ product.name }}</h1>
        <div class="price"><b>¥{{ product.price.toFixed(2) }}</b><span>库存 {{ product.stock }} 件</span></div>
        <p class="description">{{ product.description || '暂无简介' }}</p>
        <div class="quantity">
          <button @click="changeQty(-1)"><Minus :size="15" /></button>
          <b>{{ quantity }}</b>
          <button @click="changeQty(1)"><Plus :size="15" /></button>
        </div>
        <div class="detail-actions">
          <button class="outline-button" :disabled="product.stock <= 0" @click="addToCart"><ShoppingBag :size="17" /> 加入购物袋</button>
          <button class="primary-button" :disabled="product.stock <= 0" @click="buyNow">立即购买</button>
        </div>
      </div>
    </div>
  </section>
</template>
