<template>
  <div class="container">
    <h1>🔥 限时秒杀 🔥</h1>
    <div class="product-list">
      <div v-if="loading" class="loading">
        <div class="spinner"></div>
        <p>加载中...</p>
      </div>
      <div v-else-if="error" class="error">{{ error }}</div>
      <div v-else-if="products.length === 0" class="empty">
        <p>暂无秒杀商品，请前往管理页面添加商品</p>
        <router-link to="/admin" class="btn btn-primary">去添加商品</router-link>
      </div>
      <div v-else class="product-card" v-for="product in products" :key="product.id">
        <div class="product-image">
          <span class="product-icon">📱</span>
        </div>
        <div class="product-info">
          <h2>{{ product.name }}</h2>
          <div class="price-section">
            <span class="current-price">¥{{ product.price }}</span>
            <span class="original-price">¥{{ Math.round(product.price * 1.5) }}</span>
          </div>
          <div class="stock-section">
            <span class="stock-label">库存：</span>
            <span class="stock-value">{{ product.stock }}</span>
            <span class="stock-unit">件</span>
          </div>
          <div class="progress-bar">
            <div class="progress" :style="{ width: Math.max(0, (1 - product.stock / 1000)) * 100 + '%' }"></div>
          </div>
          <button 
            @click="handleSeckill(product.id)" 
            :disabled="product.stock === 0 || seckillLoading"
            class="seckill-btn"
          >
            <span v-if="!seckillLoading">{{ product.stock === 0 ? '已售罄' : '立即秒杀' }}</span>
            <span v-else class="loading-text">抢购中...</span>
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useSeckillStore } from '../store/seckill'

const seckillStore = useSeckillStore()
const loading = ref(false)
const seckillLoading = ref(false)
const error = ref('')
const products = ref<any[]>([])

const handleSeckill = async (productId: number) => {
  if (seckillLoading.value) return
  
  seckillLoading.value = true
  try {
    const response = await fetch(`/api/seckill/${productId}`, {
      method: 'POST',
    })
    const result = await response.json()
    if (result.success) {
      alert('🎉 恭喜！秒杀成功！订单正在处理中...')
      await fetchProducts()
    } else {
      alert('😢 ' + (result.message || '秒杀失败，请稍后重试'))
    }
  } catch (e) {
    alert('💥 秒杀失败：网络错误，请稍后重试')
  } finally {
    seckillLoading.value = false
  }
}

const fetchProducts = async () => {
  loading.value = true
  error.value = ''
  try {
    const response = await fetch('/api/seckill/products')
    const data = await response.json()
    if (data.success) {
      products.value = data.data || []
    } else {
      error.value = data.message || '获取商品失败'
    }
  } catch (e) {
    console.error('获取商品失败:', e)
    error.value = '获取商品失败：网络错误'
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
  padding: 40px 20px;
}

h1 {
  text-align: center;
  color: #e74c3c;
  margin-bottom: 40px;
  font-size: 32px;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.1);
}

.product-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
}

.loading {
  grid-column: 1 / -1;
  text-align: center;
  padding: 60px 20px;
  color: #666;
}

.spinner {
  width: 40px;
  height: 40px;
  border: 4px solid #f3f3f3;
  border-top: 4px solid #e74c3c;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 16px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.error,
.empty {
  grid-column: 1 / -1;
  text-align: center;
  padding: 60px 20px;
  color: #666;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.error {
  color: #e74c3c;
}

.empty p {
  margin-bottom: 20px;
  font-size: 16px;
}

.product-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.product-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
}

.product-image {
  height: 160px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.product-image::before {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: linear-gradient(
    to bottom right,
    rgba(255, 255, 255, 0.1) 0%,
    rgba(255, 255, 255, 0.3) 50%,
    rgba(255, 255, 255, 0.1) 100%
  );
  transform: rotate(45deg);
  animation: shine 3s infinite;
}

@keyframes shine {
  0% { transform: translateX(-100%) rotate(45deg); }
  100% { transform: translateX(100%) rotate(45deg); }
}

.product-icon {
  font-size: 64px;
  z-index: 1;
}

.product-info {
  padding: 20px;
}

.product-info h2 {
  margin: 0 0 12px;
  color: #333;
  font-size: 18px;
  font-weight: 600;
  line-height: 1.4;
}

.price-section {
  display: flex;
  align-items: baseline;
  gap: 8px;
  margin-bottom: 12px;
}

.current-price {
  font-size: 28px;
  font-weight: 700;
  color: #e74c3c;
}

.original-price {
  font-size: 14px;
  color: #999;
  text-decoration: line-through;
}

.stock-section {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-bottom: 12px;
}

.stock-label {
  color: #666;
  font-size: 14px;
}

.stock-value {
  color: #e74c3c;
  font-size: 20px;
  font-weight: 600;
}

.stock-unit {
  color: #666;
  font-size: 14px;
}

.progress-bar {
  height: 6px;
  background: #f0f0f0;
  border-radius: 3px;
  overflow: hidden;
  margin-bottom: 16px;
}

.progress {
  height: 100%;
  background: linear-gradient(90deg, #e74c3c, #ff6b6b);
  border-radius: 3px;
  transition: width 0.3s ease;
}

.seckill-btn {
  width: 100%;
  padding: 14px;
  background: linear-gradient(135deg, #e74c3c 0%, #c0392b 100%);
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 16px;
  font-weight: 600;
  transition: all 0.2s;
  position: relative;
  overflow: hidden;
}

.seckill-btn:hover:not(:disabled) {
  transform: scale(1.02);
  box-shadow: 0 4px 12px rgba(231, 76, 60, 0.4);
}

.seckill-btn:active:not(:disabled) {
  transform: scale(0.98);
}

.seckill-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
}

.loading-text {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.loading-text::after {
  content: '';
  width: 16px;
  height: 16px;
  border: 2px solid #fff;
  border-top-color: transparent;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

.btn {
  display: inline-block;
  padding: 10px 20px;
  border-radius: 6px;
  text-decoration: none;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.2s;
  border: none;
  cursor: pointer;
}

.btn-primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}
</style>
