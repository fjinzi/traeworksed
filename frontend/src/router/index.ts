import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/SeckillHall.vue')
  },
  {
    path: '/admin',
    name: 'Admin',
    component: () => import('../views/ProductManage.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
