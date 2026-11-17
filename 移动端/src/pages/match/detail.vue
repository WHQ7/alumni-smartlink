<template>
  <view class="match-detail-page">
    <!-- 页面头部 -->
    <view class="page-header">
      <view class="header-left" @click="goBack">
        <uni-icons type="left" size="20" color="#1E3A5F" class="back-icon"></uni-icons>
        <text class="back-text">返回</text>
      </view>
      <view class="header-content">
        <text class="header-title">匹配详情</text>
        <text class="header-sub">匹配详情</text>
      </view>
      <view class="header-right"></view>
    </view>

    <!-- 内容区域 -->
    <scroll-view scroll-y class="content-scroll" v-if="matchData">
      <!-- 匹配度分数展示 -->
      <view class="score-section">
        <view class="score-card">
          <view class="score-circle" :class="scoreLevel">
            <text class="score-number">{{ matchData.matchScore || 0 }}</text>
            <text class="score-unit">%</text>
          </view>
          <view class="score-info">
            <text class="score-label">匹配度评分</text>
            <text class="score-desc">基于AI智能分析计算</text>
          </view>
        </view>
      </view>

      <!-- 维度得分展示 -->
      <view class="dimension-section" v-if="dimensionScores.length">
        <view class="section-header">
          <view class="header-line"></view>
          <text class="header-title">维度得分</text>
        </view>
        <view class="dimension-list">
          <view class="dimension-item" v-for="(item, index) in dimensionScores" :key="index">
            <view class="dimension-header">
              <text class="dimension-name">{{ item.name }}</text>
              <text class="dimension-score">{{ item.score }}%</text>
            </view>
            <view class="dimension-bar">
              <view class="dimension-fill" :style="{ width: item.score + '%' }" :class="getScoreClass(item.score)"></view>
            </view>
          </view>
        </view>
      </view>

      <!-- 帖子对比区域 -->
      <view class="compare-section">
        <view class="section-header">
          <view class="header-line"></view>
          <text class="header-title">帖子对比</text>
        </view>

        <!-- 我的帖子 -->
        <view class="post-card my-post">
          <view class="post-header">
            <view class="post-badge my">
              <uni-icons type="person" size="16" color="#FFFFFF" class="badge-icon"></uni-icons>
              <text class="badge-text">我的帖子</text>
            </view>
            <view class="post-type-tag" :class="sourcePostType">
              <text class="type-text">{{ sourcePostTypeText }}</text>
            </view>
          </view>
          <view class="post-body">
            <text class="post-title">{{ matchData.sourcePostTitle || '暂无标题' }}</text>
            <view class="post-content">
              <text class="content-label">内容描述</text>
              <text class="content-text">{{ matchData.sourcePostContent || '暂无描述' }}</text>
            </view>
            <view class="post-category" v-if="matchData.sourcePostCategory">
              <text class="category-label">类别</text>
              <text class="category-value">{{ matchData.sourcePostCategory }}</text>
            </view>
            <view class="post-tags" v-if="matchData.sourcePostTags && matchData.sourcePostTags.length">
              <text class="tags-label">标签</text>
              <view class="tags-list">
                <text class="tag-item" v-for="(tag, index) in matchData.sourcePostTags" :key="index">{{ tag }}</text>
              </view>
            </view>
          </view>
        </view>

        <!-- 匹配连接图标 -->
        <view class="match-connector">
          <view class="connector-line"></view>
          <view class="connector-icon">
            <uni-icons type="arrow-down" size="20" color="#FFFFFF"></uni-icons>
          </view>
          <view class="connector-line"></view>
        </view>

        <!-- 对方帖子 -->
        <view class="post-card other-post">
          <view class="post-header">
            <view class="post-badge other">
              <uni-icons type="personadd" size="16" color="#FFFFFF" class="badge-icon"></uni-icons>
              <text class="badge-text">对方帖子</text>
            </view>
            <view class="post-type-tag" :class="targetPostType">
              <text class="type-text">{{ targetPostTypeText }}</text>
            </view>
          </view>
          <view class="post-body">
            <text class="post-title">{{ matchData.title || '暂无标题' }}</text>
            <view class="post-content">
              <text class="content-label">内容描述</text>
              <text class="content-text">{{ matchData.content || '暂无描述' }}</text>
            </view>
            <view class="post-category" v-if="matchData.category">
              <text class="category-label">类别</text>
              <text class="category-value">{{ matchData.category }}</text>
            </view>
            <view class="post-tags" v-if="matchData.tags && matchData.tags.length">
              <text class="tags-label">标签</text>
              <view class="tags-list">
                <text class="tag-item" v-for="(tag, index) in matchData.tags" :key="index">{{ tag }}</text>
              </view>
            </view>
          </view>
        </view>
      </view>

      <!-- 匹配理由列表 -->
      <view class="reasons-section" v-if="matchData.matchReasons && matchData.matchReasons.length">
        <view class="section-header">
          <view class="header-line"></view>
          <text class="header-title">匹配理由</text>
        </view>
        <view class="reasons-card">
          <view class="reason-item" v-for="(reason, index) in matchData.matchReasons" :key="index">
            <view class="reason-index">{{ index + 1 }}</view>
            <text class="reason-text">{{ reason }}</text>
          </view>
        </view>
      </view>

      <!-- AI 撮合建议 -->
      <view class="ai-section" v-if="matchData.aiMatchDescription">
        <view class="section-header">
          <view class="header-line ai-line"></view>
          <text class="header-title ai-title">AI 撮合建议</text>
        </view>
        <view class="ai-card">
          <view class="ai-icon">
            <uni-icons type="scan" size="20" color="#FFFFFF"></uni-icons>
          </view>
          <view class="ai-content">
            <text class="ai-text">{{ matchData.aiMatchDescription }}</text>
          </view>
        </view>
      </view>

      <!-- 关键匹配点 -->
      <view class="keypoints-section" v-if="matchData.aiKeywords && matchData.aiKeywords.length">
        <view class="section-header">
          <view class="header-line"></view>
          <text class="header-title">关键匹配点</text>
        </view>
        <view class="keypoints-card">
          <view class="keypoint-item" v-for="(keyword, index) in matchData.aiKeywords" :key="index">
            <uni-icons type="checkmarkempty" size="14" color="#B8860B" class="keypoint-dot"></uni-icons>
            <text class="keypoint-text">{{ keyword }}</text>
          </view>
        </view>
      </view>

      <!-- 发布者信息 -->
      <view class="publisher-section" v-if="matchData.publisher">
        <view class="section-header">
          <view class="header-line"></view>
          <text class="header-title">发布者信息</text>
        </view>
        <view class="publisher-card">
          <view class="publisher-avatar">
            <image v-if="matchData.publisher.avatar" class="avatar-image" :src="getAvatarUrl(matchData.publisher.avatar)" mode="aspectFill" />
            <text v-else class="avatar-letter">{{ (matchData.publisher.nickname || 'U').charAt(0) }}</text>
          </view>
          <view class="publisher-info">
            <view class="publisher-name-row">
              <text class="publisher-name">{{ matchData.publisher.nickname || '匿名用户' }}</text>
              <view class="verified-badge" v-if="matchData.publisher.isVerified">
                <uni-icons type="checkbox-filled" size="14" color="#1E3A5F"></uni-icons>
                <text class="verified-text">已认证</text>
              </view>
            </view>
            <view class="publisher-meta">
              <text class="meta-text" v-if="matchData.publisher.college">{{ matchData.publisher.college }}</text>
              <view class="meta-dot" v-if="matchData.publisher.college && matchData.publisher.graduationYear"></view>
              <text class="meta-text" v-if="matchData.publisher.graduationYear">{{ matchData.publisher.graduationYear }}届</text>
            </view>
          </view>
          <view class="publisher-action" @click="viewUserProfile">
            <text class="action-text">主页</text>
            <uni-icons type="right" size="14" color="#9CA3AF"></uni-icons>
          </view>
        </view>
      </view>

      <!-- 底部占位 -->
      <view class="bottom-space"></view>
    </scroll-view>

    <!-- 加载状态 -->
    <view v-else-if="loading" class="loading-state">
      <view class="loading-spinner"></view>
      <text class="loading-text">加载中...</text>
    </view>

    <!-- 空状态 -->
    <view v-else class="empty-state">
      <view class="empty-icon">
        <uni-icons type="info-filled" size="60" color="#D4D1C9"></uni-icons>
      </view>
      <text class="empty-title">数据不存在</text>
      <text class="empty-desc">该匹配信息可能已被删除</text>
    </view>

    <!-- 底部操作栏 -->
    <view class="action-bar" v-if="matchData">
      <view class="bar-left">
        <view class="action-item" @click="handleFavorite">
          <uni-icons :type="isFavorited ? 'star-filled' : 'star'" size="24" :color="isFavorited ? '#B8860B' : '#9CA3AF'"></uni-icons>
          <text class="item-text">{{ isFavorited ? '已收藏' : '收藏' }}</text>
        </view>
        <view class="action-item" @click="handleShare">
          <uni-icons type="redo" size="24" color="#9CA3AF"></uni-icons>
          <text class="item-text">分享</text>
        </view>
      </view>
      <view class="bar-right">
        <view class="contact-btn" @click="handleContact">
          <uni-icons type="chatbubble" size="18" color="#FFFFFF"></uni-icons>
          <text class="btn-text">{{ contactLoading ? '处理中...' : '申请联系' }}</text>
        </view>
      </view>
    </view>

    <!-- 联系申请弹窗 -->
    <ContactRequestDialog
      v-model:visible="showContactDialog"
      :targetUserId="matchData?.publisher?.id"
      :postId="matchData?.postId"
      :postType="matchData?.postType === 'need' ? 'demand' : 'supply'"
      @success="handleContactSuccess"
    />
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useAuthStore } from '@/stores/auth.js'
import { navigateTo, navigateBack, getCurrentPageOptions } from '@/utils/router.js'
import * as contactApi from '@/api/contact.js'
import * as matchApi from '@/api/match.js'
import ContactRequestDialog from '@/components/business/ContactRequestDialog.vue'
import { getAvatarUrl } from '@/utils/image.js'

