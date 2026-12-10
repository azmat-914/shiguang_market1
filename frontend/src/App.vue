<script setup lang="ts">
import { RouterLink, RouterView, useRouter } from 'vue-router'
import { ShoppingBag, Search, UserRound, LogOut, LayoutDashboard } from 'lucide-vue-next'
import { useAppStore } from './stores/app'

const store = useAppStore()
const router = useRouter()
function logout() { store.logout(); router.push('/') }
</script>

<template>
  <div class="app-shell">
    <div class="notice">满 299 元免运费 · 会员享 30 天安心退换</div>
    <header class="site-header">
      <RouterLink to="/" class="brand">
        <span class="brand-mark">拾</span>
        <span><b>拾光集市</b><small>SHIGUANG MARKET</small></span>
      </RouterLink>
      <nav>
        <RouterLink to="/">本期选物</RouterLink>
        <RouterLink to="/?category=1">居家</RouterLink>
        <RouterLink to="/?category=3">风味</RouterLink>
      </nav>
      <div class="header-actions">
        <RouterLink to="/" class="icon-link" title="搜索"><Search :size="19" /></RouterLink>
        <RouterLink v-if="store.user?.role === 'admin'" to="/admin" class="icon-link" title="管理后台"><LayoutDashboard :size="19" /></RouterLink>
        <RouterLink v-if="store.user" to="/orders" class="user-link"><UserRound :size="18" />{{ store.user.nickname }}</RouterLink>
        <RouterLink v-else to="/login" class="user-link"><UserRound :size="18" />登录</RouterLink>
        <RouterLink to="/cart" class="bag-link"><ShoppingBag :size="20" /><span>{{ store.cartCount }}</span></RouterLink>
        <button v-if="store.user" class="icon-button" title="退出登录" @click="logout"><LogOut :size="18" /></button>
      </div>
    </header>
    <main><RouterView /></main>
    <footer>
      <div><b>拾光集市</b><p>认真挑选，慢慢生活。</p></div>
      <div class="footer-meta"><span>正品保障</span><span>安心退换</span><span>隐私保护</span></div>
      <small>© 2026 SHIGUANG MARKET · 课程设计演示项目</small>
    </footer>
  </div>
</template>

