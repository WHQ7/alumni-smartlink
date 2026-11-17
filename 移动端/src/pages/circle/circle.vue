<template>
  <view class="circle-page">
    <view class="page-header">
      <view class="header-decoration">
        <view class="deco-line-left"></view>
        <view class="deco-line-right"></view>
      </view>
      <view class="header-content">
        <view class="header-main">
          <view class="title-block">
            <text class="title-text">校友圈</text>
            <text class="title-sub">校友圈</text>
          </view>
          <view class="header-action" @click="goToPublish">
            <view class="action-icon">
              <text class="icon-plus">+</text>
            </view>
            <text class="action-text">发布动态</text>
          </view>
        </view>
        <view class="header-stats">
          <view class="stat-item">
            <text class="stat-value">{{ posts.length }}</text>
            <text class="stat-label">动态</text>
          </view>
          <view class="stat-divider"></view>
          <view class="stat-item">
            <text class="stat-value">{{ totalLikes }}</text>
            <text class="stat-label">互动</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 可滑动好友列表 -->
    <view class="friends-section">
      <view class="friends-header">
        <text class="friends-title">校友动态</text>
        <text class="friends-count" v-if="friendsList.length > 0">{{ friendsList.length }}位校友</text>
      </view>
      <view class="friends-scroll-wrapper">
        <view 
          class="scroll-indicator scroll-left" 
          :class="{ visible: showLeftIndicator }"
          @click="scrollFriends('left')"
        >
          <text class="indicator-arrow">‹</text>
        </view>
        <scroll-view 
          scroll-x 
          class="friends-scroll"
          show-scrollbar="false"
          :scroll-left="friendsScrollLeft"
          @scroll="onFriendsScroll"
          :scroll-with-animation="true"
        >
          <view class="friends-list">
            <view
              class="friend-item all-friends"
              :class="{ active: selectedFriendId === 'all' }"
              @click="selectFriend('all')"
            >
              <view class="friend-avatar all-avatar">
                <text class="all-avatar-text">全</text>
              </view>
              <text class="friend-name">全部</text>
            </view>
            <view
              class="friend-item"
              v-for="friend in friendsList"
              :key="friend.id"
              :class="{ active: selectedFriendId === friend.id }"
              @click="selectFriend(friend.id)"
            >
              <image 
                v-if="friend.avatar" 
                :src="getImageUrl(friend.avatar)" 
                class="friend-avatar-image" 
                mode="aspectFill"
              />
              <view v-else class="friend-avatar">
                <text class="avatar-letter">{{ (friend.nickname || friend.username || 'U').charAt(0) }}</text>
              </view>
              <text class="friend-name">{{ truncateName(friend.nickname || friend.username) }}</text>
            </view>
          </view>
        </scroll-view>
        <view 
          class="scroll-indicator scroll-right" 
          :class="{ visible: showRightIndicator }"
          @click="scrollFriends('right')"
        >
          <text class="indicator-arrow">›</text>
        </view>
      </view>
      <view class="swipe-hint" v-if="friendsList.length > 4">
        <text class="hint-text">← 左右滑动查看更多 →</text>
      </view>
      <view class="current-view" v-if="selectedFriendId !== 'all'">
        <text class="current-view-text">当前查看: {{ getCurrentFriendName() }}</text>
        <text class="clear-filter" @click="selectFriend('all')">查看全部</text>
      </view>
    </view>

    <view class="my-posts-card" @click="goToMyCommunity">
      <view class="card-left">
        <view class="card-icon">
          <Icon name="my" size="24" color="#FFFFFF" />
        </view>
        <view class="card-info">
          <text class="card-title">我的动态</text>
          <text class="card-desc">查看我发布的所有动态</text>
        </view>
      </view>
      <view class="card-stats">
        <view class="card-stat">
          <text class="stat-num">{{ myStats.postCount }}</text>
          <text class="stat-label">发布</text>
        </view>
        <view class="card-stat">
          <text class="stat-num">{{ myStats.likeCount }}</text>
          <text class="stat-label">获赞</text>
        </view>
        <view class="card-arrow">
          <text class="arrow-text">›</text>
        </view>
      </view>
    </view>

    <scroll-view 
      scroll-y 
      class="content-scroll"
      @scrolltolower="loadMore"
      :refresher-enabled="true"
      :refresher-triggered="isRefreshing"
      @refresherrefresh="onRefresh"
    >
      <view v-if="loading && !posts.length" class="loading-state">
        <view class="loading-spinner"></view>
        <text class="loading-text">加载中</text>
      </view>

      <view v-else-if="filteredPosts.length" class="post-list">
        <view
          v-for="(post, index) in filteredPosts"
          :key="post.id"
          class="data-card"
          @click="goToPostDetail(post)"
        >
          <view class="card-main">
            <view class="card-header-row">
              <view class="card-type-tag">
                <text class="type-text">动态</text>
              </view>
              <text class="time-text">{{ formatTime(post.createdAt) }}</text>
            </view>

            <view class="post-header">
              <image 
                v-if="hasValidAvatar(post.userAvatar)" 
                :src="getAvatarUrl(post.userAvatar)" 
                class="user-avatar avatar-image" 
                mode="aspectFill"
              />
              <view v-else class="user-avatar">
                <text class="avatar-letter">{{ (post.userNickname || post.userName || 'U').charAt(0) }}</text>
              </view>
              <view class="user-info">
                <text class="user-name">{{ post.userNickname || post.userName || '匿名校友' }}</text>
                <text class="meta-from">{{ post.userTitle || '校友' }}</text>
              </view>
            </view>

            <view class="post-body">
              <text class="post-content">{{ post.content }}</text>
              <view class="post-images" v-if="post.images && post.images.length">
                <image
                  v-for="(img, imgIndex) in post.images.slice(0, 3)"
                  :key="imgIndex"
                  class="post-image"
                  :src="getImageUrl(img)"
                  mode="aspectFill"
                  @click.stop="previewImage(imgIndex, post.images)"
                />
                <view v-if="post.images.length > 3" class="image-more">
                  <text class="more-text">+{{ post.images.length - 3 }}</text>
                </view>
              </view>
            </view>

            <view class="card-footer-row">
              <view class="footer-left">
                <view class="action-btn" :class="{ active: post.isLiked }" @click.stop="handleLike(post)">
                  <Icon :name="post.isLiked ? 'like-filled' : 'like'" size="20" :color="post.isLiked ? '#B8860B' : '#6B7280'" />
                  <text class="btn-text">{{ post.likeCount || 0 }}</text>
                </view>
                <view class="action-btn" @click.stop="handleComment(post)">
                  <Icon name="comment" size="20" color="#6B7280" />
                  <text class="btn-text">{{ post.commentCount || 0 }}</text>
                </view>
              </view>
              <view class="footer-right">
                <view class="share-btn" @click.stop="handleShare(post)">
                  <Icon name="share" size="20" color="#6B7280" />
                </view>
              </view>
            </view>
          </view>
        </view>

        <view v-if="hasMore && selectedFriendId === 'all'" class="load-more" @click="loadMore">
          <view class="more-line"></view>
          <text class="more-text">加载更多</text>
          <view class="more-line"></view>
        </view>
        <view v-else-if="selectedFriendId !== 'all'" class="load-more">
          <text class="more-text">已显示该用户的全部动态</text>
        </view>
      </view>

      <view v-else class="empty-state">
        <view class="empty-icon">
          <view class="icon-circle"></view>
          <view class="icon-line"></view>
        </view>
        <text class="empty-title">暂无动态</text>
        <text class="empty-desc">成为第一个分享动态的校友吧</text>
        <view class="empty-action" @click="goToPublish">
          <text class="action-btn-text">发布动态</text>
        </view>
      </view>

      <view class="bottom-space"></view>
    </scroll-view>
    
    <CustomTabBar />
  </view>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { navigateTo } from '@/utils/router.js'
