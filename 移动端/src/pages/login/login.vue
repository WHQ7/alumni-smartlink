<template>
  <view class="login-page">
    <view class="page-decoration">
      <view class="deco-top"></view>
      <view class="deco-bottom"></view>
    </view>
    
    <view class="login-content">
      <view class="brand-section">
        <view class="brand-logo">
          <view class="logo-inner">
            <text class="logo-letter">A</text>
          </view>
          <view class="logo-ring"></view>
        </view>
        <view class="brand-text">
          <text class="brand-title">校友智联</text>
          <text class="brand-subtitle">校友智联</text>
        </view>
        <view class="brand-divider">
          <view class="divider-line"></view>
          <view class="divider-dot"></view>
          <view class="divider-line"></view>
        </view>
        <text class="brand-slogan">连接校友资源，共创合作价值</text>
      </view>

      <view class="form-section">
        <view class="form-header">
          <view class="header-line"></view>
          <text class="header-title">账号登录</text>
        </view>
        
        <view class="form-body">
          <view class="input-group">
            <view class="input-label">
              <text class="label-text">用户名</text>
            </view>
            <view class="input-wrapper">
              <text class="input-icon">U</text>
              <input
                class="input-field"
                v-model="formData.username"
                placeholder="请输入用户名"
                type="text"
              />
            </view>
          </view>

          <view class="input-group">
            <view class="input-label">
              <text class="label-text">密码</text>
            </view>
            <view class="input-wrapper">
              <text class="input-icon">P</text>
              <input
                class="input-field"
                v-model="formData.password"
                placeholder="请输入密码"
                type="password"
              />
            </view>
          </view>

          <button class="submit-btn" @click="handleLogin" :disabled="loading">
            <text class="btn-text">{{ loading ? '登录中...' : '登录' }}</text>
            <view class="btn-decoration"></view>
          </button>

          <view class="form-footer">
            <text class="footer-text">还没有账号？</text>
            <text class="footer-link" @click="goToRegister">立即注册</text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useAuthStore } from '@/stores/auth.js'
import { navigateTo, switchTab } from '@/utils/router.js'

const authStore = useAuthStore()

const formData = reactive({
  username: '',
  password: ''
})

const loading = ref(false)

const handleLogin = async () => {
  if (!formData.username.trim()) {
    uni.showToast({ title: '请输入用户名', icon: 'none' })
    return
  }
  if (!formData.password.trim()) {
    uni.showToast({ title: '请输入密码', icon: 'none' })
    return
  }

  loading.value = true
  try {
    const res = await authStore.login(formData)
    if (res.code === 200) {
      uni.showToast({ title: '登录成功', icon: 'success' })
      setTimeout(() => {
        switchTab('/pages/index/index')
      }, 1000)
    } else {
      uni.showToast({ title: res.message || '登录失败', icon: 'none' })
    }
  } catch (error) {
    uni.showToast({ title: error.message || '登录失败', icon: 'none' })
  } finally {
    loading.value = false
  }
}

const goToRegister = () => {
  navigateTo('/pages/login/register')
}
</script>

<style lang="scss" scoped>
.login-page {
  min-height: 100vh;
  background-color: #FAFAF8;
  position: relative;
  overflow: hidden;
}

.page-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
}

.deco-top {
  position: absolute;
  top: -200rpx;
  right: -100rpx;
  width: 400rpx;
  height: 400rpx;
  border: 1rpx solid rgba(184, 134, 11, 0.1);
  border-radius: 50%;
  
  &::after {
    content: '';
    position: absolute;
    top: 40rpx;
    left: 40rpx;
    right: 40rpx;
    bottom: 40rpx;
    border: 1rpx solid rgba(184, 134, 11, 0.15);
    border-radius: 50%;
  }
}

.deco-bottom {
  position: absolute;
  bottom: -150rpx;
  left: -100rpx;
  width: 300rpx;
  height: 300rpx;
  border: 1rpx solid rgba(30, 58, 95, 0.05);
  border-radius: 50%;
}

