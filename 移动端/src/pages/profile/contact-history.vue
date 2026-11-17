<template>
  <view class="contact-history-page">
    <view class="page-header">
      <view class="header-left" @click="goBack">
        <text class="back-icon"><</text>
        <text class="back-text">返回</text>
      </view>
      <view class="header-content">
        <text class="header-title">联系记录</text>
        <text class="header-sub">联系记录</text>
      </view>
    </view>

    <view class="tab-container">
      <view 
        class="tab-item" 
        :class="{ active: activeTab === 'received' }"
        @click="switchTab('received')"
      >
        <text class="tab-text">收到的申请</text>
        <view class="tab-badge" v-if="pendingReceivedCount > 0">
          <text class="badge-num">{{ pendingReceivedCount }}</text>
        </view>
      </view>
      <view 
        class="tab-item" 
        :class="{ active: activeTab === 'sent' }"
        @click="switchTab('sent')"
      >
        <text class="tab-text">发出的申请</text>
      </view>
    </view>

    <scroll-view scroll-y class="content-scroll">
      <view class="intro-section" v-if="currentList.length">
        <view class="intro-card">
          <view class="intro-icon">
            <text class="icon-letter">{{ activeTab === 'received' ? 'R' : 'S' }}</text>
          </view>
          <view class="intro-content">
            <text class="intro-title">{{ activeTab === 'received' ? '收到的申请' : '发出的申请' }}</text>
            <text class="intro-desc">{{ activeTab === 'received' ? '其他校友向您发起的联系请求' : '您向其他校友发起的联系请求' }}</text>
          </view>
          <view class="total-count">
            <text class="count-num">{{ currentList.length }}</text>
            <text class="count-label">条记录</text>
          </view>
        </view>
      </view>

      <view class="history-section" v-if="currentList.length">
        <view class="section-header">
          <view class="header-line"></view>
          <text class="header-title">全部记录</text>
        </view>

        <view class="history-list">
          <view 
            class="history-item" 
            v-for="(item, index) in currentList" 
            :key="item.id"
            :style="{ animationDelay: index * 0.05 + 's' }"
          >
            <view class="item-decoration">
              <view class="deco-corner top-left"></view>
              <view class="deco-corner top-right"></view>
            </view>

            <view class="item-main">
              <view class="item-header">
                <view class="status-badge" :class="getStatusType(item.status)">
                  <view class="badge-dot"></view>
                  <text class="badge-text">{{ getStatusText(item.status) }}</text>
                </view>
                <text class="item-time">{{ formatTime(item.createdAt) }}</text>
              </view>

              <view class="item-body">
                <view class="item-icon">
                  <text class="icon-letter">{{ (item.postTitle || 'C').charAt(0) }}</text>
                </view>
                <view class="item-content">
                  <text class="item-title">{{ item.postTitle || '合作意向' }}</text>
                  <text class="item-message">{{ item.message || '暂无留言' }}</text>
                </view>
              </view>

              <view class="item-footer">
                <view class="user-info" v-if="activeTab === 'received' ? item.requesterName : item.targetUserName">
                  <text class="user-label">{{ activeTab === 'received' ? '申请人：' : '联系人：' }}</text>
                  <text class="user-name">{{ activeTab === 'received' ? item.requesterName : item.targetUserName }}</text>
                </view>
                <view class="action-arrow" v-if="activeTab === 'sent'" @click="goToDetail(item)">
                  <text class="arrow-char">></text>
                </view>
              </view>

              <view class="action-buttons" v-if="activeTab === 'received' && item.status === 'pending'">
                <view class="btn-reject" @click="handleReject(item.id)">
                  <text class="btn-text">拒绝</text>
                </view>
                <view class="btn-accept" @click="handleAccept(item.id)">
                  <text class="btn-text">接受</text>
                </view>
              </view>
              
              <view class="action-buttons" v-if="activeTab === 'received' && item.status === 'approved'">
                <view class="btn-chat" @click="startChat(item.requesterId, item.requesterName)">
                  <text class="btn-text">发起聊天</text>
                </view>
              </view>
              
              <view class="action-buttons" v-if="activeTab === 'sent' && item.status === 'approved'">
                <view class="btn-chat" @click="startChat(item.targetUserId, item.targetUserName)">
                  <text class="btn-text">发起聊天</text>
                </view>
              </view>
            </view>
          </view>
        </view>
      </view>

      <view class="empty-section" v-else>
        <view class="empty-card">
          <view class="empty-icon">
            <view class="icon-circle"></view>
            <view class="icon-line"></view>
          </view>
          <text class="empty-title">{{ activeTab === 'received' ? '暂无收到的申请' : '暂无发出的申请' }}</text>
          <text class="empty-desc">{{ activeTab === 'received' ? '其他校友向您发起的联系申请将显示在这里' : '与其他校友建立联系后，记录将显示在这里' }}</text>
          <view class="empty-action" @click="goToMatchHall" v-if="activeTab === 'sent'">
            <text class="action-text">去匹配大厅</text>
            <text class="action-arrow">></text>
          </view>
        </view>
      </view>

      <view class="bottom-space"></view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { navigateTo, navigateBack } from '@/utils/router.js'
