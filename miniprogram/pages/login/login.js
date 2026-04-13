const { post } = require('../../utils/request')

Page({
  data: {
    username: '',
    password: '',
    loading: false,
    focusedField: '',
    showPassword: false
  },

  onInput(e) {
    this.setData({ [e.currentTarget.dataset.field]: e.detail.value })
  },

  onFocus(e) {
    this.setData({ focusedField: e.currentTarget.dataset.name })
  },

  onBlur() {
    this.setData({ focusedField: '' })
  },

  togglePassword() {
    this.setData({ showPassword: !this.data.showPassword })
  },

  async handleLogin() {
    const { username, password, loading } = this.data
    if (loading) return

    if (!username || username.length < 3) {
      return wx.showToast({ title: '用户名至少3个字符', icon: 'none' })
    }
    if (!password || password.length < 6) {
      return wx.showToast({ title: '密码至少6个字符', icon: 'none' })
    }

    this.setData({ loading: true })

    try {
      const res = await post('/auth/login', { username, password })

      if (res.code === 200) {
        const { token, userId, username: name, nickname, role } = res.data
        wx.setStorageSync('token', token)
        wx.setStorageSync('userId', userId)
        wx.setStorageSync('username', name)
        wx.setStorageSync('nickname', nickname || name)
        wx.setStorageSync('role', role)

        wx.showToast({ title: '登录成功', icon: 'success' })
        setTimeout(() => wx.switchTab({ url: '/pages/index/index' }), 1500)
      } else {
        wx.showToast({ title: res.message || '登录失败', icon: 'none' })
      }
    } catch (err) {
      wx.showToast({ title: err.message || '登录失败', icon: 'none' })
    } finally {
      this.setData({ loading: false })
    }
  },

  goToRegister() {
    wx.navigateTo({ url: '/pages/register/register' })
  },

  onLoad() {
    if (wx.getStorageSync('token')) {
      wx.switchTab({ url: '/pages/index/index' })
    }
  }
})
