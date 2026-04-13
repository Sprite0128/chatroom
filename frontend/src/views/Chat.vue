<template>
  <div class="chat-container">
    <div class="tech-bg">
      <div class="grid-lines"></div>
      <div class="scan-line"></div>
      <div class="particles">
        <div v-for="i in 30" :key="i" class="particle" :style="getParticleStyle(i)"></div>
      </div>
      <div class="glow-orbs">
        <div class="orb orb-1"></div>
        <div class="orb orb-2"></div>
        <div class="orb orb-3"></div>
      </div>
    </div>
    
    <div class="sidebar" :class="{ collapsed: sidebarCollapsed }">
      <div class="user-profile">
        <div class="avatar-wrapper">
          <div class="avatar-ring"></div>
          <div class="avatar">{{ username.charAt(0).toUpperCase() }}</div>
        </div>
        <div class="user-details">
          <span class="username">{{ username }}</span>
          <span class="role-badge" :class="isAdmin ? 'admin' : 'user'">
            {{ isAdmin ? '管理员' : '用户' }}
          </span>
        </div>
        <div class="user-actions">
          <el-tooltip content="游戏中心" placement="bottom">
            <el-button type="primary" text @click="$router.push('/games')">
              <span style="font-size: 18px">🎮</span>
            </el-button>
          </el-tooltip>
          <el-tooltip content="个人设置" placement="bottom">
            <el-button type="primary" :icon="UserFilled" text @click="showProfile = true" />
          </el-tooltip>
          <el-tooltip content="用户管理" placement="bottom" v-if="isAdmin">
            <el-button type="primary" :icon="Setting" text @click="goToUserManagement" />
          </el-tooltip>
          <el-tooltip content="退出登录" placement="bottom">
            <el-button type="danger" :icon="SwitchButton" text @click="handleLogout" />
          </el-tooltip>
        </div>
      </div>

      <div class="chatroom-section">
        <div class="section-header">
          <span class="section-title">聊天室列表</span>
          <el-tooltip content="创建聊天室" placement="bottom" v-if="isAdmin">
            <el-button
              type="primary"
              :icon="Plus"
              circle
              size="small"
              @click="showCreateDialog = true"
            />
          </el-tooltip>
        </div>

        <div class="chatroom-list">
          <div
            v-for="(room, index) in chatrooms"
            :key="room.id"
            class="chatroom-card"
            :class="{
              active: currentChatroomId === room.id,
              joined: joinedChatrooms.has(room.id)
            }"
            :style="{ animationDelay: `${index * 0.05}s` }"
            @click="handleChatroomClick(room)"
          >
            <div class="card-icon">
              <el-icon><ChatDotRound /></el-icon>
            </div>
            <div class="card-info">
              <div class="card-header">
                <span class="card-name">{{ room.name }}</span>
              </div>
              <span class="card-desc">{{ room.description || '暂无描述' }}</span>
            </div>
            <div class="card-arrow">
              <el-icon><ArrowRight /></el-icon>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="ai-assistant-btn" @click="showAIChat = true">
      <div class="ai-inner">
        <div class="ai-avatar-small">
          <svg viewBox="0 0 24 24" fill="currentColor">
            <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-1 17.93c-3.95-.49-7-3.85-7-7.93 0-.62.08-1.21.21-1.79L9 15v1c0 1.1.9 2 2 2v1.93zm6.9-2.54c-.26-.81-1-1.39-1.9-1.39h-1v-3c0-.55-.45-1-1-1H8v-2h2c.55 0 1-.45 1-1V7h2c1.1 0 2-.9 2-2v-.41c2.93 1.19 5 4.06 5 7.41 0 2.08-.8 3.97-2.1 5.39z"/>
          </svg>
        </div>
        <span class="ai-label">AI</span>
      </div>
      <div class="ai-pulse"></div>
    </div>

    <el-drawer v-model="showAIChat" size="480px" direction="rtl" class="ai-drawer" :show-close="false">
      <template #header>
        <div class="ai-drawer-header">
          <div class="ai-header-icon">
            <svg viewBox="0 0 24 24" fill="currentColor">
              <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-1 17.93c-3.95-.49-7-3.85-7-7.93 0-.62.08-1.21.21-1.79L9 15v1c0 1.1.9 2 2 2v1.93zm6.9-2.54c-.26-.81-1-1.39-1.9-1.39h-1v-3c0-.55-.45-1-1-1H8v-2h2c.55 0 1-.45 1-1V7h2c1.1 0 2-.9 2-2v-.41c2.93 1.19 5 4.06 5 7.41 0 2.08-.8 3.97-2.1 5.39z"/>
            </svg>
          </div>
          <div class="ai-header-text">
            <h3>智能助手</h3>
            <span class="ai-status">
              <span class="status-dot"></span>
              在线
            </span>
          </div>
          <el-button class="ai-close-btn" @click="showAIChat = false" :icon="Close" text />
        </div>
      </template>
      <div class="ai-chat-container">
        <div class="ai-messages" ref="aiMessageListRef">
          <div v-if="aiMessages.length === 0" class="ai-welcome">
            <div class="welcome-icon">
              <svg viewBox="0 0 24 24" fill="currentColor">
                <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-1 17.93c-3.95-.49-7-3.85-7-7.93 0-.62.08-1.21.21-1.79L9 15v1c0 1.1.9 2 2 2v1.93zm6.9-2.54c-.26-.81-1-1.39-1.9-1.39h-1v-3c0-.55-.45-1-1-1H8v-2h2c.55 0 1-.45 1-1V7h2c1.1 0 2-.9 2-2v-.41c2.93 1.19 5 4.06 5 7.41 0 2.08-.8 3.97-2.1 5.39z"/>
              </svg>
            </div>
            <h4>您好，我是智能助手</h4>
            <p>我可以帮您查询数据库信息、天气情况，也可以回答各种问题</p>
            <div class="quick-questions">
              <div class="quick-label">试试问我：</div>
              <div class="quick-btns">
                <button @click="aiInput = '查询用户列表'; sendAIMessage()">查询用户列表</button>
                <button @click="aiInput = '杭州天气怎么样？'; sendAIMessage()">杭州天气</button>
                <button @click="aiInput = '查看聊天室信息'; sendAIMessage()">聊天室信息</button>
              </div>
            </div>
          </div>
          <div v-for="(msg, index) in aiMessages" :key="index"
               class="ai-message"
               :class="msg.role">
            <div class="ai-avatar">
              <span v-if="msg.role === 'user'">{{ username.charAt(0).toUpperCase() }}</span>
              <svg v-else viewBox="0 0 24 24" fill="currentColor">
                <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-1 17.93c-3.95-.49-7-3.85-7-7.93 0-.62.08-1.21.21-1.79L9 15v1c0 1.1.9 2 2 2v1.93zm6.9-2.54c-.26-.81-1-1.39-1.9-1.39h-1v-3c0-.55-.45-1-1-1H8v-2h2c.55 0 1-.45 1-1V7h2c1.1 0 2-.9 2-2v-.41c2.93 1.19 5 4.06 5 7.41 0 2.08-.8 3.97-2.1 5.39z"/>
              </svg>
            </div>
            <div class="ai-content">
              <div class="ai-bubble" v-html="renderContent(msg.content)"></div>
              <span class="ai-time">{{ formatTime(new Date()) }}</span>
            </div>
          </div>
          <div v-if="aiTyping" class="ai-message assistant">
            <div class="ai-avatar">
              <svg viewBox="0 0 24 24" fill="currentColor">
                <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-1 17.93c-3.95-.49-7-3.85-7-7.93 0-.62.08-1.21.21-1.79L9 15v1c0 1.1.9 2 2 2v1.93zm6.9-2.54c-.26-.81-1-1.39-1.9-1.39h-1v-3c0-.55-.45-1-1-1H8v-2h2c.55 0 1-.45 1-1V7h2c1.1 0 2-.9 2-2v-.41c2.93 1.19 5 4.06 5 7.41 0 2.08-.8 3.97-2.1 5.39z"/>
              </svg>
            </div>
            <div class="ai-content">
              <div class="ai-bubble typing">
                <span class="dot"></span>
                <span class="dot"></span>
                <span class="dot"></span>
              </div>
            </div>
          </div>
        </div>
        <div class="ai-input-area">
          <el-input
            v-model="aiInput"
            type="textarea"
            :autosize="{ minRows: 1, maxRows: 3 }"
            placeholder="输入您的问题..."
            @keydown.enter.prevent="sendAIMessage"
            :disabled="aiTyping"
          />
          <el-button type="primary" @click="sendAIMessage" :loading="aiTyping" class="ai-send-btn">
            <svg viewBox="0 0 24 24" fill="currentColor" width="18" height="18">
              <path d="M2.01 21L23 12 2.01 3 2 10l15 2-15 2z"/>
            </svg>
          </el-button>
        </div>
      </div>
    </el-drawer>

    <!-- 消息搜索抽屉 -->
    <el-drawer v-model="showSearchDialog" size="500px" direction="rtl" title="搜索消息">
      <div class="search-container">
        <el-input
          v-model="searchKeyword"
          placeholder="输入关键词搜索消息..."
          @keydown.enter.prevent="handleSearch"
          clearable
        >
          <template #append>
            <el-button :icon="Search" @click="handleSearch" :loading="searchLoading" />
          </template>
        </el-input>

        <div class="search-date-range">
          <el-date-picker
            v-model="searchDateRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DDTHH:mm:ss"
            :shortcuts="dateShortcuts"
            clearable
          />
        </div>

        <div v-if="hasSearched" class="search-toolbar">
          <div class="search-stats">共 {{ searchResults.length }} 条，当前展示 {{ filteredSearchResults.length }} 条</div>
          <div class="search-filters">
            <el-select v-model="selectedSearchSender" size="small" style="width: 160px">
              <el-option label="全部发送者" value="all" />
              <el-option v-for="name in searchSenderOptions" :key="name" :label="name" :value="name" />
            </el-select>
            <el-select v-model="searchSort" size="small" style="width: 120px">
              <el-option label="倒序" value="desc" />
              <el-option label="正序" value="asc" />
            </el-select>
          </div>
        </div>

        <div v-if="filteredSearchResults.length > 0" class="search-results">
          <div
            v-for="result in filteredSearchResults"
            :key="result.id"
            class="search-result-item"
            @click="goToMessage(result)"
          >
            <div class="result-header">
              <span class="result-sender">{{ result.senderUsername }}</span>
              <span class="result-time">{{ formatTime(result.createdTime) }}</span>
            </div>
            <div class="result-content" v-html="result.content"></div>
          </div>
        </div>

        <div v-else-if="hasSearched && !searchLoading" class="search-empty">
          <el-empty description="未找到相关消息" />
        </div>

        <div v-else class="search-tips">
          <p>💡 搜索提示：</p>
          <ul>
            <li>输入关键词查找消息</li>
            <li>支持模糊匹配</li>
            <li>可以按聊天室筛选</li>
          </ul>
        </div>
      </div>
    </el-drawer>

    <div class="chat-main">
      <template v-if="currentChatroom">
        <div class="chat-header">
          <div class="header-info">
            <h2>{{ currentChatroom.name }}</h2>
            <p>{{ currentChatroom.description }}</p>
            <div class="room-meta">
              <span class="meta-chip">在线 {{ onlineMembers.length }}</span>
              <span class="meta-chip">成员 {{ members.length }}</span>
            </div>
          </div>
          <div class="header-actions">
            <el-tooltip content="侧栏" placement="bottom">
              <el-button :icon="sidebarCollapsed ? Expand : Fold" circle @click="toggleSidebar" />
            </el-tooltip>
            <el-tooltip content="搜索消息" placement="bottom">
              <el-button :icon="Search" circle @click="showSearchDialog = true" />
            </el-tooltip>
            <el-tooltip content="在线成员" placement="bottom">
              <el-button :icon="User" circle @click="showMembers = true" />
            </el-tooltip>
          </div>
        </div>

        <div class="message-list" ref="messageListRef">
          <transition-group name="message" tag="div" class="messages-wrapper">
            <template v-for="message in messages" :key="message.id || message._tempId">
              <div v-if="message.messageType === 1" class="system-message">
                <span class="system-content">
                  <el-icon><InfoFilled /></el-icon>
                  {{ message.content }}
                </span>
              </div>
              <div
                v-else
                class="message-wrapper"
                :class="{ 'is-self': message.senderId === currentUserId, 'retracted': message.status === 0 }"
                @contextmenu.prevent="showContextMenu($event, message)"
              >
                <div class="message-avatar">
                  {{ message.senderName ? message.senderName.charAt(0).toUpperCase() : '?' }}
                </div>
                <div class="message-body">
                  <div class="message-header">
                    <span class="sender-name">{{ message.senderName }}</span>
                    <span class="message-time">{{ formatTime(message.createdTime) }}</span>
                  </div>
                  <div class="message-bubble" v-if="message.status === 0">
                    <span class="retracted-text">消息已撤回</span>
                  </div>
                  <div class="message-bubble" v-else v-html="renderContent(message.content)"></div>
                </div>
              </div>
            </template>
          </transition-group>
        </div>

        <div class="message-input">
          <div class="input-wrapper">
            <el-input
              v-model="messageInput"
              type="textarea"
              :autosize="{ minRows: 1, maxRows: 4 }"
              placeholder="输入消息..."
              @keydown="handleInputKeydown"
            />
            <el-tooltip content="选择表情" placement="top">
              <el-button 
                class="emoji-btn" 
                :icon="Sunny" 
                text 
                @click="toggleEmojiPicker"
              />
            </el-tooltip>
            <div v-if="showEmojiPicker" class="emoji-picker-wrapper">
              <EmojiPicker 
                :data="emojiIndex" 
                @select="onEmojiSelect"
                :previewPosition="'none'"
                :skinPosition="'none'"
                theme="dark"
              />
            </div>
          </div>
          <el-button
            type="primary"
            :icon="Promotion"
            @click="sendMessage"
            class="send-btn"
            :disabled="!messageInput.trim() || !currentChatroomId"
          >
            发送
          </el-button>
          <span class="input-hint">Enter 发送，Shift + Enter 换行</span>
        </div>
      </template>

      <div v-else class="empty-state">
        <div class="empty-illustration">
          <div class="empty-circle"></div>
          <el-icon class="empty-icon"><ChatSquare /></el-icon>
        </div>
        <p class="empty-text">选择一个聊天室开始聊天</p>
        <p class="empty-hint">点击聊天室右侧的 + 按钮加入</p>
      </div>
    </div>

    <el-dialog v-model="showCreateDialog" title="创建聊天室" width="420px" class="custom-dialog">
      <el-form :model="newChatroom" label-position="top">
        <el-form-item label="聊天室名称">
          <el-input v-model="newChatroom.name" placeholder="请输入聊天室名称" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input
            v-model="newChatroom.description"
            type="textarea"
            :rows="2"
            placeholder="请输入描述"
          />
        </el-form-item>
        <el-form-item label="类型">
          <el-radio-group v-model="newChatroom.type">
            <el-radio :label="0">公开</el-radio>
            <el-radio :label="1">私有</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="createChatroom">创建</el-button>
      </template>
    </el-dialog>

    <el-drawer v-model="showMembers" title="聊天室成员" size="320px" direction="rtl">
      <div class="members-list">
        <div class="members-header">
          <span class="members-count">共 {{ onlineMembers.length }} 人</span>
        </div>
        <div v-for="(member, index) in onlineMembers" :key="member.userId" 
             class="member-item"
             :style="{ animationDelay: `${index * 0.05}s` }">
          <div class="member-avatar" :class="{ online: member.online }">
            {{ (member.nickname || member.username || '?').charAt(0).toUpperCase() }}
            <span class="status-dot" :class="member.online ? 'online' : 'offline'"></span>
          </div>
          <div class="member-info">
            <div class="member-name-row">
              <span class="member-name">{{ member.nickname || member.username }}</span>
              <span v-if="member.role === 2" class="role-tag owner">群主</span>
              <span v-else-if="member.role === 1" class="role-tag admin">管理员</span>
            </div>
            <span class="member-status" :class="member.online ? 'online' : 'offline'">
              {{ member.online ? '在线' : '离线' }}
            </span>
          </div>
        </div>
      </div>
    </el-drawer>

    <Teleport to="body">
      <div 
        v-if="contextMenuVisible" 
        class="context-menu"
        :style="{ left: contextMenuPosition.x + 'px', top: contextMenuPosition.y + 'px' }"
        @click.stop
      >
        <div class="context-menu-item" @click="retractMessage">
          <el-icon><Delete /></el-icon>
          <span>撤回消息</span>
        </div>
      </div>
    </Teleport>

    <el-drawer v-model="showProfile" title="个人设置" size="380px" direction="rtl" class="profile-drawer">
      <el-tabs v-model="profileTab">
        <el-tab-pane label="个人信息" name="info">
          <el-form :model="profileForm" label-position="top" class="profile-form">
            <el-form-item label="用户名">
              <el-input v-model="profileForm.username" disabled />
            </el-form-item>
            <el-form-item label="昵称">
              <el-input v-model="profileForm.nickname" placeholder="请输入昵称" />
            </el-form-item>
            <el-form-item label="邮箱">
              <el-input v-model="profileForm.email" placeholder="请输入邮箱" />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="profileForm.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="updateProfile" :loading="profileLoading">保存修改</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="修改密码" name="password">
          <el-form :model="passwordForm" label-position="top" class="profile-form">
            <el-form-item label="原密码">
              <el-input v-model="passwordForm.oldPassword" type="password" placeholder="请输入原密码" show-password />
            </el-form-item>
            <el-form-item label="新密码">
              <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码" show-password />
            </el-form-item>
            <el-form-item label="确认密码">
              <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="changePassword" :loading="passwordLoading">修改密码</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  SwitchButton,
  Plus,
  Close,
  ChatDotRound,
  ChatSquare,
  ChatLineSquare,
  User,
  Promotion,
  Setting,
  InfoFilled,
  Sunny,
  Delete,
  UserFilled,
  ArrowDown,
  ArrowRight,
  Search,
  Fold,
  Expand
} from '@element-plus/icons-vue'
import request from '@/utils/request'
import SockJS from 'sockjs-client'
import Stomp from 'stompjs'
import EmojiPicker from 'emoji-mart-vue-fast/src/components/Picker.vue'
import data from 'emoji-mart-vue-fast/data/all.json'
import { EmojiIndex } from 'emoji-mart-vue-fast'

