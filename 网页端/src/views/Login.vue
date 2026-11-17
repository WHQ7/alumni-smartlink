<template>
  <div class="login page-container">
    <div class="login-background">
      <div class="bg-gradient"></div>
      <div class="deco-line"></div>
      <div class="deco-corner top-left"></div>
      <div class="deco-corner top-right"></div>
      <div class="deco-corner bottom-left"></div>
      <div class="deco-corner bottom-right"></div>
    </div>
    
    <div class="login-container">
      <div class="card-decoration">
        <div class="deco-corner top-left"></div>
        <div class="deco-corner top-right"></div>
        <div class="deco-corner bottom-left"></div>
        <div class="deco-corner bottom-right"></div>
      </div>
      
      <div class="login-header">
        <div class="brand-wrapper">
          <div class="brand-mark"></div>
          <div class="brand-info">
            <h1>校友智联</h1>
            <span class="subtitle">Alumni Connect</span>
          </div>
        </div>
        <p class="welcome-text">欢迎回来，请登录您的账号</p>
      </div>
      
      <el-form :model="form" :rules="rules" ref="formRef" class="login-form">
        <el-form-item prop="username">
          <el-input 
            v-model="form.username" 
            placeholder="请输入用户名"
            size="large"
            prefix-icon="User"
          />
        </el-form-item>
        
        <el-form-item prop="password">
          <el-input 
            v-model="form.password" 
            type="password" 
            placeholder="请输入密码"
            size="large"
            show-password
            prefix-icon="Lock"
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button 
            type="primary" 
            size="large" 
            class="login-btn"
            :loading="loading"
            @click="handleLogin"
          >
            登录
          </el-button>
        </el-form-item>
      </el-form>
      
      <div class="login-footer">
        <span>还没有账号？</span>
        <router-link to="/register">立即注册</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  try {
    await formRef.value.validate()
    loading.value = true
    
    await userStore.login(form.username, form.password)
    ElMessage.success('登录成功')
    
    if (userStore.isAdmin) {
      router.push('/admin')
    } else {
      router.push('/')
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || error.response?.data?.error || '登录失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--bg-primary);
  position: relative;
  overflow: hidden;
}

.login-background {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  overflow: hidden;
  z-index: 0;
}

.bg-gradient {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: 
    radial-gradient(circle at 20% 20%, rgba(30, 58, 95, 0.03) 0%, transparent 50%),
    radial-gradient(circle at 80% 80%, rgba(184, 134, 11, 0.03) 0%, transparent 50%);
}

.deco-line {
  position: absolute;
  top: 40px;
  left: 40px;
  right: 40px;
  bottom: 40px;
  border: 1px solid rgba(184, 134, 11, 0.1);
  border-radius: var(--radius-lg);
}

.deco-corner {
  position: absolute;
  width: 32px;
  height: 32px;
  border-color: var(--gold);
  border-style: solid;
  opacity: 0.3;
}

.deco-corner.top-left {
  top: 32px;
  left: 32px;
  border-width: 2px 0 0 2px;
}

.deco-corner.top-right {
  top: 32px;
  right: 32px;
  border-width: 2px 2px 0 0;
}

.deco-corner.bottom-left {
  bottom: 32px;
  left: 32px;
  border-width: 0 0 2px 2px;
}

.deco-corner.bottom-right {
  bottom: 32px;
  right: 32px;
  border-width: 0 2px 2px 0;
}

.login-container {
  width: 420px;
  background: var(--bg-secondary);
  border-radius: var(--radius-lg);
  padding: 48px 40px;
  box-shadow: var(--shadow-xl);
  border: 1px solid var(--border-color);
  position: relative;
  z-index: 1;
}

.card-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
}

.card-decoration .deco-corner {
  width: 20px;
  height: 20px;
  opacity: 1;
}

.card-decoration .deco-corner.top-left {
  top: 12px;
  left: 12px;
}

.card-decoration .deco-corner.top-right {
  top: 12px;
  right: 12px;
}

.card-decoration .deco-corner.bottom-left {
  bottom: 12px;
  left: 12px;
}

.card-decoration .deco-corner.bottom-right {
  bottom: 12px;
  right: 12px;
}

.login-header {
  text-align: center;
  margin-bottom: 36px;
}

.brand-wrapper {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 14px;
  margin-bottom: 20px;
}

.brand-mark {
  width: 4px;
  height: 48px;
  background: var(--gradient-gold);
  border-radius: 2px;
}

.brand-info {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.login-header h1 {
  font-family: 'Noto Serif SC', 'Source Han Serif SC', Georgia, serif;
  font-size: 28px;
  font-weight: 700;
  color: var(--primary-color);
  letter-spacing: 2px;
  line-height: 1.2;
}

.subtitle {
  font-size: 11px;
  color: var(--text-muted);
  letter-spacing: 1px;
  text-transform: uppercase;
}

.welcome-text {
  color: var(--text-secondary);
  font-size: 14px;
}

.login-form {
  margin-bottom: 24px;
}

.login-form :deep(.el-input__wrapper) {
  border-radius: var(--radius-md);
  box-shadow: none;
  border: 1px solid var(--border-color);
  transition: all 0.2s ease;
  background: var(--bg-secondary);
}

.login-form :deep(.el-input__wrapper:hover) {
  border-color: var(--primary-light);
}

.login-form :deep(.el-input__wrapper.is-focus) {
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px var(--primary-surface);
}

.login-form :deep(.el-input__inner) {
  height: 48px;
}

.login-btn {
  width: 100%;
  height: 48px;
  font-size: 15px;
  font-weight: 600;
  border-radius: var(--radius-md);
  background: var(--primary-color) !important;
  border-color: var(--primary-color) !important;
  transition: all 0.2s ease;
}

.login-btn:hover {
  background: var(--primary-light) !important;
  border-color: var(--primary-light) !important;
  transform: translateY(-2px);
  box-shadow: var(--shadow-primary);
}

.login-footer {
  text-align: center;
  color: var(--text-secondary);
  font-size: 14px;
}

.login-footer a {
  color: var(--gold);
  font-weight: 500;
  text-decoration: none;
  margin-left: 4px;
  transition: color 0.2s ease;
}

.login-footer a:hover {
  color: var(--gold-light);
}
</style>
