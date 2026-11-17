<template>
  <nav class="navbar">
    <!-- 装饰线条 -->
    <div class="navbar-decoration">
      <div class="deco-line-top"></div>
      <div class="deco-glow"></div>
    </div>

    <div class="navbar-container">
      <!-- 品牌区域 -->
      <div class="navbar-brand" @click="$router.push('/')">
        <div class="brand-mark">
          <div class="mark-inner"></div>
        </div>
        <div class="brand-info">
          <span class="title">校友智联</span>
          <span class="subtitle">Alumni Connect</span>
        </div>
      </div>
      
      <!-- 导航菜单 -->
      <div class="navbar-menu">
        <router-link to="/" class="nav-item" :class="{ active: $route.path === '/' }">
          <el-icon class="nav-icon"><HomeFilled /></el-icon>
          <span class="nav-text">首页</span>
          <div class="nav-indicator"></div>
        </router-link>
        <router-link to="/hall" class="nav-item" :class="{ active: $route.path === '/hall' }">
          <el-icon class="nav-icon"><Grid /></el-icon>
          <span class="nav-text">匹配大厅</span>
          <div class="nav-indicator"></div>
        </router-link>
        <router-link to="/community" class="nav-item" :class="{ active: $route.path.startsWith('/community') }">
          <el-icon class="nav-icon"><UserFilled /></el-icon>
          <span class="nav-text">校友圈</span>
          <div class="nav-indicator"></div>
        </router-link>
        <router-link to="/smart-match" class="nav-item nav-item-ai" :class="{ active: $route.path === '/smart-match' }">
          <el-icon class="nav-icon"><MagicStick /></el-icon>
          <span class="nav-text">智能匹配</span>
          <span class="ai-badge">AI</span>
          <div class="nav-indicator"></div>
        </router-link>
      </div>
      
      <!-- 右侧区域 -->
      <div class="navbar-right">
        <!-- 发布按钮 -->
        <el-button type="primary" class="publish-btn" @click="$router.push('/publish')" v-if="userStore.isLoggedIn">
          <el-icon class="btn-icon"><Plus /></el-icon>
          <span class="btn-text">发布</span>
        </el-button>
        
        <!-- 联系请求 -->
        <router-link to="/contact-requests" class="nav-icon-link" v-if="userStore.isLoggedIn">
          <div class="icon-wrapper" 
               @mousedown="startPress('request', $event)"
               @touchstart="startPress('request', $event)"
               @mouseup="endPress"
               @mouseleave="endPress"
               @touchend="endPress">
            <el-icon size="20"><Bell /></el-icon>
            <span v-if="pendingRequestCount > 0" class="custom-badge">{{ formatCount(pendingRequestCount) }}</span>
            <div class="pull-indicator" :class="{ active: pullProgress > 0 && activeBadge === 'request' }">
              <div class="pull-line" :style="{ height: pullProgress + '%' }"></div>
            </div>
            <div class="icon-ripple"></div>
          </div>
        </router-link>
        
        <!-- 消息 -->
        <router-link to="/messages" class="nav-icon-link" v-if="userStore.isLoggedIn">
          <div class="icon-wrapper"
               @mousedown="startPress('message', $event)"
               @touchstart="startPress('message', $event)"
               @mouseup="endPress"
               @mouseleave="endPress"
               @touchend="endPress">
            <el-icon size="20"><ChatDotRound /></el-icon>
            <span v-if="unreadCount > 0" class="custom-badge">{{ formatCount(unreadCount) }}</span>
            <div class="pull-indicator" :class="{ active: pullProgress > 0 && activeBadge === 'message' }">
              <div class="pull-line" :style="{ height: pullProgress + '%' }"></div>
            </div>
            <div class="icon-ripple"></div>
          </div>
        </router-link>
        
        <!-- 用户菜单 -->
        <el-dropdown v-if="userStore.isLoggedIn" @command="handleCommand" trigger="click" class="user-dropdown">
          <div class="user-info">
            <div class="avatar-container">
              <el-avatar :size="36" :src="getImageUrl(userStore.user?.avatar)" class="user-avatar">
                {{ userStore.user?.nickname?.charAt(0) }}
              </el-avatar>
              <VerifiedBadge 
                v-if="userStore.user?.isVerified || userStore.user?.status === 'verified'" 
                size="small"
                class="navbar-verified"
              />
              <div class="user-avatar-ring"></div>
            </div>
          </div>
          <template #dropdown>
            <el-dropdown-menu class="user-dropdown-menu">
              <el-dropdown-item command="profile">
                <el-icon><User /></el-icon>
                个人中心
              </el-dropdown-item>
              <el-dropdown-item command="preferences">
                <el-icon><Setting /></el-icon>
                偏好设置
              </el-dropdown-item>
              <el-dropdown-item command="contact-requests">
                <el-icon><Bell /></el-icon>
                联系申请
              </el-dropdown-item>
              <el-dropdown-item command="friends">
                <el-icon><Connection /></el-icon>
                我的好友
              </el-dropdown-item>
              <el-dropdown-item command="admin" v-if="userStore.user?.isAdmin">
                <el-icon><Operation /></el-icon>
                管理后台
              </el-dropdown-item>
              <el-dropdown-item command="logout" divided>
                <el-icon><SwitchButton /></el-icon>
                退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
        
        <!-- 登录注册按钮 -->
        <div class="auth-buttons" v-if="!userStore.isLoggedIn">
          <el-button class="login-btn" @click="$router.push('/login')">登录</el-button>
          <el-button type="primary" class="register-btn" @click="$router.push('/register')">注册</el-button>
        </div>
      </div>
    </div>
  </nav>
