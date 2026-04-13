const { get, post, put, del } = require('../../utils/request')

Page({
  data: {
    users: [],
    filteredUsers: [],
    loading: false,
    keyword: '',
    tab: 'all',
    activeCount: 0,
    pendingCount: 0,
    showEditModal: false,
    editForm: { id: null, username: '', nickname: '', email: '', role: 'USER' }
  },

  onLoad() {
    if (wx.getStorageSync('role') !== 'ADMIN') {
      wx.showToast({ title: '无权限', icon: 'none' })
      return wx.navigateBack()
    }
    this.fetchUsers()
  },

  async fetchUsers() {
    this.setData({ loading: true })
    try {
      const res = await get('/users')
      const users = res.data || res || []
      const activeCount = users.filter(u => u.status === 1).length
      const pendingCount = users.filter(u => u.status === 0).length
      this.setData({ users, activeCount, pendingCount })
      this.applyFilter()
    } catch (err) {
      console.error('获取用户列表失败:', err)
    }
    this.setData({ loading: false })
  },

  applyFilter() {
    let list = this.data.users
    if (this.data.tab === 'pending') {
      list = list.filter(u => u.status === 0)
    }
    const kw = this.data.keyword.toLowerCase()
    if (kw) {
      list = list.filter(u =>
        u.username.toLowerCase().includes(kw) ||
        (u.nickname && u.nickname.toLowerCase().includes(kw)) ||
        (u.email && u.email.toLowerCase().includes(kw))
      )
    }
    this.setData({ filteredUsers: list })
  },

  onSearch(e) {
    this.setData({ keyword: e.detail.value })
    this.applyFilter()
  },

  switchTab(e) {
    this.setData({ tab: e.currentTarget.dataset.tab })
    this.applyFilter()
  },

  async approveUser(e) {
    const id = e.currentTarget.dataset.id
    try {
      await post(`/users/${id}/approve`)
      wx.showToast({ title: '审核通过', icon: 'success' })
      this.fetchUsers()
    } catch (err) {
      wx.showToast({ title: '操作失败', icon: 'none' })
    }
  },

  async rejectUser(e) {
    const id = e.currentTarget.dataset.id
    try {
      await post(`/users/${id}/reject`)
      wx.showToast({ title: '已拒绝', icon: 'success' })
      this.fetchUsers()
    } catch (err) {
      wx.showToast({ title: '操作失败', icon: 'none' })
    }
  },

  async toggleStatus(e) {
    const id = e.currentTarget.dataset.id
    const status = e.currentTarget.dataset.status
    try {
      await post(`/users/${id}/toggle-status`)
      wx.showToast({ title: status === 1 ? '已禁用' : '已启用', icon: 'success' })
      this.fetchUsers()
    } catch (err) {
      wx.showToast({ title: '操作失败', icon: 'none' })
    }
  },

  confirmDelete(e) {
    const id = e.currentTarget.dataset.id
    const username = e.currentTarget.dataset.username
    if (username === 'admin') {
      return wx.showToast({ title: '不能删除管理员', icon: 'none' })
    }
    wx.showModal({
      title: '确认删除',
      content: `确定要删除用户 ${username} 吗？此操作不可恢复`,
      confirmColor: '#ff6b6b',
      success: async (res) => {
        if (res.confirm) {
          try {
            await del(`/users/${id}`)
            wx.showToast({ title: '删除成功', icon: 'success' })
            this.fetchUsers()
          } catch (err) {
            wx.showToast({ title: '删除失败', icon: 'none' })
          }
        }
      }
    })
  },

  openEdit(e) {
    const user = this.data.filteredUsers[e.currentTarget.dataset.index]
    this.setData({
      showEditModal: true,
      editForm: {
        id: user.id,
        username: user.username,
        nickname: user.nickname || '',
        email: user.email || '',
        role: user.role
      }
    })
  },

  closeEdit() { this.setData({ showEditModal: false }) },

  onEditInput(e) {
    this.setData({ [`editForm.${e.currentTarget.dataset.field}`]: e.detail.value })
  },

  setRole(e) {
    this.setData({ 'editForm.role': e.currentTarget.dataset.role })
  },

  async submitEdit() {
    const { id, nickname, email, role } = this.data.editForm
    try {
      await put(`/users/${id}`, { nickname, email, role })
      wx.showToast({ title: '更新成功', icon: 'success' })
      this.setData({ showEditModal: false })
      this.fetchUsers()
    } catch (err) {
      wx.showToast({ title: '更新失败', icon: 'none' })
    }
  },

  goBack() {
    wx.navigateBack({ fail: () => wx.switchTab({ url: '/pages/index/index' }) })
  }
})
