<template>
  <div class="user-management">
    <div class="bg-gradient"></div>
    
    <div class="page-header">
      <div class="header-left">
        <el-button :icon="ArrowLeft" circle @click="goBack" class="back-btn" />
        <div class="title-section">
          <h1>用户管理</h1>
          <p class="subtitle">管理系统用户和权限</p>
        </div>
      </div>
      <div class="header-stats">
        <div class="stat-card">
          <div class="stat-icon users">
            <el-icon><User /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ users.length }}</span>
            <span class="stat-label">总用户数</span>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon active">
            <el-icon><CircleCheckFilled /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ activeUsers }}</span>
            <span class="stat-label">活跃用户</span>
          </div>
        </div>
      </div>
    </div>

    <div class="toolbar">
      <div class="search-area">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索用户名、昵称或邮箱..."
          :prefix-icon="Search"
          clearable
          @input="handleSearch"
          class="search-input"
        />
      </div>
      <div class="action-area">
        <el-radio-group v-model="activeTab" class="tab-group">
          <el-radio-button label="all">全部用户</el-radio-button>
          <el-radio-button label="pending">
            待审核
            <el-badge v-if="pendingUsers.length > 0" :value="pendingUsers.length" class="tab-badge" />
          </el-radio-button>
        </el-radio-group>
        <el-button type="primary" :icon="Plus" @click="openAddDialog" class="add-btn">
          新增用户
        </el-button>
      </div>
    </div>

    <div class="batch-bar" v-if="selectedUsers.length > 0">
      <span class="batch-count">已选择 {{ selectedUsers.length }} 人</span>
      <div class="batch-actions">
        <el-button size="small" @click="clearSelection">清空</el-button>
        <el-button size="small" type="success" @click="batchApprovePending" :loading="batchLoading">批量通过</el-button>
        <el-button size="small" type="warning" @click="batchSetStatus(2)" :loading="batchLoading">批量禁用</el-button>
        <el-button size="small" type="primary" @click="batchSetStatus(1)" :loading="batchLoading">批量启用</el-button>
        <el-button size="small" type="danger" @click="batchDeleteUsers" :loading="batchLoading">批量删除</el-button>
      </div>
    </div>

    <div class="user-grid" v-loading="loading">
      <div 
        v-for="(user, index) in pagedUsers"
        :key="user.id"
        class="user-card"
        :style="{ animationDelay: `${index * 0.05}s` }"
      >
        <div class="card-selector">
          <el-checkbox :model-value="selectedUserIds.has(user.id)" @change="toggleSelectUser(user.id, $event)" />
        </div>
        <div class="card-header">
          <div class="user-avatar" :class="{ 'admin-avatar': user.role === 'ADMIN' }">
            {{ user.nickname ? user.nickname.charAt(0).toUpperCase() : user.username.charAt(0).toUpperCase() }}
            <span class="status-dot" :class="user.status === 1 ? 'online' : 'offline'"></span>
          </div>
          <div class="user-basic">
            <div class="user-name">
              <span class="username">{{ user.username }}</span>
              <span class="role-badge" :class="user.role === 'ADMIN' ? 'admin' : 'user'">
                <el-icon v-if="user.role === 'ADMIN'"><Star /></el-icon>
                {{ user.role === 'ADMIN' ? '管理员' : '用户' }}
              </span>
            </div>
            <div class="user-nickname">{{ user.nickname || '未设置昵称' }}</div>
          </div>
        </div>
        
        <div class="card-body">
          <div class="info-item">
            <el-icon class="info-icon"><Message /></el-icon>
            <span class="info-text">{{ user.email || '未设置邮箱' }}</span>
          </div>
          <div class="info-item">
            <el-icon class="info-icon"><Calendar /></el-icon>
            <span class="info-text">ID: {{ user.id }}</span>
          </div>
          <div class="info-item">
            <el-icon class="info-icon" :class="getStatusClass(user.status)">
              <component :is="getStatusIcon(user.status)" />
            </el-icon>
            <span class="info-text" :class="getStatusClass(user.status)">
              {{ getStatusText(user.status) }}
            </span>
          </div>
        </div>

        <div class="card-footer">
          <template v-if="user.status === 0">
            <el-button type="success" :icon="Select" @click="approveUser(user)" class="action-btn approve-btn">
              通过
            </el-button>
            <el-button type="danger" :icon="CloseBold" @click="rejectUser(user)" class="action-btn reject-btn">
              拒绝
            </el-button>
          </template>
          <template v-else>
            <el-button type="primary" :icon="Edit" @click="openEditDialog(user)" class="action-btn edit-btn">
              编辑
            </el-button>
            <el-button
              v-if="user.status === 1"
              type="warning"
              :icon="Lock"
              @click="toggleUserStatus(user)"
              :disabled="user.username === 'admin'"
              class="action-btn disable-btn"
            >
              禁用
            </el-button>
            <el-button
              v-else
              type="success"
              :icon="Unlock"
              @click="toggleUserStatus(user)"
              class="action-btn enable-btn"
            >
              启用
            </el-button>
            <el-button
              type="danger"
              :icon="Delete"
              @click="confirmDelete(user)"
              :disabled="user.username === 'admin'"
              class="action-btn delete-btn"
            >
              删除
            </el-button>
          </template>
        </div>
      </div>
    </div>

    <div class="pagination-wrap" v-if="filteredUsers.length > pageSize">
      <el-pagination
        background
        layout="total, prev, pager, next"
        :total="filteredUsers.length"
        :page-size="pageSize"
        :current-page="currentPage"
        @current-change="handleCurrentPageChange"
      />
    </div>

    <el-dialog
      v-model="showDeleteDialog"
      title=""
      width="400px"
      class="custom-dialog delete-dialog"
      :show-close="false"
    >
      <div class="delete-content">
        <div class="warning-icon">
          <el-icon :size="40"><Warning /></el-icon>
        </div>
        <h3 class="delete-title">确认删除</h3>
        <p class="delete-message">确定要删除用户 <strong>{{ userToDelete?.username }}</strong> 吗？</p>
        <p class="delete-hint">此操作不可恢复，请谨慎操作</p>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="showDeleteDialog = false" class="cancel-btn">取消</el-button>
          <el-button type="danger" @click="deleteUser" class="confirm-btn">确认删除</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog
      v-model="showFormDialog"
      :title="isEditMode ? '编辑用户' : '新增用户'"
      width="500px"
      class="custom-dialog form-dialog"
    >
      <el-form
        ref="userFormRef"
        :model="userForm"
        :rules="userFormRules"
        label-width="80px"
        class="user-form"
      >
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="userForm.username"
            placeholder="请输入用户名"
            :disabled="isEditMode"
            :prefix-icon="User"
          />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="userForm.nickname" placeholder="请输入昵称" :prefix-icon="UserFilled" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="userForm.email" placeholder="请输入邮箱" :prefix-icon="Message" />
        </el-form-item>
        <el-form-item label="密码" :prop="isEditMode ? '' : 'password'">
          <el-input
            v-model="userForm.password"
            type="password"
            placeholder="请输入密码"
            show-password
            :prefix-icon="Lock"
          />
          <div class="form-tip" v-if="isEditMode">留空则不修改密码</div>
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="userForm.role" placeholder="请选择角色" style="width: 100%">
            <el-option label="用户" value="USER">
              <div class="select-option">
                <el-icon><User /></el-icon>
                <span>用户</span>
              </div>
            </el-option>
            <el-option label="管理员" value="ADMIN">
              <div class="select-option">
                <el-icon><Star /></el-icon>
                <span>管理员</span>
              </div>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="userForm.status" class="status-radio">
            <el-radio :label="1">
              <span class="radio-label active">正常</span>
            </el-radio>
            <el-radio :label="0">
              <span class="radio-label disabled">禁用</span>
            </el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="showFormDialog = false" class="cancel-btn">取消</el-button>
          <el-button type="primary" @click="submitForm" :loading="submitLoading" class="confirm-btn">
            {{ isEditMode ? '保存修改' : '创建用户' }}
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { 
  ArrowLeft, Warning, Plus, Search, User, CircleCheckFilled, 
  Message, Star, Edit, Delete, UserFilled, Lock, Calendar,
  CircleCloseFilled, Select, CloseBold, Unlock, Clock, QuestionFilled
} from '@element-plus/icons-vue'
import request from '@/utils/request'