import * as communityApi from '@/api/community.js'
import * as contactApi from '@/api/contact.js'
import { useAuthStore } from '@/stores/auth.js'
import { getImageUrl, getAvatarUrl } from '@/utils/image.js'
import CustomTabBar from '@/custom-tab-bar/index.vue'
import Icon from '@/components/common/Icon.vue'

const authStore = useAuthStore()
const posts = ref([])
const loading = ref(false)
const isRefreshing = ref(false)
const hasMore = ref(true)
const page = ref(0)
const initialized = ref(false)

const myStats = reactive({
  postCount: 0,
  likeCount: 0
})

const friendsList = ref([])
const selectedFriendId = ref('all')
const friendsScrollLeft = ref(0)
const showLeftIndicator = ref(false)
const showRightIndicator = ref(true)

const hasValidAvatar = (avatar) => {
  return avatar && avatar !== '/default-avatar.png'
}

const totalLikes = computed(() => {
  return posts.value.reduce((sum, post) => sum + (post.likeCount || 0), 0)
})

const filteredPosts = computed(() => {
  if (selectedFriendId.value === 'all') {
    return posts.value
  }
  return posts.value.filter(post => String(post.userId) === String(selectedFriendId.value))
})

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date
  const minutes = Math.floor(diff / 60000)
  const hours = Math.floor(diff / 3600000)
  const days = Math.floor(diff / 86400000)
  
  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  if (hours < 24) return `${hours}小时前`
  if (days < 7) return `${days}天前`
  return `${date.getMonth() + 1}月${date.getDate()}日`
}

