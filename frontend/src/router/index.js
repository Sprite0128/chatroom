import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/chat',
    name: 'Chat',
    component: () => import('@/views/Chat.vue'),
    meta: { title: '聊天室', requiresAuth: true }
  },
  {
    path: '/user-management',
    name: 'UserManagement',
    component: () => import('@/views/UserManagement.vue'),
    meta: { title: '用户管理', requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/games',
    name: 'Games',
    component: () => import('@/views/Games.vue'),
    meta: { title: '游戏中心', requiresAuth: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  document.body.classList.add('route-loading')

  // 设置页面标题
  document.title = to.meta.title || '聊天室'

  // 检查是否需要登录
  if (to.meta.requiresAuth && !localStorage.getItem('token')) {
    next('/login')
  } else if (to.meta.requiresAdmin) {
    // 检查是否需要管理员权限
    const userRole = localStorage.getItem('role')
    if (userRole !== 'ADMIN') {
      next('/chat')
    } else {
      next()
    }
  } else {
    next()
  }
})

router.afterEach(() => {
  // 使用微任务确保页面切换完成后再关闭加载态。
  Promise.resolve().then(() => {
    document.body.classList.remove('route-loading')
  })
})

router.onError(() => {
  document.body.classList.remove('route-loading')
})

export default router
