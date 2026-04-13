const { get, put, post } = require('../../utils/request')

Page({
  data: {
    username: '',
    nickname: '',
    email: '',
    phone: '',
    role: '',
    oldPassword: '',
    newPassword: '',
    confirmPassword: '',
    loading: false,
    passwordLoading: false,
    activeTab: 'info'
  },

  onLoad() {
    if (!wx.getStorageSync('token')) {
      return wx.redirectTo({ url: '/pages/login/login' })
    }
    this.loadUserProfile()
  },

  onShow() {
    this.setData({
      username: wx.getStorageSync('username') || '',
      nickname: wx.getStorageSync('nickname') || '',
      role: wx.getStorageSync('role') || ''
    })
  },

  async loadUserProfile() {
    try {
      const userId = wx.getStorageSync('userId')
      const res = await get(`/users/${userId}`)
      if (res.code === 200 && res.data) {
        const d = res.data
        this.setData({
          username: d.username,
          nickname: d.nickname || '',
          email: d.email || '',
          phone: d.phone || '',
          role: d.role || wx.getStorageSync('role')
        })
      }
    } catch (err) { console.error('获取用户信息失败:', err) }
  },

  onInput(e) {
    this.setData({ [e.currentTarget.dataset.field]: e.detail.value })
  },

  switchTab(e) {
    this.setData({ activeTab: e.currentTarget.dataset.tab })
  },

  async updateProfile() {
    const { nickname, email, phone, loading } = this.data
    if (loading) return
    this.setData({ loading: true })
    try {
      const userId = wx.getStorageSync('userId')
      const res = await put(`/users/${userId}`, { nickname, email, phone })
      if (res.code === 200) {
        wx.setStorageSync('nickname', nickname)
        wx.showToast({ title: '更新成功', icon: 'success' })
      } else {
        wx.showToast({ title: res.message || '更新失败', icon: 'none' })
      }
    } catch (err) {
      wx.showToast({ title: err.message || '更新失败', icon: 'none' })
    } finally {
      this.setData({ loading: false })
    }
  },

  async changePassword() {
    const { oldPassword, newPassword, confirmPassword, passwordLoading } = this.data
    if (passwordLoading) return
    if (!oldPassword || !newPassword || !confirmPassword) {
      return wx.showToast({ title: '请填写完整信息', icon: 'none' })
    }
    if (newPassword !== confirmPassword) {
      return wx.showToast({ title: '两次输入的新密码不一致', icon: 'none' })
    }
    if (newPassword.length < 6) {
      return wx.showToast({ title: '新密码长度不能少于6位', icon: 'none' })
    }
    this.setData({ passwordLoading: true })
    try {
      const userId = wx.getStorageSync('userId')
      const res = await post(`/users/${userId}/change-password`, { oldPassword, newPassword })
      if (res.code === 200) {
        wx.showToast({ title: '密码修改成功', icon: 'success' })
        this.setData({ oldPassword: '', newPassword: '', confirmPassword: '' })
      } else {
        wx.showToast({ title: res.message || '修改失败', icon: 'none' })
      }
    } catch (err) {
      wx.showToast({ title: err.message || '修改失败', icon: 'none' })
    } finally {
      this.setData({ passwordLoading: false })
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
