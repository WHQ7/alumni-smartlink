<template>
  <view class="index-page">
    <view class="top-header">
      <view class="header-brand">
        <text class="brand-name">校友智联</text>
      </view>
      <view class="header-search" @click="goToMatchHallWithSearch">
        <Icon name="search" size="32" color="#6B7280" />
        <text class="search-placeholder">搜索需求或供给...</text>
      </view>
      <view class="header-action" @click="goToMessages">
        <Icon name="message" size="36" color="#1E3A5F" />
        <view class="action-badge" v-if="unreadCount > 0">
          <text class="badge-num">{{ unreadCount > 9 ? '9+' : unreadCount }}</text>
        </view>
      </view>
    </view>

    <scroll-view scroll-x class="nav-scroll" show-scrollbar="false">
      <view class="nav-scroll-content">
        <view class="nav-scroll-item" @click="goToMatchHall">
          <view class="nav-scroll-icon hall">
            <Icon name="match" size="36" color="#3B82F6" />
          </view>
          <text class="nav-scroll-label">匹配大厅</text>
        </view>
        <view class="nav-scroll-item" @click="goToCircle">
          <view class="nav-scroll-icon circle">
            <Icon name="circle" size="36" color="#3B82F6" />
          </view>
          <text class="nav-scroll-label">校友圈</text>
        </view>
        <view class="nav-scroll-item" @click="goToAutoMatch">
          <view class="nav-scroll-icon automatch">
            <Icon name="search" size="36" color="#3B82F6" />
          </view>
          <text class="nav-scroll-label">关键词匹配</text>
        </view>
        <view class="nav-scroll-item" @click="goToContactHistory">
          <view class="nav-scroll-icon record">
            <Icon name="history" size="36" color="#B45309" />
          </view>
          <text class="nav-scroll-label">联系记录</text>
        </view>
        <view class="nav-scroll-item" @click="goToMyCommunity">
          <view class="nav-scroll-icon community">
            <Icon name="circle" size="36" color="#3B82F6" />
          </view>
          <text class="nav-scroll-label">我的动态</text>
        </view>
        <view class="nav-scroll-item" @click="goToPreferences">
          <view class="nav-scroll-icon pref">
            <Icon name="settings" size="36" color="#6B7280" />
          </view>
          <text class="nav-scroll-label">偏好设置</text>
        </view>
        <view class="nav-scroll-item" @click="goToSmartMatch">
          <view class="nav-scroll-icon smart">
            <Icon name="ai" size="36" color="#2D7D46" />
          </view>
          <text class="nav-scroll-label">智能匹配</text>
        </view>
        <view class="nav-scroll-item" @click="goToProfile">
          <view class="nav-scroll-icon user">
            <Icon name="profile" size="36" color="#166534" />
          </view>
          <text class="nav-scroll-label">个人中心</text>
        </view>
      </view>
    </scroll-view>

    <scroll-view scroll-y class="main-scroll">
      <view class="hero-section">
        <view class="hero-decoration">
          <view class="deco-line"></view>
          <view class="deco-corner top-left"></view>
          <view class="deco-corner top-right"></view>
          <view class="deco-corner bottom-left"></view>
          <view class="deco-corner bottom-right"></view>
        </view>
        <view class="hero-content">
          <view class="welcome-block">
            <view class="user-avatar">
              <image v-if="userInfo?.avatar" class="avatar-image" :src="getAvatarUrl(userInfo.avatar)" mode="aspectFill" />
              <text v-else class="avatar-letter">{{ avatarText }}</text>
              <view class="avatar-ring"></view>
            </view>
            <view class="welcome-text">
              <text class="greeting">{{ greetingText }}</text>
              <text class="user-name">{{ userName || '校友' }}</text>
            </view>
          </view>
          
          <view class="action-buttons">
            <view class="action-btn need" @click="goToPublish('need')">
              <view class="btn-icon">
                <Icon name="need" size="32" color="#FFFFFF" />
              </view>
              <text class="btn-text">发布需求</text>
            </view>
            <view class="action-btn supply" @click="goToPublish('supply')">
              <view class="btn-icon">
                <Icon name="supply" size="32" color="#FFFFFF" />
              </view>
              <text class="btn-text">发布供给</text>
            </view>
          </view>
          
          <view class="stats-panel">
            <view class="stat-item" @click="goToMyPosts('need')">
              <view class="stat-number">
                <text class="number-value">{{ myNeedsCount }}</text>
                <view class="stat-indicator need"></view>
              </view>
              <text class="stat-label">我的需求</text>
            </view>
            <view class="stat-divider"></view>
            <view class="stat-item" @click="goToMyPosts('supply')">
              <view class="stat-number">
                <text class="number-value">{{ mySuppliesCount }}</text>
                <view class="stat-indicator supply"></view>
              </view>
              <text class="stat-label">我的供给</text>
            </view>
            <view class="stat-divider"></view>
            <view class="stat-item" @click="goToFriendsList">
              <view class="stat-number">
                <text class="number-value">{{ friendsCount }}</text>
                <view class="stat-indicator match"></view>
              </view>
              <text class="stat-label">好友数目</text>
            </view>
          </view>
        </view>
      </view>

      <view class="section-container">
        <view class="section-header">
          <view class="header-line"></view>
          <text class="header-title">最新动态</text>
          <text class="header-more" @click="goToMatchHall">查看全部</text>
        </view>
        
        <view v-if="loading" class="loading-block">
          <view class="loading-spinner"></view>
          <text class="loading-text">加载中</text>
        </view>
        
        <view v-else-if="latestItems.length > 0" class="dynamic-list">
          <NeedCard 
            v-for="(item, index) in latestItems" 
            :key="item.id"
            :need="item"
            @click="goToDetail(item)"
          />
        </view>
        
        <view v-else class="empty-block">
          <view class="empty-icon">
            <view class="icon-box"></view>
            <view class="icon-line"></view>
          </view>
          <text class="empty-title">暂无动态</text>
          <text class="empty-hint">发布需求或供给，开启合作之旅</text>
        </view>
      </view>

      <view class="footer-space"></view>
    </scroll-view>
    
    <CustomTabBar />
  </view>
