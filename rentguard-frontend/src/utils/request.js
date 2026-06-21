import axios from "axios"
import { ElMessage } from "element-plus"
import { useUserStore } from "@/stores/user"

const service = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || "/api",
  timeout: 15000
})

// Request interceptor: attach JWT token
service.interceptors.request.use(
  (config) => {
    try {
      const userStore = useUserStore()
      if (userStore.token) {
        config.headers["Authorization"] = "Bearer " + userStore.token
      }
    } catch (e) {
      // Pinia not initialized yet, skip token attachment
    }
    return config
  },
  (error) => Promise.reject(error)
)

// Response interceptor: unwrap Result<T> and handle errors
service.interceptors.response.use(
  (response) => {
    // ⬇️ P0修复：blob响应直接返回，不做业务状态码判断
    const isBlob = response.config.responseType === 'blob'
    if (isBlob) {
      return response.data
    }

    const res = response.data
    // Success: unwrap the full Result object
    if (res.code === 200) {
      return res
    }
    // Token expired / not logged in
    if (res.code === 401) {
      ElMessage.error("登录已过期，请重新登录")
      try {
        const userStore = useUserStore()
        userStore.logout()
      } catch (e) { /* ignore */ }
      window.location.href = "/login"
      return Promise.reject(new Error(res.message || "Not logged in"))
    }
    // Other business errors
    ElMessage.error(res.message || "请求失败")
    return Promise.reject(new Error(res.message || "请求失败"))
  },
  (error) => {
    // ⬇️ P0修复：blob请求的网络错误特殊处理
    if (error.config && error.config.responseType === 'blob') {
      ElMessage.error("文件下载失败，请重试")
      return Promise.reject(error)
    }
    // Network error or HTTP 5xx
    const msg = error.response?.data?.message || error.message || "网络错误，请重试"
    ElMessage.error(msg)
    return Promise.reject(error)
  }
)

export default service