</template>

<script setup>
import { ChatDotRound, MagicStick, Setting, UserFilled, Bell, User, Operation, SwitchButton, Connection, HomeFilled, Grid, Plus } from '@element-plus/icons-vue'
import { onMounted, onUnmounted, ref, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElNotification } from 'element-plus'
import api from '../api'
import { useUserStore } from '../stores/user'
import websocket from '../utils/websocket'
import VerifiedBadge from './VerifiedBadge.vue'
import { getImageUrl } from '../utils/image'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const unreadCount = ref(0)
const pendingRequestCount = ref(0)

const pullProgress = ref(0)
const activeBadge = ref(null)
let pressTimer = null
let progressInterval = null
const PRESS_DURATION = 800

const formatCount = (count) => {
  if (typeof count === 'object') return '0'
  if (count > 99) return '99+'
  return String(count)
}

const startPress = (type, event) => {
  if (event) event.preventDefault()
  
  const targetCount = type === 'request' ? pendingRequestCount.value : unreadCount.value
  if (!targetCount || targetCount <= 0) return
  
  activeBadge.value = type
  pullProgress.value = 0
  
  const startTime = Date.now()
  
  progressInterval = setInterval(() => {
    const elapsed = Date.now() - startTime
    pullProgress.value = Math.min(100, (elapsed / PRESS_DURATION) * 100)
    
    if (pullProgress.value >= 100) {
      clearInterval(progressInterval)
      clearBadge(type)
    }
  }, 16)
}

const endPress = () => {
  if (progressInterval) {
    clearInterval(progressInterval)
    progressInterval = null
  }
  
  if (pullProgress.value < 100) {
    pullProgress.value = 0
    activeBadge.value = null
  }
}

const clearBadge = async (type) => {
  try {
    if (type === 'request') {
      pendingRequestCount.value = 0
      ElNotification({
        title: '已清空',
        message: '联系请求通知已清除',
        type: 'success',
        duration: 2000
      })
    } else {
      unreadCount.value = 0
      ElNotification({
        title: '已清空',
        message: '消息通知已清除',
        type: 'success',
        duration: 2000
      })
    }
  } catch (error) {
  } finally {
    setTimeout(() => {
      pullProgress.value = 0
      activeBadge.value = null
    }, 300)
  }
}

const fetchUnreadCount = async () => {
  if (userStore.isLoggedIn) {
    try {
      const res = await api.getUnreadCount()
      unreadCount.value = res.count || 0
    } catch (error) {
      if (error.response?.status === 401 || error.response?.status === 403) {
        userStore.logout()
      }
      unreadCount.value = 0
    }
  }
}

const fetchPendingRequestCount = async () => {
  if (userStore.isLoggedIn) {
    try {
      const res = await api.getPendingContactRequestCount()
      pendingRequestCount.value = res || 0
    } catch (error) {
      pendingRequestCount.value = 0
    }
  }
}

const handleContactRequestNotification = (data) => {
  fetchPendingRequestCount()
  
  if (data.requesterName) {
    ElNotification({
      title: '新的联系请求',
      message: `${data.requesterName} 向您发送了联系请求`,
      type: 'info',
      duration: 5000,
      onClick: () => {
        router.push('/contact-requests')
      }
    })
  }
}