import { formatRelativeTime } from '@/utils/format.js'
import * as profileApi from '@/api/profile.js'
import * as messageApi from '@/api/message.js'

const activeTab = ref('received')
const receivedList = ref([])
const sentList = ref([])

const goBack = () => {
  navigateBack()
}

const currentList = computed(() => {
  return activeTab.value === 'received' ? receivedList.value : sentList.value
})

const pendingReceivedCount = computed(() => {
  return receivedList.value.filter(item => item.status === 'pending').length
})

const loadReceivedRequests = async () => {
  try {
    const res = await profileApi.getReceivedRequests()
    if (res.code === 200 && res.data) {
      receivedList.value = res.data || []
    }
  } catch (error) {
  }
}

const loadSentRequests = async () => {
  try {
    const res = await profileApi.getContactHistory()
    if (res.code === 200 && res.data) {
      sentList.value = res.data.list || res.data.content || []
    }
  } catch (error) {
  }
}

const switchTab = (tab) => {
  activeTab.value = tab
}

const getStatusType = (status) => {
  const map = {
    pending: 'pending',
    approved: 'approved',
    rejected: 'rejected'
  }
  return map[status] || 'pending'
}

const getStatusText = (status) => {
  const map = {
    pending: '待处理',
    approved: '已接受',
    rejected: '已拒绝'
  }
  return map[status] || status
}

const formatTime = (time) => formatRelativeTime(time)

const goToDetail = (item) => {
  navigateTo('/pages/profile/contact-history-detail', { id: item.id })
}

const goToMatchHall = () => {
  navigateTo('/pages/match-hall/match-hall')
}

const handleAccept = async (id) => {
  try {
    uni.showLoading({ title: '处理中...' })
    const res = await profileApi.approveContactRequest(id)
    uni.hideLoading()
    if (res.code === 200) {
      uni.showToast({ title: '已接受', icon: 'success' })
      loadReceivedRequests()
    } else {
      uni.showToast({ title: res.message || '操作失败', icon: 'none' })
    }
  } catch (error) {
    uni.hideLoading()
    uni.showToast({ title: '操作失败', icon: 'none' })
  }
}

const handleReject = async (id) => {
  try {
    uni.showLoading({ title: '处理中...' })
    const res = await profileApi.rejectContactRequest(id)
    uni.hideLoading()
    if (res.code === 200) {
      uni.showToast({ title: '已拒绝', icon: 'success' })
      loadReceivedRequests()
    } else {
      uni.showToast({ title: res.message || '操作失败', icon: 'none' })
    }
  } catch (error) {
    uni.hideLoading()
    uni.showToast({ title: '操作失败', icon: 'none' })
  }
}

const startChat = async (userId, userName) => {
  try {
    uni.showLoading({ title: '创建会话...' })
    const res = await messageApi.createConversation(userId)
    uni.hideLoading()
    if (res.code === 200 && res.data) {
      uni.showToast({ title: '正在跳转聊天', icon: 'success' })
      navigateTo('/pages/profile/chat-detail', { 
        conversationId: res.data.id,
        userId: userId,
        userName: userName
      })
    } else {
      uni.showToast({ title: res.message || '创建会话失败', icon: 'none' })
    }
  } catch (error) {
    uni.hideLoading()
    uni.showToast({ title: '创建会话失败', icon: 'none' })
  }
}

