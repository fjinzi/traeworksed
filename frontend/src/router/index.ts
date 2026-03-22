import { createRouter, createWebHistory } from 'vue-router'
import SeckillView from '../views/SeckillView.vue'
import AdminView from '../views/AdminView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      name: 'seckill',
      component: SeckillView
    },
    {
      path: '/admin',
      name: 'admin',
      component: AdminView
    }
  ]
})

export default router
