import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器
api.interceptors.request.use(
  config => {
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
api.interceptors.response.use(
  response => {
    return response.data
  },
  error => {
    console.error('API Error:', error)
    return Promise.reject(error)
  }
)

// 用户API
export const userApi = {
  // 认证相关
  login: (data) => api.post('/auth/login', data),
  register: (data) => api.post('/auth/register', data),

  // 用户管理
  getAll: () => api.get('/users'),
  getById: (id) => api.get(`/users/${id}`),
  create: (data) => api.post('/users', data),
  update: (id, data) => api.put(`/users/${id}`, data),
  delete: (id) => api.delete(`/users/${id}`),
  getByRole: (role) => api.get(`/users/role/${role}`),
  getByStatus: (status) => api.get(`/users/status/${status}`),
  search: (keyword) => api.get(`/users/search?keyword=${keyword}`),
  updateStatus: (id, data) => api.patch(`/users/${id}/status`, data)
}

// 景点API
export const travelApi = {
  getAll: () => api.get('/travels'),
  getById: (id) => api.get(`/travels/${id}`),
  getByIdAndIncrementView: (id) => api.get(`/travels/${id}/view`),
  create: (data) => api.post('/travels', data),
  update: (id, data) => api.put(`/travels/${id}`, data),
  delete: (id) => api.delete(`/travels/${id}`),
  search: (keyword) => api.get(`/travels/search?keyword=${keyword}`),
  searchByTitle: (title) => api.get(`/travels/search/title?title=${title}`),
  searchByLocation: (location) => api.get(`/travels/search/location?location=${location}`),
  searchByTag: (tag) => api.get(`/travels/search/tag?tag=${tag}`),
  getPopular: () => api.get('/travels/popular'),
  getPopularByViewCount: (minViewCount) => api.get(`/travels/popular/${minViewCount}`),
  getByViewCountRange: (minViewCount, maxViewCount) => api.get(`/travels/viewcount?minViewCount=${minViewCount}&maxViewCount=${maxViewCount}`),
  getNearby: (latitude, longitude, range = 0.1) => api.get(`/travels/nearby?latitude=${latitude}&longitude=${longitude}&range=${range}`),
  getByPriceRange: (minPrice, maxPrice) => api.get(`/travels/price?minPrice=${minPrice}&maxPrice=${maxPrice}`),
  getByPriceAsc: () => api.get('/travels/price/asc'),
  getByPriceDesc: () => api.get('/travels/price/desc')
}

// 预约API
export const reservationApi = {
  getAll: () => api.get('/reservations'),
  getById: (id) => api.get(`/reservations/${id}`),
  getUserReservations: (userId) => api.get(`/reservations/user/${userId}`),
  getTravelReservations: (travelId) => api.get(`/reservations/travel/${travelId}`),
  create: (data) => api.post('/reservations', data),
  updateStatus: (id, data) => api.patch(`/reservations/${id}/status`, data),
  cancel: (id, userId) => api.patch(`/reservations/${id}/cancel?userId=${userId}`),
  delete: (id) => api.delete(`/reservations/${id}`)
}

// 推荐API
export const recommendationApi = {
  getAll: () => api.get('/recommendations/all'),
  getById: (id) => api.get(`/recommendations/${id}`),
  getUserRecommendations: (userId) => api.get(`/recommendations/user/${userId}`),
  getTravelRecommendations: (travelId) => api.get(`/recommendations/travel/${travelId}`),
  getTravelRecommendationCount: (travelId) => api.get(`/recommendations/travel/${travelId}/count`),
  create: (data) => api.post('/recommendations', data),
  cancel: (userId, travelId) => api.delete(`/recommendations?userId=${userId}&travelId=${travelId}`),
  checkRecommendation: (userId, travelId) => api.get(`/recommendations/check?userId=${userId}&travelId=${travelId}`),
  getTravelsSortedByRecommendation: () => api.get('/travels/recommendations/sorted')
}

// 文件上传API
export const uploadApi = {
  uploadImage: (file) => {
    const formData = new FormData()
    formData.append('file', file)
    return api.post('/upload/image', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  },
  deleteImage: (filename) => api.delete(`/upload/image/${filename}`)
}

export default api
