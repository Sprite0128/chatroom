const { post } = require('../../utils/request')

Page({
  data: {
    username: '',
    nickname: '',
    password: '',
    confirmPassword: '',
    loading: false,
    focusedField: '',
    showPassword: false,
    showConfirmPassword: false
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

  togglePassword(e) {
    const field = e.currentTarget.dataset.field
    this.setData({ [field]: !this.data[field] })
  },

  async handleRegister() {
    const { username, password, confirmPassword, nickname, loading } = this.data
    if (loading) return

    if (!username || username.length < 3) {
      return wx.showToast({ title: '用户名至少3个字符', icon: 'none' })
    }
    if (!password || password.length < 6) {
      return wx.showToast({ title: '密码至少6个字符', icon: 'none' })
    }
    if (password !== confirmPassword) {
      return wx.showToast({ title: '两次输入密码不一致', icon: 'none' })
    }

    this.setData({ loading: true })

    try {
      const res = await post('/auth/register', {
        username,
        password,
        nickname: nickname || username
      })

      if (res.code === 200) {
        wx.showToast({ title: '注册成功，请等待审核', icon: 'success' })
        setTimeout(() => wx.navigateBack(), 1500)
      } else {
        wx.showToast({ title: res.message || '注册失败', icon: 'none' })
      }
    } catch (err) {
      wx.showToast({ title: err.message || '注册失败', icon: 'none' })
    } finally {
      this.setData({ loading: false })
    }
  },

  goToLogin() {
    wx.navigateBack()
  }
})
