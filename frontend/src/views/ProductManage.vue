<template>
  <div class="product-manage">
    <div class="page-header">
      <h1>秒杀商品管理</h1>
      <div class="header-actions">
        <button class="btn btn-primary" @click="openAddModal">
          <span>+</span> 新增商品
        </button>
        <button class="btn btn-success" @click="handleSyncAll">
          同步所有到Redis
        </button>
        <button class="btn btn-default" @click="refreshData">
          刷新
        </button>
      </div>
    </div>

    <div class="table-container">
      <table class="data-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>商品名称</th>
            <th>价格</th>
            <th>库存</th>
            <th>开始时间</th>
            <th>结束时间</th>
            <th>创建时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-if="loading">
            <td colspan="8" class="loading-cell">加载中...</td>
          </tr>
          <tr v-else-if="products.length === 0">
            <td colspan="8" class="empty-cell">暂无数据</td>
          </tr>
          <tr v-for="product in products" :key="product.id">
            <td>{{ product.id }}</td>
            <td>{{ product.name }}</td>
            <td>¥{{ product.price }}</td>
            <td>{{ product.stock }}</td>
            <td>{{ formatDateTime(product.startTime) }}</td>
            <td>{{ formatDateTime(product.endTime) }}</td>
            <td>{{ formatDateTime(product.createTime) }}</td>
            <td>
              <div class="action-buttons">
                <button class="btn btn-small btn-info" @click="handleSync(product.id!)">
                  同步
                </button>
                <button class="btn btn-small btn-warning" @click="openEditModal(product)">
                  编辑
                </button>
                <button class="btn btn-small btn-danger" @click="handleDelete(product.id!)">
                  删除
                </button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- 分页 -->
    <div class="pagination" v-if="total > 0">
      <span>共 {{ total }} 条记录</span>
      <div class="page-buttons">
        <button 
          class="btn btn-small" 
          :disabled="pageNum <= 1" 
          @click="changePage(pageNum - 1)"
        >
          上一页
        </button>
        <span class="page-info">第 {{ pageNum }} 页</span>
        <button 
          class="btn btn-small" 
          :disabled="pageNum * pageSize >= total" 
          @click="changePage(pageNum + 1)"
        >
          下一页
        </button>
      </div>
    </div>

    <!-- 新增/编辑弹窗 -->
    <div class="modal-overlay" v-if="modalVisible" @click.self="closeModal">
      <div class="modal-content">
        <div class="modal-header">
          <h3>{{ editingId ? '编辑商品' : '新增商品' }}</h3>
          <button class="close-btn" @click="closeModal">&times;</button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="handleSubmit" class="product-form">
            <div class="form-group">
              <label>商品名称 <span class="required">*</span></label>
              <input 
                v-model="formData.name" 
                type="text" 
                placeholder="请输入商品名称"
                required
              />
            </div>
            <div class="form-row">
              <div class="form-group">
                <label>价格 <span class="required">*</span></label>
                <input 
                  v-model.number="formData.price" 
                  type="number" 
                  step="0.01"
                  min="0"
                  placeholder="请输入价格"
                  required
                />
              </div>
              <div class="form-group">
                <label>库存 <span class="required">*</span></label>
                <input 
                  v-model.number="formData.stock" 
                  type="number" 
                  min="0"
                  placeholder="请输入库存"
                  required
                />
              </div>
            </div>
            <div class="form-row">
              <div class="form-group">
                <label>开始时间 <span class="required">*</span></label>
                <input 
                  v-model="formData.startTime" 
                  type="datetime-local"
                  required
                />
              </div>
              <div class="form-group">
                <label>结束时间 <span class="required">*</span></label>
                <input 
                  v-model="formData.endTime" 
                  type="datetime-local"
                  required
                />
              </div>
            </div>
            <div class="form-actions">
              <button type="button" class="btn btn-default" @click="closeModal">
                取消
              </button>
              <button type="submit" class="btn btn-primary" :disabled="submitting">
                {{ submitting ? '提交中...' : '确定' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <!-- 消息提示 -->
    <div class="message" :class="message.type" v-if="message.show">
      {{ message.text }}
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { 
  getProductPage, 
  addProduct, 
  updateProduct, 
  deleteProduct,
  syncProductToRedis,
  syncAllProductsToRedis,
  type SeckillProduct 
} from '../api/product'

const loading = ref(false)
const submitting = ref(false)
const modalVisible = ref(false)
const editingId = ref<number | null>(null)

const products = ref<SeckillProduct[]>([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const formData = reactive<SeckillProduct>({
  name: '',
  stock: 0,
  price: 0,
  startTime: '',
  endTime: ''
})

const message = reactive({
  show: false,
  type: 'success',
  text: ''
})

const showMessage = (text: string, type: 'success' | 'error' = 'success') => {
  message.text = text
  message.type = type
  message.show = true
  setTimeout(() => {
    message.show = false
  }, 3000)
}

const formatDateTime = (dateStr: string | undefined) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getProductPage(pageNum.value, pageSize.value)
    if (res.data.success) {
      products.value = res.data.data
      total.value = res.data.total
    } else {
      showMessage(res.data.message || '获取数据失败', 'error')
    }
  } catch (error) {
    showMessage('获取数据失败：' + error, 'error')
  } finally {
    loading.value = false
  }
}

const refreshData = () => {
  pageNum.value = 1
  fetchData()
}

const changePage = (newPage: number) => {
  pageNum.value = newPage
  fetchData()
}

const resetForm = () => {
  formData.name = ''
  formData.stock = 0
  formData.price = 0
  formData.startTime = ''
  formData.endTime = ''
  editingId.value = null
}

const openAddModal = () => {
  resetForm()
  modalVisible.value = true
}

const openEditModal = (product: SeckillProduct) => {
  editingId.value = product.id!
  formData.name = product.name
  formData.stock = product.stock
  formData.price = product.price
  formData.startTime = product.startTime ? product.startTime.slice(0, 16) : ''
  formData.endTime = product.endTime ? product.endTime.slice(0, 16) : ''
  modalVisible.value = true
}

const closeModal = () => {
  modalVisible.value = false
  resetForm()
}

const handleSubmit = async () => {
  if (!formData.name || !formData.price || !formData.stock || !formData.startTime || !formData.endTime) {
    showMessage('请填写完整信息', 'error')
    return
  }

  submitting.value = true
  try {
    if (editingId.value) {
      const res = await updateProduct(editingId.value, formData)
      if (res.data.success) {
        showMessage('编辑成功')
        closeModal()
        fetchData()
      } else {
        showMessage(res.data.message || '编辑失败', 'error')
      }
    } else {
      const res = await addProduct(formData)
      if (res.data.success) {
        showMessage('新增成功')
        closeModal()
        fetchData()
      } else {
        showMessage(res.data.message || '新增失败', 'error')
      }
    }
  } catch (error) {
    showMessage('操作失败：' + error, 'error')
  } finally {
    submitting.value = false
  }
}

const handleDelete = async (id: number) => {
  if (!confirm('确定要删除该商品吗？')) return
  
  try {
    const res = await deleteProduct(id)
    if (res.data.success) {
      showMessage('删除成功')
      fetchData()
    } else {
      showMessage(res.data.message || '删除失败', 'error')
    }
  } catch (error) {
    showMessage('删除失败：' + error, 'error')
  }
}

const handleSync = async (id: number) => {
  try {
    const res = await syncProductToRedis(id)
    if (res.data.success) {
      showMessage('同步成功')
    } else {
      showMessage(res.data.message || '同步失败', 'error')
    }
  } catch (error) {
    showMessage('同步失败：' + error, 'error')
  }
}

const handleSyncAll = async () => {
  try {
    const res = await syncAllProductsToRedis()
    if (res.data.success) {
      showMessage('同步所有商品成功')
    } else {
      showMessage(res.data.message || '同步失败', 'error')
    }
  } catch (error) {
    showMessage('同步失败：' + error, 'error')
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.product-manage {
  padding: 20px;
  background: #f5f5f5;
  min-height: 100vh;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.page-header h1 {
  margin: 0;
  font-size: 24px;
  color: #333;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.btn {
  padding: 8px 16px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  display: inline-flex;
  align-items: center;
  gap: 4px;
  transition: all 0.2s;
}

.btn:hover {
  opacity: 0.9;
}

.btn-primary {
  background: #1890ff;
  color: #fff;
}

.btn-success {
  background: #52c41a;
  color: #fff;
}

.btn-warning {
  background: #faad14;
  color: #fff;
}

.btn-danger {
  background: #ff4d4f;
  color: #fff;
}

.btn-info {
  background: #13c2c2;
  color: #fff;
}

.btn-default {
  background: #f5f5f5;
  color: #333;
  border: 1px solid #d9d9d9;
}

.btn-small {
  padding: 4px 8px;
  font-size: 12px;
}

.btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.table-container {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  overflow: hidden;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
}

.data-table th,
.data-table td {
  padding: 12px 16px;
  text-align: left;
  border-bottom: 1px solid #f0f0f0;
}

.data-table th {
  background: #fafafa;
  font-weight: 600;
  color: #333;
}

.data-table tbody tr:hover {
  background: #fafafa;
}

.loading-cell,
.empty-cell {
  text-align: center;
  padding: 40px;
  color: #999;
}

.action-buttons {
  display: flex;
  gap: 8px;
}

.pagination {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 20px;
  padding: 16px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.page-buttons {
  display: flex;
  align-items: center;
  gap: 10px;
}

.page-info {
  color: #666;
  font-size: 14px;
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0,0,0,0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal-content {
  background: #fff;
  border-radius: 8px;
  width: 90%;
  max-width: 600px;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #f0f0f0;
}

.modal-header h3 {
  margin: 0;
  font-size: 18px;
  color: #333;
}

.close-btn {
  width: 28px;
  height: 28px;
  border: none;
  background: #f5f5f5;
  border-radius: 50%;
  cursor: pointer;
  font-size: 18px;
  color: #666;
  display: flex;
  align-items: center;
  justify-content: center;
}

.close-btn:hover {
  background: #e8e8e8;
}

.modal-body {
  padding: 20px;
}

.product-form {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.form-group label {
  font-size: 14px;
  color: #333;
  font-weight: 500;
}

.form-group .required {
  color: #ff4d4f;
}

.form-group input {
  padding: 8px 12px;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  font-size: 14px;
  transition: border-color 0.2s;
}

.form-group input:focus {
  outline: none;
  border-color: #1890ff;
  box-shadow: 0 0 0 2px rgba(24,144,255,0.2);
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  padding-top: 10px;
}

.message {
  position: fixed;
  top: 20px;
  left: 50%;
  transform: translateX(-50%);
  padding: 12px 24px;
  border-radius: 4px;
  z-index: 2000;
  animation: slideDown 0.3s ease;
}

.message.success {
  background: #f6ffed;
  border: 1px solid #b7eb8f;
  color: #52c41a;
}

.message.error {
  background: #fff2f0;
  border: 1px solid #ffccc7;
  color: #ff4d4f;
}

@keyframes slideDown {
  from {
    opacity: 0;
    transform: translateX(-50%) translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateX(-50%) translateY(0);
  }
}
</style>
