App({
  globalData: {
    userInfo: null,
    token: '',
    userId: null,
    username: '',
    nickname: '',
    role: ''
  },

  onLaunch() {
    const token = wx.getStorageSync('token')
    if (token) {
      this.globalData.token = token
      this.globalData.userId = wx.getStorageSync('userId')
      this.globalData.username = wx.getStorageSync('username')
      this.globalData.nickname = wx.getStorageSync('nickname')
      this.globalData.role = wx.getStorageSync('role')
    }
  },

  checkLogin() {
    return !!this.globalData.token
  }
})
