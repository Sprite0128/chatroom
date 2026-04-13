<template>
  <div class="register-container">
    <div class="particles-bg">
      <div v-for="i in 50" :key="i" class="particle" :style="getParticleStyle(i)"></div>
    </div>
    
    <div class="gradient-orbs">
      <div class="orb orb-1"></div>
      <div class="orb orb-2"></div>
      <div class="orb orb-3"></div>
    </div>

    <div class="register-card">
      <div class="card-glow"></div>
      
      <div class="register-header">
        <div class="logo-container">
          <div class="logo-ring"></div>
          <div class="logo">
            <el-icon :size="36"><UserFilled /></el-icon>
          </div>
        </div>
        <h1 class="title">
          <span class="title-text">创建账号</span>
        </h1>
        <p class="subtitle">注册后需要管理员审核</p>
      </div>

      <el-form
        ref="registerFormRef"
        :model="registerForm"
        :rules="registerRules"
        class="register-form"
        @submit.prevent="handleRegister"
      >
        <el-form-item prop="username">
          <div class="input-group" :class="{ focused: focusedField === 'username' }">
            <div class="input-icon-wrapper">
              <el-icon class="input-icon"><User /></el-icon>
            </div>
            <input
              v-model="registerForm.username"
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

        <el-form-item prop="nickname">
          <div class="input-group" :class="{ focused: focusedField === 'nickname' }">
            <div class="input-icon-wrapper">
              <el-icon class="input-icon"><Avatar /></el-icon>
            </div>
            <input
              v-model="registerForm.nickname"
              type="text"
              placeholder="请输入昵称（选填）"
              class="custom-input"
              autocomplete="off"
              @focus="focusedField = 'nickname'"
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
              v-model="registerForm.password"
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

        <el-form-item prop="confirmPassword">
          <div class="input-group" :class="{ focused: focusedField === 'confirmPassword' }">
            <div class="input-icon-wrapper">
              <el-icon class="input-icon"><Lock /></el-icon>
            </div>
            <input
              v-model="registerForm.confirmPassword"
              :type="showConfirmPassword ? 'text' : 'password'"
              placeholder="请确认密码"
              class="custom-input"
              autocomplete="off"
              @focus="focusedField = 'confirmPassword'"
              @blur="focusedField = ''"
            />
            <el-icon class="toggle-password" @click="showConfirmPassword = !showConfirmPassword">
              <View v-if="!showConfirmPassword" />
              <Hide v-else />
            </el-icon>
            <div class="input-line"></div>
          </div>
        </el-form-item>

        <el-form-item>
          <button type="submit" class="register-button" :disabled="loading">
            <span v-if="!loading" class="btn-content">
              <span class="btn-text">注 册</span>
              <el-icon class="btn-icon"><Right /></el-icon>
            </span>
            <span v-else class="loading-content">
              <span class="loading-spinner"></span>
              <span class="loading-text">注册中...</span>
            </span>
          </button>
        </el-form-item>
      </el-form>

      <div class="register-footer">
        <div class="divider">
          <span class="divider-text">已有账号？</span>
        </div>
        <p class="login-hint" @click="goToLogin">
          返回登录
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
import { User, Lock, UserFilled, Avatar, View, Hide, Right } from '@element-plus/icons-vue'
import axios from 'axios'

const router = useRouter()
const registerFormRef = ref(null)
const loading = ref(false)
const showPassword = ref(false)
const showConfirmPassword = ref(false)
const focusedField = ref('')

const registerForm = reactive({
  username: '',
  nickname: '',
  password: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请再次输入密码'))
  } else if (value !== registerForm.password) {
    callback(new Error('两次输入密码不一致'))
  } else {
    callback()
  }
}

const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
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