const truncateName = (name) => {
  if (!name) return '校友'
  if (name.length <= 4) return name
  return name.substring(0, 4) + '..'
}

const selectFriend = (friendId) => {
  selectedFriendId.value = friendId
}

const getCurrentFriendName = () => {
  if (selectedFriendId.value === 'all') return '全部动态'
  const friend = friendsList.value.find(f => String(f.id) === String(selectedFriendId.value))
  return friend ? (friend.nickname || friend.username) : '未知用户'
}

const onFriendsScroll = (e) => {
  friendsScrollLeft.value = e.detail.scrollLeft
  const scrollLeft = e.detail.scrollLeft
  const scrollWidth = e.detail.scrollWidth
  const clientWidth = e.detail.clientWidth
  
  showLeftIndicator.value = scrollLeft > 10
  showRightIndicator.value = scrollLeft + clientWidth < scrollWidth - 10
}

const scrollFriends = (direction) => {
  const scrollAmount = 200
  if (direction === 'left') {
    friendsScrollLeft.value = Math.max(0, friendsScrollLeft.value - scrollAmount)
  } else {
    friendsScrollLeft.value += scrollAmount
  }
}

const extractFriendsFromPosts = () => {
  const friendMap = new Map()
  
  for (const post of posts.value) {
    if (post.userId && !friendMap.has(String(post.userId))) {
      friendMap.set(String(post.userId), {
        id: post.userId,
        username: post.userName || '校友',
        nickname: post.userNickname || post.userName || '校友',
        avatar: post.userAvatar || ''
      })
    }
  }
  
  friendsList.value = Array.from(friendMap.values()).slice(0, 20)
}

const loadFriends = async () => {
  if (!authStore.isLoggedIn) return
  
  try {
    const res = await contactApi.getContacts()
    if (res.code === 200 && res.data) {
      const contacts = res.data || []
      // 将联系人转换为好友列表格式
      const contactFriends = contacts.map(contact => ({
        id: contact.contactId,
        username: contact.contactName,
        nickname: contact.contactName,
        avatar: contact.contactAvatar || ''
      }))
      
      // 合并从动态中提取的好友和联系人
      const existingIds = new Set(friendsList.value.map(f => String(f.id)))
      for (const friend of contactFriends) {
        if (!existingIds.has(String(friend.id))) {
          friendsList.value.push(friend)
        }
      }
    }
  } catch (error) {
  }
}

const loadPosts = async (isRefresh = false) => {
  if (loading.value) return
  
  loading.value = true
  try {
    const res = await communityApi.getPosts({ 
      page: isRefresh ? 0 : page.value, 
      size: 20 
    })
    if (res.code === 200 && res.data) {
      const list = res.data.list || res.data.content || []
      if (isRefresh) {
        posts.value = list
        page.value = 0
      } else {
        posts.value = [...posts.value, ...list]
      }
      hasMore.value = list.length >= 20
      if (list.length) page.value++
      
      // 提取好友列表
      extractFriendsFromPosts()
    }
  } catch (error) {
  } finally {
    loading.value = false
    isRefreshing.value = false
  }
}

const onRefresh = () => {
  isRefreshing.value = true
  loadPosts(true)
  loadFriends()
}