.login-content {
  position: relative;
  z-index: 1;
  padding: 80rpx 48rpx;
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

/* 品牌区域 */
.brand-section {
  text-align: center;
  padding-top: 40rpx;
  margin-bottom: 48rpx;
}

.brand-logo {
  position: relative;
  width: 120rpx;
  height: 120rpx;
  margin: 0 auto 32rpx;
}

.logo-inner {
  width: 100%;
  height: 100%;
  background-color: #1E3A5F;
  border-radius: 24rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.logo-letter {
  font-family: 'Noto Serif SC', serif;
  font-size: 48rpx;
  font-weight: 700;
  color: #FFFFFF;
}

.logo-ring {
  position: absolute;
  top: -8rpx;
  left: -8rpx;
  right: -8rpx;
  bottom: -8rpx;
  border: 2rpx solid #B8860B;
  border-radius: 28rpx;
}

.brand-text {
  margin-bottom: 24rpx;
}

.brand-title {
  display: block;
  font-family: 'Noto Serif SC', serif;
  font-size: 44rpx;
  font-weight: 600;
  color: #1E3A5F;
  letter-spacing: 4rpx;
  margin-bottom: 8rpx;
}

.brand-subtitle {
  display: block;
  font-size: 20rpx;
  color: #9CA3AF;
  letter-spacing: 2rpx;
}

.brand-divider {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 20rpx;
}

.divider-line {
  width: 60rpx;
  height: 1rpx;
  background-color: #D4D1C9;
}

.divider-dot {
  width: 8rpx;
  height: 8rpx;
  background-color: #B8860B;
  border-radius: 50%;
  margin: 0 16rpx;
}

.brand-slogan {
  font-size: 26rpx;
  color: #6B7280;
  letter-spacing: 2rpx;
}

/* 表单区域 */
.form-section {
  background-color: #FFFFFF;
  border-radius: 14rpx;
  border: 1rpx solid #E8E6E1;
  overflow: hidden;
  box-shadow: 0 4rpx 24rpx rgba(26, 31, 44, 0.06);
}

.form-header {
  display: flex;
  align-items: center;
  padding: 28rpx 32rpx;
  background-color: #FAFAF8;
  border-bottom: 1rpx solid #E8E6E1;
}

.header-line {
  width: 4rpx;
  height: 24rpx;
  background-color: #B8860B;
  margin-right: 16rpx;
}

.header-title {
  font-family: 'Noto Serif SC', serif;
  font-size: 28rpx;
  font-weight: 600;
  color: #1A1F2C;
}

.form-body {
  padding: 32rpx;
}

.input-group {
  margin-bottom: 28rpx;
}

.input-label {
  margin-bottom: 12rpx;
}

.label-text {
  font-size: 26rpx;
  color: #4A5060;
  font-weight: 500;
}

.input-wrapper {
  display: flex;
  align-items: center;
  height: 96rpx;
  padding: 0 24rpx;
  background-color: #FAFAF8;
  border: 1rpx solid #E8E6E1;
  border-radius: 10rpx;
  transition: all 0.2s ease;
  
  &:focus-within {
    border-color: #B8860B;
    background-color: #FFFFFF;
  }
}

.input-icon {
  font-size: 24rpx;
  font-weight: 600;
  color: #9CA3AF;
  margin-right: 16rpx;
  width: 32rpx;
  text-align: center;
}

.input-field {
  flex: 1;
  height: 100%;
  font-size: 28rpx;
  color: #1A1F2C;
  
  &::placeholder {
    color: #C4C8D0;
  }
}

.submit-btn {
  position: relative;
  width: 100%;
  height: 96rpx;
  background-color: #1E3A5F;
  border-radius: 10rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-top: 40rpx;
  overflow: hidden;
  border: none;
  
  &::after {
    display: none;
  }
  
  &:active {
    background-color: #152A45;
  }
  
  &[disabled] {
    opacity: 0.6;
  }
}

.btn-text {
  position: relative;
  z-index: 1;
  font-family: 'Noto Serif SC', serif;
  font-size: 32rpx;
  font-weight: 600;
  color: #FFFFFF;
  letter-spacing: 4rpx;
}

.btn-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 2rpx;
  background: linear-gradient(90deg, transparent, #B8860B, transparent);
}

.form-footer {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-top: 32rpx;
  padding-top: 24rpx;
  border-top: 1rpx solid #F0EEE9;
}

.footer-text {
  font-size: 26rpx;
  color: #6B7280;
}

.footer-link {
  font-size: 26rpx;
  color: #B8860B;
  font-weight: 600;
  margin-left: 8rpx;
}
</style>
