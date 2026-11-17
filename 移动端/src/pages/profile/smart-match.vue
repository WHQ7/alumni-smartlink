<template>
  <view class="smart-match-page">
    <view class="page-header">
      <view class="header-content">
        <text class="header-title">智能匹配</text>
        <text class="header-sub">智能匹配</text>
      </view>
      <view class="header-action" @click="handleRefresh">
        <view class="refresh-btn" :class="{ 'refreshing': loading }">
          <text class="refresh-icon">↻</text>
        </view>
      </view>
    </view>

    <scroll-view scroll-y class="content-scroll">
      <view class="hero-section">
        <view class="hero-decoration">
          <view class="deco-line"></view>
          <view class="deco-corner top-left"></view>
          <view class="deco-corner top-right"></view>
          <view class="deco-corner bottom-left"></view>
          <view class="deco-corner bottom-right"></view>
        </view>
        <view class="hero-content">
          <view class="intro-block">
            <view class="intro-icon">
              <text class="icon-letter">AI</text>
            </view>
            <view class="intro-text">
              <text class="intro-title">AI智能推荐</text>
              <text class="intro-desc">基于您的需求和供给，为您推荐最佳匹配</text>
            </view>
          </view>
          
          <view class="stats-panel" v-if="matches.length">
            <view class="stat-item">
              <view class="stat-number">
                <text class="number-value">{{ matches.length }}</text>
                <view class="stat-indicator total"></view>
              </view>
              <text class="stat-label">推荐数量</text>
            </view>
            <view class="stat-divider"></view>
            <view class="stat-item">
              <view class="stat-number">
                <text class="number-value">{{ highMatchCount }}</text>
                <view class="stat-indicator high"></view>
              </view>
              <text class="stat-label">高匹配度</text>
            </view>
            <view class="stat-divider"></view>
            <view class="stat-item">
              <view class="stat-number">
                <text class="number-value">{{ avgScore }}%</text>
                <view class="stat-indicator avg"></view>
              </view>
              <text class="stat-label">平均匹配</text>
            </view>
          </view>
        </view>
      </view>

      <view class="match-section" v-if="matches.length">
        <view class="section-header">
          <view class="header-line"></view>
          <text class="header-title">推荐列表</text>
          <view class="refresh-action" @click="handleRefresh">
            <text class="refresh-text">{{ loading ? '加载中...' : '重新匹配' }}</text>
          </view>
        </view>

        <view class="match-list">
          <MatchCard
            v-for="(match, index) in matches"
            :key="match.postId"
            :matchData="match"
            :style="{ animationDelay: index * 0.05 + 's' }"
            @click="handleCardClick"
            @apply="handleApply"
            @viewDetail="handleViewDetail"
          />
        </view>
      </view>

      <view class="empty-section" v-else-if="!loading">
        <view class="empty-card">
          <view class="empty-icon">
            <view class="icon-circle"></view>
            <view class="icon-cross"></view>
          </view>
          <text class="empty-title">暂无匹配推荐</text>
          <text class="empty-desc">发布您的需求或供给后，系统将为您智能匹配</text>
          <view class="empty-action" @click="goToPublish">
            <text class="action-text">去发布</text>
            <text class="action-arrow">></text>
          </view>
        </view>
      </view>

      <view class="loading-section" v-if="loading">
        <view class="loading-card">
          <view class="loading-spinner"></view>
          <text class="loading-text">AI正在分析匹配...</text>
        </view>
      </view>

      <view class="bottom-space"></view>
    </scroll-view>
    
    <CustomTabBar />
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { navigateTo } from '@/utils/router.js'
import * as matchApi from '@/api/match.js'
import MatchCard from '@/components/business/MatchCard.vue'
import CustomTabBar from '@/custom-tab-bar/index.vue'

const matches = ref([])
const loading = ref(false)

const highMatchCount = computed(() => {
  return matches.value.filter(m => m.matchScore >= 80).length
})

const avgScore = computed(() => {
  if (matches.value.length === 0) return 0
  const sum = matches.value.reduce((acc, m) => acc + (m.matchScore || 0), 0)
  return Math.round(sum / matches.value.length)
})

const loadMatches = async (forceRefresh = false) => {
  loading.value = true
  try {
    const res = forceRefresh 
      ? await matchApi.refreshSmartMatch({ limit: 20 })
      : await matchApi.getSmartMatch({ limit: 20 })
    if (res.code === 200 && res.data) {
      matches.value = res.data
      if (forceRefresh) {
        uni.showToast({
          title: '已重新匹配',
          icon: 'success'
        })
      }
    }
  } catch (error) {
    uni.showToast({
      title: '加载失败，请重试',
      icon: 'none'
    })
  } finally {
    loading.value = false
  }
}

const handleRefresh = () => {
  if (loading.value) return
  matches.value = []
  loadMatches(true)
}

