<template>
  <view class="register-page">
    <view class="page-decoration">
      <view class="deco-top"></view>
      <view class="deco-bottom"></view>
    </view>
    
    <scroll-view scroll-y class="content-scroll">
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
          <text class="header-title">创建账号</text>
        </view>
        
        <view class="form-body">
          <view class="input-group">
            <view class="input-label">
              <text class="label-text">用户名</text>
              <text class="label-required">*</text>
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
              <text class="label-text">昵称</text>
            </view>
            <view class="input-wrapper">
              <text class="input-icon">N</text>
              <input
                class="input-field"
                v-model="formData.nickname"
                placeholder="请输入昵称（选填，不填则使用用户名）"
                type="text"
              />
            </view>
          </view>

          <view class="input-group">
            <view class="input-label">
              <text class="label-text">邮箱</text>
              <text class="label-required">*</text>
            </view>
            <view class="input-wrapper">
              <text class="input-icon">E</text>
              <input
                class="input-field"
                v-model="formData.email"
                placeholder="请输入邮箱地址"
                type="text"
              />
            </view>
          </view>

          <view class="input-group">
            <view class="input-label">
              <text class="label-text">密码</text>
              <text class="label-required">*</text>
            </view>
            <view class="input-wrapper">
              <text class="input-icon">P</text>
              <input
                class="input-field"
                v-model="formData.password"
                placeholder="请输入密码（至少6位）"
                type="password"
              />
            </view>
            <view class="input-hint">
              <text class="hint-text">密码长度至少6位，建议包含字母和数字</text>
            </view>
          </view>

          <view class="input-group">
            <view class="input-label">
              <text class="label-text">确认密码</text>
              <text class="label-required">*</text>
            </view>
            <view class="input-wrapper">
              <text class="input-icon">P</text>
              <input
                class="input-field"
                v-model="formData.confirmPassword"
                placeholder="请再次输入密码"
                type="password"
              />
            </view>
          </view>

          <view class="input-group">
            <view class="input-label">
              <text class="label-text">毕业年份</text>
              <text class="label-required">*</text>
            </view>
            <picker mode="selector" :range="years" range-key="label" @change="onYearChange">
              <view class="input-wrapper picker-wrapper">
                <text class="input-icon">Y</text>
                <text class="picker-text" :class="{ placeholder: !formData.graduationYear }">
                  {{ formData.graduationYear ? formData.graduationYear + '届' : '请选择毕业年份' }}
                </text>
                <text class="picker-arrow">></text>
              </view>
            </picker>
          </view>

          <view class="input-group">
            <view class="input-label">
              <text class="label-text">学校</text>
              <text class="label-required">*</text>
            </view>
            <SearchPicker
              v-model="formData.universityId"
              :options="universities"
              title="选择学校"
              placeholder="请选择学校（注册后不可修改）"
              searchPlaceholder="输入学校名称搜索"
              icon="S"
              :loading="universitiesLoading"
            />
          </view>

          <view class="input-group">
            <view class="input-label">
              <text class="label-text">专业</text>
              <text class="label-required">*</text>
            </view>
            <SearchPicker
              v-model="formData.majorId"
              :options="majors"
              title="选择专业"
              placeholder="请选择专业（注册后不可修改）"
              searchPlaceholder="输入专业名称搜索"
              icon="M"
              :loading="majorsLoading"
              :grouped="true"
              groupKey="category"
            />
          </view>

          <view class="agreement-section">
            <view class="checkbox-wrapper" @click="toggleAgreement">
              <view class="checkbox" :class="{ checked: agreed }">
                <text class="check-icon" v-if="agreed">V</text>
              </view>
            </view>
            <text class="agreement-text">我已阅读并同意</text>
            <text class="agreement-link" @click="showAgreement('user')">《用户协议》</text>
            <text class="agreement-text">和</text>
            <text class="agreement-link" @click="showAgreement('privacy')">《隐私政策》</text>
          </view>

          <button class="submit-btn" @click="handleRegister" :disabled="loading || !agreed">
            <text class="btn-text">{{ loading ? '注册中...' : '立即注册' }}</text>
            <view class="btn-decoration"></view>
          </button>

          <view class="form-footer">
            <text class="footer-text">已有账号？</text>
            <text class="footer-link" @click="goToLogin">立即登录</text>
          </view>
        </view>
      </view>

      <view class="bottom-space"></view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useAuthStore } from '@/stores/auth.js'
import { navigateBack, switchTab } from '@/utils/router.js'
import { getUniversities, getMajors } from '@/api/common.js'
import SearchPicker from '@/components/common/SearchPicker.vue'

const authStore = useAuthStore()

const formData = reactive({
  username: '',
  nickname: '',
  email: '',
  password: '',
  confirmPassword: '',
  graduationYear: null,
  universityId: null,
  majorId: null
})

