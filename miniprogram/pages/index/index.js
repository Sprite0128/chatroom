const { get, post } = require('../../utils/request')

Page({
  data: {
    chatrooms: [],
    joinedChatrooms: [],
    username: '',
    isAdmin: false,
    currentId: null,
    showCreateDialog: false,
    newRoom: { name: '', description: '' }
  },

  onLoad() {
    this.checkLogin()
  },

  onShow() {
    if (wx.getStorageSync('token')) {
      this.fetchChatrooms()
      this.fetchJoinedChatrooms()
    }
  },

  checkLogin() {
    if (!wx.getStorageSync('token')) {
      return wx.redirectTo({ url: '/pages/login/login' })
    }
    this.setData({
      username: wx.getStorageSync('nickname') || wx.getStorageSync('username') || 'User',
      isAdmin: wx.getStorageSync('role') === 'ADMIN'
    })
  },

  async fetchChatrooms() {
    try {
      const res = await get('/chatrooms/public')
      if (res.code === 200) this.setData({ chatrooms: res.data || [] })
    } catch (err) { console.error('获取聊天室列表失败:', err) }
  },

  async fetchJoinedChatrooms() {
    try {
      const userId = wx.getStorageSync('userId')
      const res = await get(`/chatrooms/members/user/${userId}`)
      if (res.code === 200 && res.data) this.setData({ joinedChatrooms: res.data })
    } catch (err) { console.error('获取已加入聊天室失败:', err) }
  },

  toggleJoin(e) {
    const id = e.currentTarget.dataset.id
    if (this.data.joinedChatrooms.includes(id)) {
      this.leaveChatroom(id)
    } else {
      this.joinChatroom(id)
    }
  },

  async joinChatroom(id) {
    const userId = wx.getStorageSync('userId')
    try {
      const res = await post(`/chatrooms/${id}/members/${userId}`)
      if (res.code === 200) {
        wx.showToast({ title: '加入成功', icon: 'success' })
        this.fetchJoinedChatrooms()
      } else {
        wx.showToast({ title: res.message || '加入失败', icon: 'none' })
      }
    } catch (err) {
      wx.showToast({ title: err.message || '加入失败', icon: 'none' })
    }
  },

  async leaveChatroom(id) {
    const userId = wx.getStorageSync('userId')
    try {
      const res = await post(`/chatrooms/${id}/members/${userId}/leave`)
      if (res.code === 200) {
        wx.showToast({ title: '已退出', icon: 'success' })
        this.fetchJoinedChatrooms()
      } else {
        wx.showToast({ title: res.message || '退出失败', icon: 'none' })
      }
    } catch (err) {
      wx.showToast({ title: err.message || '退出失败', icon: 'none' })
    }
  },

  goToChatroom(e) {
    const id = e.currentTarget.dataset.id
    if (!this.data.joinedChatrooms.includes(id)) {
      return wx.showToast({ title: '请先加入聊天室', icon: 'none' })
    }
    wx.navigateTo({ url: `/pages/chatroom/chatroom?id=${id}` })
  },

  goToGames() {
    wx.navigateTo({ url: '/pages/games/games' })
  },

  goToUserManagement() {
    wx.navigateTo({ url: '/pages/user-manage/user-manage' })
  },

  showCreate() { this.setData({ showCreateDialog: true }) },
  hideCreate() { this.setData({ showCreateDialog: false, newRoom: { name: '', description: '' } }) },
  onRoomNameInput(e) { this.setData({ 'newRoom.name': e.detail.value }) },
  onRoomDescInput(e) { this.setData({ 'newRoom.description': e.detail.value }) },

  async createChatroom() {
    const { name, description } = this.data.newRoom
    if (!name.trim()) return wx.showToast({ title: '请输入名称', icon: 'none' })
    try {
      const res = await post('/chatrooms', { name: name.trim(), description: description.trim(), type: 0 })
      if (res.code === 200) {
        wx.showToast({ title: '创建成功', icon: 'success' })
        this.hideCreate()
        this.fetchChatrooms()
      } else {
        wx.showToast({ title: res.message || '创建失败', icon: 'none' })
      }
    } catch (err) {
      wx.showToast({ title: err.message || '创建失败', icon: 'none' })
    }
  },

  handleLogout() {
    wx.showModal({
      title: '提示',
      content: '确定要退出登录吗？',
      success: (res) => {
        if (res.confirm) {
          wx.removeStorageSync('token')
          wx.removeStorageSync('userId')
          wx.removeStorageSync('username')
          wx.removeStorageSync('nickname')
          wx.removeStorageSync('role')
          wx.redirectTo({ url: '/pages/login/login' })
        }
      }
    })
  }
})
