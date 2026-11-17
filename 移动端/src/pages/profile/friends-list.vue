<template>
  <view class="friends-page">
    <view class="page-header">
      <view class="header-left" @click="goBack">
        <text class="back-icon"><</text>
        <text class="back-text">返回</text>
      </view>
      <view class="header-content">
        <text class="header-title">我的联系人</text>
        <text class="header-sub">我的联系人</text>
      </view>
    </view>

    <scroll-view scroll-y class="content-scroll">
      <view class="intro-section" v-if="contacts.length">
        <view class="intro-card">
          <view class="intro-icon">
            <text class="icon-letter">F</text>
          </view>
          <view class="intro-content">
            <text class="intro-title">我的好友</text>
            <text class="intro-desc">已通过联系申请建立的好友关系</text>
          </view>
          <view class="total-count">
            <text class="count-num">{{ contacts.length }}</text>
            <text class="count-label">位好友</text>
          </view>
        </view>
      </view>

      <view class="search-section" v-if="contacts.length">
        <view class="search-bar">
          <input 
            class="search-input" 
            v-model="searchKeyword" 
            placeholder="搜索好友..." 
            placeholder-class="search-placeholder"
          />
        </view>
      </view>

      <view class="friends-section" v-if="filteredContacts.length">
        <view class="section-header">
          <view class="header-line"></view>
          <text class="header-title">全部好友</text>
        </view>

        <view class="friends-list">
          <view 
            class="friend-item" 
            v-for="(contact, index) in filteredContacts" 
            :key="contact.contactId"
            :style="{ animationDelay: index * 0.05 + 's' }"
          >
            <view class="item-decoration">
              <view class="deco-corner top-left"></view>
              <view class="deco-corner top-right"></view>
            </view>

            <view class="item-main">
              <view class="friend-avatar" @click="viewProfile(contact.contactId)">
                <image 
                  v-if="contact.contactAvatar" 
                  :src="getAvatarUrl(contact.contactAvatar)" 
                  class="avatar-image" 
                  mode="aspectFill"
                />
                <text v-else class="avatar-letter">{{ (contact.contactName || 'U').charAt(0) }}</text>
                <view class="online-dot"></view>
              </view>
              
              <view class="friend-info" @click="viewProfile(contact.contactId)">
                <text class="friend-name">{{ contact.contactName }}</text>
                <text class="friend-detail" v-if="contact.company || contact.position">
                  {{ [contact.company, contact.position].filter(Boolean).join(' · ') }}
                </text>
                <text class="friend-detail" v-else-if="contact.college || contact.major">
                  {{ [contact.college, contact.major].filter(Boolean).join(' · ') }}
                </text>
                <text class="friend-time">成为好友：{{ formatTime(contact.connectedAt) }}</text>
              </view>

              <view class="friend-actions">
                <view class="btn-chat" @click="startChat(contact.contactId, contact.contactName)">
                  <text class="btn-text">聊天</text>
                </view>
              </view>
            </view>
          </view>
        </view>
      </view>

      <view class="empty-section" v-if="contacts.length === 0 && !loading">
        <view class="empty-card">
          <view class="empty-icon">
            <view class="icon-circle"></view>
            <view class="icon-line"></view>
          </view>
          <text class="empty-title">暂无好友</text>
          <text class="empty-desc">通过联系申请建立的好友关系将显示在这里</text>
          <view class="empty-action" @click="goToMatchHall">
            <text class="action-text">去匹配大厅</text>
            <text class="action-arrow">></text>
          </view>
        </view>
      </view>

      <view class="empty-section" v-if="filteredContacts.length === 0 && contacts.length > 0 && searchKeyword">
        <view class="empty-card">
          <text class="empty-title">未找到匹配的好友</text>
          <text class="empty-desc">试试其他关键词</text>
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
import * as contactApi from '@/api/contact.js'
import * as messageApi from '@/api/message.js'
import { getAvatarUrl } from '@/utils/image.js'

const contacts = ref([])
const searchKeyword = ref('')
const loading = ref(true)

const filteredContacts = computed(() => {
  if (!searchKeyword.value) return contacts.value
  const keyword = searchKeyword.value.toLowerCase()
  return contacts.value.filter(c =>
    c.contactName?.toLowerCase().includes(keyword) ||
    c.company?.toLowerCase().includes(keyword) ||
    c.college?.toLowerCase().includes(keyword) ||
    c.major?.toLowerCase().includes(keyword)
  )
})

const goBack = () => {
  navigateBack()
}

const formatTime = (time) => formatRelativeTime(time)

const loadContacts = async () => {
  loading.value = true
  try {
    const res = await contactApi.getContacts()
    if (res.code === 200 && res.data) {
      contacts.value = res.data || []
    }
  } catch (error) {
  } finally {
    loading.value = false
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

const viewProfile = (userId) => {
  navigateTo(`/pages/profile/user-profile?id=${userId}`)
}

const goToMatchHall = () => {
  navigateTo('/pages/match-hall/match-hall')
}

onMounted(() => {
  loadContacts()
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.friends-page {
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
    background: $success;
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

.search-section {
  padding: 0 $page-padding $spacing-sm;
}

.search-bar {
  background: $surface;
  border-radius: $radius-base;
  border: 1rpx solid $border-light;
  overflow: hidden;
  
  .search-input {
    width: 100%;
    padding: $spacing-sm $spacing-base;
    font-size: $font-size-base;
    color: $text-primary;
    box-sizing: border-box;
  }
  
  .search-placeholder {
    color: $text-placeholder;
  }
}

.friends-section {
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

.friends-list {
  .friend-item {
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
        background: $success;
      }
    }
    
    .item-main {
      padding: $spacing-base;
      display: flex;
      align-items: center;
    }
  }
}

.friend-avatar {
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
  background: $primary;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: $spacing-base;
  flex-shrink: 0;
  position: relative;
  overflow: hidden;
  
  .avatar-image {
    width: 100%;
    height: 100%;
    border-radius: 50%;
  }
  
  .avatar-letter {
    font-size: $font-size-lg;
    font-weight: $font-weight-semibold;
    color: $text-inverse;
  }
  
  .online-dot {
    position: absolute;
    bottom: 2rpx;
    right: 2rpx;
    width: 16rpx;
    height: 16rpx;
    background: $success;
    border-radius: 50%;
    border: 2rpx solid $surface;
  }
}

.friend-info {
  flex: 1;
  min-width: 0;
  
  .friend-name {
    display: block;
    font-size: $font-size-md;
    font-weight: $font-weight-medium;
    color: $text-primary;
    margin-bottom: $spacing-2xs;
  }
  
  .friend-detail {
    display: block;
    font-size: $font-size-sm;
    color: $text-tertiary;
    margin-bottom: $spacing-2xs;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
  
  .friend-time {
    display: block;
    font-size: $font-size-xs;
    color: $text-muted;
  }
}

.friend-actions {
  flex-shrink: 0;
  margin-left: $spacing-sm;
  
  .btn-chat {
    display: flex;
    align-items: center;
    justify-content: center;
    padding: $spacing-sm $spacing-lg;
    background: $success;
    border-radius: $radius-full;
    
    .btn-text {
      font-size: $font-size-sm;
      font-weight: $font-weight-medium;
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
