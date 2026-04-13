<template>
  <div class="login-container">
    <div class="particles-bg">
      <div v-for="i in 50" :key="i" class="particle" :style="getParticleStyle(i)"></div>
    </div>
    
    <div class="gradient-orbs">
      <div class="orb orb-1"></div>
      <div class="orb orb-2"></div>
      <div class="orb orb-3"></div>
    </div>

    <div class="login-card">
      <div class="card-glow"></div>
      
      <div class="login-header">
        <div class="logo-container">
          <div class="logo-ring"></div>
          <div class="logo">
            <el-icon :size="36"><ChatSquare /></el-icon>
          </div>
        </div>
        <h1 class="title">
          <span class="title-text">欢迎回来</span>
        </h1>
        <p class="subtitle">登录您的账户开始聊天</p>
      </div>

      <el-form
        ref="loginFormRef"
        :model="loginForm"
        :rules="loginRules"
        class="login-form"
        @submit.prevent="handleLogin"
      >
        <el-form-item prop="username">
          <div class="input-group" :class="{ focused: focusedField === 'username' }">
            <div class="input-icon-wrapper">
              <el-icon class="input-icon"><User /></el-icon>
            </div>
            <input
              v-model="loginForm.username"
              type="text"
              placeholder="请输入用户名"
              class="custom-input"
              autocomplete="off"
              @focus="focusedField = 'username'"
              @blur="focusedField = ''"
            />
            <div class="input-line"></div>
          </div>
        </el-form-item>

        <el-form-item prop="password">
          <div class="input-group" :class="{ focused: focusedField === 'password' }">
            <div class="input-icon-wrapper">
              <el-icon class="input-icon"><Lock /></el-icon>
            </div>
            <input
              v-model="loginForm.password"
              :type="showPassword ? 'text' : 'password'"
              placeholder="请输入密码"
              class="custom-input"
              autocomplete="off"
              @focus="focusedField = 'password'"
              @blur="focusedField = ''"
            />
            <el-icon class="toggle-password" @click="showPassword = !showPassword">
              <View v-if="!showPassword" />
              <Hide v-else />
            </el-icon>
            <div class="input-line"></div>
          </div>
        </el-form-item>

        <el-form-item>
          <button type="submit" class="login-button" :disabled="loading">
            <span v-if="!loading" class="btn-content">
              <span class="btn-text">登 录</span>
              <el-icon class="btn-icon"><Right /></el-icon>
            </span>
            <span v-else class="loading-content">
              <span class="loading-spinner"></span>
              <span class="loading-text">登录中...</span>
            </span>
          </button>
        </el-form-item>
      </el-form>

      <div class="login-footer">
        <div class="divider">
          <span class="divider-text">没有账号？</span>
        </div>
        <p class="register-hint" @click="goToRegister">
          立即注册
        </p>
      </div>
    </div>

    <div class="floating-shapes">
      <div class="shape shape-1"></div>
      <div class="shape shape-2"></div>
      <div class="shape shape-3"></div>
      <div class="shape shape-4"></div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, ChatSquare, View, Hide, Right, InfoFilled } from '@element-plus/icons-vue'
import axios from 'axios'

const router = useRouter()
const loginFormRef = ref(null)
const loading = ref(false)
const showPassword = ref(false)
const focusedField = ref('')

const loginForm = reactive({
  username: '',
  password: ''
})

const loginRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ]
}

const getParticleStyle = (index) => {
  const size = Math.random() * 4 + 2
  const left = Math.random() * 100
  const delay = Math.random() * 20
  const duration = Math.random() * 10 + 10
  return {
    width: `${size}px`,
    height: `${size}px`,
    left: `${left}%`,
    animationDelay: `${delay}s`,
    animationDuration: `${duration}s`
  }
}

