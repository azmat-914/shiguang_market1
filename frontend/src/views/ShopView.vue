<script setup lang="ts">
import { onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { Search, SlidersHorizontal, ShoppingBag, ArrowRight } from 'lucide-vue-next'
import { ElMessage } from 'element-plus'
import { useAppStore } from '../stores/app'

const store = useAppStore()
const router = useRouter()
const keyword = ref('')
const category = ref(0)
const sort = ref('default')
const minPrice = ref<number | undefined>()
const maxPrice = ref<number | undefined>()
const page = ref(1)
const size = 12
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    await store.loadProducts({
      page: page.value, size,
      keyword: keyword.value || undefined,
      categoryId: category.value || undefined,
      minPrice: minPrice.value, maxPrice: maxPrice.value,
      sort: sort.value
    })
  } catch (e: any) { ElMessage.error(e.message) }
  finally { loading.value = false }
}

function resetPage() { page.value = 1; load() }

function goDetail(id: number) { router.push(`/product/${id}`) }

async function add(product: any) {
  try { await store.add(product); ElMessage.success('已放入购物袋') }
  catch (e: any) { ElMessage.error(e.message) }
}

let timer: number
watch(keyword, () => { window.clearTimeout(timer); timer = window.setTimeout(resetPage, 300) })
watch([category, sort, minPrice, maxPrice], resetPage)

onMounted(async () => { await store.loadCategories(); load() })
</script>

<template>
  <section class="hero">
    <div class="hero-copy">
      <span class="eyebrow">WINTER EDIT · 2026</span>
      <h1>把日常，<br><i>过成值得收藏的片段</i></h1>
      <p>从一只杯子、一支笔开始，挑选那些能陪你用很久的东西。</p>
      <a href="#collection" class="hero-cta">浏览本期选物 <ArrowRight :size="18" /></a>
    </div>
    <div class="hero-image" role="img" aria-label="冬日家居生活选物"></div>
    <aside class="hero-note"><b>08</b><span>件本期<br>编辑精选</span></aside>
  </section>

  <section id="collection" class="collection">
    <div class="section-heading">
      <div><span class="eyebrow">CURATED GOODS</span><h2>本期选物</h2></div>
      <p>不过度追逐潮流，只挑选设计克制、材质诚实、经得起日常使用的物件。</p>
    </div>
    <div class="shop-toolbar">
      <div class="category-tabs">
        <button :class="{active: category===0}" @click="category=0">全部</button>
        <button v-for="item in store.categoryList" :key="item.id" :class="{active: category===item.id}" @click="category=item.id">{{ item.name }}</button>
      </div>
      <div class="filters">
        <label><Search :size="17" /><input v-model="keyword" placeholder="搜索好物" /></label>
        <label><SlidersHorizontal :size="16" />
          <select v-model="sort"><option value="default">编辑排序</option><option value="priceAsc">价格从低到高</option><option value="priceDesc">价格从高到低</option></select>
        </label>
        <label class="price-range">
          <input v-model.number="minPrice" type="number" min="0" placeholder="最低价" />
          <span>-</span>
          <input v-model.number="maxPrice" type="number" min="0" placeholder="最高价" />
        </label>
      </div>
    </div>
    <div v-if="loading" class="loading">正在整理选物...</div>
    <div v-else class="product-grid">
      <article v-for="product in store.catalog" :key="product.id" class="product-card" @click="goDetail(product.id)">
        <div class="product-image">
          <img :src="product.imageUrl" :alt="product.name" />
          <button title="加入购物袋" @click.stop="add(product)"><ShoppingBag :size="19" /></button>
        </div>
        <div class="product-info">
          <div><h3>{{ product.name }}</h3><p>{{ product.description }}</p></div>
          <div class="price"><b>¥{{ product.price.toFixed(2) }}</b><span>库存 {{ product.stock }}</span></div>
        </div>
      </article>
    </div>
    <div v-if="!loading && !store.catalog.length" class="empty-state">没有找到匹配的商品，换个关键词试试。</div>

    <div v-if="store.total > size" class="pagination">
      <button :disabled="page <= 1" @click="page--; load()">上一页</button>
      <span>{{ page }} / {{ Math.ceil(store.total / size) }}</span>
      <button :disabled="page * size >= store.total" @click="page++; load()">下一页</button>
    </div>
  </section>
</template>
