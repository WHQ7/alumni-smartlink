<template>
  <view class="detail-page">
    <view class="page-header">
      <view class="header-left" @click="navigateBack">
        <Icon name="back" size="28" color="#6B7280" />
        <text class="back-text">返回</text>
      </view>
      <view class="header-center">
        <text class="header-title">{{ pageTitle }}</text>
        <text class="header-sub">{{ type === 'need' ? '需求详情' : '供给详情' }}</text>
      </view>
      <view class="header-right"></view>
    </view>

    <scroll-view scroll-y class="content-scroll" v-if="detail">
      <view class="main-card">
        <view class="card-decoration">
          <view class="deco-corner top-left"></view>
          <view class="deco-corner top-right"></view>
          <view class="deco-corner bottom-left"></view>
          <view class="deco-corner bottom-right"></view>
        </view>
        
        <view class="card-header">
          <text class="detail-title">{{ detail.title }}</text>
          <view class="title-meta">
            <view class="meta-item">
              <view class="meta-dot"></view>
              <text class="meta-text">{{ formatTime(detail.createdAt) }}</text>
            </view>
            <view class="meta-item">
              <view class="meta-dot"></view>
              <text class="meta-text">{{ detail.viewCount || 0 }} 次浏览</text>
            </view>
          </view>
        </view>

        <view class="card-body">
          <view class="info-section">
            <view class="section-header">
              <view class="header-line"></view>
              <text class="header-title">基本信息</text>
            </view>
            
            <view class="info-list">
              <view class="info-item">
                <view class="info-label">
                  <Icon name="category" size="18" color="#9CA3AF" />
                  <text class="label-text">分类</text>
                </view>
                <text class="info-value">{{ detail.category || '未分类' }}</text>
              </view>
              
              <view class="info-item full">
                <view class="info-label">
                  <Icon name="description" size="18" color="#9CA3AF" />
                  <text class="label-text">详细描述</text>
                </view>
                <text class="info-value desc">{{ detail.description || '暂无描述' }}</text>
              </view>
            </view>
          </view>

          <view class="info-section" v-if="detail.tags && detail.tags.length">
            <view class="section-header">
              <view class="header-line"></view>
              <text class="header-title">相关标签</text>
            </view>
            
            <view class="tag-list">
              <view class="tag-item" v-for="(tag, index) in detail.tags" :key="index">
                <text class="tag-text">{{ tag }}</text>
              </view>
            </view>
          </view>
        </view>
      </view>

      <view class="user-card">
        <view class="section-header">
          <view class="header-line"></view>
          <text class="header-title">发布者信息</text>
        </view>
        
        <view class="user-info">
          <view class="user-avatar">
            <image v-if="detail.userAvatar" class="avatar-image" :src="getAvatarUrl(detail.userAvatar)" mode="aspectFill" />
            <text v-else class="avatar-letter">{{ (detail.userName || 'U').charAt(0) }}</text>
            <view class="avatar-ring"></view>
          </view>
          <view class="user-content">
            <text class="user-name">{{ detail.userName || '匿名用户' }}</text>
            <text class="user-desc">{{ detail.userBackground || '暂无简介' }}</text>
          </view>
          <view class="user-action" @click="viewUserProfile">
            <text class="action-text">查看主页</text>
            <text class="action-arrow">></text>
          </view>
        </view>
      </view>

      <view class="bottom-space"></view>
    </scroll-view>

    <view v-else-if="loading" class="loading-state">
      <view class="loading-spinner"></view>
      <text class="loading-text">加载中</text>
    </view>

    <view v-else class="empty-state">
      <view class="empty-icon">
        <view class="icon-circle"></view>
        <view class="icon-line"></view>
      </view>
      <text class="empty-title">内容不存在</text>
      <text class="empty-desc">该信息可能已被删除</text>
    </view>

    <view class="action-bar" v-if="detail">
      <view class="bar-right">
        <view class="contact-btn" @click="handleContact">
          <Icon name="contact" size="20" color="#FFFFFF" />
          <text class="btn-text">{{ contactLoading ? '检查中...' : '联系TA' }}</text>
        </view>
      </view>
    </view>
    
    <ContactRequestDialog 
      v-model:visible="showContactDialog" 
      :targetUserId="detail?.userId"
      :postId="detail?.id"
      :postType="type === 'need' ? 'demand' : 'supply'"
      @success="handleContactSuccess"
    />
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useNeedStore } from '@/stores/need.js'
import { useSupplyStore } from '@/stores/supply.js'
import { useAuthStore } from '@/stores/auth.js'
import { navigateTo, navigateBack, getCurrentPageOptions } from '@/utils/router.js'
import * as contactApi from '@/api/contact.js'
import ContactRequestDialog from '@/components/business/ContactRequestDialog.vue'
import Icon from '@/components/common/Icon.vue'
import { getAvatarUrl } from '@/utils/image.js'