// 手动导入 uni-icons 组件
import uniIcons from '@dcloudio/uni-ui/lib/uni-icons/uni-icons.vue'

const authStore = useAuthStore()

// 页面参数
const options = getCurrentPageOptions()
const loading = ref(true)
const matchData = ref(null)
const isFavorited = ref(false)
const contactLoading = ref(false)
const showContactDialog = ref(false)

// 返回上一页
const goBack = () => {
  const pages = getCurrentPages()
  
  if (pages.length > 1) {
    uni.navigateBack({
      delta: 1,
      fail: () => {
        goBackFallback()
      }
    })
  } else {
    goBackFallback()
  }
}

const goBackFallback = () => {
  if (options.from === 'smart-match') {
    uni.switchTab({
      url: '/pages/profile/smart-match'
    })
  } else {
    uni.switchTab({
      url: '/pages/match-hall/match-hall'
    })
  }
}

// 匹配度等级
const scoreLevel = computed(() => {
  const score = matchData.value?.matchScore || 0
  if (score >= 80) return 'high'
  if (score >= 60) return 'medium'
  return 'low'
})

// 维度得分列表
const dimensionScores = computed(() => {
  const scores = matchData.value?.topsisInfo?.dimensionScores
  if (!scores) return []

  // 将 Map 或 Object 转换为数组
  const result = []
  const dimensionNames = {
    categoryMatch: '类别匹配',
    tagMatch: '标签匹配',
    contentMatch: '内容匹配',
    keywordMatch: '关键词匹配',
    timeMatch: '时间匹配'
  }

  if (scores instanceof Map) {
    scores.forEach((value, key) => {
      result.push({
        name: dimensionNames[key] || key,
        score: Math.round(value * 100)
      })
    })
  } else if (typeof scores === 'object') {
    Object.keys(scores).forEach(key => {
      result.push({
        name: dimensionNames[key] || key,
        score: Math.round(scores[key] * 100)
      })
    })
  }

  return result
})

