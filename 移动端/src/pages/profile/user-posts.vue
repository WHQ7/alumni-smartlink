<template>
  <view class="user-posts-page">
    <view class="page-header">
      <view class="header-decoration">
        <view class="deco-line-left"></view>
        <view class="deco-line-right"></view>
      </view>
      <view class="header-content">
        <text class="header-title">{{ pageTitle }}</text>
        <text class="header-sub">用户帖子</text>
      </view>
    </view>

    <scroll-view scroll-y class="content-scroll" @scrolltolower="loadMore">
      <view class="user-info-card" v-if="userInfo">
        <view class="card-decoration">
          <view class="deco-corner top-left"></view>
          <view class="deco-corner top-right"></view>
          <view class="deco-corner bottom-left"></view>
          <view class="deco-corner bottom-right"></view>
        </view>
        <view class="user-header">
          <image 
            v-if="userInfo.avatar" 
            :src="getAvatarUrl(userInfo.avatar)" 
            class="user-avatar avatar-image" 
            mode="aspectFill"
          />
          <view v-else class="user-avatar">
            <text class="avatar-letter">{{ (userInfo.username || 'U').charAt(0) }}</text>
            <view class="avatar-ring"></view>
          </view>
          <view class="user-info">
            <view class="user-name-row">
              <text class="user-name">{{ userInfo.nickname || userInfo.username || '未知用户' }}</text>
              <view class="verified-tag" v-if="userInfo.isVerified || userInfo.status === 'verified'">
                <text class="tag-text">已认证</text>
              </view>
            </view>
            <view class="user-meta">
              <text class="meta-text" v-if="userInfo.college">{{ userInfo.college }}</text>
              <text class="meta-dot" v-if="userInfo.college && userInfo.graduationYear">·</text>
              <text class="meta-text" v-if="userInfo.graduationYear">{{ userInfo.graduationYear }}届</text>
            </view>
          </view>
        </view>
        <view class="user-stats">
          <view class="stat-item">
            <text class="stat-value">{{ demandCount }}</text>
            <text class="stat-label">需求</text>
          </view>
          <view class="stat-divider"></view>
          <view class="stat-item">
            <text class="stat-value">{{ supplyCount }}</text>
            <text class="stat-label">供给</text>
          </view>
        </view>
      </view>

      <view class="filter-section">
        <view class="filter-tabs">
          <view 
            class="filter-tab" 
            :class="{ active: currentType === null }"
            @click="changeType(null)"
          >
            <text class="tab-text">全部</text>
          </view>
          <view 
            class="filter-tab" 
            :class="{ active: currentType === 'demand' }"
            @click="changeType('demand')"
          >
            <text class="tab-text">需求</text>
          </view>
          <view 
            class="filter-tab" 
            :class="{ active: currentType === 'supply' }"
            @click="changeType('supply')"
          >
            <text class="tab-text">供给</text>
          </view>
        </view>
      </view>

      <view v-if="loading && posts.length === 0" class="loading-block">
        <view class="loading-spinner"></view>
        <text class="loading-text">加载中...</text>
      </view>

      <view v-else-if="posts.length > 0" class="post-list">
        <view 
          class="post-item" 
          v-for="post in posts" 
          :key="post.id"
          @click="goToDetail(post)"
        >
          <view class="item-header">
            <view class="item-type" :class="post.type">
              <text class="type-text">{{ post.type === 'demand' ? '需求' : '供给' }}</text>
            </view>
            <view class="item-meta">
              <text class="meta-category">{{ post.category || '未分类' }}</text>
              <view class="meta-dot"></view>
              <text class="meta-time">{{ formatTime(post.createdAt) }}</text>
            </view>
          </view>
          <view class="item-body">
            <text class="item-title">{{ post.title }}</text>
            <text class="item-desc" v-if="post.description">{{ post.description }}</text>
          </view>
          <view class="item-footer">
            <text class="view-more">查看详情</text>
            <text class="action-char">></text>
          </view>
        </view>
      </view>

      <view v-else class="empty-block">
        <view class="empty-icon">
          <view class="icon-box"></view>
          <view class="icon-line"></view>
        </view>
        <text class="empty-title">暂无发布内容</text>
      </view>

      <view v-if="loading && posts.length > 0" class="loading-more">
        <text class="loading-more-text">加载更多...</text>
      </view>

      <view class="bottom-space"></view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getUserPostsByUserId } from '@/api/need.js'
