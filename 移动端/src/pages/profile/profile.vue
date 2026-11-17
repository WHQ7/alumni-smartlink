<template>
  <view class="profile-page">
    <view class="page-header">
      <view class="header-decoration">
        <view class="deco-line-left"></view>
        <view class="deco-line-right"></view>
      </view>
      <view class="header-content">
        <text class="header-title">个人中心</text>
        <text class="header-sub">个人中心</text>
      </view>
    </view>

    <scroll-view scroll-y class="content-scroll">
      <view class="user-card">
        <view class="card-decoration">
          <view class="deco-corner top-left"></view>
          <view class="deco-corner top-right"></view>
          <view class="deco-corner bottom-left"></view>
          <view class="deco-corner bottom-right"></view>
        </view>
        
        <view class="user-header">
          <view class="user-avatar-wrapper">
            <view class="user-avatar">
              <image v-if="userInfo.avatar" class="avatar-image" :src="getAvatarUrl(userInfo.avatar)" mode="aspectFill" />
              <text v-else class="avatar-letter">{{ (userInfo.username || 'U').charAt(0) }}</text>
              <view class="avatar-ring"></view>
            </view>
            <view class="verified-badge-wrapper" v-if="userInfo.isVerified || userInfo.status === 'verified'">
              <view class="verified-badge">
                <text class="badge-v">V</text>
              </view>
            </view>
          </view>
          <view class="user-info">
            <view class="user-name-row">
              <text class="user-name">{{ userInfo.nickname || userInfo.username || '未登录' }}</text>
              <view class="verified-tag" v-if="userInfo.isVerified || userInfo.status === 'verified'">
                <text class="tag-text">已认证</text>
              </view>
            </view>
            <view class="user-meta">
              <text class="meta-text">{{ userInfo.email || '暂无邮箱' }}</text>
            </view>
          </view>
          <view class="edit-btn" @click="goToPage('/pages/profile/edit-profile')">
            <Icon name="edit" size="28" color="#FFFFFF" />
          </view>
        </view>
        
        <view class="user-stats">
          <view class="stat-item" @click="goToPage('/pages/match-hall/match-hall')">
            <text class="stat-value">{{ myNeedsCount }}</text>
            <text class="stat-label">我的需求</text>
          </view>
          <view class="stat-divider"></view>
          <view class="stat-item" @click="goToPage('/pages/match-hall/match-hall')">
            <text class="stat-value">{{ mySuppliesCount }}</text>
            <text class="stat-label">我的供给</text>
          </view>
          <view class="stat-divider"></view>
          <view class="stat-item" @click="goToSmartMatch">
            <text class="stat-value">{{ matchCount }}</text>
            <text class="stat-label">匹配记录</text>
          </view>
        </view>
        
        <view class="user-bio" v-if="userInfo.background">
          <view class="bio-header">
            <view class="bio-line"></view>
            <text class="bio-title">个人简介</text>
          </view>
          <text class="bio-content">{{ userInfo.background }}</text>
        </view>
      </view>

      <view class="menu-section">
        <view class="section-header">
          <view class="header-line"></view>
          <text class="header-title">功能菜单</text>
        </view>
        
        <view class="menu-list">
          <view class="menu-item" @click="goToMyPosts">
            <view class="menu-icon posts">
              <Icon name="document" size="28" color="#FFFFFF" />
            </view>
            <view class="menu-content">
              <text class="menu-text">我的帖子</text>
              <text class="menu-desc">查看发布的供需帖子</text>
            </view>
            <view class="menu-arrow">
              <Icon name="chevron-right" size="28" color="#9CA3AF" />
            </view>
          </view>
          
          <view class="menu-item" @click="goToPage('/pages/profile/messages')">
            <view class="menu-icon message">
              <Icon name="message" size="28" color="#FFFFFF" />
            </view>
            <view class="menu-content">
              <text class="menu-text">消息中心</text>
              <text class="menu-desc">查看通知和私信</text>
            </view>
            <view class="menu-badge" v-if="unreadCount > 0">
              <text class="badge-text">{{ unreadCount > 99 ? '99+' : unreadCount }}</text>
            </view>
            <view class="menu-arrow">
              <Icon name="chevron-right" size="28" color="#9CA3AF" />
            </view>
          </view>
          
          <view class="menu-item" @click="goToSmartMatch">
            <view class="menu-icon match">
              <Icon name="ai" size="28" color="#FFFFFF" />
            </view>
            <view class="menu-content">
              <text class="menu-text">智能匹配</text>
              <text class="menu-desc">AI驱动的供需匹配</text>
            </view>
            <view class="menu-arrow">
              <Icon name="chevron-right" size="28" color="#9CA3AF" />
            </view>
          </view>
          
          <view class="menu-item" @click="goToPage('/pages/profile/auto-match')">
            <view class="menu-icon automatch">
              <Icon name="search" size="28" color="#FFFFFF" />
            </view>
            <view class="menu-content">
              <text class="menu-text">关键词匹配</text>
              <text class="menu-desc">输入关键词智能匹配</text>
            </view>
            <view class="menu-arrow">
              <Icon name="chevron-right" size="28" color="#9CA3AF" />
            </view>
          </view>
          
          <view class="menu-item" @click="goToPage('/pages/profile/contact-history')">
            <view class="menu-icon history">
              <Icon name="history" size="28" color="#FFFFFF" />
            </view>
            <view class="menu-content">
              <text class="menu-text">联系记录</text>
              <text class="menu-desc">查看历史联系</text>
            </view>
            <view class="menu-arrow">
              <Icon name="chevron-right" size="28" color="#9CA3AF" />
            </view>
          </view>
          
          <view class="menu-item" @click="goToPage('/pages/profile/messages')">
            <view class="menu-icon friends">
              <Icon name="circle" size="28" color="#FFFFFF" />
            </view>
            <view class="menu-content">
              <text class="menu-text">我的好友</text>
              <text class="menu-desc">查看已建立的好友关系</text>
            </view>
            <view class="menu-arrow">
              <Icon name="chevron-right" size="28" color="#9CA3AF" />
            </view>
          </view>
          
          <view class="menu-item" @click="goToPage('/pages/profile/my-community')">
            <view class="menu-icon community">
              <Icon name="circle" size="28" color="#FFFFFF" />
            </view>
            <view class="menu-content">
              <text class="menu-text">我的动态</text>
              <text class="menu-desc">查看发布的社区动态</text>
            </view>
            <view class="menu-arrow">
              <Icon name="chevron-right" size="28" color="#9CA3AF" />
            </view>
          </view>
          
          <view class="menu-item" @click="goToPage('/pages/profile/verification')">
            <view class="menu-icon verification">
              <Icon name="check" size="28" color="#FFFFFF" />
            </view>
            <view class="menu-content">
              <text class="menu-text">校友认证</text>
              <text class="menu-desc">{{ verificationStatusText }}</text>
            </view>
            <view class="menu-status" :class="verificationStatusClass">
              <text class="status-text">{{ verificationStatusTag }}</text>
            </view>
            <view class="menu-arrow">
              <Icon name="chevron-right" size="28" color="#9CA3AF" />
            </view>
          </view>
          
          <!-- 驳回原因显示区域 -->
          <view class="rejection-reason-box" v-if="verificationStatus?.status === 'rejected'">
            <view class="rejection-header">
              <text class="rejection-icon">!</text>
              <text class="rejection-title">驳回原因</text>
            </view>
            <text class="rejection-text">{{ verificationStatus.reviewNote || '未提供驳回原因' }}</text>
            <view class="reapply-btn" @click="goToPage('/pages/profile/verification')">
              <text class="reapply-btn-text">重新申请认证</text>
            </view>
          </view>
          
          <view class="menu-item" @click="goToPage('/pages/profile/preferences')">
            <view class="menu-icon pref">
              <Icon name="settings" size="28" color="#FFFFFF" />
            </view>
            <view class="menu-content">
              <text class="menu-text">偏好设置</text>
              <text class="menu-desc">个性化推荐设置</text>
            </view>
            <view class="menu-arrow">
              <Icon name="chevron-right" size="28" color="#9CA3AF" />
            </view>
          </view>
          
          <view class="menu-item" @click="goToPage('/pages/profile/edit-profile')">
            <view class="menu-icon edit">
              <Icon name="edit" size="28" color="#FFFFFF" />
            </view>
            <view class="menu-content">
              <text class="menu-text">编辑资料</text>
              <text class="menu-desc">修改个人信息</text>
            </view>
            <view class="menu-arrow">
              <Icon name="chevron-right" size="28" color="#9CA3AF" />
            </view>
          </view>
        </view>
      </view>

      <view class="settings-section">
        <view class="section-header">
          <view class="header-line"></view>
          <text class="header-title">账户设置</text>
        </view>
        
        <view class="menu-list">
          <view class="menu-item" @click="showAbout">
            <view class="menu-icon about">
              <Icon name="info" size="28" color="#FFFFFF" />
            </view>
            <view class="menu-content">
              <text class="menu-text">关于我们</text>
              <text class="menu-desc">版本信息与帮助</text>
            </view>
            <view class="menu-arrow">
              <Icon name="chevron-right" size="28" color="#9CA3AF" />
            </view>
          </view>
          
          <view class="menu-item logout" @click="handleLogout">
            <view class="menu-icon logout-icon">
              <Icon name="logout" size="28" color="#FFFFFF" />
            </view>
            <view class="menu-content">
              <text class="menu-text">退出登录</text>
              <text class="menu-desc">退出当前账号</text>
            </view>
            <view class="menu-arrow">
              <Icon name="chevron-right" size="28" color="#9CA3AF" />
            </view>
          </view>
        </view>
      </view>

      <view class="bottom-space"></view>
    </scroll-view>
    
    <CustomTabBar />
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useAuthStore } from '@/stores/auth.js'
import { useMessageStore } from '@/stores/message.js'
import { useNeedStore } from '@/stores/need.js'
import { useSupplyStore } from '@/stores/supply.js'
import { navigateTo, reLaunch, switchTab } from '@/utils/router.js'
import Icon from '@/components/common/Icon.vue'
import * as verificationApi from '@/api/verification.js'
import CustomTabBar from '@/custom-tab-bar/index.vue'
import { baseURL, staticBaseURL } from '@/config/env.js'

