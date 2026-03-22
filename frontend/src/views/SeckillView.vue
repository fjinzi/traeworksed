<template>
  <div class="container">
    <nav class="nav-bar">
      <h1>秒杀系统</h1>
      <router-link to="/admin" class="admin-link">商品管理</router-link>
    </nav>
    <div class="product-list">
      <div v-if="loading" class="loading">加载中...</div>
      <div v-else-if="error" class="error">{{ error }}</div>
      <div v-else-if="products.length === 0" class="empty">暂无秒杀商品</div>
      <div v-else class="product-card" v-for="product in products" :key="product.id"
           :class="{ 'inactive': !product.isActive }">
        <h2>{{ product.name }}</h2>
        <p class="description">{{ product.description }}</p>
        <div class="price-row">
          <span class="seckill-price">¥{{ product.price }}</span>
          <span class="original-price" v-if="product.originalPrice">¥{{ product.originalPrice }}</span>
        </div>
        <p class="stock">库存：{{ product.stock }}</p>
        <p class="time" v-if="product.startTime && product.endTime">
          {{ formatTime(product.startTime) }} - {{ formatTime(product.endTime) }}
        </p>
        <button
          @click="handleSeckill(product.id)"
          :disabled="!product.isActive || product.stock === 0"
          :class="{ 'disabled': !product.isActive || product.stock === 0 }"
        >
          {{ getButtonText(product) }}
        </button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'

interface Product {
  id: number
  name: string
  description: string
  price: number
  originalPrice: number
  stock: number
  startTime: string
  endTime: string
  isActive: boolean
  status: number
}

const products = ref<Product[]>([])
const loading = ref(false)
const error = ref('')

const formatTime = (time: string) => {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN')
}

const getButtonText = (product: Product) => {
  if (product.stock === 0) return '已售罄'
  if (!product.isActive) {
    const now = new Date()
    const startTime = new Date(product.startTime)
    if (now < startTime) return '即将开始'
    return '已结束'
  }
  return '立即秒杀'
}

const handleSeckill = async (productId: number) => {
  try {
    const response = await fetch(`/api/seckill/${productId}`, {
      method: 'POST',
    })
    const result = await response.json()
    if (result.success) {
      alert('秒杀成功！')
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
    const response = await fetch('/api/admin/product/active')
    const data = await response.json()
    if (data.success) {
      products.value = data.data || []
    } else {
      error.value = data.message || '获取商品失败'
    }
  } catch (e) {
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

.nav-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding-bottom: 15px;
  border-bottom: 2px solid #eee;
}

.nav-bar h1 {
  margin: 0;
  color: #333;
}

.admin-link {
  padding: 10px 20px;
  background: #42b983;
  color: white;
  text-decoration: none;
  border-radius: 4px;
  font-weight: bold;
}

.admin-link:hover {
  background: #3aa876;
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
  transition: transform 0.2s;
}

.product-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.15);
}

.product-card.inactive {
  opacity: 0.7;
  background: #f5f5f5;
}

.product-card h2 {
  margin: 0 0 10px 0;
  color: #333;
  font-size: 1.3em;
}

.description {
  color: #666;
  font-size: 0.9em;
  margin-bottom: 15px;
  min-height: 40px;
}

.price-row {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.seckill-price {
  font-size: 1.5em;
  color: #e74c3c;
  font-weight: bold;
}

.original-price {
  font-size: 1em;
  color: #999;
  text-decoration: line-through;
}

.stock {
  color: #666;
  margin-bottom: 10px;
}

.time {
  color: #999;
  font-size: 0.85em;
  margin-bottom: 15px;
}

button {
  width: 100%;
  padding: 12px;
  background: #e74c3c;
  color: white;
  border: none;
  border-radius: 4px;
  font-size: 1em;
  font-weight: bold;
  cursor: pointer;
  transition: background 0.3s;
}

button:hover:not(:disabled) {
  background: #c0392b;
}

button:disabled, button.disabled {
  background: #95a5a6;
  cursor: not-allowed;
}

.loading, .error, .empty {
  text-align: center;
  padding: 40px;
  font-size: 1.1em;
}

.error {
  color: #e74c3c;
}

.empty {
  color: #999;
}
</style>