const emojiIndex = new EmojiIndex(data)
const showEmojiPicker = ref(false)

const router = useRouter()
const messageListRef = ref(null)
const aiMessageListRef = ref(null)
const username = ref(localStorage.getItem('nickname') || localStorage.getItem('username') || 'User')
const currentUserId = ref(parseInt(localStorage.getItem('userId')) || 1)
const userRole = ref(localStorage.getItem('role') || 'USER')
const isAdmin = ref(userRole.value === 'ADMIN')
const currentChatroomId = ref(null)
const currentChatroom = ref(null)
const messageInput = ref('')
const showCreateDialog = ref(false)
const showMembers = ref(false)
const showProfile = ref(false)
const profileTab = ref('info')
const profileLoading = ref(false)
const passwordLoading = ref(false)
const chatrooms = ref([])
const messages = ref([])
const members = ref([])
const onlineMembers = ref([])
const joinedChatrooms = ref(new Set())
const stompClient = ref(null)

const showAIChat = ref(false)
const aiMessages = ref([])
const aiInput = ref('')
const aiTyping = ref(false)
const aiConversationId = ref(`ai_${Date.now()}_${Math.random().toString(36).substr(2, 9)}`)

// 搜索相关
const showSearchDialog = ref(false)
const searchKeyword = ref('')
const searchDateRange = ref(null)
const searchResults = ref([])
const searchLoading = ref(false)
const hasSearched = ref(false)
const selectedSearchSender = ref('all')
const searchSort = ref('desc')