const authStore = useAuthStore()
const messageStore = useMessageStore()
const needStore = useNeedStore()
const supplyStore = useSupplyStore()

const userInfo = computed(() => authStore.userInfo || {})
const unreadCount = computed(() => messageStore.unreadCount)

const myNeedsCount = computed(() => needStore.userNeeds?.length || 0)
const mySuppliesCount = computed(() => supplyStore.userSupplies?.length || 0)
const matchCount = ref(0)
const verificationStatus = ref(null)

// 认证状态相关计算属性
const verificationStatusText = computed(() => {
  if (userInfo.value.isVerified || userInfo.value.status === 'verified') {
    return '已通过认证'
  }
  if (verificationStatus.value?.status === 'pending') {
    return '审核中，请耐心等待'
  }
  if (verificationStatus.value?.status === 'rejected') {
    return '认证未通过，请重新申请'
  }
  return '申请校友身份认证'
})

const verificationStatusTag = computed(() => {
  if (userInfo.value.isVerified || userInfo.value.status === 'verified') {
    return '已认证'
  }
  if (verificationStatus.value?.status === 'pending') {
    return '审核中'
  }
  if (verificationStatus.value?.status === 'rejected') {
    return '未通过'
  }
  return '未认证'
})

const verificationStatusClass = computed(() => {
  if (userInfo.value.isVerified || userInfo.value.status === 'verified') {
    return 'verified'
  }
  if (verificationStatus.value?.status === 'pending') {
    return 'pending'
  }
  if (verificationStatus.value?.status === 'rejected') {
    return 'rejected'
  }
  return ''
})