import { formatRelativeTime } from '@/utils/format.js'
import { getAvatarUrl } from '@/utils/image.js'

const userId = ref(null)
const loading = ref(false)
const posts = ref([])
const currentPage = ref(0)
const pageSize = ref(10)
const total = ref(0)
const currentType = ref(null)
const userInfo = ref(null)
const demandCount = ref(0)
const supplyCount = ref(0)

const pageTitle = computed(() => {
  if (userInfo.value) {
    return `${userInfo.value.nickname || userInfo.value.username || '用户'}的帖子`
  }
  return '用户帖子'
})

const formatTime = (time) => {
  return formatRelativeTime(time)
}

const fetchUserInfo = async () => {
  if (!userId.value) return
  if (posts.value.length > 0 && posts.value[0].publisher) {
    userInfo.value = posts.value[0].publisher
  }
}

const fetchPosts = async (isLoadMore = false) => {
  if (!userId.value) return
  
  if (loading.value) return
  loading.value = true
  
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value
    }
    if (currentType.value) {
      params.type = currentType.value
    }
    
    const res = await getUserPostsByUserId(userId.value, params)
    if (res.code === 200 && res.data) {
      const list = res.data.list || []
      if (isLoadMore) {
        posts.value = [...posts.value, ...list]
      } else {
        posts.value = list
        total.value = res.data.total || 0
        
        if (!currentType.value) {
          demandCount.value = list.filter(p => p.type === 'demand').length
          supplyCount.value = list.filter(p => p.type === 'supply').length
        }
      }
    }
  } catch (error) {
  } finally {
    loading.value = false
  }
}

const changeType = (type) => {
  currentType.value = type
  currentPage.value = 0
  posts.value = []
  fetchPosts()
}

const loadMore = () => {
  if (posts.value.length < total.value) {
    currentPage.value++
    fetchPosts(true)
  }
}

const goToDetail = (post) => {
  uni.navigateTo({
    url: `/pages/match-hall/item-detail?id=${post.id}&type=${post.type === 'demand' ? 'need' : 'supply'}`
  })
}

onLoad((options) => {
  if (options.id) {
    userId.value = options.id
    fetchPosts().then(() => {
      fetchUserInfo()
    })
  }
  if (options.type) {
    currentType.value = options.type
  }
})
</script>