</template>

<script>
import { mapState, mapActions } from 'pinia'
import { useAuthStore } from '@/stores/auth.js'
import { useNeedStore } from '@/stores/need.js'
import { useSupplyStore } from '@/stores/supply.js'
import { useMessageStore } from '@/stores/message.js'
import { formatRelativeTime } from '@/utils/format.js'
import { CATEGORIES } from '@/config/constants.js'
import { getAvatarUrl } from '@/utils/image.js'
import Icon from '@/components/common/Icon.vue'
import CustomTabBar from '@/custom-tab-bar/index.vue'
import NeedCard from '@/components/business/NeedCard.vue'
import * as contactApi from '@/api/contact.js'

export default {
  components: {
    Icon,
    CustomTabBar,
    NeedCard
  },
  data() {
    return {
      loading: false,
      latestItems: [],
      friendsCount: 0
    }
  },
  computed: {
    ...mapState(useAuthStore, ['userInfo']),
    ...mapState(useMessageStore, ['unreadCount']),
    ...mapState(useNeedStore, ['needs', 'userNeeds']),
    ...mapState(useSupplyStore, ['supplies', 'userSupplies']),

    userName() {
      return this.userInfo?.nickname || this.userInfo?.username || ''
    },

    avatarText() {
      return this.userName ? this.userName.charAt(0).toUpperCase() : 'A'
    },

    greetingText() {
      const hour = new Date().getHours()
      if (hour < 12) return '上午好'
      if (hour < 18) return '下午好'
      return '晚上好'
    },

    myNeedsCount() {
      return this.userNeeds?.length || 0
    },

    mySuppliesCount() {
      return this.userSupplies?.length || 0
    },

    matchCount() {
      return 0
    }
  },
  methods: {
    ...mapActions(useNeedStore, ['fetchNeeds', 'fetchUserNeeds']),
    ...mapActions(useSupplyStore, ['fetchSupplies', 'fetchUserSupplies']),
    ...mapActions(useMessageStore, ['fetchUnreadCount']),

    formatTime(time) {
      return formatRelativeTime(time)
    },

    goToPublish(type) {
      uni.navigateTo({
        url: `/pages/publish/publish?type=${type}`
      })
    },

    goToMatchHall() {
      uni.switchTab({
        url: '/pages/match-hall/match-hall'
      })
    },

    goToMatchHallWithSearch() {
      uni.switchTab({
        url: '/pages/match-hall/match-hall',
        success: () => {
          setTimeout(() => {
            uni.$emit('showSearch', true)
          }, 300)
        }
      })
    },

    goToCircle() {
      uni.switchTab({
        url: '/pages/circle/circle'
      })
    },

    goToProfile() {
      uni.switchTab({
        url: '/pages/profile/profile'
      })
    },

    goToMessages() {
      uni.navigateTo({
        url: '/pages/profile/messages'
      })
    },

    goToSmartMatch() {
      uni.navigateTo({
        url: '/pages/profile/smart-match'
      })
    },

    goToFriendsList() {
      uni.navigateTo({
        url: '/pages/profile/friends-list'
      })
    },

    goToContactHistory() {
      uni.navigateTo({
        url: '/pages/profile/contact-history'
      })
    },

    goToAutoMatch() {
      uni.navigateTo({
        url: '/pages/profile/auto-match'
      })
    },

    goToMyCommunity() {
      uni.navigateTo({
        url: '/pages/profile/my-community'
      })
    },

    goToPreferences() {
      uni.navigateTo({
        url: '/pages/profile/preferences'
      })
    },

    goToMyPosts(type) {
      if (this.userInfo?.id) {
        uni.navigateTo({
          url: `/pages/profile/user-posts?id=${this.userInfo.id}&type=${type}`
        })
      }
    },

    goToDetail(item) {
      uni.navigateTo({
        url: `/pages/match-hall/item-detail?id=${item.id}&type=${item.type}`
      })
    },

    getCategoryName(category) {
      const found = CATEGORIES.find(c => c.value === category)
      return found ? found.label : category
    },

    async loadData() {
      this.loading = true
      try {
        await Promise.all([
          this.fetchNeeds({ page: 0, size: 5 }),
          this.fetchSupplies({ page: 0, size: 5 }),
          this.fetchUserNeeds({ page: 0, size: 100 }),
          this.fetchUserSupplies({ page: 0, size: 100 })
        ])

        const needItems = (this.needs || []).slice(0, 3).map(n => ({
          ...n,
          type: 'need',
          categoryName: this.getCategoryName(n.category),
          status: n.status || 'published',
          userName: n.publisher?.nickname || '匿名用户',
          tags: n.tags || []
        }))
        const supplyItems = (this.supplies || []).slice(0, 3).map(s => ({
          ...s,
          type: 'supply',
          categoryName: this.getCategoryName(s.category),
          status: s.status || 'published',
          userName: s.publisher?.nickname || '匿名用户',
          tags: s.tags || []
        }))

        this.latestItems = [...needItems, ...supplyItems]
          .sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt))
          .slice(0, 5)
      } catch (error) {
      } finally {
        this.loading = false
      }

      this.fetchUnreadCount().catch(() => {
        // 未读消息数获取失败不影响主页数据显示
      })

      // 获取好友数目
      try {
        const res = await contactApi.getContacts()
        if (res.code === 200 && res.data) {
          this.friendsCount = res.data.length || 0
        }
      } catch (error) {
      }
    }
  },
  onShow() {
    this.loadData()
  }
}
</script>

