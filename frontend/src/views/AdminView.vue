<template>
  <div class="container">
    <nav class="nav-bar">
      <h1>秒杀商品管理</h1>
      <router-link to="/" class="back-link">返回秒杀页面</router-link>
    </nav>

    <div class="toolbar">
      <button class="btn-primary" @click="showAddModal = true">+ 添加商品</button>
      <button class="btn-secondary" @click="syncAllToRedis">同步所有到Redis</button>
      <div class="search-box">
        <input
          v-model="searchKeyword"
          placeholder="搜索商品名称"
          @keyup.enter="handleSearch"
        />
        <button @click="handleSearch">搜索</button>
      </div>
    </div>

    <div class="table-container">
      <table>
        <thead>
          <tr>
            <th>ID</th>
            <th>商品名称</th>
            <th>秒杀价</th>
            <th>原价</th>
            <th>库存</th>
            <th>开始时间</th>
            <th>结束时间</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="product in products" :key="product.id">
            <td>{{ product.id }}</td>
            <td>{{ product.name }}</td>
            <td class="price">¥{{ product.price }}</td>
            <td class="original-price">¥{{ product.originalPrice || '-' }}</td>
            <td>{{ product.stock }}</td>
            <td>{{ formatTime(product.startTime) }}</td>
            <td>{{ formatTime(product.endTime) }}</td>
            <td>
              <span :class="['status', product.status === 1 ? 'active' : 'inactive']">
                {{ product.status === 1 ? '上架' : '下架' }}
              </span>
            </td>
            <td class="actions">
              <button class="btn-edit" @click="editProduct(product)">编辑</button>
              <button class="btn-sync" @click="syncToRedis(product.id)">同步</button>
              <button class="btn-delete" @click="deleteProduct(product.id)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-if="products.length === 0" class="no-data">暂无数据</div>
    </div>

    <!-- 添加/编辑商品弹窗 -->
    <div v-if="showAddModal || showEditModal" class="modal-overlay" @click.self="closeModal">
      <div class="modal">
        <h2>{{ showEditModal ? '编辑商品' : '添加商品' }}</h2>
        <form @submit.prevent="handleSubmit">
          <div class="form-group">
            <label>商品名称 *</label>
            <input v-model="form.name" required placeholder="请输入商品名称" />
          </div>
          <div class="form-group">
            <label>商品描述</label>
            <textarea v-model="form.description" rows="3" placeholder="请输入商品描述"></textarea>
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>秒杀价格 *</label>
              <input v-model.number="form.price" type="number" step="0.01" min="0.01" required placeholder="请输入秒杀价格" />
            </div>
            <div class="form-group">
              <label>原价</label>
              <input v-model.number="form.originalPrice" type="number" step="0.01" min="0" placeholder="请输入原价" />
            </div>
          </div>
          <div class="form-group">
            <label>库存数量 *</label>
            <input v-model.number="form.stock" type="number" min="0" required placeholder="请输入库存数量" />
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>开始时间 *</label>
              <input v-model="form.startTime" type="datetime-local" required />
            </div>
            <div class="form-group">
              <label>结束时间 *</label>
              <input v-model="form.endTime" type="datetime-local" required />
            </div>
          </div>
          <div class="form-group">
            <label>状态</label>
            <select v-model="form.status">
              <option :value="1">上架</option>
              <option :value="0">下架</option>
            </select>
          </div>
          <div class="form-actions">
            <button type="button" class="btn-cancel" @click="closeModal">取消</button>
            <button type="submit" class="btn-submit" :disabled="submitting">
              {{ submitting ? '提交中...' : '保存' }}
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, reactive } from 'vue'

interface Product {
  id: number
  name: string
  description: string
  price: number
  originalPrice: number
  stock: number
  startTime: string
  endTime: string
  status: number
}

const products = ref<Product[]>([])
const showAddModal = ref(false)
const showEditModal = ref(false)
const submitting = ref(false)
const searchKeyword = ref('')

const form = reactive({
  id: 0,
  name: '',
  description: '',
  price: 0,
  originalPrice: 0,
  stock: 0,
  startTime: '',
  endTime: '',
  status: 1
})

const formatTime = (time: string) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

const resetForm = () => {
  form.id = 0
  form.name = ''
  form.description = ''
  form.price = 0
  form.originalPrice = 0
  form.stock = 0
  form.startTime = ''
  form.endTime = ''
  form.status = 1
}

const closeModal = () => {
  showAddModal.value = false
  showEditModal.value = false
  resetForm()
}

const editProduct = (product: Product) => {
  Object.assign(form, product)
  form.startTime = formatDateTimeLocal(product.startTime)
  form.endTime = formatDateTimeLocal(product.endTime)
  showEditModal.value = true
}

const formatDateTimeLocal = (time: string) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toISOString().slice(0, 16)
}