const goToPage = (url) => {
  navigateTo(url)
}

const goToSmartMatch = () => {
  switchTab('/pages/profile/smart-match')
}

const goToMyPosts = () => {
  if (userInfo.value?.id) {
    navigateTo(`/pages/profile/user-posts?id=${userInfo.value.id}`)
  }
}

const showAbout = () => {
  uni.showModal({
    title: '关于校友合作平台',
    content: '版本：1.0.0\n\n连接校友资源，共创合作价值\n\n为校友提供供需匹配、资源共享、交流互动的平台',
    showCancel: false,
    confirmText: '我知道了'
  })
}

const handleLogout = () => {
  uni.showModal({
    title: '提示',
    content: '确定要退出登录吗？',
    confirmColor: '#1E3A5F',
    success: (res) => {
      if (res.confirm) {
        authStore.logout()
      }
    }
  })
}

// 获取认证状态
const fetchVerificationStatus = async () => {
  try {
    const res = await verificationApi.getMyVerificationStatus()
    if (res.code === 200 && res.data) {
      verificationStatus.value = res.data
    }
  } catch (error) {
  }
}

onMounted(async () => {
  await authStore.fetchUserInfo()
  messageStore.fetchUnreadCount()
  fetchVerificationStatus()
  needStore.fetchUserNeeds({ page: 0, size: 100 })
  supplyStore.fetchUserSupplies({ page: 0, size: 100 })
})