<style lang="scss" scoped>
.index-page {
  min-height: 100vh;
  background-color: #FAFAF8;
  display: flex;
  flex-direction: column;
}

/* 顶部标题栏 */
.top-header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 100;
  height: 88rpx;
  padding: 0 32rpx;
  padding-top: var(--status-bar-height, 44rpx);
  background-color: #FFFFFF;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1rpx solid #E8E6E1;
}

.header-brand {
  display: flex;
  align-items: center;
}

.header-brand .brand-name {
  font-family: 'Noto Serif SC', serif;
  font-size: 36rpx;
  font-weight: 600;
  color: #1E3A5F;
  letter-spacing: 2rpx;
}

.header-search {
  flex: 1;
  display: flex;
  align-items: center;
  margin: 0 20rpx;
  padding: 0 24rpx;
  height: 64rpx;
  background-color: #F7FAFC;
  border-radius: 32rpx;
  border: 1rpx solid #E8E6E1;
}

.search-placeholder {
  margin-left: 12rpx;
  font-size: 26rpx;
  color: #9CA3AF;
}

.header-action {
  position: relative;
  width: 72rpx;
  height: 72rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1rpx solid #E8E6E1;
  border-radius: 10rpx;
}

.action-badge {
  position: absolute;
  top: -8rpx;
  right: -8rpx;
  min-width: 32rpx;
  height: 32rpx;
  padding: 0 8rpx;
  background-color: #C53030;
  border-radius: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 2rpx solid #FFFFFF;
}