const needStore = useNeedStore()
const supplyStore = useSupplyStore()
const authStore = useAuthStore()

const options = getCurrentPageOptions()
const type = ref(options.type || 'need')
const id = ref(options.id)
const loading = ref(true)
const contactLoading = ref(false)
const showContactDialog = ref(false)

const detail = computed(() => {
  return type.value === 'need' ? needStore.currentNeed : supplyStore.currentSupply
})

const pageTitle = computed(() => type.value === 'need' ? '需求详情' : '供给详情')

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

const loadDetail = async () => {
  loading.value = true
  try {
    if (type.value === 'need') {
      await needStore.fetchNeedById(id.value)
    } else {
      await supplyStore.fetchSupplyById(id.value)
    }
  } catch (error) {
  } finally {
    loading.value = false
  }
}

const viewUserProfile = () => {
  navigateTo('/pages/profile/user-profile', { userId: detail.value.userId })
}

const handleContact = async () => {
  if (contactLoading.value || !detail.value) return
  
  const currentUserId = authStore.userInfo?.id
  if (!currentUserId) {
    uni.showToast({ title: '请先登录', icon: 'none' })
    return
  }
  
  if (currentUserId == detail.value.userId) {
    uni.showToast({ title: '不能联系自己', icon: 'none' })
    return
  }
  
  contactLoading.value = true
  try {
    const res = await contactApi.checkUserPermission(detail.value.userId)
    if (res.code === 200 && res.data === true) {
      navigateTo('/pages/profile/chat-detail', {
        userId: detail.value.userId,
        userName: detail.value.userName
      })
    } else {
      showContactDialog.value = true
    }
  } catch (error) {
    showContactDialog.value = true
  } finally {
    contactLoading.value = false
  }
}

const handleContactSuccess = () => {
  uni.showToast({ title: '申请已提交，等待审批', icon: 'success' })
}

onMounted(() => {
  loadDetail()
})
</script>

<style lang="scss" scoped>
.detail-page {
  min-height: 100vh;
  background-color: #FAFAF8;
  display: flex;
  flex-direction: column;
}

.page-header {
  background-color: #FFFFFF;
  padding: 0 32rpx 20rpx;
  border-bottom: 1rpx solid #E8E6E1;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 8rpx;
  min-width: 100rpx;
  
  &:active {
    opacity: 0.6;
  }
}

.back-icon {
  font-size: 28rpx;
  color: #6B7280;
  margin-right: 4rpx;
}

.back-text {
  font-size: 26rpx;
  color: #6B7280;
}