onShow(() => {
  messageStore.fetchUnreadCount()
})
</script>

<style lang="scss" scoped>
.profile-page {
  min-height: 100vh;
  background-color: #FAFAF8;
  display: flex;
  flex-direction: column;
}

.page-header {
  background-color: #FFFFFF;
  padding: 0 32rpx 24rpx;
  position: relative;
  border-bottom: 1rpx solid #E8E6E1;
}

.header-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4rpx;
  display: flex;
  justify-content: space-between;
  padding: 0 32rpx;
  
  .deco-line-left,
  .deco-line-right {
    width: 80rpx;
    height: 4rpx;
    background-color: #B8860B;
  }
}

.header-content {
  padding-top: 24rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.header-title {
  font-family: 'Noto Serif SC', serif;
  font-size: 36rpx;
  font-weight: 600;
  color: #1A1F2C;
  letter-spacing: 2rpx;
}

.header-sub {
  font-size: 20rpx;
  color: #9CA3AF;
  letter-spacing: 1rpx;
  margin-top: 4rpx;
}

.content-scroll {
  flex: 1;
  height: 0;
}

.user-card {
  margin: 24rpx;
  background-color: #FFFFFF;
  border-radius: 16rpx;
  padding: 32rpx;
  position: relative;
  border: 1rpx solid #F0EEE9;
  box-shadow: 0 4rpx 20rpx rgba(26, 31, 44, 0.04);
}

.card-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
  
  .deco-corner {
    position: absolute;
    width: 32rpx;
    height: 32rpx;
    
    &.top-left {
      top: 0;
      left: 0;
      border-left: 2rpx solid #B8860B;
      border-top: 2rpx solid #B8860B;
      border-top-left-radius: 16rpx;
    }
    
    &.top-right {
      top: 0;
      right: 0;
      border-right: 2rpx solid #B8860B;
      border-top: 2rpx solid #B8860B;
      border-top-right-radius: 16rpx;
    }
    
    &.bottom-left {
      bottom: 0;
      left: 0;
      border-left: 2rpx solid #B8860B;
      border-bottom: 2rpx solid #B8860B;
      border-bottom-left-radius: 16rpx;
    }
    
    &.bottom-right {
      bottom: 0;
      right: 0;
      border-right: 2rpx solid #B8860B;
      border-bottom: 2rpx solid #B8860B;
      border-bottom-right-radius: 16rpx;
    }
  }
}

