<template>
  <view class="messages-page">
    <view class="page-header">
      <view class="header-decoration">
        <view class="deco-line-left"></view>
        <view class="deco-line-right"></view>
      </view>
      <view class="header-content">
        <text class="header-title">消息中心</text>
        <text class="header-sub">消息中心</text>
      </view>
    </view>

    <view class="tab-bar">
      <view 
        class="tab-item" 
        :class="{ active: activeTab === 'conversations' }"
        @click="activeTab = 'conversations'"
      >
        <text class="tab-text">会话</text>
        <view class="tab-badge" v-if="totalUnread > 0">
          <text class="badge-text">{{ totalUnread > 99 ? '99+' : totalUnread }}</text>
        </view>
      </view>
      <view 
        class="tab-item" 
        :class="{ active: activeTab === 'friends' }"
        @click="switchToFriends"
      >
        <text class="tab-text">好友</text>
        <view class="tab-badge friends-badge" v-if="friends.length > 0">
          <text class="badge-text">{{ friends.length }}</text>
        </view>
      </view>
    </view>

    <scroll-view 
      scroll-y 
      class="content-scroll"
      :refresher-enabled="true"
      :refresher-triggered="isRefreshing"
      @refresherrefresh="onRefresh"
      @scrolltolower="loadMore"
    >
      <view v-if="activeTab === 'conversations'">
        <view class="intro-section" v-if="conversations.length">
          <view class="intro-card">
            <view class="intro-icon">
              <text class="icon-letter">M</text>
            </view>
            <view class="intro-content">
              <text class="intro-title">会话列表</text>
              <text class="intro-desc">与校友保持联系，把握合作机会</text>
            </view>
            <view class="unread-total" v-if="totalUnread > 0">
              <text class="unread-num">{{ totalUnread }}</text>
              <text class="unread-label">未读</text>
            </view>
          </view>
        </view>

        <view class="message-section" v-if="conversations.length">
          <view class="section-header">
            <view class="header-line"></view>
            <text class="header-title">最近会话</text>
          </view>

          <view class="message-list">
            <view 
              class="message-item" 
              v-for="(conv, index) in conversations" 
              :key="conv.id"
              :style="{ animationDelay: index * 0.05 + 's' }"
              @click="goToChat(conv)"
            >
              <view class="item-decoration">
                <view class="deco-corner top-left"></view>
                <view class="deco-corner top-right"></view>
              </view>

              <view class="item-main">
                <view class="avatar-section">
                  <view class="user-avatar">
                    <image 
                      v-if="conv.otherUserAvatar" 
                      :src="getAvatarUrl(conv.otherUserAvatar)" 
                      class="avatar-image" 
                      mode="aspectFill"
                    />
                    <text v-else class="avatar-letter">{{ (conv.otherUserName || 'U').charAt(0) }}</text>
                    <view class="avatar-ring"></view>
                  </view>
                  <view class="unread-dot" v-if="conv.unreadCount > 0"></view>
                </view>

                <view class="content-section">
                  <view class="content-header">
                    <text class="user-name">{{ conv.otherUserName || '用户' }}</text>
                    <text class="message-time">{{ formatTime(conv.lastMessageTime) }}</text>
                  </view>
                  <view class="content-body">
                    <text class="message-preview">{{ conv.lastMessage || '暂无消息' }}</text>
                    <view class="unread-badge" v-if="conv.unreadCount > 0">
                      <text class="badge-text">{{ conv.unreadCount > 99 ? '99+' : conv.unreadCount }}</text>
                    </view>
                  </view>
                </view>

                <view class="action-section">
                  <text class="action-arrow">></text>
                </view>
              </view>
            </view>
          </view>
        </view>

        <view class="empty-section" v-if="conversations.length === 0">
          <view class="empty-card">
            <view class="empty-icon">
              <view class="icon-circle"></view>
              <view class="icon-line-left"></view>
              <view class="icon-line-right"></view>
            </view>
            <text class="empty-title">暂无会话</text>
            <text class="empty-desc">与其他校友互动后，消息将显示在这里</text>
            <view class="empty-action" @click="goToMatchHall">
              <text class="action-text">去匹配大厅看看</text>
              <text class="action-arrow">></text>
            </view>
          </view>
        </view>
      </view>

      <view v-if="activeTab === 'friends'">
        <view class="search-section" v-if="friends.length > 0">
          <view class="search-bar">
            <input 
              class="search-input" 
              v-model="searchKeyword" 
              placeholder="搜索好友..." 
              placeholder-class="search-placeholder"
            />
          </view>
        </view>

        <view class="friends-section" v-if="filteredFriends.length > 0">
          <view class="section-header">
            <view class="header-line friends-line"></view>
            <text class="header-title">全部好友</text>
            <text class="header-count">{{ friends.length }}位</text>
          </view>

          <view class="friends-list">
            <view 
              class="friend-item" 
              v-for="(contact, index) in filteredFriends" 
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

        <view class="empty-section" v-if="friends.length === 0 && !friendsLoading">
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

        <view class="empty-section" v-if="filteredFriends.length === 0 && friends.length > 0 && searchKeyword">
          <view class="empty-card">
            <text class="empty-title">未找到匹配的好友</text>
            <text class="empty-desc">试试其他关键词</text>
          </view>
        </view>
      </view>

      <view class="bottom-space"></view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useMessageStore } from '@/stores/message.js'
