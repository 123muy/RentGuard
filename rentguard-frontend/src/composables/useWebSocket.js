import { ref, onMounted, onUnmounted } from 'vue'
import { ElNotification } from 'element-plus'
import { useUserStore } from '@/stores/user'

export function useWebSocket() {
  const ws = ref(null)
  const connected = ref(false)
  const reconnectTimer = ref(null)
  const heartbeatTimer = ref(null)
  const reconnectAttempts = ref(0)
  const maxReconnectAttempts = 5

  function connect() {
    const userStore = useUserStore()
    if (!userStore.isLoggedIn) {
      console.log('[WebSocket] Not logged in, skip connect')
      return
    }

    const wsUrl = import.meta.env.VITE_WS_URL || 'ws://localhost:8888/api'
    const fullUrl = wsUrl + '/ws/notification?userId=' + userStore.userId

    try {
      ws.value = new WebSocket(fullUrl)

      ws.value.onopen = () => {
        console.log('[WebSocket] Connected')
        connected.value = true
        reconnectAttempts.value = 0
        startHeartbeat()
      }

      ws.value.onmessage = (event) => {
        try {
          const data = JSON.parse(event.data)
          handleMessage(data)
        } catch (e) {
          console.warn('[WebSocket] Parse error:', event.data)
        }
      }

      ws.value.onclose = (event) => {
        console.log('[WebSocket] Closed:', event.code, event.reason)
        connected.value = false
        stopHeartbeat()
        tryReconnect()
      }

      ws.value.onerror = (error) => {
        console.error('[WebSocket] Error:', error)
      }

    } catch (error) {
      console.error('[WebSocket] Connect failed:', error)
      tryReconnect()
    }
  }

  function handleMessage(data) {
    switch (data.type) {
      case 'connected':
        console.log('[WebSocket] Handshake complete')
        break

      case 'pong':
        break

      case 'ocr_complete':
        ElNotification({
          title: data.title || 'OCR Complete',
          message: data.content || '',
          type: 'success',
          duration: 5000,
          onClick: () => { window.location.href = '/ocr' }
        })
        break

      case 'file_upload_complete':
        ElNotification({
          title: data.title || 'Upload Complete',
          message: data.content || '',
          type: 'success',
          duration: 4000,
          onClick: () => { window.location.href = '/file' }
        })
        break

      case 'house_add_success':
        ElNotification({
          title: data.title || 'House Added',
          message: data.content || '',
          type: 'success',
          duration: 5000,
          onClick: () => {
            if (data.relatedId) {
              window.location.href = '/house/detail/' + data.relatedId
            }
          }
        })
        break

      default:
        console.log('[WebSocket] Unknown msg type:', data.type, data)
    }
  }

  function startHeartbeat() {
    stopHeartbeat()
    heartbeatTimer.value = setInterval(() => {
      if (ws.value && ws.value.readyState === WebSocket.OPEN) {
        ws.value.send('ping')
      }
    }, 30000)
  }

  function stopHeartbeat() {
    if (heartbeatTimer.value) {
      clearInterval(heartbeatTimer.value)
      heartbeatTimer.value = null
    }
  }

  function tryReconnect() {
    if (reconnectAttempts.value >= maxReconnectAttempts) {
      console.log('[WebSocket] Max reconnect attempts reached')
      return
    }
    const delay = Math.min(1000 * Math.pow(2, reconnectAttempts.value), 30000)
    reconnectAttempts.value++
    console.log('[WebSocket] Reconnecting in ' + (delay / 1000) + 's (attempt ' + reconnectAttempts.value + ')...')
    reconnectTimer.value = setTimeout(() => { connect() }, delay)
  }

  function disconnect() {
    stopHeartbeat()
    if (reconnectTimer.value) {
      clearTimeout(reconnectTimer.value)
      reconnectTimer.value = null
    }
    if (ws.value) {
      ws.value.close()
      ws.value = null
    }
    connected.value = false
    console.log('[WebSocket] Disconnected')
  }

  onMounted(() => connect())
  onUnmounted(() => disconnect())

  return {
    connected,
    disconnect,
    reconnect: connect
  }
}