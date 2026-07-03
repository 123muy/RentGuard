/**
 * WebSocket 消息通知组合式工具函数 useWebSocket
 * 功能：建立前端与后端长连接，实时接收服务端推送业务通知弹窗
 * 业务场景：OCR识别完成、文件上传完成、新增房源成功 实时桌面通知
 * 内置能力：自动心跳保活、断线指数退避重连、页面销毁自动断开、登录状态校验
 */
import { ref, onMounted, onUnmounted } from 'vue'
import { ElNotification } from 'element-plus'
import { useUserStore } from '@/stores/user'

export function useWebSocket() {
  // WebSocket 实例对象
  const ws = ref(null)
  // 连接状态标识 true=已连通 false=断开
  const connected = ref(false)
  // 重连延时定时器标识
  const reconnectTimer = ref(null)
  // 心跳发送定时器标识
  const heartbeatTimer = ref(null)
  // 当前重连尝试次数
  const reconnectAttempts = ref(0)
  // 最大重连次数，超过则停止重连
  const maxReconnectAttempts = 5

  /**
   * 建立WebSocket长连接核心方法
   * 逻辑：未登录直接放弃连接；拼接ws地址+当前用户userId建立私有通道
   */
  function connect() {
    // 获取用户登录状态仓库
    const userStore = useUserStore()
    // 未登录，不发起连接
    if (!userStore.isLoggedIn) {
      console.log('[WebSocket] Not logged in, skip connect')
      return
    }

    // 读取环境变量WS基础地址，无则使用本地默认地址
    const wsUrl = import.meta.env.VITE_WS_URL || 'ws://localhost:8888/api'
    // 拼接完整连接地址，携带当前登录用户ID，后端区分用户推送消息
    const fullUrl = wsUrl + '/ws/notification?userId=' + userStore.userId

    try {
      // 实例化WebSocket长连接
      ws.value = new WebSocket(fullUrl)

      /**
       * 连接成功回调
       */
      ws.value.onopen = () => {
        console.log('[WebSocket] Connected')
        connected.value = true
        // 重置重连次数
        reconnectAttempts.value = 0
        // 启动心跳保活机制
        startHeartbeat()
      }

      /**
       * 收到后端推送消息回调
       * @param {MessageEvent} event WebSocket原始消息事件
       */
      ws.value.onmessage = (event) => {
        try {
          // 后端统一返回JSON字符串，解析为对象
          const data = JSON.parse(event.data)
          // 分发处理不同类型业务消息
          handleMessage(data)
        } catch (e) {
          // JSON解析失败，打印警告日志
          console.warn('[WebSocket] Parse error:', event.data)
        }
      }

      /**
       * 连接关闭回调（主动关闭/网络断开/服务端下线）
       */
      ws.value.onclose = (event) => {
        console.log('[WebSocket] Closed:', event.code, event.reason)
        connected.value = false
        // 停止心跳包发送
        stopHeartbeat()
        // 执行断线重连逻辑
        tryReconnect()
      }

      /**
       * WebSocket连接异常回调
       */
      ws.value.onerror = (error) => {
        console.error('[WebSocket] Error:', error)
      }

    } catch (error) {
      // 实例化连接直接报错，执行重连
      console.error('[WebSocket] Connect failed:', error)
      tryReconnect()
    }
  }

  /**
   * 消息分发处理器：根据type区分不同业务通知，弹出ElementPlus桌面通知
   * @param {Object} data 后端推送的标准消息体 { type, title, content, relatedId }
   */
  function handleMessage(data) {
    switch (data.type) {
      // 握手成功回执，仅打印日志，无需弹窗
      case 'connected':
        console.log('[WebSocket] Handshake complete')
        break

      // 后端心跳响应pong，无需处理
      case 'pong':
        break

      // OCR图片识别完成通知弹窗
      case 'ocr_complete':
        ElNotification({
          title: data.title || 'OCR Complete',
          message: data.content || '',
          type: 'success',
          duration: 5000,
          // 点击通知跳转OCR识别页面
          onClick: () => { window.location.href = '/ocr' }
        })
        break

      // 文件上传MinIO完成通知弹窗
      case 'file_upload_complete':
        ElNotification({
          title: data.title || 'Upload Complete',
          message: data.content || '',
          type: 'success',
          duration: 4000,
          // 点击通知跳转文件管理页面
          onClick: () => { window.location.href = '/file' }
        })
        break

      // 新增房源成功通知弹窗
      case 'house_add_success':
        ElNotification({
          title: data.title || 'House Added',
          message: data.content || '',
          type: 'success',
          duration: 5000,
          // 携带房源ID，点击跳转房源详情页
          onClick: () => {
            if (data.relatedId) {
              window.location.href = '/house/detail/' + data.relatedId
            }
          }
        })
        break

      // 未知消息类型，打印日志不弹窗
      default:
        console.log('[WebSocket] Unknown msg type:', data.type, data)
    }
  }

  /**
   * 启动心跳保活定时器
   * 每30秒向前端发送ping，防止网关/nginx长时间闲置断开长连接
   */
  function startHeartbeat() {
    // 先清除旧定时器，避免重复创建
    stopHeartbeat()
    heartbeatTimer.value = setInterval(() => {
      // 仅连接正常时发送ping文本
      if (ws.value && ws.value.readyState === WebSocket.OPEN) {
        ws.value.send('ping')
      }
    }, 30000)
  }

  /**
   * 停止心跳定时器，清空标识
   */
  function stopHeartbeat() {
    if (heartbeatTimer.value) {
      clearInterval(heartbeatTimer.value)
      heartbeatTimer.value = null
    }
  }

  /**
   * 断线重连策略：指数退避算法
   * 1次=1s、2次=2s、3次=4s、4次=8s、5次=16s，最大不超过30秒
   * 重连达到最大次数则放弃，不再尝试
   */
  function tryReconnect() {
    if (reconnectAttempts.value >= maxReconnectAttempts) {
      console.log('[WebSocket] Max reconnect attempts reached')
      return
    }
    // 计算延时时间，指数增长，上限30000ms
    const delay = Math.min(1000 * Math.pow(2, reconnectAttempts.value), 30000)
    reconnectAttempts.value++
    console.log('[WebSocket] Reconnecting in ' + (delay / 1000) + 's (attempt ' + reconnectAttempts.value + ')...')
    // 延时后重新执行连接
    reconnectTimer.value = setTimeout(() => { connect() }, delay)
  }

  /**
   * 主动断开WebSocket连接，清理所有定时器，释放资源
   */
  function disconnect() {
    // 停止心跳
    stopHeartbeat()
    // 清除重连延时
    if (reconnectTimer.value) {
      clearTimeout(reconnectTimer.value)
      reconnectTimer.value = null
    }
    // 关闭并销毁ws实例
    if (ws.value) {
      ws.value.close()
      ws.value = null
    }
    connected.value = false
    console.log('[WebSocket] Disconnected')
  }

  // 组件挂载页面时自动发起连接
  onMounted(() => connect())
  // 组件销毁/页面切换时主动断开连接，防止后台持续占用长连接
  onUnmounted(() => disconnect())

  // 对外暴露变量与方法，供页面组件使用
  return {
    connected, // 连接状态
    disconnect, // 手动断开连接
    reconnect: connect // 手动重连方法
  }
}