const router = useRouter()
const users = ref([])
const loading = ref(false)
const searchKeyword = ref('')
const activeTab = ref('all')
const pageSize = 9
const currentPage = ref(1)
const selectedUserIds = ref(new Set())
const batchLoading = ref(false)

const showDeleteDialog = ref(false)
const userToDelete = ref(null)

const showFormDialog = ref(false)
const isEditMode = ref(false)
const submitLoading = ref(false)
const userFormRef = ref(null)

const userForm = ref({
  id: null,
  username: '',
  nickname: '',
  email: '',
  password: '',
  role: 'USER',
  status: 1
})

const userFormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  password: [
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  role: [
    { required: true, message: '请选择角色', trigger: 'change' }
  ]
}

const activeUsers = computed(() => {
  return users.value.filter(u => u.status === 1).length
})

const pendingUsers = computed(() => {
  return users.value.filter(u => u.status === 0)
})

const filteredUsers = computed(() => {
  let result = users.value
  
  if (activeTab.value === 'pending') {
    result = result.filter(u => u.status === 0)
  }
  
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(user =>
      user.username.toLowerCase().includes(keyword) ||
      (user.nickname && user.nickname.toLowerCase().includes(keyword)) ||
      (user.email && user.email.toLowerCase().includes(keyword))
    )
  }
  
  return result
})