import { navigateTo } from '@/utils/router.js'
import { formatRelativeTime } from '@/utils/format.js'
import * as contactApi from '@/api/contact.js'
import * as messageApi from '@/api/message.js'
import { getAvatarUrl } from '@/utils/image.js'

const messageStore = useMessageStore()

const activeTab = ref('conversations')
const friends = ref([])
const friendsLoading = ref(false)
const searchKeyword = ref('')
const isRefreshing = ref(false)
const hasMore = ref(true)
const currentPage = ref(0)
const pageSize = 20
let friendsLoaded = false

const conversations = computed(() => messageStore.conversations)

const totalUnread = computed(() => {
  return conversations.value.reduce((sum, conv) => sum + (conv.unreadCount || 0), 0)
})

const filteredFriends = computed(() => {
  if (!searchKeyword.value) return friends.value
  const keyword = searchKeyword.value.toLowerCase()
  return friends.value.filter(c =>
    c.contactName?.toLowerCase().includes(keyword) ||
    c.company?.toLowerCase().includes(keyword) ||
    c.college?.toLowerCase().includes(keyword) ||
    c.major?.toLowerCase().includes(keyword)
  )
})

const switchToFriends = async () => {
  activeTab.value = 'friends'
  if (!friendsLoaded) {
    await loadFriends()
  }
}

const loadFriends = async () => {
  friendsLoading.value = true
  try {
    const res = await contactApi.getContacts()
    if (res.code === 200 && res.data) {
      friends.value = res.data || []
    }
    friendsLoaded = true
  } catch (error) {
  } finally {
    friendsLoading.value = false
  }
}

const formatTime = (time) => formatRelativeTime(time)