// 卡片点击事件
const handleCardClick = (matchData) => {
  navigateTo('/pages/match-hall/item-detail', { 
    id: matchData.postId, 
    type: matchData.postType 
  })
}

// 申请联系事件
const handleApply = (matchData) => {
  navigateTo('/pages/match-hall/item-detail', { 
    id: matchData.postId, 
    type: matchData.postType 
  })
}

// 查看详情事件
const handleViewDetail = (matchData) => {
  // 使用 localStorage 临时存储匹配数据
  uni.setStorageSync('temp_match_data', JSON.stringify(matchData))
  
  uni.navigateTo({
    url: `/pages/match/detail?id=${matchData.postId}&type=${matchData.postType}&from=smart-match`
  })
}

const goToPublish = () => {
  navigateTo('/pages/publish/publish')
}

onMounted(() => {
  loadMatches()
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.smart-match-page {
  min-height: 100vh;
  background-color: #FAFAF8;
}

.page-header {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: $spacing-base $page-padding;
  padding-top: calc(var(--status-bar-height, 44rpx) + $spacing-base);
  background: #FFFFFF;
  border-bottom: 1rpx solid #E8E6E1;
  z-index: 10;
  
  .header-content {
    text-align: center;
    flex: 1;
    
    .header-title {
      display: block;
      font-family: 'Noto Serif SC', serif;
      font-size: 36rpx;
      font-weight: 600;
      color: #1E3A5F;
      letter-spacing: 4rpx;
    }
    
    .header-sub {
      display: block;
      font-size: 24rpx;
      color: #6B7280;
      margin-top: 4rpx;
      letter-spacing: 2rpx;
    }
  }
  
  .header-action {
    position: absolute;
    right: $page-padding;
    top: 50%;
    transform: translateY(-50%);
    
    .refresh-btn {
      width: 64rpx;
      height: 64rpx;
      display: flex;
      align-items: center;
      justify-content: center;
      background: rgba(30, 58, 95, 0.08);
      border-radius: 50%;
      
      .refresh-icon {
        font-size: 32rpx;
        color: #1E3A5F;
        font-weight: 600;
      }
      
      &.refreshing {
        animation: spin 1s linear infinite;
        
        @keyframes spin {
          to {
            transform: rotate(360deg);
          }
        }
      }
    }
  }
}

.content-scroll {
  height: calc(100vh - 120rpx);
}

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

.intro-block {
  display: flex;
  align-items: center;
  margin-bottom: 28rpx;
  
  .intro-icon {
    width: 72rpx;
    height: 72rpx;
    background: rgba(184, 134, 11, 0.2);
    border: 1rpx solid rgba(184, 134, 11, 0.4);
    border-radius: 10rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: 20rpx;
    
    .icon-letter {
      font-size: 24rpx;
      font-weight: 700;
      color: #B8860B;
    }
  }
  
  .intro-text {
    flex: 1;
    
    .intro-title {
      display: block;
      font-family: 'Noto Serif SC', serif;
      font-size: 32rpx;
      font-weight: 600;
      color: #FFFFFF;
      letter-spacing: 1rpx;
    }
    
    .intro-desc {
      display: block;
      font-size: 24rpx;
      color: rgba(255, 255, 255, 0.6);
      margin-top: 6rpx;
    }
  }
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
  
  &.total { background-color: #60A5FA; }
  &.high { background-color: #34D399; }
  &.avg { background-color: #B8860B; }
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

.match-section {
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
    flex: 1;
  }
  
  .refresh-action {
    padding: $spacing-xs $spacing-base;
    background: rgba(30, 58, 95, 0.08);
    border-radius: $radius-full;
    
    .refresh-text {
      font-size: $font-size-xs;
      color: #1E3A5F;
      font-weight: $font-weight-medium;
    }
  }
}

.match-list {
  // MatchCard 组件自带样式，这里只需要简单的容器样式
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
    
    .icon-cross {
      position: absolute;
      top: 50%;
      left: 50%;
      width: 40rpx;
      height: 4rpx;
      background: $border;
      transform: translate(-50%, -50%) rotate(45deg);
      
      &::after {
        content: '';
        position: absolute;
        width: 40rpx;
        height: 4rpx;
        background: $border;
        transform: rotate(90deg);
      }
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

.loading-section {
  padding: $spacing-3xl $page-padding;
}

.loading-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: $spacing-2xl;
  background: $surface;
  border-radius: $radius-lg;
  box-shadow: $shadow-sm;
  
  .loading-spinner {
    width: 64rpx;
    height: 64rpx;
    border: 4rpx solid $border-light;
    border-top-color: $primary;
    border-radius: 50%;
    animation: spin 1s linear infinite;
    
    @keyframes spin {
      to {
        transform: rotate(360deg);
      }
    }
  }
  
  .loading-text {
    font-size: $font-size-sm;
    color: $text-tertiary;
    margin-top: $spacing-base;
  }
}

.bottom-space {
  height: $spacing-3xl;
}
</style>