const handleRegister = async () => {
  if (!registerFormRef.value) return

  try {
    await registerFormRef.value.validate()
    loading.value = true

    const response = await axios.post('/api/auth/register', {
      username: registerForm.username,
      password: registerForm.password,
      nickname: registerForm.nickname || registerForm.username
    })

    if (response.data.code === 200) {
      ElMessage.success('注册成功，请等待管理员审核')
      setTimeout(() => {
        router.push('/login')
      }, 1500)
    } else {
      ElMessage.error(response.data.message || '注册失败')
    }
  } catch (error) {
    console.error('注册失败:', error)
    ElMessage.error(error.response?.data?.message || '注册失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const goToLogin = () => {
  router.push('/login')
}
</script>

<style lang="scss" scoped>
.register-container {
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
    animation: orbFloat2 12s ease-in-out infinite;
  }

  &.orb-3 {
    width: 300px;
    height: 300px;
    background: radial-gradient(circle, rgba(0, 255, 136, 0.3), transparent);
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
    animation: orbFloat3 18s ease-in-out infinite;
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

.register-card {
  position: relative;
  width: min(420px, 100%);
  padding: clamp(24px, 3.6vw, 40px);
  background: rgba(10, 15, 30, 0.8);
  backdrop-filter: blur(20px);
  border-radius: 24px;
  border: 1px solid rgba(0, 255, 255, 0.15);
  box-shadow: 
    0 25px 50px -12px rgba(0, 0, 0, 0.5),
    0 0 100px rgba(0, 255, 255, 0.1),
    inset 0 0 60px rgba(0, 255, 255, 0.02);
  z-index: 1;
  animation: cardFadeIn 0.6s ease-out;
}

@keyframes cardFadeIn {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.card-glow {
  position: absolute;
  top: -1px;
  left: -1px;
  right: -1px;
  bottom: -1px;
  border-radius: 24px;
  background: linear-gradient(135deg, rgba(0, 255, 255, 0.3), rgba(139, 92, 246, 0.3), rgba(0, 255, 136, 0.3));
  z-index: -1;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.register-card:hover .card-glow {
  opacity: 1;
}

.register-header {
  text-align: center;
  margin-bottom: 32px;
}

.logo-container {
  position: relative;
  width: 80px;
  height: 80px;
  margin: 0 auto 20px;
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
  border-radius: 20px;
  background: linear-gradient(135deg, #00b4d8, #0077b6);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  position: relative;
  overflow: hidden;
  box-shadow: 
    0 10px 40px rgba(0, 255, 255, 0.4),
    0 0 60px rgba(0, 255, 255, 0.2),
    inset 0 0 30px rgba(255, 255, 255, 0.1);

  &::before {
    content: '';
    position: absolute;
    top: -50%;
    left: -50%;
    width: 200%;
    height: 200%;
    background: linear-gradient(45deg, transparent, rgba(255, 255, 255, 0.1), transparent);
    animation: logoShine 3s ease-in-out infinite;
  }
}

@keyframes logoShine {
  0%, 100% { transform: translateX(-100%) rotate(45deg); }
  50% { transform: translateX(100%) rotate(45deg); }
}

.title {
  margin: 0 0 8px;
  font-size: 28px;
  font-weight: 700;
}

.title-text {
  background: linear-gradient(135deg, #00ffff, #fff, #00ffff);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  text-shadow: 0 0 30px rgba(0, 255, 255, 0.3);
}

.subtitle {
  margin: 0;
  font-size: 14px;
  color: rgba(0, 255, 255, 0.6);
}

@media (max-width: 768px) {
  .register-container {
    padding: 16px;
  }

  .register-card {
    border-radius: 20px;
  }

  .logo-container,
  .logo {
    width: 64px;
    height: 64px;
  }

  .title {
    font-size: 24px;
  }

  .custom-input,
  .register-button {
    min-height: 48px;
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

  .register-form :deep(.el-form-item) {
    margin-bottom: 18px;
  }
}

.register-form {
  :deep(.el-form-item) {
    margin-bottom: 24px;
  }

  :deep(.el-form-item__error) {
    padding-top: 4px;
    font-size: 12px;
  }
}

.input-group {
  position: relative;
  display: flex;
  align-items: center;
  background: rgba(0, 20, 40, 0.5);
  border: 1px solid rgba(0, 255, 255, 0.15);
  border-radius: 12px;
  padding: 14px 16px;
  transition: all 0.3s ease;

  &:hover {
    background: rgba(0, 30, 50, 0.6);
    border-color: rgba(0, 255, 255, 0.25);
  }

  &.focused {
    background: rgba(0, 30, 50, 0.6);
    border-color: rgba(0, 255, 255, 0.5);
    box-shadow: 
      0 0 20px rgba(0, 255, 255, 0.2),
      inset 0 0 20px rgba(0, 255, 255, 0.05);

    .input-icon {
      color: #00ffff;
      text-shadow: 0 0 10px rgba(0, 255, 255, 0.8);
    }

    .input-line {
      transform: scaleX(1);
    }
  }
}

.input-icon-wrapper {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12px;
}

.input-icon {
  font-size: 18px;
  color: rgba(0, 255, 255, 0.5);
  transition: all 0.3s ease;
}

.custom-input {
  flex: 1;
  background: transparent;
  border: none;
  outline: none;
  font-size: 15px;
  color: #fff;

  &::placeholder {
    color: rgba(0, 255, 255, 0.4);
  }
}

.toggle-password {
  font-size: 18px;
  color: rgba(0, 255, 255, 0.5);
  cursor: pointer;
  transition: all 0.3s ease;

  &:hover {
    color: #00ffff;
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
  transition: transform 0.3s ease;
  border-radius: 0 0 12px 12px;
  box-shadow: 0 0 10px rgba(0, 255, 255, 0.5);
}

.register-button {
  width: 100%;
  height: 52px;
  border: none;
  border-radius: 12px;
  background: linear-gradient(135deg, #00b4d8, #0077b6);
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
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
    background: linear-gradient(45deg, transparent, rgba(0, 255, 255, 0.15), transparent);
    transform: rotate(45deg);
    animation: btnShine 3s linear infinite;
  }

  &:hover:not(:disabled) {
    transform: translateY(-2px);
    box-shadow: 
      0 10px 30px rgba(0, 255, 255, 0.5),
      0 0 50px rgba(0, 255, 255, 0.3),
      inset 0 0 20px rgba(255, 255, 255, 0.2);
    border-color: rgba(0, 255, 255, 0.6);
  }

  &:active:not(:disabled) {
    transform: translateY(0);
  }

  &:disabled {
    opacity: 0.7;
    cursor: not-allowed;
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
  letter-spacing: 4px;
}

.btn-icon {
  font-size: 18px;
  transition: transform 0.3s ease;
}

.register-button:hover .btn-icon {
  transform: translateX(4px);
}

.loading-content {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
}

.loading-spinner {
  width: 18px;
  height: 18px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.loading-text {
  font-size: 14px;
}

.register-footer {
  margin-top: 24px;
  text-align: center;
}

.divider {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 16px;

  &::before,
  &::after {
    content: '';
    flex: 1;
    height: 1px;
    background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.1), transparent);
  }
}

.divider-text {
  padding: 0 16px;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.3);
  text-transform: uppercase;
  letter-spacing: 2px;
}

.login-hint {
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
  border-radius: 50%;
  opacity: 0.1;

  &.shape-1 {
    width: 60px;
    height: 60px;
    background: linear-gradient(135deg, #6366f1, #8b5cf6);
    top: 15%;
    left: 10%;
    animation: float1 8s ease-in-out infinite;
  }

  &.shape-2 {
    width: 40px;
    height: 40px;
    background: linear-gradient(135deg, #8b5cf6, #a855f7);
    top: 70%;
    left: 5%;
    animation: float2 10s ease-in-out infinite;
  }

  &.shape-3 {
    width: 80px;
    height: 80px;
    background: linear-gradient(135deg, #a855f7, #6366f1);
    top: 20%;
    right: 10%;
    animation: float3 12s ease-in-out infinite;
  }

  &.shape-4 {
    width: 50px;
    height: 50px;
    background: linear-gradient(135deg, #6366f1, #a855f7);
    bottom: 20%;
    right: 15%;
    animation: float4 9s ease-in-out infinite;
  }
}

@keyframes float1 {
  0%, 100% { transform: translate(0, 0) rotate(0deg); }
  50% { transform: translate(20px, -20px) rotate(180deg); }
}

@keyframes float2 {
  0%, 100% { transform: translate(0, 0) rotate(0deg); }
  50% { transform: translate(-15px, 15px) rotate(-180deg); }
}

@keyframes float3 {
  0%, 100% { transform: translate(0, 0) rotate(0deg); }
  50% { transform: translate(-25px, 25px) rotate(180deg); }
}

@keyframes float4 {
  0%, 100% { transform: translate(0, 0) rotate(0deg); }
  50% { transform: translate(15px, -15px) rotate(-180deg); }
}
</style>