.badge-num {
  font-size: 18rpx;
  font-weight: 600;
  color: #FFFFFF;
}

/* 横向滑动导航栏 */
.nav-scroll {
  position: fixed;
  top: 88rpx;
  left: 0;
  right: 0;
  z-index: 99;
  height: 160rpx;
  background-color: #FFFFFF;
  border-bottom: 1rpx solid #E8E6E1;
  white-space: nowrap;
}

.nav-scroll-content {
  display: inline-flex;
  padding: 20rpx 16rpx;
  gap: 16rpx;
}

.nav-scroll-item {
  display: inline-flex;
  flex-direction: column;
  align-items: center;
  min-width: 120rpx;
  padding: 12rpx 16rpx;
  
  &:active {
    opacity: 0.7;
  }
}

.nav-scroll-icon {
  width: 72rpx;
  height: 72rpx;
  border-radius: 10rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 8rpx;
  border: 1rpx solid;
  
  &.hall { 
    background-color: #EFF6FF;
    border-color: #DBEAFE;
  }
  &.circle { 
    background-color: #F0F9FF;
    border-color: #BAE6FD;
  }
  &.automatch { 
    background-color: #EBF8FF;
    border-color: #BEE3F8;
  }
  &.record { 
    background-color: #FFFBEB;
    border-color: #FEF3C7;
  }
  &.community { 
    background-color: #F0F9FF;
    border-color: #BAE6FD;
  }
  &.pref { 
    background-color: #F9FAFB;
    border-color: #E5E7EB;
  }
  &.smart { 
    background-color: #ECFDF5;
    border-color: #D1FAE5;
  }
  &.user { 
    background-color: #ECFDF5;
    border-color: #D1FAE5;
  }
}

.nav-scroll-label {
  font-size: 22rpx;
  color: #4A5060;
  white-space: nowrap;
}

/* 主滚动区 */
.main-scroll {
  flex: 1;
  margin-top: 248rpx;
}

/* Hero 区域 */
.hero-section {
  position: relative;
  margin: 32rpx;
  padding: 40rpx;
  background-color: #1E3A5F;
  border-radius: 14rpx;
  overflow: hidden;
}

.hero-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
}

.deco-line {
  position: absolute;
  top: 20rpx;
  left: 20rpx;
  right: 20rpx;
  bottom: 20rpx;
  border: 1rpx solid rgba(184, 134, 11, 0.3);
  border-radius: 10rpx;
}