.user-header {
  display: flex;
  align-items: center;
  margin-bottom: 28rpx;
}

.user-avatar-wrapper {
  position: relative;
}

.user-avatar {
  width: 100rpx;
  height: 100rpx;
  border-radius: 50%;
  background-color: #1E3A5F;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.avatar-letter {
  font-size: 44rpx;
  color: #FFFFFF;
  font-weight: 600;
}

.avatar-image {
  width: 100%;
  height: 100%;
  border-radius: 50%;
}

.avatar-ring {
  position: absolute;
  top: -6rpx;
  left: -6rpx;
  right: -6rpx;
  bottom: -6rpx;
  border: 2rpx solid #B8860B;
  border-radius: 50%;
  opacity: 0.4;
}

.verified-badge-wrapper {
  position: absolute;
  bottom: -4rpx;
  right: -4rpx;
}

.verified-badge {
  width: 32rpx;
  height: 32rpx;
  background: linear-gradient(135deg, #3182CE 0%, #2B6CB0 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 2rpx solid #FFFFFF;
  box-shadow: 0 2rpx 6rpx rgba(49, 130, 206, 0.4);
}

.badge-v {
  font-size: 18rpx;
  font-weight: 700;
  font-style: italic;
  color: #FFFFFF;
}

.user-info {
  flex: 1;
  margin-left: 24rpx;
  display: flex;
  flex-direction: column;
}

.user-name-row {
  display: flex;
  align-items: center;
}

.user-name {
  font-size: 36rpx;
  font-weight: 600;
  color: #1A1F2C;
}

.verified-tag {
  margin-left: 12rpx;
  padding: 4rpx 12rpx;
  background-color: rgba(49, 130, 206, 0.1);
  border-radius: 4rpx;
  
  .tag-text {
    font-size: 20rpx;
    color: #3182CE;
    font-weight: 500;
  }
}

.user-meta {
  margin-top: 8rpx;
}

.meta-text {
  font-size: 24rpx;
  color: #6B7280;
}

.edit-btn {
  width: 64rpx;
  height: 64rpx;
  border-radius: 50%;
  background-color: #F5F3EE;
  display: flex;
  align-items: center;
  justify-content: center;
  
  &:active {
    background-color: #EDEAE3;
  }
}

.edit-icon {
  font-size: 26rpx;
  color: #6B7280;
  font-weight: 500;
}

.user-stats {
  display: flex;
  align-items: center;
  padding: 24rpx 0;
  border-top: 1rpx solid #F0EEE9;
  border-bottom: 1rpx solid #F0EEE9;
}

.stat-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  
  &:active {
    opacity: 0.6;
  }
}

.stat-value {
  font-size: 36rpx;
  font-weight: 600;
  color: #1E3A5F;
}

.stat-label {
  font-size: 24rpx;
  color: #6B7280;
  margin-top: 8rpx;
}

.stat-divider {
  width: 1rpx;
  height: 48rpx;
  background-color: #E8E6E1;
}

.user-bio {
  margin-top: 24rpx;
}

.bio-header {
  display: flex;
  align-items: center;
  margin-bottom: 12rpx;
}

.bio-line {
  width: 4rpx;
  height: 20rpx;
  background-color: #B8860B;
  margin-right: 12rpx;
}

.bio-title {
  font-size: 26rpx;
  font-weight: 500;
  color: #4A5060;
}

.bio-content {
  font-size: 26rpx;
  color: #6B7280;
  line-height: 1.6;
  padding-left: 16rpx;
}

.menu-section,
.settings-section {
  margin: 0 24rpx 24rpx;
}

.section-header {
  display: flex;
  align-items: center;
  margin-bottom: 16rpx;
  padding-left: 8rpx;
}

.header-line {
  width: 4rpx;
  height: 24rpx;
  background-color: #B8860B;
  margin-right: 12rpx;
}

.header-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #1A1F2C;
}

.menu-list {
  background-color: #FFFFFF;
  border-radius: 12rpx;
  border: 1rpx solid #F0EEE9;
  overflow: hidden;
}