const searchSenderOptions = computed(() => {
  return Array.from(new Set(searchResults.value.map(item => item.senderUsername).filter(Boolean)))
})

const filteredSearchResults = computed(() => {
  const senderFiltered = selectedSearchSender.value === 'all'
    ? searchResults.value
    : searchResults.value.filter(item => item.senderUsername === selectedSearchSender.value)

  return [...senderFiltered].sort((a, b) => {
    const aTime = new Date(a.createdTime).getTime()
    const bTime = new Date(b.createdTime).getTime()
    return searchSort.value === 'asc' ? aTime - bTime : bTime - aTime
  })
})

const dateShortcuts = [
  {
    text: '今天',
    value: () => {
      const now = new Date()
      now.setHours(0, 0, 0, 0)
      const end = new Date()
      end.setHours(23, 59, 59, 999)
      return [now, end]
    }
  },
  {
    text: '最近3天',
    value: () => {
      const start = new Date()
      start.setDate(start.getDate() - 3)
      const end = new Date()
      return [start, end]
    }
  },
  {
    text: '最近一周',
    value: () => {
      const start = new Date()
      start.setDate(start.getDate() - 7)
      const end = new Date()
      return [start, end]
    }
  }
]
const currentSubscription = ref(null)
const memberSubscription = ref(null)

const newChatroom = reactive({
  name: '',
  description: '',
  type: 0,
  ownerId: currentUserId.value
})

const profileForm = reactive({
  username: localStorage.getItem('username') || '',
  nickname: localStorage.getItem('nickname') || '',
  email: '',
  phone: ''
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const today = new Date(now.getFullYear(), now.getMonth(), now.getDate())
  const messageDate = new Date(date.getFullYear(), date.getMonth(), date.getDate())
  const hours = date.getHours().toString().padStart(2, '0')
  const minutes = date.getMinutes().toString().padStart(2, '0')
  
  const diffDays = Math.floor((today - messageDate) / (1000 * 60 * 60 * 24))
  
  if (diffDays === 0) {
    return `今天 ${hours}:${minutes}`
  } else if (diffDays === 1) {
    return `昨天 ${hours}:${minutes}`
  } else if (date.getFullYear() === now.getFullYear()) {
    return `${(date.getMonth() + 1).toString().padStart(2, '0')}-${date.getDate().toString().padStart(2, '0')} ${hours}:${minutes}`
  } else {
    return `${date.getFullYear()}-${(date.getMonth() + 1).toString().padStart(2, '0')}-${date.getDate().toString().padStart(2, '0')} ${hours}:${minutes}`
  }
}

const renderContent = (content) => {
  if (!content) return ''
  return content.replace(/\n/g, '<br>')
}

const getParticleStyle = (index) => {
  const size = Math.random() * 3 + 1
  const left = Math.random() * 100
  const delay = Math.random() * 20
  const duration = Math.random() * 15 + 10
  return {
    width: `${size}px`,
    height: `${size}px`,
    left: `${left}%`,
    animationDelay: `${delay}s`,
    animationDuration: `${duration}s`
  }
}

const contextMenuVisible = ref(false)
const contextMenuPosition = ref({ x: 0, y: 0 })
const selectedMessage = ref(null)

const showContextMenu = (event, message) => {
  if (message.status === 0 || message.messageType === 1) return
  
  const canRetract = message.senderId === currentUserId.value || isAdmin.value
  if (!canRetract) return
  
  selectedMessage.value = message
  contextMenuPosition.value = { x: event.clientX, y: event.clientY }
  contextMenuVisible.value = true
}

const hideContextMenu = () => {
  contextMenuVisible.value = false
  selectedMessage.value = null
}

const retractMessage = async () => {
  if (!selectedMessage.value || !selectedMessage.value.id) {
    ElMessage.warning('无法撤回该消息')
    hideContextMenu()
    return
  }
  
  try {
    const response = await request.post(`/messages/${selectedMessage.value.id}/retract`)
    if (response.code === 200) {
      const msgIndex = messages.value.findIndex(m => m.id === selectedMessage.value.id)
      if (msgIndex !== -1) {
        messages.value[msgIndex].status = 0
      }
      ElMessage.success('消息已撤回')
    } else {
      ElMessage.error(response.message || '撤回失败')
    }
  } catch (error) {
    console.error('撤回消息失败:', error)
    ElMessage.error('撤回失败')
  }
  hideContextMenu()
}

document.addEventListener('click', hideContextMenu)

const fetchChatrooms = async () => {
  try {
    const response = await request.get('/chatrooms/public')
    chatrooms.value = response.data
  } catch (error) {
    console.error('获取聊天室列表失败:', error)
  }
}

const fetchJoinedChatrooms = async () => {
  try {
    const response = await request.get(`/chatrooms/members/user/${currentUserId.value}`)
    console.log('获取已加入聊天室响应:', response)
    if (response.code === 200 && response.data) {
      joinedChatrooms.value = new Set(response.data)
    } else {
      console.error('获取已加入聊天室失败:', response.message)
      joinedChatrooms.value = new Set()
    }
  } catch (error) {
    console.error('获取已加入聊天室失败:', error)
    joinedChatrooms.value = new Set()
  }
}

const fetchMembers = async () => {
  if (!currentChatroomId.value) return
  try {
    const response = await request.get(`/chatrooms/${currentChatroomId.value}/members`)
    const memberList = response.data || []
    members.value = memberList.map(member => ({
      ...member,
      online: onlineUsers.value.has(member.userId)
    }))
    onlineMembers.value = members.value
  } catch (error) {
    console.error('获取成员列表失败:', error)
  }
}

const joinChatroom = async (room) => {
  try {
    const response = await request.post(`/chatrooms/${room.id}/members/${currentUserId.value}`)
    console.log('加入聊天室响应:', response)
    if (response.code === 200) {
      joinedChatrooms.value.add(room.id)
      joinedChatrooms.value = new Set(joinedChatrooms.value)
      ElMessage.success(`已加入 ${room.name}`)

      if (currentChatroomId.value === room.id) {
        subscribeToChatroom(room.id)
      }
    } else {
      ElMessage.error(response.message || '加入失败')
    }
  } catch (error) {
    console.error('加入聊天室失败:', error)
    ElMessage.error('加入失败')
  }
}

const leaveChatroom = async (room) => {
  try {
    await request.delete(`/chatrooms/${room.id}/members/${currentUserId.value}`)
    joinedChatrooms.value.delete(room.id)
    joinedChatrooms.value = new Set(joinedChatrooms.value)
    ElMessage.success(`已退出 ${room.name}`)

    if (currentChatroomId.value === room.id) {
      if (stompClient.value && stompClient.value.connected) {
        stompClient.value.send('/app/chat.leave', {}, JSON.stringify({
          chatroomId: room.id,
          senderId: currentUserId.value,
          senderName: username.value
        }))
      }
      currentChatroomId.value = null
      currentChatroom.value = null
      messages.value = []
    }
  } catch (error) {
    console.error('退出聊天室失败:', error)
    ElMessage.error('退出失败')
  }
}

const enterChat = (room) => {
  selectChatroom(room)
}

const handleRoomAction = (command, room) => {
  if (command === 'enter') {
    enterChat(room)
  } else if (command === 'leave') {
    leaveChatroom(room)
  }
}

const onlineUsers = ref(new Set())
const sidebarCollapsed = ref(false)

const toggleSidebar = () => {
  sidebarCollapsed.value = !sidebarCollapsed.value
}

const handleInputKeydown = (event) => {
  // Enter 发送，Shift+Enter 保留换行，贴合常见 IM 习惯。
  if (event.key === 'Enter' && !event.shiftKey) {
    event.preventDefault()
    sendMessage()
  }
}

const handleChatroomClick = async (room) => {
  if (!joinedChatrooms.value.has(room.id)) {
    await joinChatroom(room)
  }
  selectChatroom(room)
}

const selectChatroom = async (room) => {
  if (!joinedChatrooms.value.has(room.id)) {
    ElMessage.warning('请先加入聊天室')
    return
  }

  currentChatroomId.value = room.id
  currentChatroom.value = room

  try {
    const response = await request.get(`/messages/chatroom/${room.id}`)
    messages.value = response.data || []
    scrollToBottom()
    fetchMembers()
    subscribeToMemberStatus(room.id)

    if (currentSubscription.value) {
      currentSubscription.value.unsubscribe()
    }

    if (stompClient.value && stompClient.value.connected) {
      subscribeToChatroom(room.id)
    }
  } catch (error) {
    console.error('获取消息失败:', error)
  }
}

const subscribeToChatroom = (chatroomId) => {
  if (stompClient.value && stompClient.value.connected) {
    currentSubscription.value = stompClient.value.subscribe(`/topic/chatroom/${chatroomId}`, (message) => {
      const msg = JSON.parse(message.body)

      if (msg.senderId === currentUserId.value) {
        const tempIndex = messages.value.findIndex(m =>
          m._tempId &&
          m.senderId === msg.senderId &&
          m.content === msg.content &&
          Math.abs(new Date(m.createdTime) - new Date(msg.createdTime)) < 5000
        )

        if (tempIndex !== -1) {
          messages.value[tempIndex] = msg
          scrollToBottom()
          return
        }
      }

      const exists = messages.value.some(m => m.id && m.id === msg.id)
      if (!exists) {
        messages.value.push(msg)
        messages.value.sort((a, b) => new Date(a.createdTime) - new Date(b.createdTime))
        scrollToBottom()
      }
    })

    stompClient.value.send('/app/chat.addUser', {}, JSON.stringify({
      chatroomId: chatroomId,
      senderId: currentUserId.value,
      senderName: username.value
    }))
  }
}

const subscribeToMemberStatus = (chatroomId) => {
  if (stompClient.value && stompClient.value.connected) {
    if (memberSubscription.value) {
      memberSubscription.value.unsubscribe()
    }

    memberSubscription.value = stompClient.value.subscribe(`/topic/chatroom/${chatroomId}/members`, (message) => {
      const data = JSON.parse(message.body)

      if (data.type === 'join') {
        onlineUsers.value.add(data.userId)
        onlineUsers.value = new Set(onlineUsers.value)
        updateMemberOnlineStatus(data.userId, true)
      } else if (data.type === 'leave') {
        onlineUsers.value.delete(data.userId)
        onlineUsers.value = new Set(onlineUsers.value)
        updateMemberOnlineStatus(data.userId, false)
      }
    })
  }
}

const updateMemberOnlineStatus = (userId, online) => {
  const member = members.value.find(m => m.id === userId)
  if (member) {
    member.online = online
  }
  onlineMembers.value = members.value.filter(m => onlineUsers.value.has(m.id))
}

const toggleEmojiPicker = () => {
  showEmojiPicker.value = !showEmojiPicker.value
}

const onEmojiSelect = (emoji) => {
  messageInput.value += emoji.native
  showEmojiPicker.value = false
}

const sendMessage = () => {
  if (!messageInput.value.trim()) return
  if (!currentChatroomId.value) {
    ElMessage.warning('请先选择聊天室')
    return
  }

  const tempId = `temp_${Date.now()}_${Math.random()}`
  const message = {
    _tempId: tempId,
    chatroomId: currentChatroomId.value,
    senderId: currentUserId.value,
    senderName: username.value,
    content: messageInput.value,
    messageType: 0,
    createdTime: new Date().toISOString()
  }

  if (stompClient.value && stompClient.value.connected) {
    messages.value.push(message)
    messages.value.sort((a, b) => new Date(a.createdTime) - new Date(b.createdTime))
    scrollToBottom()

    const { _tempId, ...messageToSend } = message
    stompClient.value.send('/app/chat.sendMessage', {}, JSON.stringify(messageToSend))
    messageInput.value = ''
  } else {
    ElMessage.error('连接已断开，请刷新页面重试')
  }
}

const scrollToBottom = () => {
  nextTick(() => {
    if (messageListRef.value) {
      messageListRef.value.scrollTop = messageListRef.value.scrollHeight
    }
  })
}

const scrollToAIBottom = () => {
  nextTick(() => {
    if (aiMessageListRef.value) {
      aiMessageListRef.value.scrollTop = aiMessageListRef.value.scrollHeight
    }
  })
}

const sendAIMessage = async () => {
  if (!aiInput.value.trim() || aiTyping.value) return

  const userMessage = aiInput.value.trim()
  aiMessages.value.push({
    role: 'user',
    content: userMessage
  })
  aiInput.value = ''
  scrollToAIBottom()

  aiTyping.value = true

  try {
    const response = await fetch('/api/ai/chat', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Accept': 'text/event-stream'
      },
      body: JSON.stringify({
        message: userMessage,
        conversationId: aiConversationId.value
      })
    })

    if (!response.ok) {
      const errorText = await response.text()
      console.error('AI服务响应错误:', response.status, errorText)
      throw new Error(`AI服务请求失败: ${response.status}`)
    }

    const reader = response.body.getReader()
    const decoder = new TextDecoder()
    let assistantMessage = ''

    aiMessages.value.push({
      role: 'assistant',
      content: ''
    })
    const assistantIndex = aiMessages.value.length - 1

    let buffer = ''

    while (true) {
      const { done, value } = await reader.read()
      if (done) break

      buffer += decoder.decode(value, { stream: true })
      const lines = buffer.split('\n')
      buffer = lines.pop() || ''

      for (const line of lines) {
        if (line.startsWith('data:')) {
          const data = line.slice(5).trim()
          if (data && data !== '[DONE]') {
            assistantMessage += data
            aiMessages.value[assistantIndex].content = assistantMessage
            scrollToAIBottom()
          }
        }
      }
    }

    if (!assistantMessage) {
      aiMessages.value[assistantIndex].content = '抱歉，没有收到有效回复。'
    }
  } catch (error) {
    console.error('AI对话失败:', error)
    aiMessages.value.push({
      role: 'assistant',
      content: '抱歉，AI服务暂时不可用，请稍后再试。错误: ' + error.message
    })
  } finally {
    aiTyping.value = false
    scrollToAIBottom()
  }
}