const handleCommand = (command) => {
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'preferences') {
    router.push('/preferences')
  } else if (command === 'contact-requests') {
    router.push('/contact-requests')
  } else if (command === 'friends') {
    router.push('/messages')
  } else if (command === 'admin') {
    router.push('/admin')
  } else if (command === 'logout') {
    userStore.logout()
    router.push('/login')
  }
}

let unsubscribeContactRequest = null

onMounted(() => {
  fetchUnreadCount()
  fetchPendingRequestCount()
  
  if (userStore.isLoggedIn) {
    websocket.connect()
    unsubscribeContactRequest = websocket.onContactRequest(handleContactRequestNotification)
  }
})

watch(() => route.path, () => {
  fetchUnreadCount()
  fetchPendingRequestCount()
})

onUnmounted(() => {
  if (unsubscribeContactRequest) {
    unsubscribeContactRequest()
  }
  if (progressInterval) {
    clearInterval(progressInterval)
  }
})
</script>

<style scoped>
.navbar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  height: 72px;
  background: rgba(255, 255, 255, 0.98);
  backdrop-filter: blur(20px);
  box-shadow: 0 1px 0 var(--border-color);
  z-index: 1000;
}

/* 装饰元素 */
.navbar-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
  overflow: hidden;
}

.deco-line-top {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: linear-gradient(90deg, transparent, var(--gold), transparent);
  opacity: 0.5;
}

.deco-glow {
  position: absolute;
  top: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 200px;
  height: 100%;
  background: radial-gradient(ellipse at center top, rgba(184, 134, 11, 0.05) 0%, transparent 70%);
}

.navbar-container {
  max-width: 1200px;
  margin: 0 auto;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 32px;
}

/* 品牌区域 */
.navbar-brand {
  display: flex;
  align-items: center;
  gap: 14px;
  cursor: pointer;
  transition: transform 0.2s ease;
  position: relative;
}

.navbar-brand:hover {
  transform: scale(1.02);
}

.brand-mark {
  width: 4px;
  height: 36px;
  position: relative;
}

.mark-inner {
  width: 100%;
  height: 100%;
  background: var(--gradient-gold);
  border-radius: 2px;
  position: relative;
  overflow: hidden;
}

.mark-inner::after {
  content: '';
  position: absolute;
  top: -100%;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(180deg, transparent, rgba(255, 255, 255, 0.4), transparent);
  animation: markShine 3s ease-in-out infinite;
}

@keyframes markShine {
  0%, 100% { top: -100%; }
  50% { top: 100%; }
}

.brand-info {
  display: flex;
  flex-direction: column;
}

.title {
  font-family: 'Noto Serif SC', 'Source Han Serif SC', Georgia, serif;
  font-size: 20px;
  font-weight: 600;
  color: var(--primary-color);
  letter-spacing: 2px;
  line-height: 1.2;
}

.subtitle {
  font-size: 10px;
  color: var(--text-muted);
  letter-spacing: 1px;
  text-transform: uppercase;
}

/* 导航菜单 */
.navbar-menu {
  display: flex;
  gap: 4px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 6px;
  color: var(--text-secondary);
  text-decoration: none;
  font-size: 14px;
  font-weight: 500;
  padding: 10px 18px;
  border-radius: var(--radius-md);
  transition: all 0.2s ease;
  position: relative;
}

.nav-item .nav-icon {
  font-size: 16px;
  transition: transform 0.2s ease;
}

.nav-item:hover {
  color: var(--primary-color);
  background: var(--primary-surface);
}

.nav-item:hover .nav-icon {
  transform: scale(1.1);
}

.nav-item.active {
  color: var(--primary-color);
  background: var(--primary-surface);
}

.nav-indicator {
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%) scaleX(0);
  width: 20px;
  height: 2px;
  background: var(--gold);
  border-radius: 1px;
  transition: transform 0.2s ease;
}

.nav-item.active .nav-indicator {
  transform: translateX(-50%) scaleX(1);
}

.nav-item-ai {
  position: relative;
}

.ai-badge {
  position: absolute;
  top: 4px;
  right: 8px;
  padding: 1px 5px;
  font-size: 9px;
  font-weight: 700;
  color: var(--gold);
  background: var(--gold-surface);
  border: 1px solid rgba(184, 134, 11, 0.3);
  border-radius: 3px;
  letter-spacing: 0.5px;
  animation: badgePulse 2s ease-in-out infinite;
}

@keyframes badgePulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.7; }
}