const handleSubmit = async () => {
  submitting.value = true
  try {
    const url = showEditModal.value ? `/api/admin/product/${form.id}` : '/api/admin/product'
    const method = showEditModal.value ? 'PUT' : 'POST'

    const submitData = {
      ...form,
      price: Number(form.price),
      originalPrice: Number(form.originalPrice),
      stock: Number(form.stock)
    }

    const response = await fetch(url, {
      method,
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(submitData)
    })
    const result = await response.json()

    if (result.success) {
      alert(showEditModal.value ? '商品更新成功！' : '商品添加成功！')
      closeModal()
      fetchProducts()
    } else {
      alert(result.message || '操作失败')
    }
  } catch (e) {
    alert('操作失败：' + e)
  } finally {
    submitting.value = false
  }
}

const deleteProduct = async (id: number) => {
  if (!confirm('确定要删除该商品吗？')) return

  try {
    const response = await fetch(`/api/admin/product/${id}`, { method: 'DELETE' })
    const result = await response.json()

    if (result.success) {
      alert('商品删除成功！')
      fetchProducts()
    } else {
      alert(result.message || '删除失败')
    }
  } catch (e) {
    alert('删除失败：' + e)
  }
}

const syncToRedis = async (id: number) => {
  try {
    const response = await fetch(`/api/admin/product/sync/${id}`, { method: 'POST' })
    const result = await response.json()

    if (result.success) {
      alert('同步到Redis成功！')
    } else {
      alert(result.message || '同步失败')
    }
  } catch (e) {
    alert('同步失败：' + e)
  }
}

const syncAllToRedis = async () => {
  if (!confirm('确定要同步所有商品到Redis吗？')) return

  try {
    const response = await fetch('/api/admin/product/sync-all', { method: 'POST' })
    const result = await response.json()

    if (result.success) {
      alert('所有商品同步到Redis成功！')
    } else {
      alert(result.message || '同步失败')
    }
  } catch (e) {
    alert('同步失败：' + e)
  }
}

const handleSearch = () => {
  fetchProducts()
}

const fetchProducts = async () => {
  try {
    let url = '/api/admin/product/list'
    if (searchKeyword.value) {
      url += `?keyword=${encodeURIComponent(searchKeyword.value)}`
    }

    const response = await fetch(url)
    const data = await response.json()

    if (data.success) {
      products.value = data.data || []
    } else {
      alert(data.message || '获取商品列表失败')
    }
  } catch (e) {
    alert('获取商品列表失败：' + e)
  }
}

onMounted(() => {
  fetchProducts()
})
</script>

<style scoped>
.container {
  max-width: 1400px;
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

.back-link {
  padding: 10px 20px;
  background: #42b983;
  color: white;
  text-decoration: none;
  border-radius: 4px;
}

.back-link:hover {
  background: #3aa876;
}

.toolbar {
  display: flex;
  gap: 15px;
  margin-bottom: 20px;
  align-items: center;
}

.btn-primary, .btn-secondary {
  padding: 10px 20px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-weight: bold;
}

.btn-primary {
  background: #42b983;
  color: white;
}

.btn-primary:hover {
  background: #3aa876;
}

.btn-secondary {
  background: #3498db;
  color: white;
}

.btn-secondary:hover {
  background: #2980b9;
}

.search-box {
  display: flex;
  gap: 10px;
  margin-left: auto;
}

.search-box input {
  padding: 8px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  width: 200px;
}

.search-box button {
  padding: 8px 16px;
  background: #95a5a6;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.table-container {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

table {
  width: 100%;
  border-collapse: collapse;
}

th, td {
  padding: 15px;
  text-align: left;
  border-bottom: 1px solid #eee;
}

th {
  background: #f8f9fa;
  font-weight: bold;
  color: #333;
}

tr:hover {
  background: #f8f9fa;
}

.price {
  color: #e74c3c;
  font-weight: bold;
}

.original-price {
  color: #999;
  text-decoration: line-through;
}

.status {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 0.85em;
}

.status.active {
  background: #d4edda;
  color: #155724;
}

.status.inactive {
  background: #f8d7da;
  color: #721c24;
}

.actions {
  display: flex;
  gap: 8px;
}

.actions button {
  padding: 6px 12px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.85em;
}

.btn-edit {
  background: #3498db;
  color: white;
}

.btn-sync {
  background: #9b59b6;
  color: white;
}

.btn-delete {
  background: #e74c3c;
  color: white;
}

.no-data {
  text-align: center;
  padding: 40px;
  color: #999;
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal {
  background: white;
  border-radius: 8px;
  padding: 30px;
  width: 90%;
  max-width: 600px;
  max-height: 90vh;
  overflow-y: auto;
}

.modal h2 {
  margin: 0 0 20px 0;
  color: #333;
}

.form-group {
  margin-bottom: 15px;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 15px;
}

.form-group label {
  display: block;
  margin-bottom: 5px;
  color: #333;
  font-weight: bold;
}

.form-group input,
.form-group textarea,
.form-group select {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 1em;
  box-sizing: border-box;
}

.form-group textarea {
  resize: vertical;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 20px;
}

.btn-cancel {
  padding: 10px 20px;
  background: #95a5a6;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.btn-submit {
  padding: 10px 20px;
  background: #42b983;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.btn-submit:disabled {
  background: #95a5a6;
  cursor: not-allowed;
}
</style>
