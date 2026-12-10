import { createRouter, createWebHashHistory, createWebHistory } from 'vue-router'
import { useAppStore } from './stores/app'

const router = createRouter({
  history: import.meta.env.VITE_DEMO_MODE === 'true' ? createWebHashHistory() : createWebHistory(),
  scrollBehavior: () => ({ top: 0 }),
  routes: [
    { path: '/', component: () => import('./views/ShopView.vue') },
    { path: '/product/:id', component: () => import('./views/ProductDetailView.vue') },
    { path: '/cart', component: () => import('./views/CartView.vue'), meta: { requiresAuth: true } },
    { path: '/orders', component: () => import('./views/OrdersView.vue'), meta: { requiresAuth: true } },
    { path: '/login', component: () => import('./views/LoginView.vue') },
    { path: '/admin', component: () => import('./views/AdminView.vue'), meta: { requiresAuth: true, admin: true } }
  ]
})

router.beforeEach((to) => {
  const store = useAppStore()
  if (to.meta.requiresAuth && !store.user) return { path: '/login', query: { redirect: to.fullPath } }
  if (to.meta.admin && store.user?.role !== 'admin') return { path: '/' }
  return true
})

export default router
