<template>
  <div class="container">
    <h1>秒杀系统</h1>
    <div class="product-list">
      <div v-if="loading">加载中...</div>
      <div v-else-if="error" class="error">{{ error }}</div>
      <div v-else class="product-card" v-for="product in products" :key="product.id">
        <h2>{{ product.name }}</h2>
        <p>价格：¥{{ product.price }}</p>
        <p>库存：{{ product.stock }}</p>
        <button @click="handleSeckill(product.id)" :disabled="product.stock === 0">
          {{ product.stock === 0 ? '已售罄' : '立即秒杀' }}
        </button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useSeckillStore } from './store/seckill'

const seckillStore = useSeckillStore()
const loading = ref(false)
const error = ref('')
const products = ref<any[]>([])

const handleSeckill = async (productId: number) => {
  try {
    const response = await fetch(`/api/seckill/${productId}`, {
      method: 'POST',
    })
    const result = await response.json()
    if (result.success) {
      alert('秒杀成功！')
      // 刷新库存
      await fetchProducts()
    } else {
      alert(result.message || '秒杀失败')
    }
  } catch (e) {
    alert('秒杀失败：' + e)
  }
}

const fetchProducts = async () => {
  loading.value = true
  error.value = ''
  try {
    console.log('开始请求 /api/seckill/products')
    const response = await fetch('/api/seckill/products')
    console.log('响应状态:', response.status)
    const data = await response.json()
    console.log('响应数据:', data)
    if (data.success) {
      products.value = data.data || []
      console.log('商品列表:', products.value)
    } else {
      error.value = data.message || '获取商品失败'
    }
  } catch (e) {
    console.error('获取商品失败:', e)
    error.value = '获取商品失败：' + e
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchProducts()
})
</script>

<style scoped>
.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

h1 {
  text-align: center;
  color: #333;
  margin-bottom: 30px;
}

.product-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.product-card {
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 20px;
  background: #fff;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.product-card h2 {
  margin: 0 0 10px;
  color: #333;
}

.product-card p {
  margin: 8px 0;
  color: #666;
}

.product-card button {
  width: 100%;
  padding: 12px;
  margin-top: 15px;
  background: #e74c3c;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
  transition: background 0.3s;
}

.product-card button:hover:not(:disabled) {
  background: #c0392b;
}

.product-card button:disabled {
  background: #ccc;
  cursor: not-allowed;
}

.error {
  color: #e74c3c;
  text-align: center;
  padding: 20px;
}
</style>
