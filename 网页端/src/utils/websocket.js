import { useUserStore } from '../stores/user'
import { getWsUrl } from '../config'

class WebSocketService {
  constructor() {
    this.ws = null
    this.connected = false
    this.reconnectAttempts = 0
    this.maxReconnectAttempts = 5
    this.reconnectDelay = 3000
    this.messageCallbacks = new Set()
    this.contactRequestCallbacks = new Set()
    this.heartbeatInterval = null
  }

  connect() {
    const userStore = useUserStore()
    const token = localStorage.getItem('token')

    if (!token) {
      return
    }

    if (this.ws && this.connected) {
      return
    }

    // 使用动态获取的 WebSocket 地址
    const wsUrl = getWsUrl()

    try {
      this.ws = new WebSocket(wsUrl)

      this.ws.onopen = () => {
        this.connected = true
        this.reconnectAttempts = 0
        
        this.ws.send(JSON.stringify({
          type: 'auth',
          userId: userStore.user?.id
        }))

        this.startHeartbeat()
      }

      this.ws.onmessage = (event) => {
        try {
          const data = JSON.parse(event.data)

          switch (data.type) {
            case 'auth_success':
              break
            case 'new_message':
              this.messageCallbacks.forEach(callback => callback(data.data))
              break
            case 'contact_request':
              this.contactRequestCallbacks.forEach(callback => callback(data.data))
              break
            case 'contact_request_approved':
              this.contactRequestCallbacks.forEach(callback => callback(data.data))
              break
            case 'contact_request_rejected':
              this.contactRequestCallbacks.forEach(callback => callback(data.data))
              break
            case 'heartbeat':
              break
            case 'error':
              break
            default:
              break
          }
        } catch (e) {
        }
      }

      this.ws.onclose = (event) => {
        this.connected = false
        this.stopHeartbeat()
        this.attemptReconnect()
      }

      this.ws.onerror = (error) => {
      }
    } catch (error) {
      this.attemptReconnect()
    }
  }

  startHeartbeat() {
    this.heartbeatInterval = setInterval(() => {
      if (this.ws && this.connected) {
        this.ws.send(JSON.stringify({ type: 'heartbeat' }))
      }
    }, 30000)
  }

  stopHeartbeat() {
    if (this.heartbeatInterval) {
      clearInterval(this.heartbeatInterval)
      this.heartbeatInterval = null
    }
  }

  attemptReconnect() {
    if (this.reconnectAttempts < this.maxReconnectAttempts) {
      this.reconnectAttempts++
      setTimeout(() => this.connect(), this.reconnectDelay)
    }
  }

  onMessage(callback) {
    this.messageCallbacks.add(callback)
    return () => {
      this.messageCallbacks.delete(callback)
    }
  }

  onContactRequest(callback) {
    this.contactRequestCallbacks.add(callback)
    return () => {
      this.contactRequestCallbacks.delete(callback)
    }
  }

  sendMessage(receiverId, content, conversationId = null) {
    if (!this.ws || !this.connected) {
      return false
    }

    this.ws.send(JSON.stringify({
      type: 'message',
      receiverId,
      content,
      conversationId
    }))
    return true
  }

  disconnect() {
    this.stopHeartbeat()
    if (this.ws) {
      this.ws.close()
      this.ws = null
      this.connected = false
    }
  }

  isConnected() {
    return this.connected
  }
}

export default new WebSocketService()