const pagedUsers = computed(() => {
  const start = (currentPage.value - 1) * pageSize
  return filteredUsers.value.slice(start, start + pageSize)
})

const selectedUsers = computed(() => {
  return users.value.filter(user => selectedUserIds.value.has(user.id))
})

watch([searchKeyword, activeTab], () => {
  currentPage.value = 1
})

watch(filteredUsers, (list) => {
  if (list.length === 0) {
    currentPage.value = 1
    return
  }
  const maxPage = Math.ceil(list.length / pageSize)
  if (currentPage.value > maxPage) {
    currentPage.value = maxPage
  }
})

const fetchUsers = async () => {
  loading.value = true
  try {
    const res = await request.get('/users')
    if (res && res.data) {
      users.value = res.data
      const validIds = new Set(res.data.map(user => user.id))
      selectedUserIds.value = new Set([...selectedUserIds.value].filter(id => validIds.has(id)))
    }
  } catch (error) {
    console.error('获取用户列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
}

const handleCurrentPageChange = (page) => {
  currentPage.value = page
}

const toggleSelectUser = (userId, checked) => {
  if (checked) {
    selectedUserIds.value.add(userId)
  } else {
    selectedUserIds.value.delete(userId)
  }
  selectedUserIds.value = new Set(selectedUserIds.value)
}

const clearSelection = () => {
  selectedUserIds.value = new Set()
}

const batchApprovePending = async () => {
  const pendingTargets = selectedUsers.value.filter(user => user.status === 0)
  if (pendingTargets.length === 0) {
    ElMessage.warning('请选择待审核用户')
    return
  }

  batchLoading.value = true
  try {
    const tasks = pendingTargets.map(user => request.post(`/users/${user.id}/approve`))
    const results = await Promise.allSettled(tasks)
    const successCount = results.filter(item => item.status === 'fulfilled').length
    ElMessage.success(`批量通过完成：${successCount}/${pendingTargets.length}`)
    await fetchUsers()
  } catch (error) {
    console.error('批量通过失败:', error)
    ElMessage.error('批量通过失败')
  } finally {
    batchLoading.value = false
  }
}

const batchSetStatus = async (targetStatus) => {
  const targets = selectedUsers.value.filter(user => user.username !== 'admin' && user.status !== targetStatus)
  if (targets.length === 0) {
    ElMessage.warning(targetStatus === 1 ? '没有可启用的用户' : '没有可禁用的用户')
    return
  }

  batchLoading.value = true
  try {
    const tasks = targets.map(user => request.post(`/users/${user.id}/toggle-status`))
    const results = await Promise.allSettled(tasks)
    const successCount = results.filter(item => item.status === 'fulfilled').length
    ElMessage.success(`批量操作完成：${successCount}/${targets.length}`)
    await fetchUsers()
  } catch (error) {
    console.error('批量状态切换失败:', error)
    ElMessage.error('批量操作失败')
  } finally {
    batchLoading.value = false
  }
}

const batchDeleteUsers = async () => {
  const targets = selectedUsers.value.filter(user => user.username !== 'admin')
  if (targets.length === 0) {
    ElMessage.warning('没有可删除的用户')
    return
  }

  batchLoading.value = true
  try {
    const tasks = targets.map(user => request.delete(`/users/${user.id}`))
    const results = await Promise.allSettled(tasks)
    const successCount = results.filter(item => item.status === 'fulfilled').length
    ElMessage.success(`批量删除完成：${successCount}/${targets.length}`)
    clearSelection()
    await fetchUsers()
  } catch (error) {
    console.error('批量删除失败:', error)
    ElMessage.error('批量删除失败')
  } finally {
    batchLoading.value = false
  }
}

const openAddDialog = () => {
  isEditMode.value = false
  userForm.value = {
    id: null,
    username: '',
    nickname: '',
    email: '',
    password: '',
    role: 'USER',
    status: 1
  }
  showFormDialog.value = true
}

const openEditDialog = (user) => {
  isEditMode.value = true
  userForm.value = {
    id: user.id,
    username: user.username,
    nickname: user.nickname || '',
    email: user.email || '',
    password: '',
    role: user.role,
    status: user.status
  }
  showFormDialog.value = true
}

const submitForm = async () => {
  if (!userFormRef.value) return

  try {
    await userFormRef.value.validate()
    submitLoading.value = true

    if (isEditMode.value) {
      await request.put(`/users/${userForm.value.id}`, {
        nickname: userForm.value.nickname,
        email: userForm.value.email,
        role: userForm.value.role,
        status: userForm.value.status
      })
      ElMessage.success('更新成功')
    } else {
      await request.post('/users', {
        username: userForm.value.username,
        nickname: userForm.value.nickname,
        email: userForm.value.email,
        password: userForm.value.password,
        role: userForm.value.role,
        status: userForm.value.status
      })
      ElMessage.success('创建成功')
    }

    showFormDialog.value = false
    fetchUsers()
  } catch (error) {
    console.error('提交失败:', error)
    if (!error.response?.data?.message) {
      ElMessage.error(isEditMode.value ? '更新失败' : '创建失败')
    }
  } finally {
    submitLoading.value = false
  }
}

const confirmDelete = (user) => {
  if (user.username === 'admin') {
    ElMessage.warning('不能删除管理员账户')
    return
  }
  userToDelete.value = user
  showDeleteDialog.value = true
}

const deleteUser = async () => {
  if (!userToDelete.value) return

  try {
    await request.delete(`/users/${userToDelete.value.id}`)
    ElMessage.success('删除成功')
    showDeleteDialog.value = false
    fetchUsers()
  } catch (error) {
    console.error('删除用户失败:', error)
    ElMessage.error('删除用户失败')
  }
}

const approveUser = async (user) => {
  try {
    await request.post(`/users/${user.id}/approve`)
    ElMessage.success('审核通过')
    fetchUsers()
  } catch (error) {
    console.error('审核失败:', error)
    ElMessage.error(error.response?.data?.message || '审核失败')
  }
}

const rejectUser = async (user) => {
  try {
    await request.post(`/users/${user.id}/reject`)
    ElMessage.success('已拒绝该用户')
    fetchUsers()
  } catch (error) {
    console.error('拒绝失败:', error)
    ElMessage.error(error.response?.data?.message || '拒绝失败')
  }
}

const toggleUserStatus = async (user) => {
  try {
    await request.post(`/users/${user.id}/toggle-status`)
    ElMessage.success(user.status === 1 ? '已禁用用户' : '已启用用户')
    fetchUsers()
  } catch (error) {
    console.error('操作失败:', error)
    ElMessage.error(error.response?.data?.message || '操作失败')
  }
}

const getStatusClass = (status) => {
  switch (status) {
    case 0: return 'status-pending'
    case 1: return 'status-online'
    case 2: return 'status-offline'
    default: return ''
  }
}

const getStatusIcon = (status) => {
  switch (status) {
    case 0: return 'Clock'
    case 1: return 'CircleCheckFilled'
    case 2: return 'CircleCloseFilled'
    default: return 'QuestionFilled'
  }
}

const getStatusText = (status) => {
  switch (status) {
    case 0: return '待审核'
    case 1: return '正常'
    case 2: return '已禁用'
    default: return '未知'
  }
}

const goBack = () => {
  router.push('/chat')
}

onMounted(() => {
  fetchUsers()
})
</script>

<style lang="scss" scoped>
.user-management {
  min-height: 100vh;
  background: linear-gradient(135deg, #0f0f23 0%, #1a1a2e 50%, #16213e 100%);
  padding: 32px;
  position: relative;
}

.bg-gradient {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: 
    radial-gradient(circle at 20% 80%, rgba(99, 102, 241, 0.15) 0%, transparent 50%),
    radial-gradient(circle at 80% 20%, rgba(139, 92, 246, 0.15) 0%, transparent 50%),
    radial-gradient(circle at 40% 40%, rgba(168, 85, 247, 0.1) 0%, transparent 40%);
  pointer-events: none;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 32px;
  position: relative;
  z-index: 1;
  animation: fadeInDown 0.6s ease-out;
}

@keyframes fadeInDown {
  from {
    opacity: 0;
    transform: translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.header-left {
  display: flex;
  align-items: center;
  gap: 20px;

  .back-btn {
    background: rgba(255, 255, 255, 0.05);
    border: 1px solid rgba(255, 255, 255, 0.1);
    color: rgba(255, 255, 255, 0.7);

    &:hover {
      background: rgba(99, 102, 241, 0.2);
      border-color: rgba(99, 102, 241, 0.3);
      color: #fff;
      transform: translateX(-2px);
    }
  }

  .title-section {
    h1 {
      font-size: 28px;
      font-weight: 700;
      color: #fff;
      margin-bottom: 4px;
      background: linear-gradient(135deg, #fff, rgba(255, 255, 255, 0.8));
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
      background-clip: text;
    }

    .subtitle {
      font-size: 14px;
      color: rgba(255, 255, 255, 0.5);
    }
  }
}

.header-stats {
  display: flex;
  gap: 20px;

  .stat-card {
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 20px 28px;
    background: rgba(30, 30, 46, 0.8);
    backdrop-filter: blur(20px);
    border-radius: 20px;
    border: 1px solid rgba(255, 255, 255, 0.08);
    transition: all 0.3s ease;

    &:hover {
      transform: translateY(-4px);
      box-shadow: 0 12px 40px rgba(0, 0, 0, 0.3);
    }

    .stat-icon {
      width: 52px;
      height: 52px;
      border-radius: 16px;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 24px;

      &.users {
        background: linear-gradient(135deg, rgba(99, 102, 241, 0.2), rgba(139, 92, 246, 0.2));
        color: #818cf8;
      }

      &.active {
        background: linear-gradient(135deg, rgba(16, 185, 129, 0.2), rgba(52, 211, 153, 0.2));
        color: #34d399;
      }
    }

    .stat-info {
      display: flex;
      flex-direction: column;
      gap: 4px;

      .stat-value {
        font-size: 32px;
        font-weight: 700;
        color: #fff;
      }

      .stat-label {
        font-size: 13px;
        color: rgba(255, 255, 255, 0.5);
      }
    }
  }
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 28px;
  position: relative;
  z-index: 1;
  animation: fadeIn 0.6s ease-out 0.2s backwards;
}

.batch-bar {
  margin-bottom: 20px;
  padding: 12px 14px;
  border-radius: 14px;
  background: rgba(30, 30, 46, 0.82);
  border: 1px solid rgba(255, 255, 255, 0.1);
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
  position: relative;
  z-index: 1;

  .batch-count {
    color: rgba(255, 255, 255, 0.78);
    font-size: 13px;
  }

  .batch-actions {
    display: flex;
    gap: 8px;
    flex-wrap: wrap;
  }
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

.search-area {
  .search-input {
    width: 360px;

    :deep(.el-input__wrapper) {
      background: rgba(30, 30, 46, 0.8);
      border: 1px solid rgba(255, 255, 255, 0.08);
      border-radius: 14px;
      box-shadow: none;
      padding: 10px 18px;

      &:hover {
        border-color: rgba(99, 102, 241, 0.3);
      }

      &.is-focus {
        border-color: rgba(99, 102, 241, 0.5);
        box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.1);
      }

      .el-input__inner {
        color: #fff;

        &::placeholder {
          color: rgba(255, 255, 255, 0.3);
        }
      }

      .el-input__prefix {
        color: rgba(255, 255, 255, 0.4);
      }
    }
  }
}

.action-area {
  display: flex;
  align-items: center;
  gap: 16px;
}

.tab-group {
  :deep(.el-radio-button__inner) {
    background: rgba(30, 30, 46, 0.8);
    border: 1px solid rgba(255, 255, 255, 0.08);
    color: rgba(255, 255, 255, 0.6);
    padding: 12px 20px;
    font-weight: 500;
    transition: all 0.3s ease;

    &:hover {
      color: #fff;
      border-color: rgba(99, 102, 241, 0.3);
    }
  }

  :deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
    background: linear-gradient(135deg, #6366f1, #8b5cf6);
    border-color: transparent;
    color: #fff;
    box-shadow: 0 4px 15px rgba(99, 102, 241, 0.4);
  }

  :deep(.el-radio-button:first-child .el-radio-button__inner) {
    border-radius: 12px 0 0 12px;
  }

  :deep(.el-radio-button:last-child .el-radio-button__inner) {
    border-radius: 0 12px 12px 0;
  }

  .tab-badge {
    margin-left: 6px;
    
    :deep(.el-badge__content) {
      background: #ef4444;
      border: none;
      font-size: 10px;
      height: 16px;
      line-height: 16px;
      padding: 0 5px;
    }
  }
}

.add-btn {
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  border: none;
  border-radius: 14px;
  padding: 14px 28px;
  font-weight: 500;
  font-size: 15px;
  transition: all 0.3s ease;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 8px 25px rgba(99, 102, 241, 0.4);
  }
}

.user-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(340px, 1fr));
  gap: 24px;
  position: relative;
  z-index: 1;
}

.user-card {
  background: rgba(30, 30, 46, 0.8);
  backdrop-filter: blur(20px);
  border-radius: 24px;
  border: 1px solid rgba(255, 255, 255, 0.08);
  overflow: hidden;
  position: relative;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  animation: cardFadeIn 0.5s ease-out backwards;

  @keyframes cardFadeIn {
    from {
      opacity: 0;
      transform: translateY(30px) scale(0.95);
    }
    to {
      opacity: 1;
      transform: translateY(0) scale(1);
    }
  }

  &:hover {
    transform: translateY(-8px);
    border-color: rgba(99, 102, 241, 0.3);
    box-shadow: 
      0 20px 40px rgba(0, 0, 0, 0.3),
      0 0 60px rgba(99, 102, 241, 0.1);

    .card-header {
      background: linear-gradient(135deg, rgba(99, 102, 241, 0.15), rgba(139, 92, 246, 0.1));
    }

    .user-avatar {
      transform: scale(1.1);
    }
  }
}

.card-selector {
  position: absolute;
  top: 12px;
  right: 12px;
  z-index: 2;
  padding: 4px;
  border-radius: 8px;
  background: rgba(15, 23, 42, 0.52);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 18px;
  padding: 24px;
  background: rgba(255, 255, 255, 0.02);
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
  transition: background 0.3s ease;
}

.user-avatar {
  width: 64px;
  height: 64px;
  border-radius: 18px;
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26px;
  font-weight: 700;
  position: relative;
  transition: transform 0.3s ease;
  box-shadow: 0 8px 20px rgba(99, 102, 241, 0.3);

  &.admin-avatar {
    background: linear-gradient(135deg, #f59e0b, #ef4444);
    box-shadow: 0 8px 20px rgba(239, 68, 68, 0.3);
  }

  .status-dot {
    position: absolute;
    bottom: -2px;
    right: -2px;
    width: 16px;
    height: 16px;
    border-radius: 50%;
    border: 3px solid rgba(30, 30, 46, 1);

    &.online {
      background: #10b981;
      box-shadow: 0 0 12px rgba(16, 185, 129, 0.6);
    }

    &.offline {
      background: #6b7280;
    }
  }
}

.user-basic {
  flex: 1;
  min-width: 0;

  .user-name {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-bottom: 6px;

    .username {
      font-size: 18px;
      font-weight: 600;
      color: #fff;
    }

    .role-badge {
      display: inline-flex;
      align-items: center;
      gap: 4px;
      padding: 4px 10px;
      border-radius: 8px;
      font-size: 11px;
      font-weight: 600;

      &.admin {
        background: rgba(245, 158, 11, 0.15);
        color: #fbbf24;
        border: 1px solid rgba(245, 158, 11, 0.3);
      }

      &.user {
        background: rgba(99, 102, 241, 0.15);
        color: #818cf8;
        border: 1px solid rgba(99, 102, 241, 0.3);
      }
    }
  }

  .user-nickname {
    font-size: 14px;
    color: rgba(255, 255, 255, 0.5);
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
}

.card-body {
  padding: 20px 24px;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 12px;

  .info-icon {
    font-size: 18px;
    color: rgba(255, 255, 255, 0.4);
  }

  .info-text {
    font-size: 14px;
    color: rgba(255, 255, 255, 0.7);

    &.status-pending {
      color: #fbbf24;
    }

    &.status-online {
      color: #34d399;
    }

    &.status-offline {
      color: #9ca3af;
    }
  }

  .status-pending {
    color: #fbbf24;
  }

  .status-online {
    color: #34d399;
  }

  .status-offline {
    color: #9ca3af;
  }
}

.card-footer {
  display: flex;
  gap: 12px;
  padding: 20px 24px;
  background: rgba(255, 255, 255, 0.02);
  border-top: 1px solid rgba(255, 255, 255, 0.05);

  .action-btn {
    flex: 1;
    border-radius: 12px;
    padding: 12px;
    font-weight: 500;
    transition: all 0.3s ease;

    &.edit-btn {
      background: rgba(99, 102, 241, 0.15);
      border: 1px solid rgba(99, 102, 241, 0.3);
      color: #818cf8;

      &:hover {
        background: rgba(99, 102, 241, 0.25);
        transform: translateY(-2px);
      }
    }

    &.delete-btn {
      background: rgba(239, 68, 68, 0.1);
      border: 1px solid rgba(239, 68, 68, 0.2);
      color: #f87171;

      &:hover {
        background: rgba(239, 68, 68, 0.2);
        transform: translateY(-2px);
      }

      &:disabled {
        opacity: 0.4;
        cursor: not-allowed;
      }
    }

    &.approve-btn {
      background: rgba(16, 185, 129, 0.15);
      border: 1px solid rgba(16, 185, 129, 0.3);
      color: #34d399;

      &:hover {
        background: rgba(16, 185, 129, 0.25);
        transform: translateY(-2px);
      }
    }

    &.reject-btn {
      background: rgba(239, 68, 68, 0.15);
      border: 1px solid rgba(239, 68, 68, 0.3);
      color: #f87171;

      &:hover {
        background: rgba(239, 68, 68, 0.25);
        transform: translateY(-2px);
      }
    }

    &.disable-btn {
      background: rgba(245, 158, 11, 0.15);
      border: 1px solid rgba(245, 158, 11, 0.3);
      color: #fbbf24;

      &:hover {
        background: rgba(245, 158, 11, 0.25);
        transform: translateY(-2px);
      }

      &:disabled {
        opacity: 0.4;
        cursor: not-allowed;
      }
    }

    &.enable-btn {
      background: rgba(16, 185, 129, 0.15);
      border: 1px solid rgba(16, 185, 129, 0.3);
      color: #34d399;

      &:hover {
        background: rgba(16, 185, 129, 0.25);
        transform: translateY(-2px);
      }
    }
  }
}

.pagination-wrap {
  margin-top: 20px;
  display: flex;
  justify-content: center;
  position: relative;
  z-index: 1;
}

@media (max-width: 900px) {
  .user-management {
    padding: 18px;
  }

  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 14px;
  }

  .toolbar {
    flex-direction: column;
    align-items: stretch;
  }

  .search-area .search-input {
    width: 100%;
  }

  .action-area {
    flex-wrap: wrap;
    justify-content: space-between;
  }

  .user-grid {
    grid-template-columns: 1fr;
  }
}

.custom-dialog {
  :deep(.el-dialog) {
    background: rgba(30, 30, 46, 0.95);
    backdrop-filter: blur(20px);
    border-radius: 24px;
    border: 1px solid rgba(255, 255, 255, 0.08);
    box-shadow: 0 25px 50px rgba(0, 0, 0, 0.5);

    .el-dialog__header {
      padding: 24px 28px 0;
      border-bottom: none;

      .el-dialog__title {
        color: #fff;
        font-size: 20px;
        font-weight: 600;
      }
    }

    .el-dialog__body {
      padding: 24px 28px;
    }

    .el-dialog__footer {
      padding: 0 28px 24px;
      border-top: none;
    }
  }
}

.delete-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 0;
  text-align: center;

  .warning-icon {
    width: 80px;
    height: 80px;
    border-radius: 50%;
    background: rgba(239, 68, 68, 0.15);
    color: #f87171;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-bottom: 24px;
    animation: shake 0.5s ease-in-out;
  }

  @keyframes shake {
    0%, 100% { transform: translateX(0); }
    25% { transform: translateX(-5px); }
    75% { transform: translateX(5px); }
  }

  .delete-title {
    font-size: 20px;
    font-weight: 600;
    color: #fff;
    margin-bottom: 12px;
  }

  .delete-message {
    font-size: 15px;
    color: rgba(255, 255, 255, 0.7);
    margin-bottom: 8px;

    strong {
      color: #f87171;
    }
  }

  .delete-hint {
    font-size: 13px;
    color: rgba(255, 255, 255, 0.4);
  }
}

.dialog-footer {
  display: flex;
  gap: 12px;
  justify-content: flex-end;

  .cancel-btn {
    background: rgba(255, 255, 255, 0.05);
    border: 1px solid rgba(255, 255, 255, 0.1);
    color: rgba(255, 255, 255, 0.7);
    border-radius: 12px;
    padding: 12px 24px;

    &:hover {
      background: rgba(255, 255, 255, 0.1);
      color: #fff;
    }
  }

  .confirm-btn {
    border-radius: 12px;
    padding: 12px 24px;
    font-weight: 500;
  }
}

.user-form {
  :deep(.el-form-item) {
    margin-bottom: 24px;

    .el-form-item__label {
      color: rgba(255, 255, 255, 0.7);
      font-weight: 500;
    }

    .el-input__wrapper {
      background: rgba(255, 255, 255, 0.05);
      border: 1px solid rgba(255, 255, 255, 0.1);
      border-radius: 12px;
      box-shadow: none;

      &:hover {
        border-color: rgba(99, 102, 241, 0.3);
      }

      &.is-focus {
        border-color: rgba(99, 102, 241, 0.5);
        box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.1);
      }

      .el-input__inner {
        color: #fff;

        &::placeholder {
          color: rgba(255, 255, 255, 0.3);
        }
      }

      .el-input__prefix {
        color: rgba(255, 255, 255, 0.4);
      }
    }

    .el-select {
      width: 100%;

      .el-select__wrapper {
        background: rgba(255, 255, 255, 0.05);
        border: 1px solid rgba(255, 255, 255, 0.1);
        border-radius: 12px;
        box-shadow: none;

        &:hover {
          border-color: rgba(99, 102, 241, 0.3);
        }

        &.is-focus {
          border-color: rgba(99, 102, 241, 0.5);
          box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.1);
        }

        .el-select__placeholder {
          color: rgba(255, 255, 255, 0.3);
        }

        .el-select__selected-item {
          color: #fff;
        }
      }
    }

    .el-radio-group {
      .el-radio {
        margin-right: 24px;

        .el-radio__inner {
          background: rgba(255, 255, 255, 0.05);
          border-color: rgba(255, 255, 255, 0.2);

          &:hover {
            border-color: rgba(99, 102, 241, 0.5);
          }
        }

        &.is-checked {
          .el-radio__inner {
            border-color: #6366f1;
            background: #6366f1;
          }
        }

        .el-radio__label {
          color: rgba(255, 255, 255, 0.7);
        }
      }
    }
  }
}

.select-option {
  display: flex;
  align-items: center;
  gap: 8px;
}

.form-tip {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.4);
  margin-top: 6px;
}

.status-radio {
  .radio-label {
    &.active {
      color: #34d399;
    }

    &.disabled {
      color: #f87171;
    }
  }
}
</style>