.menu-item {
  display: flex;
  align-items: center;
  padding: 28rpx 24rpx;
  border-bottom: 1rpx solid #F0EEE9;
  
  &:last-child {
    border-bottom: none;
  }
  
  &:active {
    background-color: #FAFAF8;
  }
  
  &.logout {
    .menu-text {
      color: #C53030;
    }
  }
}

.menu-icon {
  width: 56rpx;
  height: 56rpx;
  border-radius: 10rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20rpx;
  
  &.message {
    background-color: #1E3A5F;
  }
  
  &.posts {
    background-color: #6366F1;
  }
  
  &.match {
    background-color: #2D7D46;
  }
  
  &.automatch {
    background-color: #3182CE;
  }
  
  &.history {
    background-color: #B7791F;
  }
  
  &.friends {
    background-color: #38A169;
  }
  
  &.community {
    background-color: #0284C7;
  }
  
  &.verification {
    background-color: #3182CE;
  }
  
  &.pref {
    background-color: #6B7280;
  }
  
  &.edit {
    background-color: #3182CE;
  }
  
  &.admin {
    background-color: #E53E3E;
  }
  
  &.about {
    background-color: #6B7280;
  }
  
  &.logout-icon {
    background-color: #C53030;
  }
}

.icon-letter {
  font-size: 26rpx;
  color: #FFFFFF;
  font-weight: 500;
}

.menu-content {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.menu-text {
  font-size: 30rpx;
  font-weight: 500;
  color: #1A1F2C;
}

.menu-desc {
  font-size: 24rpx;
  color: #9CA3AF;
  margin-top: 4rpx;
}

.menu-badge {
  background-color: #C53030;
  padding: 6rpx 16rpx;
  border-radius: 20rpx;
  margin-right: 16rpx;
}

.badge-text {
  font-size: 22rpx;
  color: #FFFFFF;
  font-weight: 500;
}

.menu-status {
  padding: 6rpx 16rpx;
  border-radius: 20rpx;
  margin-right: 16rpx;
  
  &.verified {
    background-color: rgba(45, 125, 70, 0.1);
    
    .status-text {
      color: #2D7D46;
    }
  }
  
  &.pending {
    background-color: rgba(183, 121, 31, 0.1);
    
    .status-text {
      color: #B7791F;
    }
  }
  
  &.rejected {
    background-color: rgba(197, 48, 48, 0.1);
    
    .status-text {
      color: #C53030;
    }
  }
  
  .status-text {
    font-size: 22rpx;
    font-weight: 500;
  }
}

.menu-arrow {
  width: 32rpx;
  height: 32rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.arrow-char {
  font-size: 24rpx;
  color: #9CA3AF;
  font-weight: 300;
}

/* 驳回原因显示区域 */
.rejection-reason-box {
  margin: 0 24rpx 24rpx;
  padding: 24rpx;
  background-color: rgba(197, 48, 48, 0.05);
  border: 1rpx solid rgba(197, 48, 48, 0.2);
  border-radius: 12rpx;
}

.rejection-header {
  display: flex;
  align-items: center;
  margin-bottom: 12rpx;
}

.rejection-icon {
  width: 32rpx;
  height: 32rpx;
  background-color: #C53030;
  color: #FFFFFF;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20rpx;
  font-weight: 700;
  margin-right: 12rpx;
}

.rejection-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #C53030;
}

.rejection-text {
  font-size: 26rpx;
  color: #4A5060;
  line-height: 1.6;
  margin-bottom: 20rpx;
  display: block;
}

.reapply-btn {
  background-color: #1E3A5F;
  border-radius: 8rpx;
  padding: 20rpx 0;
  display: flex;
  align-items: center;
  justify-content: center;
  
  &:active {
    background-color: #162D4A;
  }
}

.reapply-btn-text {
  font-size: 28rpx;
  color: #FFFFFF;
  font-weight: 500;
}

.bottom-space {
  height: 40rpx;
}
</style>
