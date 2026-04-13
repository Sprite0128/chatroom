const { get, post } = require('../../utils/request')

Page({
  data: {
    chatroomId: null,
    chatroom: {},
    messages: [],
    members: [],
    inputMessage: '',
    sending: false,
    userId: null,
    username: '',
    socketOpen: false,
    scrollToView: '',
    showMembers: false,
    onlineCount: 0,
    memberCount: 0
  },

  onLoad(options) {
    if (!options.id) {
      wx.showToast({ title: '聊天室不存在', icon: 'none' })
      return setTimeout(() => wx.navigateBack(), 1500)
    }
    if (!wx.getStorageSync('token')) {
      return wx.redirectTo({ url: '/pages/login/login' })
    }
    this.setData({
      chatroomId: parseInt(options.id),
      userId: wx.getStorageSync('userId'),
      username: wx.getStorageSync('nickname') || wx.getStorageSync('username')
    })
    this.loadChatroom()
    this.loadMessages()
    this.loadMembers()
    this.connectWebSocket()
  },

  onUnload() {
    this.closeWebSocket()
  },

  async loadChatroom() {
    try {
      const res = await get(`/chatrooms/${this.data.chatroomId}`)
      if (res.code === 200) {
        this.setData({ chatroom: res.data })
        wx.setNavigationBarTitle({ title: res.data.name })
      }
    } catch (err) { console.error('加载聊天室失败:', err) }
  },

  async loadMessages() {
    try {
      const res = await get(`/messages/chatroom/${this.data.chatroomId}/all`)
      if (res.code === 200) {
        const messages = (res.data || []).map(m => ({
          ...m,
          timeStr: this.formatTime(m.createdTime)
        }))
        this.setData({ messages })
        this.scrollToBottom()
      }
    } catch (err) { console.error('加载消息失败:', err) }
  },

  async loadMembers() {
    try {
      const res = await get(`/chatrooms/${this.data.chatroomId}/members`)
      if (res.code === 200) {
        const members = res.data || []
        const onlineCount = members.filter(m => m.online).length
        this.setData({ members, memberCount: members.length, onlineCount })
      }
    } catch (err) { console.error('加载成员失败:', err) }
  },

  connectWebSocket() {
    const token = wx.getStorageSync('token')
    const userId = this.data.userId

    wx.connectSocket({
      url: `ws://localhost:8080/ws?token=${token}&userId=${userId}`,
      success: () => console.log('WebSocket连接中...'),
      fail: (err) => console.error('WebSocket连接失败:', err)
    })

    wx.onSocketOpen(() => {
      console.log('WebSocket已连接')
      this.setData({ socketOpen: true })
      this.sendSocketMessage({
        type: 'register',
        senderId: this.data.userId,
        senderName: this.data.username
      })
    })

    wx.onSocketMessage((res) => {
      try {
        const data = JSON.parse(res.data)
        this.handleSocketMessage(data)
      } catch (err) { console.error('解析消息失败:', err) }
    })

    wx.onSocketError(() => this.setData({ socketOpen: false }))
    wx.onSocketClose(() => this.setData({ socketOpen: false }))
  },

  closeWebSocket() {
    if (this.data.socketOpen) {
      this.sendSocketMessage({
        type: 'leave',
        chatroomId: this.data.chatroomId,
        senderId: this.data.userId,
        senderName: this.data.username
      })
    }
    wx.closeSocket()
  },

  sendSocketMessage(data) {
    if (this.data.socketOpen) {
      wx.sendSocketMessage({ data: JSON.stringify(data) })
    }
  },

  handleSocketMessage(data) {
    if (data.type === 'new_message' && data.chatroomId === this.data.chatroomId) {
      const msg = data.message || data
      msg.timeStr = this.formatTime(msg.createdTime)
      const messages = [...this.data.messages, msg]
      this.setData({ messages })
      this.scrollToBottom()
    }
    if (data.type === 'retract' && data.chatroomId === this.data.chatroomId) {
      const messages = this.data.messages.map(m =>
        m.id === data.messageId ? { ...m, status: 0 } : m
      )
      this.setData({ messages })
    }
  },

  onInputChange(e) {
    this.setData({ inputMessage: e.detail.value })
  },

  async sendMessage() {
    const { inputMessage, chatroomId, sending } = this.data
    if (sending || !inputMessage.trim()) return

    this.setData({ sending: true })
    try {
      const res = await post('/messages', {
        chatroomId,
        content: inputMessage.trim()
      })
      if (res.code === 200) {
        this.setData({ inputMessage: '' })
      } else {
        wx.showToast({ title: res.message || '发送失败', icon: 'none' })
      }
    } catch (err) {
      wx.showToast({ title: err.message || '发送失败', icon: 'none' })
    } finally {
      this.setData({ sending: false })
    }
  },

  onLongPress(e) {
    const msg = e.currentTarget.dataset.msg
    if (msg.senderId != this.data.userId) return

    wx.showActionSheet({
      itemList: ['撤回消息'],
      success: async (res) => {
        if (res.tapIndex === 0) {
          try {
            const result = await post(`/messages/${msg.id}/retract`)
            if (result.code === 200) {
              const messages = this.data.messages.map(m =>
                m.id === msg.id ? { ...m, status: 0 } : m
              )
              this.setData({ messages })
            } else {
              wx.showToast({ title: result.message || '撤回失败', icon: 'none' })
            }
          } catch (err) {
            wx.showToast({ title: '撤回失败', icon: 'none' })
          }
        }
      }
    })
  },

  toggleMembers() {
    this.setData({ showMembers: !this.data.showMembers })
    if (!this.data.showMembers) return
    this.loadMembers()
  },

  scrollToBottom() {
    setTimeout(() => this.setData({ scrollToView: 'bottom-anchor' }), 100)
  },

  formatTime(time) {
    if (!time) return ''
    const d = new Date(time)
    const pad = n => n.toString().padStart(2, '0')
    return `${pad(d.getHours())}:${pad(d.getMinutes())}`
  }
})
