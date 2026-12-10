import axios from 'axios'

export const api = axios.create({ baseURL: import.meta.env.VITE_API_BASE || '/api', timeout: 10000 })
api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})
api.interceptors.response.use(r => r.data.data, error => {
  const message = error.response?.data?.message || '网络异常，请稍后重试'
  return Promise.reject(new Error(message))
})