onMounted(() => {
  loadReceivedRequests()
  loadSentRequests()
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.contact-history-page {
  min-height: 100vh;
  background-color: $background;
}

.page-header {
  position: relative;
  display: flex;
  align-items: center;
  padding: $spacing-base $page-padding;
  background: $surface;
  box-shadow: $shadow-xs;
  z-index: 10;
  
  .header-left {
    display: flex;
    align-items: center;
    padding: $spacing-sm;
    margin-left: -$spacing-sm;
    
    .back-icon {
      font-size: $font-size-lg;
      color: $primary;
      margin-right: $spacing-xs;
    }
    
    .back-text {
      font-size: $font-size-sm;
      color: $primary;
    }
  }
  
  .header-content {
    flex: 1;
    text-align: center;
    margin-right: 80rpx;
    
    .header-title {
      display: block;
      font-family: $font-family-serif;
      font-size: $font-size-lg;
      font-weight: $font-weight-semibold;
      color: $text-primary;
    }
    
    .header-sub {
      display: block;
      font-size: $font-size-xs;
      color: $text-muted;
      margin-top: $spacing-2xs;
    }
  }
}

.tab-container {
  display: flex;
  padding: 0 $page-padding;
  background: $surface;
  border-bottom: 1rpx solid $border-light;
  
  .tab-item {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: $spacing-base 0;
    position: relative;
    
    &.active {
      .tab-text {
        color: $primary;
        font-weight: $font-weight-semibold;
      }
      
      &::after {
        content: '';
        position: absolute;
        bottom: 0;
        left: 50%;
        transform: translateX(-50%);
        width: 48rpx;
        height: 4rpx;
        background: $primary;
        border-radius: 2rpx;
      }
    }
    
    .tab-text {
      font-size: $font-size-base;
      color: $text-secondary;
    }
    
    .tab-badge {
      margin-left: $spacing-xs;
      padding: 2rpx 12rpx;
      background: $error;
      border-radius: $radius-full;
      
      .badge-num {
        font-size: $font-size-xs;
        color: $text-inverse;
      }
    }
  }
}

.content-scroll {
  height: calc(100vh - 180rpx);
}

.intro-section {
  padding: $spacing-md $page-padding;
}

.intro-card {
  display: flex;
  align-items: center;
  padding: $spacing-md;
  background: $surface;
  border-radius: $radius-md;
  box-shadow: $shadow-sm;
  
  .intro-icon {
    width: 72rpx;
    height: 72rpx;
    background: $primary;
    border-radius: $radius-base;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: $spacing-base;
    
    .icon-letter {
      font-size: $font-size-lg;
      font-weight: $font-weight-bold;
      color: $text-inverse;
    }
  }
  
  .intro-content {
    flex: 1;
    
    .intro-title {
      display: block;
      font-size: $font-size-md;
      font-weight: $font-weight-medium;
      color: $text-primary;
    }
    
    .intro-desc {
      display: block;
      font-size: $font-size-sm;
      color: $text-tertiary;
      margin-top: $spacing-2xs;
    }
  }
  
  .total-count {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: $spacing-sm $spacing-base;
    background: $gold-surface;
    border-radius: $radius-base;
    
    .count-num {
      font-size: $font-size-lg;
      font-weight: $font-weight-bold;
      color: $gold-dark;
    }
    
    .count-label {
      font-size: $font-size-xs;
      color: $gold;
    }
  }
}

.history-section {
  padding: 0 $page-padding;
}

.section-header {
  display: flex;
  align-items: center;
  padding: $spacing-base 0;
  
  .header-line {
    width: 4rpx;
    height: 24rpx;
    background: $gold;
    margin-right: $spacing-sm;
  }
  
  .header-title {
    font-size: $font-size-base;
    font-weight: $font-weight-medium;
    color: $text-secondary;
  }
}

.history-list {
  .history-item {
    position: relative;
    background: $surface;
    border-radius: $radius-md;
    margin-bottom: $spacing-base;
    box-shadow: $shadow-xs;
    overflow: hidden;
    animation: slideUp 0.4s ease forwards;
    opacity: 0;
    transform: translateY(20rpx);
    
    @keyframes slideUp {
      to {
        opacity: 1;
        transform: translateY(0);
      }
    }
    
    &:active {
      transform: scale(0.98);
    }
    
    .item-decoration {
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      height: 3rpx;
      display: flex;
      justify-content: space-between;
      
      .deco-corner {
        width: 40rpx;
        height: 3rpx;
        background: $gold;
      }
    }
    
    .item-main {
      padding: $spacing-base;
    }
  }
}

.item-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: $spacing-sm;
  
  .status-badge {
    display: flex;
    align-items: center;
    padding: $spacing-2xs $spacing-sm;
    border-radius: $radius-full;
    
    &.pending {
      background: rgba($warning, 0.1);
      
      .badge-dot {
        background: $warning;
      }
      
      .badge-text {
        color: $warning;
      }
    }
    
    &.approved {
      background: rgba($success, 0.1);
      
      .badge-dot {
        background: $success;
      }
      
      .badge-text {
        color: $success;
      }
    }
    
    &.rejected {
      background: rgba($error, 0.1);
      
      .badge-dot {
        background: $error;
      }
      
      .badge-text {
        color: $error;
      }
    }
    
    .badge-dot {
      width: 8rpx;
      height: 8rpx;
      border-radius: 50%;
      margin-right: $spacing-xs;
    }
    
    .badge-text {
      font-size: $font-size-xs;
      font-weight: $font-weight-medium;
    }
  }
  
  .item-time {
    font-size: $font-size-xs;
    color: $text-muted;
  }
}

.item-body {
  display: flex;
  align-items: flex-start;
  margin-bottom: $spacing-sm;
  
  .item-icon {
    width: 56rpx;
    height: 56rpx;
    background: linear-gradient(135deg, $primary-light 0%, $primary 100%);
    border-radius: $radius-base;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: $spacing-base;
    flex-shrink: 0;
    
    .icon-letter {
      font-size: $font-size-base;
      font-weight: $font-weight-semibold;
      color: $text-inverse;
    }
  }
  
  .item-content {
    flex: 1;
    min-width: 0;
    
    .item-title {
      display: block;
      font-size: $font-size-md;
      font-weight: $font-weight-medium;
      color: $text-primary;
      margin-bottom: $spacing-xs;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
    
    .item-message {
      display: block;
      font-size: $font-size-sm;
      color: $text-tertiary;
      line-height: $line-height-normal;
      display: -webkit-box;
      -webkit-box-orient: vertical;
      -webkit-line-clamp: 2;
      overflow: hidden;
    }
  }
}

.item-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: $spacing-sm;
  border-top: 1rpx solid $border-light;
  
  .user-info {
    display: flex;
    align-items: center;
    
    .user-label {
      font-size: $font-size-xs;
      color: $text-muted;
    }
    
    .user-name {
      font-size: $font-size-xs;
      color: $text-secondary;
    }
  }
  
  .action-arrow {
    .arrow-char {
      font-size: $font-size-md;
      color: $text-muted;
    }
  }
}

.action-buttons {
  display: flex;
  gap: $spacing-base;
  margin-top: $spacing-base;
  padding-top: $spacing-base;
  border-top: 1rpx solid $border-light;
  
  .btn-reject,
  .btn-accept,
  .btn-chat {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: $spacing-sm 0;
    border-radius: $radius-base;
    
    .btn-text {
      font-size: $font-size-sm;
      font-weight: $font-weight-medium;
    }
  }
  
  .btn-reject {
    background: rgba($error, 0.1);
    
    .btn-text {
      color: $error;
    }
    
    &:active {
      background: rgba($error, 0.2);
    }
  }
  
  .btn-accept {
    background: $primary;
    
    .btn-text {
      color: $text-inverse;
    }
    
    &:active {
      opacity: 0.8;
    }
  }
  
  .btn-chat {
    background: $success;
    
    .btn-text {
      color: $text-inverse;
    }
    
    &:active {
      opacity: 0.8;
    }
  }
}

.empty-section {
  padding: $spacing-3xl $page-padding;
}

.empty-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: $spacing-2xl;
  background: $surface;
  border-radius: $radius-lg;
  box-shadow: $shadow-sm;
  
  .empty-icon {
    position: relative;
    width: 120rpx;
    height: 120rpx;
    margin-bottom: $spacing-lg;
    
    .icon-circle {
      width: 120rpx;
      height: 120rpx;
      border: 4rpx solid $border;
      border-radius: 50%;
    }
    
    .icon-line {
      position: absolute;
      top: 50%;
      left: 50%;
      width: 50rpx;
      height: 4rpx;
      background: $border;
      transform: translate(-50%, -50%);
    }
  }
  
  .empty-title {
    font-size: $font-size-lg;
    font-weight: $font-weight-medium;
    color: $text-primary;
    margin-bottom: $spacing-sm;
  }
  
  .empty-desc {
    font-size: $font-size-sm;
    color: $text-tertiary;
    text-align: center;
    margin-bottom: $spacing-lg;
  }
  
  .empty-action {
    display: flex;
    align-items: center;
    padding: $spacing-sm $spacing-lg;
    background: $primary;
    border-radius: $radius-full;
    
    .action-text {
      font-size: $font-size-sm;
      color: $text-inverse;
      margin-right: $spacing-xs;
    }
    
    .action-arrow {
      font-size: $font-size-sm;
      color: $text-inverse;
    }
  }
}

.bottom-space {
  height: $spacing-3xl;
}
</style>