const goToChat = (conv) => {
  navigateTo('/pages/profile/chat-detail', { 
    conversationId: conv.id,
    userId: conv.otherUserId,
    userName: conv.otherUserName
  })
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

const onRefresh = async () => {
  isRefreshing.value = true
  currentPage.value = 0
  hasMore.value = true
  await messageStore.fetchConversations()
  isRefreshing.value = false
}

const loadMore = async () => {
  if (!hasMore.value) return
  currentPage.value++
  // 这里可以根据需要实现分页加载
  // 目前消息列表是一次性加载，所以设置 hasMore 为 false
  hasMore.value = false
}

onMounted(() => {
  messageStore.fetchConversations()
})

onShow(() => {
  messageStore.fetchConversations()
  messageStore.fetchUnreadCount()
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.messages-page {
  min-height: 100vh;
  background-color: $background;
}

.page-header {
  position: relative;
  padding: $spacing-xl $page-padding;
  background: linear-gradient(180deg, $surface 0%, $bg-level-2 100%);
  
  .header-decoration {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 4rpx;
    display: flex;
    justify-content: space-between;
    padding: 0 $spacing-2xl;
    
    .deco-line-left,
    .deco-line-right {
      width: 80rpx;
      height: 4rpx;
      background: $gold;
    }
  }
  
  .header-content {
    text-align: center;
    
    .header-title {
      display: block;
      font-family: $font-family-serif;
      font-size: $font-size-xxl;
      font-weight: $font-weight-semibold;
      color: $text-primary;
      letter-spacing: 4rpx;
    }
    
    .header-sub {
      display: block;
      font-size: $font-size-sm;
      color: $text-muted;
      margin-top: $spacing-xs;
      letter-spacing: 2rpx;
    }
  }
}

.tab-bar {
  display: flex;
  margin: 0 $page-padding $spacing-md;
  background: $surface;
  border-radius: $radius-md;
  padding: 6rpx;
  box-shadow: $shadow-xs;
  
  .tab-item {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: $spacing-sm 0;
    border-radius: $radius-base;
    transition: all 0.2s ease;
    position: relative;
    
    .tab-text {
      font-size: $font-size-base;
      font-weight: $font-weight-medium;
      color: $text-secondary;
    }
    
    .tab-badge {
      margin-left: $spacing-xs;
      min-width: 32rpx;
      height: 32rpx;
      background: $error;
      border-radius: $radius-full;
      display: flex;
      align-items: center;
      justify-content: center;
      padding: 0 $spacing-xs;
      
      .badge-text {
        font-size: $font-size-xs;
        font-weight: $font-weight-medium;
        color: $text-inverse;
      }
    }
    
    .friends-badge {
      background: $success;
    }
    
    &.active {
      background: $primary;
      
      .tab-text {
        color: $text-inverse;
      }
      
      .tab-badge {
        background: rgba(255, 255, 255, 0.3);
      }
    }
  }
}

.content-scroll {
  height: calc(100vh - 300rpx);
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
  
  .unread-total {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: $spacing-sm $spacing-base;
    background: $gold-surface;
    border-radius: $radius-base;
    
    .unread-num {
      font-size: $font-size-lg;
      font-weight: $font-weight-bold;
      color: $gold-dark;
    }
    
    .unread-label {
      font-size: $font-size-xs;
      color: $gold;
    }
  }
}

.message-section {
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
    
    &.friends-line {
      background: $success;
    }
  }
  
  .header-title {
    font-size: $font-size-base;
    font-weight: $font-weight-medium;
    color: $text-secondary;
  }
  
  .header-count {
    font-size: $font-size-xs;
    color: $text-muted;
    margin-left: $spacing-xs;
  }
}

.message-list {
  .message-item {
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
      display: flex;
      align-items: center;
      padding: $spacing-base;
    }
  }
}

.avatar-section {
  position: relative;
  margin-right: $spacing-base;
  
  .user-avatar {
    width: 88rpx;
    height: 88rpx;
    background: linear-gradient(135deg, $primary-light 0%, $primary 100%);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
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
    
    .avatar-ring {
      position: absolute;
      top: -4rpx;
      left: -4rpx;
      right: -4rpx;
      bottom: -4rpx;
      border: 2rpx solid $gold;
      border-radius: 50%;
      opacity: 0;
      transition: opacity $transition-base;
    }
  }
  
  .unread-dot {
    position: absolute;
    top: 0;
    right: 0;
    width: 16rpx;
    height: 16rpx;
    background: $error;
    border-radius: 50%;
    border: 2rpx solid $surface;
  }
}

.content-section {
  flex: 1;
  overflow: hidden;
  
  .content-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: $spacing-xs;
    
    .user-name {
      font-size: $font-size-md;
      font-weight: $font-weight-medium;
      color: $text-primary;
    }
    
    .message-time {
      font-size: $font-size-xs;
      color: $text-muted;
    }
  }
  
  .content-body {
    display: flex;
    align-items: center;
    
    .message-preview {
      flex: 1;
      font-size: $font-size-sm;
      color: $text-tertiary;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
    
    .unread-badge {
      margin-left: $spacing-sm;
      min-width: 36rpx;
      height: 36rpx;
      background: $error;
      border-radius: $radius-full;
      display: flex;
      align-items: center;
      justify-content: center;
      padding: 0 $spacing-xs;
      
      .badge-text {
        font-size: $font-size-xs;
        font-weight: $font-weight-medium;
        color: $text-inverse;
      }
    }
  }
}

.action-section {
  margin-left: $spacing-sm;
  
  .action-arrow {
    font-size: $font-size-md;
    color: $text-muted;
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
    
    &:active {
      transform: scale(0.98);
    }
  }
}

.friend-avatar {
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
  background: $success;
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
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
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
    background: $primary;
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
    
    .icon-line-left,
    .icon-line-right {
      position: absolute;
      top: 50%;
      width: 40rpx;
      height: 4rpx;
      background: $border;
    }
    
    .icon-line-left {
      left: -20rpx;
      transform: translateY(-50%) rotate(-45deg);
    }
    
    .icon-line-right {
      right: -20rpx;
      transform: translateY(-50%) rotate(45deg);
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