const handleLogin = async () => {
  if (!loginFormRef.value) return

  try {
    await loginFormRef.value.validate()
    loading.value = true

    const response = await axios.post('/api/auth/login', loginForm)

    if (response.data.code === 200) {
      const { token, userId, username, nickname, role } = response.data.data

      localStorage.setItem('token', token)
      localStorage.setItem('userId', userId)
      localStorage.setItem('username', username)
      localStorage.setItem('nickname', nickname || username)
      localStorage.setItem('role', role)

      ElMessage.success('登录成功')
      router.push('/chat')
    } else {
      ElMessage.error(response.data.message || '登录失败')
    }
  } catch (error) {
    console.error('登录失败:', error)
    ElMessage.error(error.response?.data?.message || '登录失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const goToRegister = () => {
  router.push('/register')
}
</script>

<style lang="scss" scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100vh;
  background: linear-gradient(135deg, #0a0a1a 0%, #0d0d2b 50%, #0a0a1a 100%);
  position: relative;
  overflow: hidden;

  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background-image: 
      linear-gradient(rgba(0, 255, 255, 0.02) 1px, transparent 1px),
      linear-gradient(90deg, rgba(0, 255, 255, 0.02) 1px, transparent 1px);
    background-size: 40px 40px;
    pointer-events: none;
  }
}

.particles-bg {
  position: absolute;
  width: 100%;
  height: 100%;
  pointer-events: none;
}

.particle {
  position: absolute;
  bottom: -10px;
  background: rgba(0, 255, 255, 0.6);
  border-radius: 50%;
  animation: rise linear infinite;
  box-shadow: 0 0 6px rgba(0, 255, 255, 0.8);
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

.gradient-orbs {
  position: absolute;
  width: 100%;
  height: 100%;
  pointer-events: none;
}

.orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.3;

  &.orb-1 {
    width: 500px;
    height: 500px;
    background: radial-gradient(circle, rgba(0, 255, 255, 0.4), transparent);
    top: -150px;
    left: -150px;
    animation: orbFloat1 15s ease-in-out infinite;
  }

  &.orb-2 {
    width: 400px;
    height: 400px;
    background: radial-gradient(circle, rgba(139, 92, 246, 0.4), transparent);
    bottom: -100px;
    right: -100px;
    animation: orbFloat2 18s ease-in-out infinite;
  }

  &.orb-3 {
    width: 300px;
    height: 300px;
    background: radial-gradient(circle, rgba(0, 255, 136, 0.3), transparent);
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
    animation: orbFloat3 12s ease-in-out infinite;
  }
}

@keyframes orbFloat1 {
  0%, 100% { transform: translate(0, 0) scale(1); }
  33% { transform: translate(50px, 50px) scale(1.1); }
  66% { transform: translate(-30px, 30px) scale(0.9); }
}

@keyframes orbFloat2 {
  0%, 100% { transform: translate(0, 0) scale(1); }
  33% { transform: translate(-40px, -40px) scale(1.1); }
  66% { transform: translate(30px, -20px) scale(0.95); }
}

@keyframes orbFloat3 {
  0%, 100% { transform: translate(-50%, -50%) scale(1); opacity: 0.2; }
  50% { transform: translate(-50%, -50%) scale(1.3); opacity: 0.4; }
}

.login-card {
  width: 100%;
  max-width: 420px;
  background: rgba(10, 15, 30, 0.8);
  backdrop-filter: blur(40px);
  border-radius: 28px;
  padding: clamp(28px, 4vw, 48px) clamp(20px, 3.6vw, 40px);
  box-shadow:
    0 25px 50px rgba(0, 0, 0, 0.5),
    0 0 100px rgba(0, 255, 255, 0.1),
    inset 0 0 60px rgba(0, 255, 255, 0.02);
  border: 1px solid rgba(0, 255, 255, 0.15);
  position: relative;
  z-index: 1;
  animation: cardEntrance 0.8s cubic-bezier(0.16, 1, 0.3, 1);
}

@keyframes cardEntrance {
  from {
    opacity: 0;
    transform: translateY(40px) scale(0.95);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

.card-glow {
  position: absolute;
  top: -2px;
  left: -2px;
  right: -2px;
  bottom: -2px;
  background: linear-gradient(135deg, #00ffff, #8b5cf6, #00ff88, #00ffff);
  border-radius: 30px;
  z-index: -1;
  opacity: 0;
  animation: glowPulse 3s ease-in-out infinite;
}

@keyframes glowPulse {
  0%, 100% { opacity: 0; }
  50% { opacity: 0.3; }
}

.login-header {
  text-align: center;
  margin-bottom: 40px;
}

.logo-container {
  position: relative;
  width: 80px;
  height: 80px;
  margin: 0 auto 24px;
}

.logo-ring {
  position: absolute;
  top: -4px;
  left: -4px;
  right: -4px;
  bottom: -4px;
  border: 2px solid transparent;
  border-radius: 24px;
  background: linear-gradient(135deg, #00ffff, #8b5cf6, #00ff88) border-box;
  -webkit-mask: linear-gradient(#fff 0 0) padding-box, linear-gradient(#fff 0 0);
  mask: linear-gradient(#fff 0 0) padding-box, linear-gradient(#fff 0 0);
  -webkit-mask-composite: xor;
  mask-composite: exclude;
  animation: ringRotate 4s linear infinite;
  box-shadow: 0 0 20px rgba(0, 255, 255, 0.5);
}

@keyframes ringRotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.logo {
  width: 80px;
  height: 80px;
  background: linear-gradient(135deg, #00b4d8, #0077b6);
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  box-shadow: 
    0 10px 40px rgba(0, 255, 255, 0.4),
    0 0 60px rgba(0, 255, 255, 0.2),
    inset 0 0 30px rgba(255, 255, 255, 0.1);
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
      rgba(255, 255, 255, 0.1),
      transparent
    );
    animation: logoShine 3s ease-in-out infinite;
  }
}

@keyframes logoShine {
  0%, 100% { transform: translateX(-100%) rotate(45deg); }
  50% { transform: translateX(100%) rotate(45deg); }
}

.title {
  margin-bottom: 8px;
  
  .title-text {
    font-size: 28px;
    font-weight: 700;
    background: linear-gradient(135deg, #00ffff, #fff, #00ffff);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
    text-shadow: 0 0 30px rgba(0, 255, 255, 0.3);
  }
}

.subtitle {
  font-size: 14px;
  color: rgba(0, 255, 255, 0.6);
  letter-spacing: 0.5px;
}

@media (max-width: 768px) {
  .login-container {
    padding: 16px;
  }

  .login-card {
    max-width: 100%;
    border-radius: 20px;
    box-shadow: 0 16px 40px rgba(0, 0, 0, 0.45);
  }

  .logo-container,
  .logo {
    width: 64px;
    height: 64px;
  }

  .title .title-text {
    font-size: 24px;
  }

  .custom-input,
  .login-button {
    height: 50px;
  }

  .floating-shapes,
  .particles-bg {
    opacity: 0.35;
  }
}

@media (max-width: 480px) {
  .gradient-orbs,
  .floating-shapes {
    display: none;
  }

  .login-form :deep(.el-form-item) {
    margin-bottom: 20px;
  }
}

.login-form {
  :deep(.el-form-item) {
    margin-bottom: 28px;
  }
}

.input-group {
  position: relative;
  width: 100%;
  background: rgba(0, 20, 40, 0.5);
  border: 1px solid rgba(0, 255, 255, 0.15);
  border-radius: 14px;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  overflow: hidden;

  &.focused {
    border-color: rgba(0, 255, 255, 0.5);
    background: rgba(0, 30, 50, 0.6);
    box-shadow: 
      0 0 0 4px rgba(0, 255, 255, 0.1),
      0 0 30px rgba(0, 255, 255, 0.2),
      inset 0 0 20px rgba(0, 255, 255, 0.05);
    
    .input-icon {
      color: #00ffff;
      transform: scale(1.1);
      text-shadow: 0 0 10px rgba(0, 255, 255, 0.8);
    }
    
    .input-line {
      transform: scaleX(1);
    }
  }
}

.input-icon-wrapper {
  position: absolute;
  left: 16px;
  top: 50%;
  transform: translateY(-50%);
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.input-icon {
  color: rgba(0, 255, 255, 0.5);
  font-size: 18px;
  transition: all 0.3s ease;
}

.custom-input {
  width: 100%;
  height: 56px;
  padding: 0 48px;
  background: transparent;
  border: none;
  outline: none;
  color: #fff;
  font-size: 15px;
  letter-spacing: 0.3px;

  &::placeholder {
    color: rgba(0, 255, 255, 0.4);
  }
}

.toggle-password {
  position: absolute;
  right: 16px;
  top: 50%;
  transform: translateY(-50%);
  color: rgba(0, 255, 255, 0.5);
  cursor: pointer;
  font-size: 18px;
  transition: all 0.3s;

  &:hover {
    color: #00ffff;
    transform: translateY(-50%) scale(1.1);
    text-shadow: 0 0 10px rgba(0, 255, 255, 0.8);
  }
}

.input-line {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 2px;
  background: linear-gradient(90deg, #00ffff, #8b5cf6);
  transform: scaleX(0);
  transform-origin: left;
  transition: transform 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 0 10px rgba(0, 255, 255, 0.5);
}

.login-button {
  width: 100%;
  height: 56px;
  border: none;
  border-radius: 14px;
  background: linear-gradient(135deg, #00b4d8, #0077b6);
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
  border: 1px solid rgba(0, 255, 255, 0.3);
  box-shadow: 
    0 0 30px rgba(0, 255, 255, 0.3),
    inset 0 0 20px rgba(255, 255, 255, 0.1);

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
      rgba(0, 255, 255, 0.15),
      transparent
    );
    transform: rotate(45deg);
    animation: btnShine 3s linear infinite;
  }

  &:hover:not(:disabled) {
    transform: translateY(-3px);
    box-shadow: 
      0 10px 30px rgba(0, 255, 255, 0.5),
      0 0 50px rgba(0, 255, 255, 0.3),
      inset 0 0 20px rgba(255, 255, 255, 0.2);
    border-color: rgba(0, 255, 255, 0.6);
  }

  &:active:not(:disabled) {
    transform: translateY(-1px);
  }

  &:disabled {
    opacity: 0.7;
    cursor: not-allowed;
    transform: none;
  }
}

@keyframes btnShine {
  0% { transform: translateX(-100%) rotate(45deg); }
  100% { transform: translateX(100%) rotate(45deg); }
}

.btn-content {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.btn-text {
  letter-spacing: 2px;
}

.btn-icon {
  transition: transform 0.3s ease;
}

.login-button:hover .btn-icon {
  transform: translateX(4px);
}

.loading-content {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
}

.loading-spinner {
  width: 20px;
  height: 20px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.loading-text {
  font-size: 15px;
}

.login-footer {
  margin-top: 32px;
}

.divider {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
  
  &::before,
  &::after {
    content: '';
    flex: 1;
    height: 1px;
    background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.1), transparent);
  }
  
  .divider-text {
    padding: 0 16px;
    font-size: 12px;
    color: rgba(255, 255, 255, 0.3);
    text-transform: uppercase;
    letter-spacing: 2px;
  }
}

.register-hint {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  font-size: 13px;
  color: rgba(0, 255, 255, 0.6);
  margin: 0;
  cursor: pointer;
  transition: all 0.3s ease;

  &:hover {
    color: #00ffff;
    text-shadow: 0 0 10px rgba(0, 255, 255, 0.8);
  }
}

.floating-shapes {
  position: absolute;
  width: 100%;
  height: 100%;
  pointer-events: none;
  overflow: hidden;
}

.shape {
  position: absolute;
  border: 1px solid rgba(0, 255, 255, 0.2);
  animation: shapeFloat 20s ease-in-out infinite;
  box-shadow: 0 0 10px rgba(0, 255, 255, 0.1);

  &.shape-1 {
    width: 60px;
    height: 60px;
    border-radius: 12px;
    top: 15%;
    left: 10%;
    animation-delay: 0s;
  }

  &.shape-2 {
    width: 40px;
    height: 40px;
    border-radius: 50%;
    top: 70%;
    left: 15%;
    animation-delay: -5s;
  }

  &.shape-3 {
    width: 80px;
    height: 80px;
    border-radius: 20px;
    top: 20%;
    right: 10%;
    animation-delay: -10s;
  }

  &.shape-4 {
    width: 50px;
    height: 50px;
    border-radius: 50%;
    bottom: 20%;
    right: 15%;
    animation-delay: -15s;
  }
}

@keyframes shapeFloat {
  0%, 100% {
    transform: translate(0, 0) rotate(0deg);
    opacity: 0.3;
  }
  25% {
    transform: translate(20px, -30px) rotate(90deg);
    opacity: 0.5;
  }
  50% {
    transform: translate(-10px, -60px) rotate(180deg);
    opacity: 0.3;
  }
  75% {
    transform: translate(30px, -30px) rotate(270deg);
    opacity: 0.5;
  }
}
</style>