const createChatroom = async () => {
  if (!newChatroom.name) {
    ElMessage.warning('请输入聊天室名称')
    return
  }

  try {
    await request.post('/chatrooms', newChatroom)
    ElMessage.success('创建成功')
    showCreateDialog.value = false
    fetchChatrooms()
    newChatroom.name = ''
    newChatroom.description = ''
  } catch (error) {
    console.error('创建聊天室失败:', error)
  }
}

const handleLogout = () => {
  if (currentChatroomId.value && joinedChatrooms.value.has(currentChatroomId.value)) {
    if (stompClient.value && stompClient.value.connected) {
      stompClient.value.send('/app/chat.leave', {}, JSON.stringify({
        chatroomId: currentChatroomId.value,
        senderId: currentUserId.value,
        senderName: username.value
      }))
    }
  }

  localStorage.removeItem('token')
  localStorage.removeItem('username')

  if (stompClient.value && stompClient.value.connected) {
    stompClient.value.disconnect()
  }

  router.push('/login')
}

const goToUserManagement = () => {
  router.push('/user-management')
}

const fetchUserProfile = async () => {
  try {
    const response = await request.get(`/users/${currentUserId.value}`)
    if (response.code === 200 && response.data) {
      profileForm.username = response.data.username
      profileForm.nickname = response.data.nickname || ''
      profileForm.email = response.data.email || ''
      profileForm.phone = response.data.phone || ''
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
  }
}

const updateProfile = async () => {
  profileLoading.value = true
  try {
    const response = await request.put(`/users/${currentUserId.value}`, {
      nickname: profileForm.nickname,
      email: profileForm.email,
      phone: profileForm.phone
    })
    if (response.code === 200) {
      localStorage.setItem('nickname', profileForm.nickname)
      username.value = profileForm.nickname || profileForm.username
      ElMessage.success('个人信息更新成功')
    } else {
      ElMessage.error(response.message || '更新失败')
    }
  } catch (error) {
    console.error('更新个人信息失败:', error)
    ElMessage.error('更新失败')
  } finally {
    profileLoading.value = false
  }
}

const changePassword = async () => {
  if (!passwordForm.oldPassword || !passwordForm.newPassword || !passwordForm.confirmPassword) {
    ElMessage.warning('请填写完整信息')
    return
  }
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    ElMessage.warning('两次输入的新密码不一致')
    return
  }
  if (passwordForm.newPassword.length < 6) {
    ElMessage.warning('新密码长度不能少于6位')
    return
  }
  
  passwordLoading.value = true
  try {
    const response = await request.post(`/users/${currentUserId.value}/change-password`, {
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    if (response.code === 200) {
      ElMessage.success('密码修改成功')
      passwordForm.oldPassword = ''
      passwordForm.newPassword = ''
      passwordForm.confirmPassword = ''
    } else {
      ElMessage.error(response.message || '修改失败')
    }
  } catch (error) {
    console.error('修改密码失败:', error)
    ElMessage.error('修改失败')
  } finally {
    passwordLoading.value = false
  }
}

// 搜索消息
const handleSearch = async () => {
  if (!searchKeyword.value.trim() && !searchDateRange.value) {
    ElMessage.warning('请输入搜索关键词或选择日期范围')
    return
  }
  searchLoading.value = true
  hasSearched.value = true
  try {
    const params = {
      keyword: searchKeyword.value.trim() || null,
      chatroomId: currentChatroomId.value || null,
      from: 0,
      size: 50
    }
    if (searchDateRange.value && searchDateRange.value.length === 2) {
      params.startTime = searchDateRange.value[0]
      params.endTime = searchDateRange.value[1]
    }
    const response = await request.get('/messages/search', { params })
    if (response.code === 200) {
      searchResults.value = response.data || []
      selectedSearchSender.value = 'all'
    } else {
      ElMessage.error('搜索失败')
    }
  } catch (error) {
    console.error('搜索失败:', error)
    ElMessage.error('搜索失败')
  } finally {
    searchLoading.value = false
  }
}

// 跳转到消息位置
const goToMessage = (result) => {
  // 如果是当前聊天室的消息，直接滚动到该位置
  if (result.chatroomId === currentChatroomId.value) {
    showSearchDialog.value = false
    ElMessage.info('请在消息列表中查看')
  } else {
    // TODO: 可以扩展为切换到对应聊天室
    ElMessage.info('该消息在聊天室ID: ' + result.chatroomId)
  }
}

const initWebSocket = () => {
  const socket = new SockJS('/ws')
  stompClient.value = Stomp.over(socket)

  stompClient.value.connect(
    { userId: currentUserId.value, username: username.value },
    () => {
      console.log('WebSocket连接成功')
      stompClient.value.send('/app/chat.register', {}, JSON.stringify({
        senderId: currentUserId.value,
        senderName: username.value
      }))
      stompClient.value.subscribe('/topic/user/status', (message) => {
        const data = JSON.parse(message.body)
        console.log('用户状态变化:', data)
        if (data.type === 'online') {
          ElMessage.success(`${data.username || '用户'} 已上线`)
        } else if (data.type === 'offline') {
          ElMessage.info(`${data.username || '用户'} 已离线`)
        }
      })
      if (currentChatroomId.value && joinedChatrooms.value.has(currentChatroomId.value)) {
        subscribeToChatroom(currentChatroomId.value)
        subscribeToMemberStatus(currentChatroomId.value)
      }
    },
    (error) => {
      console.error('WebSocket连接失败:', error)
      ElMessage.error('连接服务器失败，请刷新页面重试')
    }
  )
}

onMounted(() => {
  fetchChatrooms()
  fetchJoinedChatrooms()
  fetchUserProfile()
  initWebSocket()
})

onUnmounted(() => {
  if (currentChatroomId.value && joinedChatrooms.value.has(currentChatroomId.value)) {
    if (stompClient.value && stompClient.value.connected) {
      stompClient.value.send('/app/chat.leave', {}, JSON.stringify({
        chatroomId: currentChatroomId.value,
        senderId: currentUserId.value,
        senderName: username.value
      }))
    }
  }

  if (stompClient.value && stompClient.value.connected) {
    stompClient.value.disconnect()
  }
})
</script>

<style lang="scss" scoped>
.chat-container {
  display: flex;
  width: 100%;
  height: 100vh;
  background: linear-gradient(135deg, #0a0a1a 0%, #0d0d2b 50%, #0a0a1a 100%);
  position: relative;
  overflow: hidden;
}

.tech-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
  overflow: hidden;

  .grid-lines {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background-image: 
      linear-gradient(rgba(0, 255, 255, 0.03) 1px, transparent 1px),
      linear-gradient(90deg, rgba(0, 255, 255, 0.03) 1px, transparent 1px);
    background-size: 50px 50px;
    animation: gridMove 20s linear infinite;
  }

  .scan-line {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 2px;
    background: linear-gradient(90deg, transparent, rgba(0, 255, 255, 0.5), transparent);
    animation: scan 4s linear infinite;
    box-shadow: 0 0 20px rgba(0, 255, 255, 0.5);
  }

  .particles {
    position: absolute;
    width: 100%;
    height: 100%;
    
    .particle {
      position: absolute;
      bottom: -10px;
      background: rgba(0, 255, 255, 0.6);
      border-radius: 50%;
      animation: rise linear infinite;
      box-shadow: 0 0 6px rgba(0, 255, 255, 0.8);
    }
  }

  .glow-orbs {
    position: absolute;
    width: 100%;
    height: 100%;

    .orb {
      position: absolute;
      border-radius: 50%;
      filter: blur(80px);
      opacity: 0.3;

      &.orb-1 {
        width: 400px;
        height: 400px;
        background: radial-gradient(circle, rgba(0, 255, 255, 0.4), transparent);
        top: -100px;
        left: -100px;
        animation: orbFloat1 15s ease-in-out infinite;
      }

      &.orb-2 {
        width: 300px;
        height: 300px;
        background: radial-gradient(circle, rgba(139, 92, 246, 0.4), transparent);
        bottom: -50px;
        right: -50px;
        animation: orbFloat2 12s ease-in-out infinite;
      }

      &.orb-3 {
        width: 250px;
        height: 250px;
        background: radial-gradient(circle, rgba(0, 255, 136, 0.3), transparent);
        top: 50%;
        left: 50%;
        transform: translate(-50%, -50%);
        animation: orbFloat3 18s ease-in-out infinite;
      }
    }
  }
}

@keyframes gridMove {
  0% { transform: translate(0, 0); }
  100% { transform: translate(50px, 50px); }
}

@keyframes scan {
  0% { top: 0; opacity: 0; }
  10% { opacity: 1; }
  90% { opacity: 1; }
  100% { top: 100%; opacity: 0; }
}

@keyframes rise {
  0% {
    transform: translateY(0) scale(1);
    opacity: 0;
  }
  10% {
    opacity: 1;
  }
  90% {
    opacity: 1;
  }
  100% {
    transform: translateY(-100vh) scale(0);
    opacity: 0;
  }
}

@keyframes orbFloat1 {
  0%, 100% { transform: translate(0, 0); }
  50% { transform: translate(50px, 50px); }
}

@keyframes orbFloat2 {
  0%, 100% { transform: translate(0, 0); }
  50% { transform: translate(-50px, -50px); }
}

@keyframes orbFloat3 {
  0%, 100% { transform: translate(-50%, -50%) scale(1); }
  50% { transform: translate(-50%, -50%) scale(1.2); }
}

.sidebar {
  width: 340px;
  background: rgba(10, 15, 30, 0.85);
  backdrop-filter: blur(20px);
  border-right: 1px solid rgba(0, 255, 255, 0.15);
  display: flex;
  flex-direction: column;
  position: relative;
  z-index: 1;
  animation: slideInLeft 0.5s ease-out;
  box-shadow: 
    0 0 30px rgba(0, 255, 255, 0.1),
    inset 0 0 60px rgba(0, 255, 255, 0.02);

  &::before {
    content: '';
    position: absolute;
    top: 0;
    right: 0;
    width: 1px;
    height: 100%;
    background: linear-gradient(
      180deg,
      transparent,
      rgba(0, 255, 255, 0.5),
      rgba(139, 92, 246, 0.5),
      transparent
    );
    animation: borderGlow 3s ease-in-out infinite;
  }
}

@keyframes borderGlow {
  0%, 100% { opacity: 0.5; }
  50% { opacity: 1; }
}

@keyframes slideInLeft {
  from {
    opacity: 0;
    transform: translateX(-30px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.user-profile {
  display: flex;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid rgba(0, 255, 255, 0.1);
  gap: 14px;
  flex-wrap: wrap;

  .avatar-wrapper {
    position: relative;
    width: 44px;
    height: 44px;
    flex-shrink: 0;
  }

  .avatar-ring {
    position: absolute;
    top: -4px;
    left: -4px;
    right: -4px;
    bottom: -4px;
    border: 2px solid transparent;
    border-radius: 16px;
    background: linear-gradient(135deg, #00ffff, #8b5cf6, #00ff88) border-box;
    -webkit-mask: linear-gradient(#fff 0 0) padding-box, linear-gradient(#fff 0 0);
    mask: linear-gradient(#fff 0 0) padding-box, linear-gradient(#fff 0 0);
    -webkit-mask-composite: xor;
    mask-composite: exclude;
    animation: ringRotate 4s linear infinite;
    box-shadow: 0 0 15px rgba(0, 255, 255, 0.5);
  }

  @keyframes ringRotate {
    from { transform: rotate(0deg); }
    to { transform: rotate(360deg); }
  }

  .avatar {
    width: 44px;
    height: 44px;
    border-radius: 12px;
    background: linear-gradient(135deg, #00ffff, #0088ff);
    color: #fff;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 18px;
    font-weight: 600;
    flex-shrink: 0;
    position: relative;
    box-shadow: 
      0 0 20px rgba(0, 255, 255, 0.4),
      inset 0 0 20px rgba(255, 255, 255, 0.1);
    overflow: hidden;

    &::before {
      content: '';
      position: absolute;
      top: -50%;
      left: -50%;
      width: 200%;
      height: 200%;
      background: linear-gradient(45deg, transparent, rgba(255, 255, 255, 0.1), transparent);
      animation: avatarShine 3s ease-in-out infinite;
    }
  }

  @keyframes avatarShine {
    0%, 100% { transform: translateX(-100%) rotate(45deg); }
    50% { transform: translateX(100%) rotate(45deg); }
  }

  .user-details {
    flex: 1;
    min-width: 0;
    display: flex;
    flex-direction: column;
    gap: 4px;

    .username {
      font-size: 14px;
      font-weight: 600;
      color: #fff;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
      max-width: 120px;
    }

    .role-badge {
      font-size: 10px;
      padding: 2px 8px;
      border-radius: 4px;
      width: fit-content;
      font-weight: 500;
      white-space: nowrap;

      &.admin {
        background: rgba(239, 68, 68, 0.2);
        color: #f87171;
        border: 1px solid rgba(239, 68, 68, 0.3);
      }

      &.user {
        background: rgba(99, 102, 241, 0.2);
        color: #818cf8;
        border: 1px solid rgba(99, 102, 241, 0.3);
      }
    }
  }

  .user-actions {
    display: flex;
    gap: 4px;
    flex-shrink: 0;
    
    .el-button {
      color: rgba(255, 255, 255, 0.6);
      padding: 8px;
      
      &:hover {
        color: #fff;
        background: rgba(255, 255, 255, 0.1);
      }
    }
  }
}

.chatroom-section {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);

  .section-title {
    font-size: 13px;
    font-weight: 600;
    color: rgba(255, 255, 255, 0.5);
    text-transform: uppercase;
    letter-spacing: 1.5px;
  }
}

.chatroom-list {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.chatroom-card {
  display: flex;
  align-items: center;
  padding: 16px;
  border-radius: 16px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  gap: 14px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.06);
  animation: fadeInUp 0.4s ease-out backwards;

  &:hover {
    background: rgba(99, 102, 241, 0.08);
    border-color: rgba(99, 102, 241, 0.2);
    transform: translateY(-2px);
    box-shadow: 0 8px 25px rgba(0, 0, 0, 0.3);
  }

  &.active {
    background: rgba(99, 102, 241, 0.12);
    border: 1px solid rgba(99, 102, 241, 0.35);
    box-shadow:
      0 4px 20px rgba(99, 102, 241, 0.25),
      inset 0 0 20px rgba(99, 102, 241, 0.05);

    .card-icon {
      background: linear-gradient(135deg, #6366f1, #8b5cf6);
      color: #fff;
      transform: scale(1.05);
      box-shadow: 0 4px 15px rgba(99, 102, 241, 0.4);
    }
  }

  &.joined:not(.active) {
    border-color: rgba(99, 102, 241, 0.15);
  }

  .card-icon {
    width: 48px;
    height: 48px;
    border-radius: 14px;
    background: rgba(99, 102, 241, 0.1);
    color: #a5b4fc;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 22px;
    flex-shrink: 0;
    transition: all 0.3s ease;
    border: 1px solid rgba(99, 102, 241, 0.15);
  }

  .card-info {
    flex: 1;
    min-width: 0;
    display: flex;
    flex-direction: column;
    gap: 4px;

    .card-header {
      display: flex;
      align-items: center;
      gap: 10px;
    }

    .card-name {
      font-size: 15px;
      font-weight: 600;
      color: #fff;
    }

    .card-desc {
      font-size: 12px;
      color: rgba(255, 255, 255, 0.4);
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
  }

  .card-arrow {
    color: rgba(255, 255, 255, 0.3);
    font-size: 16px;
    transition: all 0.3s ease;
  }

  &:hover .card-arrow {
    color: rgba(99, 102, 241, 0.8);
    transform: translateX(3px);
  }

  &.active .card-arrow {
    color: #6366f1;
  }
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(15px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

.chat-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: rgba(5, 10, 20, 0.5);
  position: relative;
  z-index: 1;
  animation: fadeIn 0.5s ease-out;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

.chat-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 28px;
  border-bottom: 1px solid rgba(0, 255, 255, 0.15);
  background: rgba(10, 15, 30, 0.8);
  backdrop-filter: blur(20px);
  position: relative;

  &::after {
    content: '';
    position: absolute;
    bottom: 0;
    left: 0;
    right: 0;
    height: 1px;
    background: linear-gradient(90deg, transparent, rgba(0, 255, 255, 0.5), transparent);
  }

  .header-info {
    h2 {
      font-size: 20px;
      font-weight: 600;
      color: #fff;
      margin-bottom: 6px;
      text-shadow: 0 0 20px rgba(0, 255, 255, 0.3);
    }

    p {
      font-size: 13px;
      color: rgba(255, 255, 255, 0.5);
    }
  }

  .header-actions {
    .el-button {
      background: rgba(0, 255, 255, 0.08);
      border: 1px solid rgba(0, 255, 255, 0.2);
      color: rgba(0, 255, 255, 0.8);
      transition: all 0.3s ease;

      &:hover {
        background: rgba(0, 255, 255, 0.15);
        border-color: rgba(0, 255, 255, 0.4);
        color: #00ffff;
        box-shadow: 0 0 15px rgba(0, 255, 255, 0.3);
      }
    }
  }
}

.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 24px 28px;
  display: flex;
  flex-direction: column;
  
  .messages-wrapper {
    display: flex;
    flex-direction: column;
    gap: 20px;
  }
}

.message-enter-active {
  animation: messageIn 0.4s ease-out;
}

@keyframes messageIn {
  from {
    opacity: 0;
    transform: translateY(20px) scale(0.95);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

.system-message {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 10px 0;

  .system-content {
    font-size: 12px;
    color: rgba(255, 255, 255, 0.5);
    background: rgba(255, 255, 255, 0.05);
    padding: 8px 16px;
    border-radius: 20px;
    display: flex;
    align-items: center;
    gap: 6px;
    border: 1px solid rgba(255, 255, 255, 0.08);
  }
}

.message-wrapper {
  display: flex;
  gap: 14px;
  max-width: 75%;

  &.is-self {
    flex-direction: row-reverse;
    margin-left: auto;

    .message-body {
      align-items: flex-end;
    }

    .message-bubble {
      background: linear-gradient(135deg, #6366f1, #8b5cf6);
      color: #fff;
      border-radius: 20px 20px 6px 20px;
      box-shadow:
        0 4px 20px rgba(99, 102, 241, 0.4),
        0 0 30px rgba(139, 92, 246, 0.2),
        inset 0 0 20px rgba(255, 255, 255, 0.1);
      border: 1px solid rgba(139, 92, 246, 0.3);
    }

    .message-header {
      flex-direction: row-reverse;
    }
  }

  .message-avatar {
    width: 44px;
    height: 44px;
    border-radius: 14px;
    background: linear-gradient(135deg, #6366f1, #8b5cf6);
    color: #fff;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 16px;
    font-weight: 600;
    flex-shrink: 0;
    box-shadow:
      0 4px 15px rgba(99, 102, 241, 0.4),
      0 0 20px rgba(139, 92, 246, 0.2);
  }

  .message-body {
    display: flex;
    flex-direction: column;
    gap: 8px;

    .message-header {
      display: flex;
      align-items: center;
      gap: 10px;

      .sender-name {
        font-size: 13px;
        font-weight: 500;
        color: #a5b4fc;
      }

      .message-time {
        font-size: 11px;
        color: rgba(255, 255, 255, 0.4);
      }
    }

    .message-bubble {
      padding: 14px 18px;
      background: rgba(30, 30, 46, 0.8);
      border-radius: 20px 20px 20px 6px;
      font-size: 14px;
      line-height: 1.6;
      color: #fff;
      border: 1px solid rgba(255, 255, 255, 0.08);
      word-wrap: break-word;
      transition: all 0.3s ease;
      box-shadow:
        0 4px 20px rgba(0, 0, 0, 0.3),
        inset 0 0 30px rgba(99, 102, 241, 0.05);
      position: relative;
      overflow: hidden;

      &::before {
        content: '';
        position: absolute;
        top: 0;
        left: -100%;
        width: 100%;
        height: 100%;
        background: linear-gradient(90deg, transparent, rgba(0, 255, 255, 0.1), transparent);
        transition: left 0.5s ease;
      }

      &:hover {
        background: rgba(0, 30, 50, 0.7);
        border-color: rgba(0, 255, 255, 0.4);
        box-shadow: 
          0 4px 25px rgba(0, 255, 255, 0.2),
          inset 0 0 30px rgba(0, 255, 255, 0.1);

        &::before {
          left: 100%;
        }
      }
    }
  }
}

.message-input {
  padding: 20px 28px;
  border-top: 1px solid rgba(0, 255, 255, 0.15);
  display: flex;
  gap: 14px;
  align-items: flex-end;
  background: rgba(10, 15, 30, 0.8);
  backdrop-filter: blur(20px);
  position: relative;

  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 1px;
    background: linear-gradient(90deg, transparent, rgba(0, 255, 255, 0.5), transparent);
  }

  .input-wrapper {
    flex: 1;
    position: relative;

    :deep(.el-textarea__inner) {
      background: rgba(0, 20, 40, 0.6);
      border: 1px solid rgba(0, 255, 255, 0.2);
      border-radius: 16px;
      resize: none;
      padding: 14px 50px 14px 18px;
      color: #fff;
      font-size: 14px;
      box-shadow: 
        inset 0 0 20px rgba(0, 255, 255, 0.05),
        0 0 15px rgba(0, 255, 255, 0.1);

      &::placeholder {
        color: rgba(0, 255, 255, 0.4);
      }

      &:focus {
        border-color: rgba(0, 255, 255, 0.5);
        box-shadow: 
          0 0 20px rgba(0, 255, 255, 0.3),
          inset 0 0 20px rgba(0, 255, 255, 0.1);
      }
    }

    .emoji-btn {
      position: absolute;
      right: 8px;
      bottom: 8px;
      color: rgba(255, 255, 255, 0.5);
      font-size: 20px;
      z-index: 1;
      transition: all 0.3s ease;

      &:hover {
        color: #fbbf24;
        transform: scale(1.1);
      }
    }

    .emoji-picker-wrapper {
      position: absolute;
      bottom: 60px;
      right: 0;
      z-index: 100;
      border-radius: 16px;
      overflow: hidden;
      box-shadow: 0 10px 40px rgba(0, 0, 0, 0.4);
      animation: emojiFadeIn 0.2s ease-out;
    }

    @keyframes emojiFadeIn {
      from {
        opacity: 0;
        transform: translateY(10px);
      }
      to {
        opacity: 1;
        transform: translateY(0);
      }
    }
  }

  .send-btn {
    height: 48px;
    padding: 0 28px;
    border-radius: 14px;
    background: linear-gradient(135deg, #00b4d8, #0077b6);
    border: 1px solid rgba(0, 255, 255, 0.3);
    font-weight: 500;
    transition: all 0.3s ease;
    box-shadow: 
      0 0 20px rgba(0, 255, 255, 0.3),
      inset 0 0 20px rgba(255, 255, 255, 0.1);
    position: relative;
    overflow: hidden;

    &::before {
      content: '';
      position: absolute;
      top: -50%;
      left: -50%;
      width: 200%;
      height: 200%;
      background: linear-gradient(
        45deg,
        transparent,
        rgba(0, 255, 255, 0.1),
        transparent
      );
      transform: rotate(45deg);
      animation: btnShine 3s linear infinite;
    }

    &:hover {
      transform: translateY(-2px);
      box-shadow: 
        0 8px 25px rgba(0, 255, 255, 0.5),
        0 0 40px rgba(0, 255, 255, 0.3),
        inset 0 0 20px rgba(255, 255, 255, 0.2);
      border-color: rgba(0, 255, 255, 0.6);
    }

    &:active {
      transform: translateY(0);
    }
  }

  @keyframes btnShine {
    0% { transform: translateX(-100%) rotate(45deg); }
    100% { transform: translateX(100%) rotate(45deg); }
  }
}

.empty-state {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  animation: fadeIn 0.5s ease-out;

  .empty-illustration {
    position: relative;
    width: 140px;
    height: 140px;
    margin-bottom: 28px;

    .empty-circle {
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      border: 2px solid rgba(99, 102, 241, 0.3);
      border-radius: 50%;
      animation: pulse 2s ease-in-out infinite;
    }

    @keyframes pulse {
      0%, 100% {
        transform: scale(1);
        opacity: 0.5;
      }
      50% {
        transform: scale(1.1);
        opacity: 0.3;
      }
    }
  }

  .empty-icon {
    font-size: 64px;
    color: rgba(99, 102, 241, 0.5);
    position: absolute;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
    animation: float 3s ease-in-out infinite;
  }

  @keyframes float {
    0%, 100% { transform: translate(-50%, -50%); }
    50% { transform: translate(-50%, -55%); }
  }

  .empty-text {
    font-size: 16px;
    color: rgba(255, 255, 255, 0.7);
    margin-bottom: 10px;
    font-weight: 500;
  }

  .empty-hint {
    font-size: 13px;
    color: rgba(255, 255, 255, 0.4);
  }
}

.members-list {
  padding: 12px;

  .members-header {
    padding: 8px 16px;
    margin-bottom: 12px;
    border-bottom: 1px solid rgba(0, 255, 255, 0.1);
    
    .members-count {
      font-size: 13px;
      color: rgba(0, 255, 255, 0.7);
      text-shadow: 0 0 10px rgba(0, 255, 255, 0.3);
    }
  }

  .member-item {
    display: flex;
    align-items: center;
    gap: 14px;
    padding: 14px 16px;
    border-radius: 14px;
    transition: all 0.3s ease;
    animation: fadeInUp 0.5s ease-out backwards;
    margin-bottom: 8px;
    border: 1px solid transparent;

    &:hover {
      background: rgba(0, 255, 255, 0.08);
      border-color: rgba(0, 255, 255, 0.2);
    }

    .member-avatar {
      width: 44px;
      height: 44px;
      border-radius: 14px;
      background: linear-gradient(135deg, #00b4d8, #0077b6);
      color: #fff;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 16px;
      font-weight: 600;
      position: relative;
      box-shadow: 0 0 15px rgba(0, 255, 255, 0.3);

      .status-dot {
        position: absolute;
        bottom: -2px;
        right: -2px;
        width: 14px;
        height: 14px;
        border-radius: 50%;
        border: 3px solid rgba(30, 30, 46, 1);

        &.online {
          background: #10b981;
          animation: pulse 2s ease-in-out infinite;
        }

        &.offline {
          background: #6b7280;
        }
      }

      &.online {
        background: linear-gradient(135deg, #10b981, #34d399);
      }
    }

    .member-info {
      flex: 1;
      display: flex;
      flex-direction: column;
      gap: 4px;

      .member-name-row {
        display: flex;
        align-items: center;
        gap: 8px;

        .member-name {
          font-size: 14px;
          font-weight: 500;
          color: #fff;
        }

        .role-tag {
          font-size: 10px;
          padding: 2px 6px;
          border-radius: 4px;
          font-weight: 500;

          &.owner {
            background: rgba(245, 158, 11, 0.2);
            color: #fbbf24;
            border: 1px solid rgba(245, 158, 11, 0.3);
          }

          &.admin {
            background: rgba(99, 102, 241, 0.2);
            color: #818cf8;
            border: 1px solid rgba(99, 102, 241, 0.3);
          }
        }
      }

      .member-status {
        font-size: 12px;
        
        &.online {
          color: #10b981;
        }
        
        &.offline {
          color: rgba(255, 255, 255, 0.4);
        }
      }
    }
  }
}

.message-wrapper {
  &.retracted {
    opacity: 0.6;
    
    .message-bubble {
      background: rgba(255, 255, 255, 0.03);
      border: 1px dashed rgba(255, 255, 255, 0.1);
    }
  }
}

.retracted-text {
  color: rgba(255, 255, 255, 0.4);
  font-style: italic;
}

.context-menu {
  position: fixed;
  z-index: 9999;
  background: rgba(30, 30, 46, 0.95);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  padding: 8px 0;
  min-width: 140px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.5);
  animation: contextMenuFadeIn 0.15s ease-out;
}

@keyframes contextMenuFadeIn {
  from {
    opacity: 0;
    transform: scale(0.95);
  }
  to {
    opacity: 1;
    transform: scale(1);
  }
}

.context-menu-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 16px;
  cursor: pointer;
  color: rgba(255, 255, 255, 0.8);
  font-size: 14px;
  transition: all 0.2s ease;

  &:hover {
    background: rgba(239, 68, 68, 0.2);
    color: #f87171;
  }

  .el-icon {
    font-size: 16px;
  }
}

.profile-drawer {
  :deep(.el-drawer__header) {
    margin-bottom: 0;
    padding: 20px;
    border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  }

  :deep(.el-drawer__body) {
    padding: 0;
  }
}

.profile-form {
  padding: 20px;

  :deep(.el-form-item__label) {
    color: rgba(255, 255, 255, 0.7);
    font-weight: 500;
  }

  :deep(.el-input__wrapper) {
    background: rgba(255, 255, 255, 0.05);
    border: 1px solid rgba(255, 255, 255, 0.1);
    box-shadow: none;

    &:hover {
      border-color: rgba(99, 102, 241, 0.5);
    }

    &.is-focus {
      border-color: rgba(99, 102, 241, 0.8);
    }
  }

  :deep(.el-input__inner) {
    color: #fff;

    &::placeholder {
      color: rgba(255, 255, 255, 0.3);
    }

    &:disabled {
      color: rgba(255, 255, 255, 0.4);
    }
  }

  :deep(.el-button--primary) {
    background: linear-gradient(135deg, #6366f1, #8b5cf6);
    border: none;
    width: 100%;
    height: 44px;
    font-weight: 500;

    &:hover {
      background: linear-gradient(135deg, #4f46e5, #7c3aed);
    }
  }
}

.ai-drawer {
  :deep(.el-drawer__header) {
    margin-bottom: 0;
    padding: 0;
    border-bottom: 1px solid rgba(255, 255, 255, 0.06);
  }

  :deep(.el-drawer__body) {
    padding: 0;
    background: linear-gradient(180deg, #0f0f1a 0%, #1a1a2e 50%, #16213e 100%);
  }
}

.ai-drawer-header {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 18px 20px;
  background: linear-gradient(135deg, rgba(99, 102, 241, 0.15), rgba(139, 92, 246, 0.08));
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);

  .ai-header-icon {
    width: 44px;
    height: 44px;
    border-radius: 14px;
    background: linear-gradient(135deg, #6366f1, #8b5cf6);
    display: flex;
    align-items: center;
    justify-content: center;
    box-shadow: 0 4px 15px rgba(99, 102, 241, 0.4);

    svg {
      width: 24px;
      height: 24px;
      color: #fff;
    }
  }

  .ai-header-text {
    flex: 1;

    h3 {
      margin: 0;
      font-size: 17px;
      font-weight: 600;
      color: #fff;
      letter-spacing: 0.5px;
    }

    .ai-status {
      display: flex;
      align-items: center;
      gap: 6px;
      font-size: 12px;
      color: rgba(255, 255, 255, 0.5);
      margin-top: 2px;

      .status-dot {
        width: 7px;
        height: 7px;
        border-radius: 50%;
        background: #22c55e;
        box-shadow: 0 0 8px rgba(34, 197, 94, 0.6);
        animation: statusPulse 2s ease-in-out infinite;
      }
    }
  }

  .ai-close-btn {
    width: 36px;
    height: 36px;
    border-radius: 10px;
    color: rgba(255, 255, 255, 0.6);

    &:hover {
      background: rgba(255, 255, 255, 0.1);
      color: #fff;
    }
  }
}

@keyframes statusPulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

.ai-chat-container {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 80px);
}

.ai-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;

  &::-webkit-scrollbar {
    width: 6px;
  }

  &::-webkit-scrollbar-track {
    background: transparent;
  }

  &::-webkit-scrollbar-thumb {
    background: rgba(99, 102, 241, 0.3);
    border-radius: 3px;

    &:hover {
      background: rgba(99, 102, 241, 0.5);
    }
  }
}

.ai-welcome {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
  padding: 40px 20px;
  animation: fadeInUp 0.5s ease-out;

  .welcome-icon {
    width: 72px;
    height: 72px;
    border-radius: 20px;
    background: linear-gradient(135deg, rgba(99, 102, 241, 0.2), rgba(139, 92, 246, 0.1));
    border: 1px solid rgba(99, 102, 241, 0.3);
    display: flex;
    align-items: center;
    justify-content: center;
    margin-bottom: 20px;
    box-shadow: 0 8px 32px rgba(99, 102, 241, 0.2);

    svg {
      width: 36px;
      height: 36px;
      color: #8b5cf6;
    }
  }

  h4 {
    font-size: 20px;
    font-weight: 600;
    color: #fff;
    margin: 0 0 8px;
  }

  p {
    font-size: 14px;
    color: rgba(255, 255, 255, 0.5);
    margin: 0 0 24px;
    max-width: 280px;
    line-height: 1.5;
  }

  .quick-questions {
    width: 100%;
    max-width: 320px;

    .quick-label {
      font-size: 12px;
      color: rgba(255, 255, 255, 0.4);
      margin-bottom: 12px;
    }

    .quick-btns {
      display: flex;
      flex-wrap: wrap;
      gap: 8px;
      justify-content: center;

      button {
        padding: 8px 16px;
        border-radius: 20px;
        border: 1px solid rgba(99, 102, 241, 0.4);
        background: rgba(99, 102, 241, 0.1);
        color: #a5b4fc;
        font-size: 13px;
        cursor: pointer;
        transition: all 0.3s ease;

        &:hover {
          background: rgba(99, 102, 241, 0.25);
          border-color: rgba(99, 102, 241, 0.6);
          color: #fff;
          transform: translateY(-2px);
        }
      }
    }
  }
}

.ai-message {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
  animation: fadeInUp 0.3s ease-out;

  &.user {
    flex-direction: row-reverse;

    .ai-bubble {
      background: linear-gradient(135deg, #6366f1, #8b5cf6);
      border: 1px solid rgba(139, 92, 246, 0.4);
      box-shadow: 0 4px 20px rgba(99, 102, 241, 0.3);
    }

    .ai-time {
      text-align: right;
    }
  }

  &.assistant {
    .ai-bubble {
      background: rgba(30, 30, 46, 0.8);
      border: 1px solid rgba(255, 255, 255, 0.08);
      box-shadow: 0 4px 15px rgba(0, 0, 0, 0.2);
    }
  }
}

.ai-avatar {
  width: 38px;
  height: 38px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 600;
  flex-shrink: 0;

  .user & {
    background: linear-gradient(135deg, #6366f1, #8b5cf6);
    color: #fff;
    box-shadow: 0 4px 12px rgba(99, 102, 241, 0.4);
  }

  .assistant & {
    background: linear-gradient(135deg, rgba(99, 102, 241, 0.2), rgba(139, 92, 246, 0.1));
    border: 1px solid rgba(99, 102, 241, 0.3);
    color: #a5b4fc;

    svg {
      width: 20px;
      height: 20px;
    }
  }
}

.ai-content {
  max-width: 78%;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.ai-bubble {
  padding: 12px 16px;
  border-radius: 16px;
  color: #fff;
  font-size: 14px;
  line-height: 1.6;
  word-break: break-word;

  &.typing {
    display: flex;
    gap: 5px;
    padding: 16px 20px;
    background: rgba(30, 30, 46, 0.8);
    border: 1px solid rgba(255, 255, 255, 0.08);

    .dot {
      width: 8px;
      height: 8px;
      border-radius: 50%;
      background: linear-gradient(135deg, #6366f1, #8b5cf6);
      animation: typingDot 1.4s ease-in-out infinite;

      &:nth-child(2) {
        animation-delay: 0.2s;
      }

      &:nth-child(3) {
        animation-delay: 0.4s;
      }
    }
  }
}

.ai-time {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.35);
  padding: 0 4px;
}

@keyframes typingDot {
  0%, 60%, 100% {
    transform: translateY(0);
    opacity: 0.4;
  }
  30% {
    transform: translateY(-8px);
    opacity: 1;
  }
}

.ai-input-area {
  padding: 16px 20px;
  border-top: 1px solid rgba(255, 255, 255, 0.06);
  background: rgba(20, 20, 35, 0.95);
  backdrop-filter: blur(10px);
  display: flex;
  gap: 12px;
  align-items: flex-end;

  :deep(.el-textarea) {
    flex: 1;
  }

  :deep(.el-textarea__inner) {
    background: rgba(255, 255, 255, 0.05);
    border: 1px solid rgba(255, 255, 255, 0.1);
    border-radius: 14px;
    color: #fff;
    padding: 12px 16px;
    resize: none;
    font-size: 14px;
    box-shadow: none;

    &::placeholder {
      color: rgba(255, 255, 255, 0.35);
    }

    &:focus {
      border-color: rgba(99, 102, 241, 0.5);
      box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.15);
      background: rgba(255, 255, 255, 0.08);
    }
  }

  .ai-send-btn {
    height: 42px;
    width: 42px;
    padding: 0;
    background: linear-gradient(135deg, #6366f1, #8b5cf6);
    border: none;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    transition: all 0.3s ease;
    box-shadow: 0 4px 15px rgba(99, 102, 241, 0.35);

    &:hover:not(:disabled) {
      transform: translateY(-2px);
      box-shadow: 0 6px 20px rgba(99, 102, 241, 0.5);
    }

    &:disabled {
      opacity: 0.5;
    }
  }
}

.ai-assistant-btn {
  position: fixed;
  right: 24px;
  bottom: 24px;
  width: 56px;
  height: 56px;
  border-radius: 16px;
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  z-index: 100;
  transition: all 0.3s ease;
  border: none;
  box-shadow: 0 4px 20px rgba(99, 102, 241, 0.45);

  &:hover {
    transform: translateY(-3px) scale(1.05);
    box-shadow: 0 8px 30px rgba(99, 102, 241, 0.6);
  }

  .ai-inner {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 2px;
  }

  .ai-avatar-small {
    width: 26px;
    height: 26px;
    color: #fff;

    svg {
      width: 100%;
      height: 100%;
    }
  }

  .ai-label {
    font-size: 10px;
    font-weight: 600;
    color: rgba(255, 255, 255, 0.9);
    letter-spacing: 0.5px;
  }

  .ai-pulse {
    position: absolute;
    width: 100%;
    height: 100%;
    border-radius: 16px;
    background: linear-gradient(135deg, #6366f1, #8b5cf6);
    animation: aiPulse 2s ease-in-out infinite;
    z-index: -1;
  }
}

@keyframes aiPulse {
  0%, 100% {
    transform: scale(1);
    opacity: 0;
  }
  50% {
    transform: scale(1.15);
    opacity: 0.4;
  }
}

.search-container {
  padding: 16px;

  .search-toolbar {
    margin-top: 12px;
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 10px;
    flex-wrap: wrap;

    .search-stats {
      font-size: 12px;
      color: rgba(255, 255, 255, 0.58);
    }

    .search-filters {
      display: flex;
      gap: 8px;
      flex-wrap: wrap;
    }
  }

  .search-date-range {
    margin-top: 12px;
  }

  .search-results {
    margin-top: 20px;
    max-height: calc(100vh - 200px);
    overflow-y: auto;

    .search-result-item {
      padding: 14px;
      background: rgba(255, 255, 255, 0.05);
      border-radius: 10px;
      margin-bottom: 12px;
      cursor: pointer;
      transition: all 0.2s;

      &:hover {
        background: rgba(255, 255, 255, 0.1);
      }

      .result-header {
        display: flex;
        justify-content: space-between;
        margin-bottom: 8px;

        .result-sender {
          font-weight: 600;
          color: #a5b4fc;
        }

        .result-time {
          font-size: 12px;
          color: rgba(255, 255, 255, 0.5);
        }
      }

      .result-content {
        color: rgba(255, 255, 255, 0.8);
        font-size: 14px;
        line-height: 1.5;

        em {
          color: #fbbf24;
          font-style: normal;
          background: rgba(251, 191, 36, 0.2);
          padding: 0 4px;
          border-radius: 4px;
        }
      }
    }
  }

  .search-empty {
    margin-top: 60px;
  }

  .search-tips {
    margin-top: 30px;
    padding: 20px;
    background: rgba(255, 255, 255, 0.03);
    border-radius: 10px;

    p {
      color: rgba(255, 255, 255, 0.6);
      margin-bottom: 10px;
    }

    ul {
      color: rgba(255, 255, 255, 0.4);
      padding-left: 20px;

      li {
        margin: 6px 0;
      }
    }
  }
}

.room-meta {
  display: flex;
  gap: 8px;
  margin-top: 8px;

  .meta-chip {
    padding: 2px 10px;
    border-radius: 999px;
    font-size: 12px;
    color: rgba(226, 232, 240, 0.9);
    background: rgba(99, 102, 241, 0.18);
    border: 1px solid rgba(129, 140, 248, 0.25);
  }
}

.input-hint {
  align-self: center;
  margin-left: 4px;
  font-size: 12px;
  color: rgba(226, 232, 240, 0.55);
  white-space: nowrap;
}

.sidebar {
  transition: width 0.28s ease, transform 0.28s ease, opacity 0.28s ease;
}

.sidebar.collapsed {
  width: 0;
  min-width: 0;
  border-right: none;
  opacity: 0;
  overflow: hidden;
}

@media (max-width: 1200px) {
  .chat-container {
    overflow: hidden;
  }

  .sidebar {
    position: absolute;
    left: 0;
    top: 0;
    bottom: 0;
    width: 300px;
    z-index: 5;
  }

  .sidebar.collapsed {
    width: 300px;
    transform: translateX(-100%);
  }

  .chat-main {
    width: 100%;
  }

  .message-input {
    flex-wrap: wrap;

    .input-hint {
      width: 100%;
      margin-left: 0;
      margin-top: 4px;
    }
  }
}
</style>