const loadMore = () => {
  if (!loading.value && hasMore.value && selectedFriendId.value === 'all') {
    loadPosts()
  }
}

const goToPublish = () => {
  navigateTo('/pages/circle/publish-post')
}

const goToMyCommunity = () => {
  if (!authStore.isLoggedIn) {
    uni.showToast({ title: '请先登录', icon: 'none' })
    return
  }
  navigateTo('/pages/profile/my-community')
}

const fetchMyStats = async () => {
  if (!authStore.isLoggedIn) return
  
  try {
    const res = await communityApi.getMyPosts({ page: 0, size: 100 })
    if (res.code === 200 && res.data) {
      const posts = res.data.list || res.data || []
      myStats.postCount = posts.length || 0
      myStats.likeCount = posts.reduce((sum, post) => sum + (post.likeCount || 0), 0)
    }
  } catch (error) {
  }
}

const goToPostDetail = (post) => {
  navigateTo('/pages/circle/post-detail', { id: post.id })
}

const handleLike = async (post) => {
  try {
    await communityApi.toggleLike(post.id)
    post.isLiked = !post.isLiked
    post.likeCount = post.isLiked ? post.likeCount + 1 : post.likeCount - 1
  } catch (error) {
    uni.showToast({ title: error.message || '操作失败', icon: 'none' })
  }
}

const handleComment = (post) => {
  goToPostDetail(post)
}

const handleShare = (post) => {
  uni.showToast({ title: '分享功能开发中', icon: 'none' })
}

const previewImage = (index, images) => {
  const fullUrls = images.map(img => getImageUrl(img))
  uni.previewImage({
    urls: fullUrls,
    current: index
  })
}

onMounted(() => {
  loadPosts()
  fetchMyStats()
  loadFriends()
  initialized.value = true
})

onShow(() => {
  if (initialized.value) {
    loadPosts(true)
    fetchMyStats()
    loadFriends()
  }
})
</script>

<style lang="scss" scoped>
.circle-page {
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
}

.header-main {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20rpx;
}

.title-block {
  display: flex;
  flex-direction: column;
}

.title-text {
  font-family: 'Noto Serif SC', serif;
  font-size: 40rpx;
  font-weight: 600;
  color: #1A1F2C;
  letter-spacing: 2rpx;
}

.title-sub {
  font-size: 22rpx;
  color: #9CA3AF;
  letter-spacing: 1rpx;
  margin-top: 4rpx;
}

.header-action {
  display: flex;
  align-items: center;
  padding: 16rpx 28rpx;
  background-color: #1E3A5F;
  border-radius: 8rpx;
  
  &:active {
    background-color: #152A45;
  }
}

.action-icon {
  width: 32rpx;
  height: 32rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 8rpx;
}

.icon-plus {
  font-size: 28rpx;
  color: #FFFFFF;
  font-weight: 300;
}

.action-text {
  font-size: 26rpx;
  color: #FFFFFF;
  font-weight: 500;
}

.header-stats {
  display: flex;
  align-items: center;
  padding: 16rpx 0;
  border-top: 1rpx solid #F0EEE9;
}

.stat-item {
  display: flex;
  align-items: baseline;
}

.stat-value {
  font-size: 32rpx;
  font-weight: 600;
  color: #1E3A5F;
  margin-right: 8rpx;
}

.stat-label {
  font-size: 24rpx;
  color: #6B7280;
}

.stat-divider {
  width: 1rpx;
  height: 24rpx;
  background-color: #E8E6E1;
  margin: 0 32rpx;
}

// 好友列表样式
.friends-section {
  background-color: #FFFFFF;
  margin: 16rpx 24rpx;
  padding: 20rpx 24rpx;
  border-radius: 12rpx;
  border: 1rpx solid #F0EEE9;
  box-shadow: 0 2rpx 12rpx rgba(26, 31, 44, 0.04);
}

.friends-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16rpx;
}

.friends-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #1E3A5F;
}

.friends-count {
  font-size: 22rpx;
  color: #9CA3AF;
}

.friends-scroll {
  width: 100%;
  white-space: nowrap;
}

.friends-scroll-wrapper {
  position: relative;
  width: 100%;
}