.deco-corner {
  position: absolute;
  width: 24rpx;
  height: 24rpx;
  border-color: #B8860B;
  border-style: solid;
  
  &.top-left {
    top: 12rpx;
    left: 12rpx;
    border-width: 2rpx 0 0 2rpx;
  }
  
  &.top-right {
    top: 12rpx;
    right: 12rpx;
    border-width: 2rpx 2rpx 0 0;
  }
  
  &.bottom-left {
    bottom: 12rpx;
    left: 12rpx;
    border-width: 0 0 2rpx 2rpx;
  }
  
  &.bottom-right {
    bottom: 12rpx;
    right: 12rpx;
    border-width: 0 2rpx 2rpx 0;
  }
}

.hero-content {
  position: relative;
  z-index: 1;
}

.welcome-block {
  display: flex;
  align-items: center;
  margin-bottom: 28rpx;
}

.action-buttons {
  display: flex;
  gap: 16rpx;
  margin-bottom: 28rpx;
}

.action-btn {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 18rpx 20rpx;
  border-radius: 8rpx;
  transition: all 0.2s ease;
  
  &:active {
    transform: scale(0.98);
    opacity: 0.9;
  }
  
  &.need {
    background: #B8860B;
    border: none;
    box-shadow: 0 4rpx 12rpx rgba(184, 134, 11, 0.3);
  }
  
  &.supply {
    background: rgba(255, 255, 255, 0.12);
    border: 1rpx solid rgba(255, 255, 255, 0.25);
  }
}

.btn-icon {
  width: 44rpx;
  height: 44rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12rpx;
}

.btn-text {
  font-size: 28rpx;
  font-weight: 500;
  color: #FFFFFF !important;
  
  span {
    color: #FFFFFF !important;
  }
}

.action-btn .btn-text {
  color: #FFFFFF !important;
}

.action-btn .btn-text span {
  color: #FFFFFF !important;
}