<style lang="scss" scoped>
.user-posts-page {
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

.user-info-card {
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
  margin-bottom: 24rpx;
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
  
  &.avatar-image {
    background-color: transparent;
  }
}

.avatar-letter {
  font-size: 36rpx;
  color: #FFFFFF;
  font-weight: 600;
}

.avatar-ring {
  position: absolute;
  top: -4rpx;
  left: -4rpx;
  right: -4rpx;
  bottom: -4rpx;
  border: 2rpx solid #B8860B;
  border-radius: 50%;
  opacity: 0.4;
}

.user-info {
  flex: 1;
  margin-left: 20rpx;
  display: flex;
  flex-direction: column;
}

.user-name-row {
  display: flex;
  align-items: center;
}

.user-name {
  font-size: 32rpx;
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
  display: flex;
  align-items: center;
}

.meta-text {
  font-size: 24rpx;
  color: #6B7280;
}

.meta-dot {
  margin: 0 8rpx;
  color: #9CA3AF;
}

.user-stats {
  display: flex;
  align-items: center;
  padding-top: 24rpx;
  border-top: 1rpx solid #F0EEE9;
}

.stat-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-value {
  font-size: 32rpx;
  font-weight: 600;
  color: #1E3A5F;
}

.stat-label {
  font-size: 24rpx;
  color: #6B7280;
  margin-top: 6rpx;
}

.stat-divider {
  width: 1rpx;
  height: 48rpx;
  background-color: #E8E6E1;
}

.filter-section {
  padding: 0 24rpx;
  margin-bottom: 24rpx;
}

.filter-tabs {
  display: flex;
  gap: 16rpx;
  background-color: #FFFFFF;
  padding: 12rpx;
  border-radius: 12rpx;
  border: 1rpx solid #F0EEE9;
}

.filter-tab {
  flex: 1;
  padding: 16rpx 24rpx;
  border-radius: 8rpx;
  text-align: center;
  
  &.active {
    background-color: #1E3A5F;
    
    .tab-text {
      color: #FFFFFF;
    }
  }
}

.tab-text {
  font-size: 26rpx;
  font-weight: 500;
  color: #4A5060;
}

.post-list {
  padding: 0 24rpx;
}

.post-item {
  display: flex;
  flex-direction: column;
  padding: 20rpx 24rpx;
  margin-bottom: 16rpx;
  background-color: #FFFFFF;
  border-radius: 12rpx;
  border: 1rpx solid #F0EEE9;
  
  &:active {
    background-color: #FAFAF8;
  }
}

.item-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12rpx;
}

.item-type {
  padding: 6rpx 12rpx;
  border-radius: 6rpx;
  
  &.demand {
    background-color: #EFF6FF;
    border: 1rpx solid #DBEAFE;
    
    .type-text { color: #1D4ED8; }
  }
  
  &.supply {
    background-color: #ECFDF5;
    border: 1rpx solid #D1FAE5;
    
    .type-text { color: #166534; }
  }
}

.type-text {
  font-size: 20rpx;
  font-weight: 600;
}

.item-body {
  flex: 1;
  min-width: 0;
}

.item-title {
  display: block;
  font-size: 28rpx;
  font-weight: 600;
  color: #1A1F2C;
  margin-bottom: 8rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-desc {
  display: -webkit-box;
  font-size: 24rpx;
  color: #6B7280;
  line-height: 1.5;
  overflow: hidden;
  text-overflow: ellipsis;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.item-meta {
  display: flex;
  align-items: center;
}

.meta-category {
  font-size: 20rpx;
  color: #6B7280;
}

.meta-dot {
  width: 4rpx;
  height: 4rpx;
  border-radius: 2rpx;
  background-color: #D4D1C9;
  margin: 0 10rpx;
}

.meta-time {
  font-size: 20rpx;
  color: #9CA3AF;
}

.item-footer {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  margin-top: 12rpx;
  padding-top: 12rpx;
  border-top: 1rpx solid #F0EEE9;
}

.view-more {
  font-size: 22rpx;
  color: #9CA3AF;
  margin-right: 8rpx;
}

.action-char {
  font-size: 22rpx;
  color: #C4C8D0;
}

.loading-block {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 80rpx 0;
}

.loading-spinner {
  width: 48rpx;
  height: 48rpx;
  border: 4rpx solid #E8E6E1;
  border-top-color: #1E3A5F;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
  margin-bottom: 20rpx;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.loading-text {
  font-size: 26rpx;
  color: #6B7280;
}

.loading-more {
  display: flex;
  justify-content: center;
  padding: 24rpx 0;
}

.loading-more-text {
  font-size: 24rpx;
  color: #9CA3AF;
}

.empty-block {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 80rpx 32rpx;
}

.empty-icon {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 24rpx;
}

.icon-box {
  width: 64rpx;
  height: 64rpx;
  border: 2rpx solid #E8E6E1;
  border-radius: 8rpx;
  margin-bottom: 16rpx;
}

.icon-line {
  width: 96rpx;
  height: 8rpx;
  border-radius: 4rpx;
  background-color: #E8E6E1;
}

.empty-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #1A1F2C;
}

.bottom-space {
  height: 48rpx;
}
</style>
