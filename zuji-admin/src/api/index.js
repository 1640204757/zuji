import axios from 'axios'

const http = axios.create({
  baseURL: '/',
  timeout: 10000,
})

// ── 请求拦截：自动带 token ─────────────────────────────────────────────────
http.interceptors.request.use(cfg => {
  const token = localStorage.getItem('admin_token')
  if (token) cfg.headers.Authorization = `Bearer ${token}`
  return cfg
})

// ── 响应拦截：统一处理 401 ──────────────────────────────────────────────────
http.interceptors.response.use(
  res => res.data,
  err => {
    if (err.response?.status === 401 || err.response?.data?.code === 401) {
      localStorage.removeItem('admin_token')
      window.location.hash = '/login'
    }
    return Promise.reject(err.response?.data?.message || '网络错误')
  }
)

// ── 认证 ───────────────────────────────────────────────────────────────────
export const authApi = {
  login:          data => http.post('/admin/auth/login', data),
  logout:         ()   => http.post('/admin/auth/logout'),
  info:           ()   => http.get('/admin/auth/info'),
  changePassword: data => http.post('/admin/auth/change-password', data),
}

// ── 打卡审核 ────────────────────────────────────────────────────────────────
export const checkinApi = {
  list:          params => http.get('/admin/checkin/list', { params }),
  pending:       params => http.get('/admin/checkin/pending', { params }),
  approve:       id     => http.put(`/admin/checkin/${id}/approve`),
  reject:        (id, reason) => http.put(`/admin/checkin/${id}/reject`, { reason }),
  takeDown:      id     => http.put(`/admin/checkin/${id}/take-down`),
  forceDelete:   id     => http.delete(`/admin/checkin/${id}`),
  flushMapCache: ()     => http.post('/admin/checkin/flush-map-cache'),
  detail:        id     => http.get(`/admin/checkin/${id}/detail`),
}

// ── 评论管理 ────────────────────────────────────────────────────────────────
export const commentApi = {
  list:        params => http.get('/admin/comment/list', { params }),
  delete:      id     => http.delete(`/admin/comment/${id}`),
  batchDelete: ids    => http.delete('/admin/comment/batch', { data: ids }),
}

// ── 预约管理 ────────────────────────────────────────────────────────────────
export const reservationApi = {
  list:    params => http.get('/admin/reservation/list', { params }),
  approve: id     => http.put(`/admin/reservation/${id}/approve`),
  verify:  id     => http.put(`/admin/reservation/${id}/verify`),
}

// ── 用户管理 ────────────────────────────────────────────────────────────────
export const userApi = {
  search:          keyword => http.get('/admin/user/search', { params: { keyword } }),
  setAdminByPhone: (phone, isAdmin) =>
    http.post('/admin/user/set-admin-by-phone', null, { params: { phone, isAdmin } }),
  setAdmin:        (id, isAdmin) =>
    http.put(`/admin/user/${id}/set-admin`, null, { params: { isAdmin } }),
}