.scroll-indicator {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  width: 48rpx;
  height: 48rpx;
  background: linear-gradient(135deg, rgba(30, 58, 95, 0.9) 0%, rgba(45, 74, 111, 0.9) 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 10;
  opacity: 0;
  transition: opacity 0.3s ease;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.15);
  
  &.visible {
    opacity: 1;
  }
  
  &:active {
    transform: translateY(-50%) scale(0.95);
  }
  
  &.scroll-left {
    left: 0;
  }
  
  &.scroll-right {
    right: 0;
  }
}

.indicator-arrow {
  font-size: 32rpx;
  color: #FFFFFF;
  font-weight: 300;
  line-height: 1;
}

.swipe-hint {
  text-align: center;
  margin-top: 12rpx;
  padding: 8rpx 0;
}

.hint-text {
  font-size: 20rpx;
  color: #9CA3AF;
  letter-spacing: 1rpx;
}

.friends-list {
  display: flex;
  flex-direction: row;
  padding: 8rpx 0;
}

.friend-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-right: 24rpx;
  padding: 12rpx 8rpx;
  border-radius: 12rpx;
  transition: all 0.3s;
  flex-shrink: 0;
  min-width: 100rpx;
  
  &:active {
    background-color: #F5F3EE;
  }
  
  &.active {
    background-color: rgba(184, 134, 11, 0.1);
    
    .friend-avatar,
    .all-avatar,
    .friend-avatar-image {
      box-shadow: 0 0 0 3rpx #B8860B;
    }
    
    .friend-name {
      color: #B8860B;
      font-weight: 600;
    }
  }
}

.friend-avatar {
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #1E3A5F 0%, #2D4A6F 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 8rpx;
}

.friend-avatar-image {
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
  margin-bottom: 8rpx;
  border: 2rpx solid #E8E6E1;
}

.all-avatar {
  background: linear-gradient(135deg, #B8860B 0%, #D4A84B 100%);
}

.all-avatar-text {
  font-size: 32rpx;
  color: #FFFFFF;
  font-weight: 600;
}

.avatar-letter {
  font-size: 28rpx;
  font-weight: 600;
  color: #FFFFFF;
}

.friend-name {
  font-size: 22rpx;
  color: #6B7280;
  text-align: center;
  max-width: 100rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.current-view {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 16rpx;
  padding-top: 16rpx;
  border-top: 1rpx solid #F0EEE9;
}

.current-view-text {
  font-size: 24rpx;
  color: #6B7280;
}

.clear-filter {
  font-size: 24rpx;
  color: #B8860B;
  font-weight: 500;
  
  &:active {
    opacity: 0.7;
  }
}

.my-posts-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: 0 24rpx 16rpx;
  padding: 24rpx;
  background-color: #FFFFFF;
  border-radius: 12rpx;
  border: 1rpx solid #F0EEE9;
  box-shadow: 0 2rpx 12rpx rgba(26, 31, 44, 0.04);
  
  &:active {
    background-color: #FAFAF8;
  }
}

.card-left {
  display: flex;
  align-items: center;
}

.card-icon {
  width: 64rpx;
  height: 64rpx;
  border-radius: 12rpx;
  background: linear-gradient(135deg, #1E3A5F 0%, #2D4A6F 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20rpx;
}

.icon-text {
  font-size: 28rpx;
  color: #FFFFFF;
  font-weight: 600;
}

.card-info {
  display: flex;
  flex-direction: column;
}

.card-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #1A1F2C;
}

.card-desc {
  font-size: 22rpx;
  color: #9CA3AF;
  margin-top: 4rpx;
}

.card-stats {
  display: flex;
  align-items: center;
}

.card-stat {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-right: 24rpx;
  
  .stat-num {
    font-size: 32rpx;
    font-weight: 600;
    color: #1E3A5F;
  }
  
  .stat-label {
    font-size: 20rpx;
    color: #9CA3AF;
    margin-top: 2rpx;
  }
}

.card-arrow {
  width: 40rpx;
  height: 40rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.arrow-text {
  font-size: 36rpx;
  color: #9CA3AF;
  font-weight: 300;
}

.content-scroll {
  flex: 1;
  height: 0;
}

.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 120rpx 0;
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

.post-list {
  padding: 16rpx 24rpx;
}

.data-card {
  background-color: #FFFFFF;
  border-radius: 16rpx;
  overflow: hidden;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.04);
  margin: 0 auto 20rpx;
  width: calc(100% - 48rpx);
  max-width: calc(100% - 48rpx);
  box-sizing: border-box;
  border-left: 6rpx solid #B8860B;

  &:active {
    opacity: 0.9;
  }

  .card-main {
    padding: 24rpx;
  }
}

.card-header-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16rpx;
}