const loading = ref(false)
const agreed = ref(false)
const universities = ref([])
const majors = ref([])
const universitiesLoading = ref(false)
const majorsLoading = ref(false)

const currentYear = new Date().getFullYear()
const years = computed(() => {
  return Array.from({ length: 20 }, (_, i) => ({
    value: currentYear - i,
    label: `${currentYear - i}届`
  }))
})

const toggleAgreement = () => {
  agreed.value = !agreed.value
}

const showAgreement = (type) => {
  uni.showToast({ title: `${type === 'user' ? '用户协议' : '隐私政策'}页面开发中`, icon: 'none' })
}

const onYearChange = (e) => {
  const index = e.detail.value
  formData.graduationYear = years.value[index].value
}

const loadUniversities = async () => {
  universitiesLoading.value = true
  try {
    const res = await getUniversities()
    if (res.code === 200) {
      universities.value = res.data || []
    }
  } catch (error) {
  } finally {
    universitiesLoading.value = false
  }
}

const loadMajors = async () => {
  majorsLoading.value = true
  try {
    const res = await getMajors()
    if (res.code === 200) {
      majors.value = res.data || []
    }
  } catch (error) {
  } finally {
    majorsLoading.value = false
  }
}

onMounted(() => {
  loadUniversities()
  loadMajors()
})

const handleRegister = async () => {
  if (!agreed.value) {
    uni.showToast({ title: '请先同意用户协议和隐私政策', icon: 'none' })
    return
  }
  
  if (!formData.username.trim()) {
    uni.showToast({ title: '请输入用户名', icon: 'none' })
    return
  }
  if (!formData.email.trim()) {
    uni.showToast({ title: '请输入邮箱', icon: 'none' })
    return
  }
  if (!formData.password.trim() || formData.password.length < 6) {
    uni.showToast({ title: '密码至少6位', icon: 'none' })
    return
  }
  if (formData.password !== formData.confirmPassword) {
    uni.showToast({ title: '两次密码不一致', icon: 'none' })
    return
  }
  if (!formData.graduationYear) {
    uni.showToast({ title: '请选择毕业年份', icon: 'none' })
    return
  }
  if (!formData.universityId) {
    uni.showToast({ title: '请选择学校', icon: 'none' })
    return
  }
  if (!formData.majorId) {
    uni.showToast({ title: '请选择专业', icon: 'none' })
    return
  }

  loading.value = true
  try {
    const res = await authStore.register({
      username: formData.username,
      nickname: formData.nickname,
      email: formData.email,
      password: formData.password,
      graduationYear: formData.graduationYear,
      universityId: formData.universityId,
      majorId: formData.majorId
    })
    if (res.code === 200) {
      uni.showToast({ title: '注册成功', icon: 'success' })
      setTimeout(() => {
        switchTab('/pages/index/index')
      }, 1000)
    } else {
      uni.showToast({ title: res.message || '注册失败', icon: 'none' })
    }
  } catch (error) {
    uni.showToast({ title: error.message || '注册失败', icon: 'none' })
  } finally {
    loading.value = false
  }
}

const goToLogin = () => {
  navigateBack()
}
</script>

<style lang="scss" scoped>
.register-page {
  min-height: 100vh;
  background-color: #FAFAF8;
  position: relative;
}

.page-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
  
  .deco-top {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 200rpx;
    background: linear-gradient(to bottom, rgba(30, 58, 95, 0.03) 0%, transparent 100%);
  }
  
  .deco-bottom {
    position: absolute;
    bottom: 0;
    left: 0;
    right: 0;
    height: 200rpx;
    background: linear-gradient(to top, rgba(184, 134, 11, 0.03) 0%, transparent 100%);
  }
}

.content-scroll {
  height: 100vh;
}

