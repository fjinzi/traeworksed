import { defineStore } from 'pinia'
import { getAllProducts, type SeckillProduct } from '../api/product'

export const useSeckillStore = defineStore('seckill', {
  state: () => ({
    products: [] as SeckillProduct[],
    loading: false,
    error: ''
  }),
  getters: {
    getProduct: (state) => (id: number) => {
      return state.products.find(product => product.id === id)
    }
  },
  actions: {
    async fetchProducts() {
      this.loading = true
      this.error = ''
      try {
        const res = await getAllProducts()
        if (res.data.success) {
          this.products = res.data.data || []
        } else {
          this.error = res.data.message || '获取商品失败'
        }
      } catch (error) {
        this.error = '获取商品失败：' + error
      } finally {
        this.loading = false
      }
    }
  }
})