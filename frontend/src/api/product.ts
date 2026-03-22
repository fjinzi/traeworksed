import axios from 'axios'

const api = axios.create({
  baseURL: '/api/admin',
  timeout: 10000
})

export interface SeckillProduct {
  id?: number
  name: string
  stock: number
  price: number
  startTime: string
  endTime: string
  createTime?: string
  updateTime?: string
  version?: number
  isDeleted?: number
}

export interface ApiResponse<T = any> {
  success: boolean
  message?: string
  data?: T
  total?: number
  pageNum?: number
  pageSize?: number
}

// 新增商品
export const addProduct = (data: SeckillProduct) => {
  return api.post<ApiResponse>('/products', data)
}

// 更新商品
export const updateProduct = (id: number, data: SeckillProduct) => {
  return api.put<ApiResponse>(`/products/${id}`, data)
}

// 删除商品
export const deleteProduct = (id: number) => {
  return api.delete<ApiResponse>(`/products/${id}`)
}

// 获取商品详情
export const getProductById = (id: number) => {
  return api.get<ApiResponse<SeckillProduct>>(`/products/${id}`)
}

// 分页获取商品列表
export const getProductPage = (pageNum: number = 1, pageSize: number = 10) => {
  return api.get<ApiResponse<SeckillProduct[]>>(`/products`, {
    params: { pageNum, pageSize }
  })
}

// 获取所有商品
export const getAllProducts = () => {
  return api.get<ApiResponse<SeckillProduct[]>>('/products/all')
}

// 同步单个商品到Redis
export const syncProductToRedis = (id: number) => {
  return api.post<ApiResponse>(`/products/${id}/sync`)
}

// 同步所有商品到Redis
export const syncAllProductsToRedis = () => {
  return api.post<ApiResponse>('/products/sync-all')
}

export default api
