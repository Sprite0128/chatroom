const { BASE_URL } = require('../../utils/request')

Page({
  data: {
    messages: [],
    inputMessage: '',
    sending: false,
    conversationId: '',
    username: '',
    scrollToView: ''
  },

  onLoad() {
    if (!wx.getStorageSync('token')) {
      return wx.redirectTo({ url: '/pages/login/login' })
    }
    this.setData({
      conversationId: `ai_${Date.now()}_${Math.random().toString(36).substr(2, 9)}`,
      username: wx.getStorageSync('nickname') || wx.getStorageSync('username') || 'User'
    })
  },

  onInputChange(e) {
    this.setData({ inputMessage: e.detail.value })
  },

  quickAsk(e) {
    this.setData({ inputMessage: e.currentTarget.dataset.q })
    this.sendMessage()
  },

  async sendMessage() {
    const { inputMessage, sending, conversationId } = this.data
    if (sending || !inputMessage.trim()) return

    const userMessage = inputMessage.trim()
    const now = this.formatTime()

    this.data.messages.push({ role: 'user', content: userMessage, time: now })
    this.setData({ messages: this.data.messages, inputMessage: '', sending: true })
    this.scrollToBottom()

    try {
      const token = wx.getStorageSync('token')

      wx.request({
        url: `${BASE_URL}/ai/chat`,
        method: 'POST',
        data: { message: userMessage, conversationId },
        header: {
          'Content-Type': 'application/json',
          'Authorization': token ? `Bearer ${token}` : '',
          'Accept': 'text/event-stream'
        },
        enableChunked: true,
        success: (res) => {
          let aiContent = ''
          if (res.statusCode === 200) {
            const data = res.data
            if (typeof data === 'string') {
              data.split('\n').forEach(line => {
                if (line.startsWith('data:')) {
                  const content = line.substring(5).trim()
                  if (content && content !== '[DONE]') aiContent += content
                }
              })
            } else if (data?.content) {
              aiContent = data.content
            }
          }
          this.data.messages.push({
            role: 'assistant',
            content: aiContent || '抱歉，没有收到有效回复。',
            time: this.formatTime()
          })
          this.setData({ messages: this.data.messages })
          this.scrollToBottom()
        },
        fail: () => {
          this.data.messages.push({
            role: 'assistant',
            content: '抱歉，AI服务暂时不可用，请稍后再试。',
            time: this.formatTime()
          })
          this.setData({ messages: this.data.messages })
        },
        complete: () => {
          this.setData({ sending: false })
          this.scrollToBottom()
        }
      })
    } catch (err) {
      this.data.messages.push({
        role: 'assistant',
        content: '抱歉，AI服务暂时不可用，请稍后再试。',
        time: this.formatTime()
      })
      this.setData({ messages: this.data.messages, sending: false })
    }
  },

  scrollToBottom() {
    setTimeout(() => this.setData({ scrollToView: 'bottom-anchor' }), 100)
  },

  formatTime() {
    const d = new Date()
    const pad = n => n.toString().padStart(2, '0')
    return `${pad(d.getHours())}:${pad(d.getMinutes())}`
  }
})