.brand-section {
  padding: 60rpx 48rpx 40rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.brand-logo {
  width: 120rpx;
  height: 120rpx;
  position: relative;
  margin-bottom: 24rpx;
}

.logo-inner {
  width: 120rpx;
  height: 120rpx;
  background-color: #1E3A5F;
  border-radius: 24rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.logo-letter {
  font-size: 56rpx;
  color: #FFFFFF;
  font-weight: 600;
  font-family: 'Noto Serif SC', serif;
}

.logo-ring {
  position: absolute;
  top: -8rpx;
  left: -8rpx;
  right: -8rpx;
  bottom: -8rpx;
  border: 2rpx solid #B8860B;
  border-radius: 32rpx;
  opacity: 0.3;
}

.brand-text {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 20rpx;
}

.brand-title {
  font-family: 'Noto Serif SC', serif;
  font-size: 36rpx;
  font-weight: 600;
  color: #1A1F2C;
  letter-spacing: 2rpx;
}

.brand-subtitle {
  font-size: 22rpx;
  color: #9CA3AF;
  letter-spacing: 1rpx;
  margin-top: 6rpx;
}

.brand-divider {
  display: flex;
  align-items: center;
  margin-bottom: 16rpx;
}

.divider-line {
  width: 60rpx;
  height: 1rpx;
  background-color: #E8E6E1;
}

.divider-dot {
  width: 8rpx;
  height: 8rpx;
  border-radius: 50%;
  background-color: #B8860B;
  margin: 0 16rpx;
}

.brand-slogan {
  font-size: 24rpx;
  color: #6B7280;
  letter-spacing: 1rpx;
}

.form-section {
  margin: 0 32rpx;
  background-color: #FFFFFF;
  border-radius: 16rpx;
  padding: 32rpx;
  border: 1rpx solid #F0EEE9;
  box-shadow: 0 4rpx 20rpx rgba(26, 31, 44, 0.04);
}

.form-header {
  display: flex;
  align-items: center;
  margin-bottom: 32rpx;
  padding-bottom: 20rpx;
  border-bottom: 1rpx solid #F0EEE9;
}

.header-line {
  width: 4rpx;
  height: 28rpx;
  background-color: #B8860B;
  margin-right: 16rpx;
}

.header-title {
  font-family: 'Noto Serif SC', serif;
  font-size: 32rpx;
  font-weight: 600;
  color: #1A1F2C;
}

.form-body {
  padding: 0 8rpx;
}

.input-group {
  margin-bottom: 28rpx;
}

.input-label {
  display: flex;
  align-items: center;
  margin-bottom: 12rpx;
}

.label-text {
  font-size: 26rpx;
  color: #4A5060;
  font-weight: 500;
}

.label-required {
  font-size: 26rpx;
  color: #C53030;
  margin-left: 4rpx;
}

.input-wrapper {
  display: flex;
  align-items: center;
  height: 96rpx;
  background-color: #FAFAF8;
  border: 1rpx solid #E8E6E1;
  border-radius: 10rpx;
  padding: 0 24rpx;
  
  &:focus-within {
    border-color: #1E3A5F;
    background-color: #FFFFFF;
  }
}

.input-icon {
  font-size: 28rpx;
  color: #9CA3AF;
  margin-right: 16rpx;
  font-weight: 500;
}

.input-field {
  flex: 1;
  height: 100%;
  font-size: 28rpx;
  color: #1A1F2C;
}

.input-hint {
  margin-top: 8rpx;
  padding-left: 4rpx;
}

.hint-text {
  font-size: 22rpx;
  color: #9CA3AF;
}

.picker-wrapper {
  justify-content: flex-start;
}

.picker-text {
  flex: 1;
  font-size: 28rpx;
  color: #1A1F2C;
  
  &.placeholder {
    color: #9CA3AF;
  }
}

.picker-arrow {
  font-size: 24rpx;
  color: #9CA3AF;
  transform: rotate(90deg);
}

.agreement-section {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  margin: 32rpx 0;
  padding: 20rpx 0;
  border-top: 1rpx solid #F0EEE9;
  border-bottom: 1rpx solid #F0EEE9;
}

.checkbox-wrapper {
  margin-right: 12rpx;
}

.checkbox {
  width: 36rpx;
  height: 36rpx;
  border: 2rpx solid #D4D1C9;
  border-radius: 6rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  
  &.checked {
    background-color: #1E3A5F;
    border-color: #1E3A5F;
  }
}

.check-icon {
  font-size: 22rpx;
  color: #FFFFFF;
  font-weight: 500;
}

.agreement-text {
  font-size: 24rpx;
  color: #6B7280;
}

.agreement-link {
  font-size: 24rpx;
  color: #1E3A5F;
  font-weight: 500;
}

.submit-btn {
  width: 100%;
  height: 96rpx;
  background-color: #1E3A5F;
  border-radius: 10rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-top: 32rpx;
  position: relative;
  overflow: hidden;
  
  &:active {
    background-color: #152A45;
  }

  &[disabled] {
    background-color: #D4D1C9;
  }

  &::after {
    display: none;
  }
}

.btn-text {
  font-size: 30rpx;
  font-weight: 500;
  color: #FFFFFF;
  letter-spacing: 2rpx;
}

.btn-decoration {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 3rpx;
  background-color: #B8860B;
  opacity: 0.5;
}

.form-footer {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-top: 28rpx;
}

.footer-text {
  font-size: 26rpx;
  color: #6B7280;
}

.footer-link {
  font-size: 26rpx;
  color: #1E3A5F;
  font-weight: 500;
  margin-left: 8rpx;
}

.bottom-space {
  height: 60rpx;
}
</style>
