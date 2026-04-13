const app = getApp()

class WebSocketClient {
  constructor() {
    this.socketTask = null
    this.isConnected = false
    this.reconnectTimer = null
    this.heartbeatTimer = null
    this.messageCallbacks = []
  }

  connect(userId) {
    if (this.isConnected) {
      return
    }

    const url = `${app.globalData.wsUrl}?userId=${userId}`
    
    this.socketTask = wx.connectSocket({
      url: url,
      success: () => {
        console.log('WebSocket连接中...')
      },
      fail: (err) => {
        console.error('WebSocket连接失败:', err)
        this.reconnect(userId)
      }
    })

    this.socketTask.onOpen(() => {
      console.log('WebSocket连接成功')
      this.isConnected = true
      this.startHeartbeat()
    })

    this.socketTask.onMessage((res) => {
      const data = JSON.parse(res.data)
      this.messageCallbacks.forEach(callback => callback(data))
    })

    this.socketTask.onClose(() => {
      console.log('WebSocket连接关闭')
      this.isConnected = false
      this.stopHeartbeat()
      this.reconnect(userId)
    })

    this.socketTask.onError((err) => {
      console.error('WebSocket错误:', err)
      this.isConnected = false
    })
  }

  disconnect() {
    if (this.socketTask) {
      this.socketTask.close()
      this.socketTask = null
    }
    this.isConnected = false
    this.stopHeartbeat()
    if (this.reconnectTimer) {
      clearTimeout(this.reconnectTimer)
      this.reconnectTimer = null
    }
  }

  reconnect(userId) {
    if (this.reconnectTimer) return
    
    this.reconnectTimer = setTimeout(() => {
      console.log('尝试重新连接WebSocket...')
      this.reconnectTimer = null
      this.connect(userId)
    }, 5000)
  }

  startHeartbeat() {
    this.heartbeatTimer = setInterval(() => {
      if (this.isConnected) {
        this.send({ type: 'heartbeat' })
      }
    }, 30000)
  }

  stopHeartbeat() {
    if (this.heartbeatTimer) {
      clearInterval(this.heartbeatTimer)
      this.heartbeatTimer = null
    }
  }

  send(data) {
    if (this.isConnected && this.socketTask) {
      this.socketTask.send({
        data: JSON.stringify(data)
      })
    }
  }

  onMessage(callback) {
    this.messageCallbacks.push(callback)
  }

  offMessage(callback) {
    const index = this.messageCallbacks.indexOf(callback)
    if (index > -1) {
      this.messageCallbacks.splice(index, 1)
    }
  }
}

const wsClient = new WebSocketClient()

module.exports = wsClient