.user-avatar {
  position: relative;
  width: 88rpx;
  height: 88rpx;
  border-radius: 50%;
  background-color: rgba(255, 255, 255, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.avatar-image {
  width: 100%;
  height: 100%;
  border-radius: 50%;
}

.avatar-letter {
  font-family: 'Noto Serif SC', serif;
  font-size: 36rpx;
  font-weight: 600;
  color: #FFFFFF;
}

.avatar-ring {
  position: absolute;
  top: -4rpx;
  left: -4rpx;
  right: -4rpx;
  bottom: -4rpx;
  border: 2rpx solid #B8860B;
  border-radius: 50%;
}

.welcome-text {
  margin-left: 24rpx;
}

.greeting {
  display: block;
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.6);
  margin-bottom: 4rpx;
}

.user-name {
  display: block;
  font-family: 'Noto Serif SC', serif;
  font-size: 36rpx;
  font-weight: 600;
  color: #FFFFFF;
}

.stats-panel {
  display: flex;
  background-color: rgba(255, 255, 255, 0.06);
  border-radius: 10rpx;
  padding: 28rpx 20rpx;
  border: 1rpx solid rgba(255, 255, 255, 0.08);
}

.stat-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-number {
  position: relative;
  margin-bottom: 8rpx;
}

.number-value {
  font-family: 'Noto Serif SC', serif;
  font-size: 44rpx;
  font-weight: 700;
  color: #FFFFFF;
}

.stat-indicator {
  position: absolute;
  bottom: -12rpx;
  left: 50%;
  transform: translateX(-50%);
  width: 24rpx;
  height: 3rpx;
  border-radius: 2rpx;
  
  &.need { background-color: #1E3A5F; }
  &.supply { background-color: #34D399; }
  &.match { background-color: #B8860B; }
}

.stat-label {
  font-size: 22rpx;
  color: rgba(255, 255, 255, 0.5);
  letter-spacing: 1rpx;
}

.stat-divider {
  width: 1rpx;
  height: 56rpx;
  background-color: rgba(255, 255, 255, 0.1);
  align-self: center;
}

/* 区块容器 */
.section-container {
  padding: 0 32rpx;
  margin-bottom: 32rpx;
}

.section-header {
  display: flex;
  align-items: center;
  margin-bottom: 24rpx;
}

.header-line {
  width: 4rpx;
  height: 28rpx;
  background-color: #B8860B;
  margin-right: 16rpx;
}

.header-title {
  font-family: 'Noto Serif SC', serif;
  font-size: 30rpx;
  font-weight: 600;
  color: #1A1F2C;
  letter-spacing: 1rpx;
}

.header-more {
  margin-left: auto;
  font-size: 24rpx;
  color: #6B7280;
  padding: 8rpx 16rpx;
  border: 1rpx solid #E8E6E1;
  border-radius: 6rpx;
}

/* AI 区块 */
.ai-section {
  margin: 0 32rpx 32rpx;
  background-color: #1E3A5F;
  border-radius: 10rpx;
  padding: 28rpx 32rpx;
  position: relative;
  overflow: hidden;
  
  &:active {
    opacity: 0.95;
  }
}

.ai-decoration {
  position: absolute;
  top: 0;
  right: 0;
  bottom: 0;
  width: 200rpx;
  pointer-events: none;
}

.ai-line {
  position: absolute;
  top: 20rpx;
  right: 20rpx;
  width: 80rpx;
  height: 80rpx;
  border: 1rpx solid rgba(184, 134, 11, 0.2);
  transform: rotate(45deg);
}

.ai-content {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
}

.ai-badge {
  width: 56rpx;
  height: 56rpx;
  border-radius: 10rpx;
  background-color: rgba(184, 134, 11, 0.2);
  border: 1rpx solid rgba(184, 134, 11, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20rpx;
}

.badge-text {
  font-size: 20rpx;
  font-weight: 700;
  color: #B8860B;
  letter-spacing: 1rpx;
}

.ai-info {
  flex: 1;
}

.ai-title {
  display: block;
  font-family: 'Noto Serif SC', serif;
  font-size: 28rpx;
  font-weight: 600;
  color: #FFFFFF;
  margin-bottom: 4rpx;
}

.ai-desc {
  display: block;
  font-size: 22rpx;
  color: rgba(255, 255, 255, 0.5);
}

.ai-button {
  background-color: rgba(184, 134, 11, 0.2);
  border: 1rpx solid rgba(184, 134, 11, 0.4);
  padding: 12rpx 24rpx;
  border-radius: 6rpx;
}

.btn-text {
  font-size: 22rpx;
  font-weight: 500;
  color: #B8860B;
}

/* 动态列表 */
.dynamic-list {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

/* 加载状态 */
.loading-block {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 60rpx 0;
  background-color: #FFFFFF;
  border-radius: 10rpx;
  border: 1rpx solid #E8E6E1;
}

.loading-spinner {
  width: 40rpx;
  height: 40rpx;
  border: 3rpx solid #E8E6E1;
  border-top-color: #1E3A5F;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
  margin-bottom: 16rpx;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.loading-text {
  font-size: 24rpx;
  color: #6B7280;
}

/* 空状态 */
.empty-block {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 60rpx 32rpx;
  background-color: #FFFFFF;
  border-radius: 10rpx;
  border: 1rpx solid #E8E6E1;
}

.empty-icon {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 20rpx;
}

.icon-box {
  width: 56rpx;
  height: 56rpx;
  border: 2rpx solid #E8E6E1;
  border-radius: 6rpx;
  margin-bottom: 12rpx;
}

.icon-line {
  width: 80rpx;
  height: 6rpx;
  border-radius: 3rpx;
  background-color: #E8E6E1;
}

.empty-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #1A1F2C;
  margin-bottom: 8rpx;
}

.empty-hint {
  font-size: 24rpx;
  color: #9CA3AF;
}

/* 底部间距 */
.footer-space {
  height: 48rpx;
}
</style>
