import axios from "axios"
import { ElMessage } from "element-plus"
import { useUserStore } from "@/stores/user"

// 创建独立axios实例，避免和第三方页面axios冲突
const service = axios.create({
  // 后端基础接口地址：优先读取vite环境变量，无变量则默认/api
  baseURL: import.meta.env.VITE_API_BASE_URL || "/api",
  // 请求超时时间15秒，超时直接判定网络失败
  timeout: 15000
})

/**
 * 请求拦截器：每次发送接口请求前自动执行
 * 核心功能：自动在请求头挂载登录Token，后端鉴权使用
 */
service.interceptors.request.use(
  // 请求配置处理函数
  (config) => {
    try {
      // 获取全局用户仓库
      const userStore = useUserStore()
      // 判断存在登录凭证token
      if (userStore.token) {
        // 往请求头添加鉴权字段，后端通过此字段识别登录用户
        config.headers["Authorization"] = "Bearer " + userStore.token
      }
    } catch (e) {
    }
    // 返回处理完成的请求配置，正式发起网络请求
    return config
  },
  // 请求创建阶段异常，直接抛出错误给页面catch捕获
  (error) => Promise.reject(error)
)

/**
 * 响应拦截器：后端返回数据后统一处理（核心）
 * 1. 区分二进制文件blob下载，不做业务码判断
 * 2. 统一解析后端返回标准JSON结构
 * 3. 拦截401登录过期，自动清空登录态并跳转登录页
 * 4. 所有业务错误统一弹窗提示，页面无需重复写报错代码
 */
service.interceptors.response.use(
  // HTTP状态码200正常响应回调
  (response) => {
    // 判断当前接口是否为文件下载（二进制流blob）
    const isBlob = response.config.responseType === 'blob'
    if (isBlob) {
      // 文件流直接返回二进制数据，跳过业务code判断，避免下载报错
      return response.data
    }

    // 提取后端返回的JSON业务数据
    const res = response.data
    // 业务码200：接口操作成功，返回完整后端结果给页面
    if (res.code === 200) {
      return res
    }
    // 业务码401：未登录 / token过期 / 登录失效
    if (res.code === 401) {
      // 全局弹窗提示
      ElMessage.error("登录已过期，请重新登录")
      try {
        // 清空Pinia内存用户信息 + localStorage本地token
        const userStore = useUserStore()
        userStore.logout()
      } catch (e) { /* 捕获初始化异常，忽略 */ }
      // 强制页面跳转登录页，刷新路由清除旧登录缓存
      window.location.href = "/login"
      // 抛出错误，终止页面后续逻辑，进入页面catch
      return Promise.reject(new Error(res.message || "Not logged in"))
    }
    // 其余业务错误：参数错误、权限不足、服务异常等统一弹窗
    ElMessage.error(res.message || "请求失败")
    // 抛出错误，交由页面try-catch捕获
    return Promise.reject(new Error(res.message || "请求失败"))
  },
  // HTTP层面异常回调：断网、跨域、404、500服务器崩溃等
  (error) => {
    // 文件下载类接口网络错误，单独提示文案
    if (error.config && error.config.responseType === 'blob') {
      ElMessage.error("文件下载失败，请重试")
      return Promise.reject(error)
    }
    // 优先取后端返回错误信息，无则使用原生错误信息，兜底网络错误
    const msg = error.response?.data?.message || error.message || "网络错误，请重试"
    ElMessage.error(msg)
    // 抛出错误，传递给业务页面catch捕获
    return Promise.reject(error)
  }
)

// 导出封装完成的axios实例，全局api统一引入使用
export default service