// 获取分数样式类
const getScoreClass = (score) => {
  if (score >= 80) return 'high'
  if (score >= 60) return 'medium'
  return 'low'
}

// 源帖子类型
const sourcePostType = computed(() => {
  return matchData.value?.sourcePostType || 'need'
})

const sourcePostTypeText = computed(() => {
  return sourcePostType.value === 'need' ? '需求' : '供给'
})

// 目标帖子类型
const targetPostType = computed(() => {
  return matchData.value?.postType || 'supply'
})

const targetPostTypeText = computed(() => {
  return targetPostType.value === 'need' ? '需求' : '供给'
})

// 加载匹配详情
const loadMatchDetail = async () => {
  loading.value = true
  try {
    // 检查是否从 smart-match 页面跳转过来
    if (options.from === 'smart-match') {
      // 从 localStorage 读取临时存储的匹配数据
      const tempData = uni.getStorageSync('temp_match_data')
      if (tempData) {
        try {
          const matchDataFromStorage = JSON.parse(tempData)
          matchData.value = matchDataFromStorage
          // 清除临时数据
          uni.removeStorageSync('temp_match_data')
          loading.value = false
          return
        } catch (e) {
        }
      }
    }

    // 如果没有从 localStorage 获取到数据，则从页面参数获取 postId 和 postType
    const postId = options.id
    const postType = options.type

    if (postId && postType) {
      // 通过 API 获取匹配详情
      const res = await matchApi.analyzeMatch(postId, postType)
      
      if (res.code === 200 && res.data) {
        matchData.value = res.data
      } else {
        uni.showToast({
          title: res.message || '获取匹配详情失败',
          icon: 'none'
        })
      }
    } else if (options.data) {
      // 通过 URL 参数接收数据（JSON 字符串）
      try {
        matchData.value = JSON.parse(decodeURIComponent(options.data))
      } catch (e) {
        uni.showToast({
          title: '数据格式错误',
          icon: 'none'
        })
      }
    } else {
      uni.showToast({
        title: '缺少必要参数',
        icon: 'none'
      })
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

// 查看用户主页
const viewUserProfile = () => {
  if (matchData.value?.publisher?.id) {
    navigateTo('/pages/profile/user-profile', { userId: matchData.value.publisher.id })
  }
}

// 收藏
const handleFavorite = () => {
  isFavorited.value = !isFavorited.value
  uni.showToast({
    title: isFavorited.value ? '已收藏' : '已取消收藏',
    icon: 'none'
  })
}

// 分享
const handleShare = () => {
  uni.showToast({ title: '分享功能开发中', icon: 'none' })
}

// 申请联系
const handleContact = async () => {
  if (contactLoading.value || !matchData.value) return

  const currentUserId = authStore.userInfo?.id
  if (!currentUserId) {
    uni.showToast({ title: '请先登录', icon: 'none' })
    return
  }

  const publisherId = matchData.value.publisher?.id
  if (currentUserId == publisherId) {
    uni.showToast({ title: '不能联系自己', icon: 'none' })
    return
  }

  contactLoading.value = true
  try {
    const res = await contactApi.checkUserPermission(publisherId)
    if (res.code === 200 && res.data === true) {
      // 已有权限，直接跳转聊天
      navigateTo('/pages/profile/chat-detail', {
        userId: publisherId,
        userName: matchData.value.publisher?.nickname
      })
    } else {
      // 无权限，显示申请弹窗
      showContactDialog.value = true
    }
  } catch (error) {
    showContactDialog.value = true
  } finally {
    contactLoading.value = false
  }
}

// 联系申请成功
const handleContactSuccess = () => {
  uni.showToast({ title: '申请已提交，等待审核', icon: 'success' })
}

onMounted(() => {
  loadMatchDetail()
})
</script>

<style lang="scss" scoped>
// 蓝白金配色变量
$blue-primary: #1E3A5F;
$blue-light: #2C4F7C;
$blue-dark: #152A45;
$gold-accent: #B8860B;
$gold-light: #D4A84B;
$white: #FFFFFF;
$silver: #C0C0C0;
$silver-light: #E8E8E8;
$text-dark: #1A1F2C;
$text-gray: #6B7280;

.match-detail-page {
  min-height: 100vh;
  background: linear-gradient(180deg, #F8FAFC 0%, #FFFFFF 100%);
  display: flex;
  flex-direction: column;
}

// 页面头部 - 白色背景风格
.page-header {
  background: #FFFFFF;
  padding: calc(var(--status-bar-height, 44rpx) + 20rpx) 32rpx 24rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.06);
  border-bottom: 1rpx solid #E8E8E8;
}

.header-left {
  display: flex;
  align-items: center;
  min-width: 100rpx;
  padding: 12rpx 16rpx;
  background: #F5F5F5;
  border-radius: 30rpx;
  border: 1rpx solid #E0E0E0;

  &:active {
    background: #E8E8E8;
  }
}

.back-icon {
  margin-right: 8rpx;
}

.back-text {
  font-size: 26rpx;
  color: #1A1F2C;
  font-weight: 500;
}

.header-center {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.header-title {
  font-size: 36rpx;
  font-weight: 600;
  color: #1A1F2C;
  letter-spacing: 2rpx;
}

.header-sub {
  font-size: 22rpx;
  color: #6B7280;
  margin-top: 4rpx;
  letter-spacing: 1rpx;
}

.header-right {
  min-width: 100rpx;
}

// 内容滚动区域
.content-scroll {
  flex: 1;
  height: 0;
}

// 匹配度分数区域 - 蓝白金风格
.score-section {
  padding: 32rpx;
}

.score-card {
  display: flex;
  align-items: center;
  padding: 40rpx;
  background: #FFFFFF;
  border-radius: 24rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.08);
  border: 2rpx solid #E8E8E8;
}

.score-circle {
  width: 160rpx;
  height: 160rpx;
  border-radius: 50%;
  background: #FFFFFF;
  border: 4rpx solid $gold-accent;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 32rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.1);

  &.high {
    border-color: #10B981;
    box-shadow: 0 0 20rpx rgba(16, 185, 129, 0.4);
  }

  &.medium {
    border-color: $gold-accent;
    box-shadow: 0 0 20rpx rgba(184, 134, 11, 0.4);
  }

  &.low {
    border-color: #EF4444;
    box-shadow: 0 0 20rpx rgba(239, 68, 68, 0.4);
  }
}

.score-number {
  font-size: 64rpx;
  font-weight: 700;
  color: $blue-primary;
}

.score-unit {
  font-size: 28rpx;
  font-weight: 600;
  color: $gold-accent;
  margin-left: 4rpx;
}

.score-info {
  flex: 1;
}

.score-label {
  display: block;
  font-size: 32rpx;
  font-weight: 600;
  color: #1A1F2C;
  margin-bottom: 12rpx;
}

.score-desc {
  display: block;
  font-size: 24rpx;
  color: #6B7280;
}

// 维度得分区域
.dimension-section {
  padding: 0 32rpx 32rpx;
}

.section-header {
  display: flex;
  align-items: center;
  padding: 24rpx 0;
}

.header-line {
  width: 6rpx;
  height: 32rpx;
  background: linear-gradient(180deg, $blue-primary 0%, $gold-accent 100%);
  margin-right: 16rpx;
  border-radius: 3rpx;

  &.ai-line {
    background: linear-gradient(180deg, $blue-light 0%, $gold-light 100%);
  }
}

.header-title {
  font-size: 30rpx;
  font-weight: 600;
  color: $blue-primary;

  &.ai-title {
    color: $blue-light;
  }
}

.dimension-list {
  background: #FFFFFF;
  border-radius: 16rpx;
  padding: 24rpx;
  box-shadow: 0 2rpx 12rpx rgba(30, 58, 95, 0.08);
  border: 1rpx solid $silver-light;
}

.dimension-item {
  margin-bottom: 24rpx;

  &:last-child {
    margin-bottom: 0;
  }
}

.dimension-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12rpx;
}

.dimension-name {
  font-size: 26rpx;
  color: $text-gray;
}

.dimension-score {
  font-size: 26rpx;
  font-weight: 600;
  color: $blue-primary;
}

.dimension-bar {
  height: 12rpx;
  background-color: $silver-light;
  border-radius: 6rpx;
  overflow: hidden;
}

.dimension-fill {
  height: 100%;
  border-radius: 6rpx;
  transition: width 0.3s ease;

  &.high {
    background: linear-gradient(90deg, #10B981 0%, #34D399 100%);
  }

  &.medium {
    background: linear-gradient(90deg, $gold-accent 0%, $gold-light 100%);
  }

  &.low {
    background: linear-gradient(90deg, #EF4444 0%, #F87171 100%);
  }
}

// 帖子对比区域
.compare-section {
  padding: 0 32rpx 32rpx;
}

.post-card {
  background: #FFFFFF;
  border-radius: 20rpx;
  overflow: hidden;
  box-shadow: 0 4rpx 16rpx rgba(30, 58, 95, 0.08);
  margin-bottom: 24rpx;
  border: 2rpx solid $silver-light;

  &.my-post {
    border-left: 6rpx solid $blue-primary;
  }

  &.other-post {
    border-left: 6rpx solid $gold-accent;
  }
}

.post-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx;
  background: linear-gradient(90deg, #F8FAFC 0%, #FFFFFF 100%);
  border-bottom: 1rpx solid $silver-light;
}

.post-badge {
  display: flex;
  align-items: center;

  &.my {
    .badge-icon {
      background: linear-gradient(135deg, $blue-primary 0%, $blue-light 100%);
    }
  }

  &.other {
    .badge-icon {
      background: linear-gradient(135deg, $gold-accent 0%, $gold-light 100%);
    }
  }
}

.badge-icon {
  width: 48rpx;
  height: 48rpx;
  border-radius: 12rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16rpx;
}

.badge-text {
  font-size: 28rpx;
  font-weight: 600;
  color: $blue-primary;
}

.post-type-tag {
  padding: 8rpx 20rpx;
  border-radius: 24rpx;

  &.need {
    background: linear-gradient(135deg, #FEF2F2 0%, #FEE2E2 100%);
    border: 1rpx solid #FECACA;

    .type-text {
      color: #DC2626;
    }
  }

  &.supply {
    background: linear-gradient(135deg, #ECFDF5 0%, #D1FAE5 100%);
    border: 1rpx solid #A7F3D0;

    .type-text {
      color: #059669;
    }
  }
}

.type-text {
  font-size: 24rpx;
  font-weight: 600;
}

.post-body {
  padding: 24rpx;
}

.post-title {
  display: block;
  font-size: 30rpx;
  font-weight: 600;
  color: $blue-primary;
  margin-bottom: 20rpx;
  line-height: 1.5;
}

.post-content {
  margin-bottom: 20rpx;
}

.content-label,
.category-label,
.tags-label {
  display: block;
  font-size: 24rpx;
  color: $text-gray;
  margin-bottom: 8rpx;
}

.content-text {
  display: block;
  font-size: 26rpx;
  color: $text-dark;
  line-height: 1.6;
}

.post-category {
  margin-bottom: 20rpx;
}

.category-value {
  display: inline-block;
  font-size: 26rpx;
  color: $blue-primary;
  background: linear-gradient(135deg, #E8EEF4 0%, #F0F4F8 100%);
  padding: 12rpx 20rpx;
  border-radius: 12rpx;
  border: 1rpx solid $silver-light;
}

.post-tags {
  margin-bottom: 0;
}

.tags-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
}

.tag-item {
  font-size: 24rpx;
  color: $blue-primary;
  background: linear-gradient(135deg, rgba(30, 58, 95, 0.08) 0%, rgba(30, 58, 95, 0.04) 100%);
  padding: 8rpx 16rpx;
  border-radius: 20rpx;
  border: 1rpx solid rgba(30, 58, 95, 0.15);
}

// 匹配连接图标
.match-connector {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24rpx 0;
}

.connector-line {
  flex: 1;
  height: 2rpx;
  background: linear-gradient(90deg, transparent 0%, $silver 50%, transparent 100%);
}

.connector-icon {
  width: 72rpx;
  height: 72rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, $blue-primary 0%, $gold-accent 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 24rpx;
  box-shadow: 0 4rpx 16rpx rgba(30, 58, 95, 0.2);
  border: 2rpx solid rgba(255, 255, 255, 0.3);
}

// 匹配理由区域
.reasons-section {
  padding: 0 32rpx 32rpx;
}

.reasons-card {
  background: #FFFFFF;
  border-radius: 16rpx;
  padding: 24rpx;
  box-shadow: 0 2rpx 12rpx rgba(30, 58, 95, 0.08);
  border: 1rpx solid $silver-light;
}

.reason-item {
  display: flex;
  align-items: flex-start;
  padding: 16rpx 0;
  border-bottom: 1rpx solid $silver-light;

  &:last-child {
    border-bottom: none;
    padding-bottom: 0;
  }

  &:first-child {
    padding-top: 0;
  }
}

.reason-index {
  width: 44rpx;
  height: 44rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, $blue-primary 0%, $blue-light 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16rpx;
  flex-shrink: 0;
  font-size: 24rpx;
  font-weight: 600;
  color: #FFFFFF;
  box-shadow: 0 2rpx 8rpx rgba(30, 58, 95, 0.2);
}

.reason-text {
  flex: 1;
  font-size: 26rpx;
  color: $text-dark;
  line-height: 1.6;
  padding-top: 4rpx;
}

// AI 撮合建议区域
.ai-section {
  padding: 0 32rpx 32rpx;
}

.ai-card {
  background: linear-gradient(135deg, #F0F7FF 0%, #E8F4FD 100%);
  border-radius: 16rpx;
  padding: 24rpx;
  border-left: 6rpx solid $blue-primary;
  display: flex;
  align-items: flex-start;
  box-shadow: 0 2rpx 12rpx rgba(30, 58, 95, 0.08);
}

.ai-icon {
  width: 56rpx;
  height: 56rpx;
  border-radius: 16rpx;
  background: linear-gradient(135deg, $blue-primary 0%, $blue-light 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20rpx;
  flex-shrink: 0;
  box-shadow: 0 4rpx 12rpx rgba(30, 58, 95, 0.2);
}

.ai-content {
  flex: 1;
}

.ai-text {
  font-size: 26rpx;
  color: $blue-primary;
  line-height: 1.7;
}

// 关键匹配点区域
.keypoints-section {
  padding: 0 32rpx 32rpx;
}

.keypoints-card {
  background: #FFFFFF;
  border-radius: 16rpx;
  padding: 24rpx;
  box-shadow: 0 2rpx 12rpx rgba(30, 58, 95, 0.08);
  border: 1rpx solid $silver-light;
}

.keypoint-item {
  display: flex;
  align-items: center;
  padding: 12rpx 0;

  &:first-child {
    padding-top: 0;
  }

  &:last-child {
    padding-bottom: 0;
  }
}

.keypoint-dot {
  margin-right: 16rpx;
  flex-shrink: 0;
}

.keypoint-text {
  font-size: 26rpx;
  color: $text-dark;
}

// 发布者信息区域
.publisher-section {
  padding: 0 32rpx 32rpx;
}

.publisher-card {
  display: flex;
  align-items: center;
  background: #FFFFFF;
  border-radius: 16rpx;
  padding: 24rpx;
  box-shadow: 0 2rpx 12rpx rgba(30, 58, 95, 0.08);
  border: 1rpx solid $silver-light;
}

.publisher-avatar {
  width: 88rpx;
  height: 88rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, $blue-primary 0%, $blue-light 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20rpx;
  box-shadow: 0 4rpx 12rpx rgba(30, 58, 95, 0.2);
  overflow: hidden;
}

.avatar-image {
  width: 100%;
  height: 100%;
  border-radius: 50%;
}

.avatar-letter {
  font-size: 36rpx;
  font-weight: 600;
  color: #FFFFFF;
}

.publisher-info {
  flex: 1;
}

.publisher-name-row {
  display: flex;
  align-items: center;
  margin-bottom: 8rpx;
}

.publisher-name {
  font-size: 30rpx;
  font-weight: 600;
  color: $blue-primary;
  margin-right: 12rpx;
}

.verified-badge {
  display: flex;
  align-items: center;
  background: linear-gradient(135deg, #E8EEF4 0%, #F0F4F8 100%);
  padding: 4rpx 12rpx;
  border-radius: 20rpx;
  border: 1rpx solid rgba(30, 58, 95, 0.1);
}

.verified-text {
  font-size: 22rpx;
  color: $blue-primary;
  margin-left: 6rpx;
  font-weight: 500;
}

.publisher-meta {
  display: flex;
  align-items: center;
}

.meta-text {
  font-size: 24rpx;
  color: $text-gray;
}

.meta-dot {
  width: 6rpx;
  height: 6rpx;
  border-radius: 50%;
  background-color: $silver;
  margin: 0 12rpx;
}

.publisher-action {
  display: flex;
  align-items: center;
  padding: 16rpx 24rpx;
  background: linear-gradient(135deg, #F8FAFC 0%, #FFFFFF 100%);
  border-radius: 30rpx;
  border: 1rpx solid $silver-light;

  &:active {
    background: linear-gradient(135deg, #E8EEF4 0%, #F0F4F8 100%);
  }
}

.action-text {
  font-size: 26rpx;
  color: $blue-primary;
  margin-right: 8rpx;
  font-weight: 500;
}

// 加载状态
.loading-state,
.empty-state {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 120rpx 32rpx;
}

.loading-spinner {
  width: 60rpx;
  height: 60rpx;
  border: 4rpx solid $silver-light;
  border-top-color: $blue-primary;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

.loading-text {
  font-size: 28rpx;
  color: $text-gray;
  margin-top: 24rpx;
}

.empty-icon {
  margin-bottom: 32rpx;
}

.empty-title {
  font-size: 32rpx;
  font-weight: 600;
  color: $blue-primary;
  margin-bottom: 16rpx;
}

.empty-desc {
  font-size: 26rpx;
  color: $text-gray;
}

// 底部占位
.bottom-space {
  height: 180rpx;
}

// 底部操作栏 - 蓝白金风格
.action-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: #FFFFFF;
  padding: 24rpx 32rpx;
  padding-bottom: calc(24rpx + env(safe-area-inset-bottom));
  border-top: 1rpx solid $silver-light;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 -4rpx 20rpx rgba(30, 58, 95, 0.08);
}

.bar-left {
  display: flex;
  align-items: center;
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-right: 40rpx;

  &:active {
    opacity: 0.7;
  }
}

.item-text {
  font-size: 22rpx;
  color: $text-gray;
  margin-top: 8rpx;
}

.bar-right {
  flex: 1;
  display: flex;
  justify-content: flex-end;
}

.contact-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24rpx 48rpx;
  background: linear-gradient(135deg, $blue-primary 0%, $blue-light 100%);
  border-radius: 40rpx;
  box-shadow: 0 4rpx 16rpx rgba(30, 58, 95, 0.3);
  border: 2rpx solid rgba(255, 255, 255, 0.2);

  &:active {
    background: linear-gradient(135deg, $blue-dark 0%, $blue-primary 100%);
    transform: translateY(2rpx);
  }
}

.btn-text {
  font-size: 28rpx;
  color: #FFFFFF;
  font-weight: 600;
  margin-left: 12rpx;
}
</style>