/* 右侧区域 */
.navbar-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.publish-btn {
  background: var(--primary-color) !important;
  border-color: var(--primary-color) !important;
  color: #fff !important;
  font-weight: 500;
  padding: 10px 20px;
  height: 40px;
  border-radius: var(--radius-md);
  transition: all 0.2s ease;
  display: flex;
  align-items: center;
  gap: 6px;
}

.publish-btn:hover {
  background: var(--primary-light) !important;
  border-color: var(--primary-light) !important;
  transform: translateY(-1px);
  box-shadow: var(--shadow-primary);
}

.publish-btn .btn-icon {
  font-size: 16px;
}

.nav-icon-link {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  color: var(--text-secondary);
  border-radius: var(--radius-md);
  transition: all 0.2s ease;
  text-decoration: none;
  border: 1px solid transparent;
}

.nav-icon-link:hover {
  color: var(--primary-color);
  background: var(--primary-surface);
  border-color: var(--border-color);
}

.icon-wrapper {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  cursor: pointer;
  user-select: none;
}

.icon-ripple {
  position: absolute;
  top: 50%;
  left: 50%;
  width: 0;
  height: 0;
  background: var(--primary-surface);
  border-radius: 50%;
  transform: translate(-50%, -50%);
  transition: width 0.3s ease, height 0.3s ease;
}

.nav-icon-link:active .icon-ripple {
  width: 100%;
  height: 100%;
}

.custom-badge {
  position: absolute;
  top: -6px;
  right: -6px;
  min-width: 18px;
  height: 18px;
  padding: 0 5px;
  font-size: 10px;
  font-weight: 600;
  color: #fff;
  background: var(--danger-color);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 6px rgba(197, 48, 48, 0.3);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  z-index: 10;
}

.custom-badge:hover {
  transform: scale(1.1);
}

.pull-indicator {
  position: absolute;
  bottom: -8px;
  left: 50%;
  transform: translateX(-50%);
  width: 24px;
  height: 4px;
  background: var(--bg-tertiary);
  border-radius: 2px;
  overflow: hidden;
  opacity: 0;
  transition: opacity 0.2s ease;
}

.pull-indicator.active {
  opacity: 1;
}

.pull-line {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  background: var(--gradient-gold);
  border-radius: 2px;
  transition: height 0.05s linear;
}

/* 用户信息 */
.user-info {
  cursor: pointer;
  padding: 4px;
  border-radius: 50%;
  transition: all 0.2s ease;
  position: relative;
}

.user-info:hover {
  background: var(--primary-surface);
}

.user-info .avatar-container {
  position: relative;
  display: inline-block;
}

.user-avatar {
  background: var(--primary-color) !important;
  color: #fff !important;
  font-weight: 600;
}

.user-avatar-ring {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  border: 2px solid transparent;
  border-radius: 50%;
  transition: border-color 0.2s ease;
  pointer-events: none;
}

.user-info:hover .user-avatar-ring {
  border-color: var(--gold);
}

.navbar-verified {
}

/* 登录注册按钮 */
.auth-buttons {
  display: flex;
  gap: 12px;
}

.login-btn {
  background: transparent !important;
  border: 1px solid var(--border-color) !important;
  color: var(--text-secondary) !important;
  font-weight: 500;
  padding: 10px 20px;
  height: 40px;
  border-radius: var(--radius-md);
  transition: all 0.2s ease;
}

.login-btn:hover {
  border-color: var(--primary-color) !important;
  color: var(--primary-color) !important;
  background: var(--primary-surface) !important;
}

.register-btn {
  background: var(--primary-color) !important;
  border-color: var(--primary-color) !important;
  color: #fff !important;
  font-weight: 500;
  padding: 10px 20px;
  height: 40px;
  border-radius: var(--radius-md);
  transition: all 0.2s ease;
}

.register-btn:hover {
  background: var(--primary-light) !important;
  border-color: var(--primary-light) !important;
  transform: translateY(-1px);
  box-shadow: var(--shadow-primary);
}

/* 下拉菜单 */
:deep(.user-dropdown-menu) {
  background: var(--bg-secondary) !important;
  border: 1px solid var(--border-color) !important;
  border-radius: var(--radius-md) !important;
  box-shadow: var(--shadow-lg) !important;
  padding: 8px !important;
}

:deep(.user-dropdown-menu .el-dropdown-menu__item) {
  color: var(--text-primary) !important;
  border-radius: var(--radius-sm) !important;
  padding: 10px 16px !important;
  transition: all 0.2s ease;
}

:deep(.user-dropdown-menu .el-dropdown-menu__item:hover) {
  background: var(--primary-surface) !important;
  color: var(--primary-color) !important;
}
</style>