.card-type-tag {
  padding: 6rpx 14rpx;
  border-radius: 6rpx;
  background-color: #FFFBEB;
  border: 1rpx solid #FEF3C7;

  .type-text {
    font-size: 22rpx;
    font-weight: 600;
    color: #B45309;
  }
}

.time-text {
  font-size: 22rpx;
  color: #9CA3AF;
}

.post-header {
  display: flex;
  align-items: center;
  margin-bottom: 16rpx;
}

.user-avatar {
  width: 44rpx;
  height: 44rpx;
  border-radius: 50%;
  background-color: #1E3A5F;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12rpx;
  
  &.avatar-image {
    background-color: transparent;
  }
}

.avatar-letter {
  font-size: 22rpx;
  font-weight: 600;
  color: #FFFFFF;
}

.user-info {
  display: flex;
  flex-direction: column;
}

.user-name {
  font-size: 28rpx;
  font-weight: 600;
  color: #1A1F2C;
}

.meta-from {
  font-size: 22rpx;
  color: #6B7280;
  margin-top: 4rpx;
}

.post-body {
  margin-bottom: 16rpx;
}

.post-content {
  font-size: 28rpx;
  color: #1A1F2C;
  line-height: 1.7;
  letter-spacing: 0.5rpx;
}

.post-images {
  display: flex;
  flex-wrap: wrap;
  margin-top: 16rpx;
  margin-left: -8rpx;
}

.post-image {
  width: 180rpx;
  height: 180rpx;
  margin-left: 8rpx;
  margin-bottom: 8rpx;
  border-radius: 8rpx;
  border: 1rpx solid #E8E6E1;
}

.image-more {
  width: 180rpx;
  height: 180rpx;
  margin-left: 8rpx;
  margin-bottom: 8rpx;
  border-radius: 8rpx;
  background-color: rgba(30, 58, 95, 0.6);
  display: flex;
  align-items: center;
  justify-content: center;
}

.more-text {
  font-size: 32rpx;
  color: #FFFFFF;
  font-weight: 500;
}

.card-footer-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 16rpx;
  border-top: 1rpx solid #F3F4F6;
}

.footer-left {
  display: flex;
  align-items: center;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 12rpx 20rpx;
  border-radius: 6rpx;
  background-color: #F5F3EE;
  margin-right: 16rpx;

  &:active {
    background-color: #EDEAE3;
  }

  &.active {
    background-color: rgba(184, 134, 11, 0.1);

    .btn-icon {
      color: #B8860B;
    }

    .btn-text {
      color: #B8860B;
    }
  }
}

.btn-icon {
  font-size: 26rpx;
  color: #6B7280;
  margin-right: 8rpx;
  font-weight: 500;
}

.btn-text {
  font-size: 24rpx;
  color: #6B7280;
}

.footer-right {
  display: flex;
  align-items: center;
}

.share-btn {
  width: 56rpx;
  height: 56rpx;
  border-radius: 50%;
  background-color: #F5F3EE;
  display: flex;
  align-items: center;
  justify-content: center;

  &:active {
    background-color: #EDEAE3;
  }
}

.share-icon {
  font-size: 24rpx;
  color: #6B7280;
  font-weight: 500;
}

.load-more {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 32rpx 0;
}

.more-line {
  width: 60rpx;
  height: 1rpx;
  background-color: #E8E6E1;
}

.more-text {
  font-size: 26rpx;
  color: #9CA3AF;
  margin: 0 20rpx;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 120rpx 48rpx;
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
  margin-bottom: 40rpx;
}

.empty-action {
  padding: 20rpx 48rpx;
  background-color: #1E3A5F;
  border-radius: 8rpx;
  
  &:active {
    background-color: #152A45;
  }
}

.action-btn-text {
  font-size: 28rpx;
  color: #FFFFFF;
  font-weight: 500;
}

.bottom-space {
  height: 40rpx;
}
</style>