.header-center {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.header-title {
  font-family: 'Noto Serif SC', serif;
  font-size: 32rpx;
  font-weight: 600;
  color: #1A1F2C;
}

.header-sub {
  font-size: 18rpx;
  color: #9CA3AF;
  margin-top: 2rpx;
}

.header-right {
  min-width: 100rpx;
}

.content-scroll {
  flex: 1;
  height: 0;
}

.main-card {
  margin: 0 24rpx;
  background-color: #FFFFFF;
  border-radius: 16rpx;
  padding: 28rpx;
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

.card-header {
  margin-bottom: 28rpx;
  padding-bottom: 20rpx;
  border-bottom: 1rpx solid #F0EEE9;
}

.detail-title {
  font-size: 36rpx;
  font-weight: 600;
  color: #1A1F2C;
  line-height: 1.4;
  display: block;
  margin-bottom: 12rpx;
}

.title-meta {
  display: flex;
  align-items: center;
}

.meta-item {
  display: flex;
  align-items: center;
  margin-right: 24rpx;
}

.meta-dot {
  width: 6rpx;
  height: 6rpx;
  border-radius: 50%;
  background-color: #D4D1C9;
  margin-right: 8rpx;
}

.meta-text {
  font-size: 24rpx;
  color: #9CA3AF;
}

.card-body {
  display: flex;
  flex-direction: column;
}

.info-section {
  margin-bottom: 24rpx;
  
  &:last-child {
    margin-bottom: 0;
  }
}

.section-header {
  display: flex;
  align-items: center;
  margin-bottom: 16rpx;
}

.header-line {
  width: 4rpx;
  height: 20rpx;
  background-color: #B8860B;
  margin-right: 12rpx;
}

.header-title {
  font-size: 26rpx;
  font-weight: 600;
  color: #4A5060;
}

.info-list {
  display: flex;
  flex-direction: column;
}

.info-item {
  display: flex;
  align-items: flex-start;
  padding: 16rpx 0;
  border-bottom: 1rpx solid #F5F3EE;
  
  &:last-child {
    border-bottom: none;
  }
  
  &.full {
    flex-direction: column;
  }
}

.info-label {
  display: flex;
  align-items: center;
  gap: 8rpx;
  min-width: 160rpx;
}

.label-icon {
  font-size: 22rpx;
  color: #9CA3AF;
  margin-right: 8rpx;
  font-weight: 500;
}

.label-text {
  font-size: 26rpx;
  color: #6B7280;
}

.info-value {
  flex: 1;
  font-size: 28rpx;
  color: #1A1F2C;
  line-height: 1.6;
  
  &.desc {
    margin-top: 12rpx;
    line-height: 1.8;
  }
}

.tag-list {
  display: flex;
  flex-wrap: wrap;
}

.tag-item {
  padding: 10rpx 20rpx;
  background-color: rgba(30, 58, 95, 0.08);
  border-radius: 6rpx;
  margin-right: 12rpx;
  margin-bottom: 12rpx;
  border: 1rpx solid rgba(30, 58, 95, 0.15);
}

.tag-text {
  font-size: 24rpx;
  color: #1E3A5F;
}

.user-card {
  margin: 24rpx;
  background-color: #FFFFFF;
  border-radius: 12rpx;
  padding: 24rpx;
  border: 1rpx solid #F0EEE9;
}

.user-info {
  display: flex;
  align-items: center;
  margin-top: 16rpx;
}

.user-avatar {
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
  background-color: #1E3A5F;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.avatar-image {
  width: 100%;
  height: 100%;
  border-radius: 50%;
}

.avatar-letter {
  font-size: 36rpx;
  color: #FFFFFF;
  font-weight: 500;
}

.avatar-ring {
  position: absolute;
  top: -4rpx;
  left: -4rpx;
  right: -4rpx;
  bottom: -4rpx;
  border: 2rpx solid #B8860B;
  border-radius: 50%;
  opacity: 0.3;
}

.user-content {
  flex: 1;
  margin-left: 20rpx;
  display: flex;
  flex-direction: column;
}

.user-name {
  font-size: 30rpx;
  font-weight: 600;
  color: #1A1F2C;
}

.user-desc {
  font-size: 24rpx;
  color: #6B7280;
  margin-top: 6rpx;
}

.user-action {
  display: flex;
  align-items: center;
  padding: 12rpx 20rpx;
  background-color: #F5F3EE;
  border-radius: 8rpx;
  
  &:active {
    background-color: #EDEAE3;
  }
}

.action-text {
  font-size: 24rpx;
  color: #4A5060;
  margin-right: 4rpx;
}

.action-arrow {
  font-size: 20rpx;
  color: #9CA3AF;
}

.loading-state,
.empty-state {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 120rpx 48rpx;
}

.loading-spinner {
  width: 48rpx;
  height: 48rpx;
  border: 3rpx solid #E8E6E1;
  border-top-color: #1E3A5F;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.loading-text {
  font-size: 26rpx;
  color: #6B7280;
  margin-top: 16rpx;
}

.empty-icon {
  width: 120rpx;
  height: 120rpx;
  position: relative;
  margin-bottom: 32rpx;
}

.icon-circle {
  width: 120rpx;
  height: 120rpx;
  border: 3rpx solid #E8E6E1;
  border-radius: 50%;
}

.icon-line {
  position: absolute;
  top: 50%;
  left: 50%;
  width: 60rpx;
  height: 3rpx;
  background-color: #E8E6E1;
  transform: translate(-50%, -50%);
}

.empty-title {
  font-size: 32rpx;
  font-weight: 600;
  color: #1A1F2C;
  margin-bottom: 12rpx;
}

.empty-desc {
  font-size: 26rpx;
  color: #6B7280;
}

.bottom-space {
  height: 160rpx;
}

.action-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background-color: #FFFFFF;
  padding: 16rpx 32rpx;
  padding-bottom: calc(16rpx + env(safe-area-inset-bottom));
  border-top: 1rpx solid #E8E6E1;
  display: flex;
  align-items: center;
  justify-content: flex-end;
}

.bar-right {
  flex: 1;
  display: flex;
  justify-content: flex-end;
}

.contact-btn {
  display: flex;
  align-items: center;
  gap: 8rpx;
  justify-content: center;
  padding: 20rpx 48rpx;
  background-color: #1E3A5F;
  border-radius: 10rpx;
  
  &:active {
    background-color: #152A45;
  }
}

.btn-icon {
  font-size: 26rpx;
  color: #FFFFFF;
  margin-right: 8rpx;
}

.btn-text {
  font-size: 28rpx;
  color: #FFFFFF;
  font-weight: 500;
}
</style>
