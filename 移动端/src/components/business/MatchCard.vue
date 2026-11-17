<template>
  <view class="match-card" @click="handleClick">
    <!-- 匹配度分数区域 -->
    <view class="match-score-section">
      <view class="decorative-corner top-left"></view>
      <view class="decorative-corner top-right"></view>
      <view class="decorative-corner bottom-left"></view>
      <view class="decorative-corner bottom-right"></view>
      
      <view class="score-circle" :class="scoreLevel">
        <text class="score-number">{{ matchData.matchScore }}</text>
        <text class="score-unit">%</text>
      </view>
      <view class="score-label">
        <text class="label-text">匹配度</text>
      </view>
    </view>

    <!-- 卡片主体 -->
    <view class="card-main">
      <!-- 类型标签 -->
      <view class="card-header-row">
        <view class="card-type-tag" :class="matchData.postType">
          <text class="type-text">{{ postTypeText }}</text>
        </view>
        <view class="category-tag">
          <text class="category-text">{{ matchData.category }}</text>
        </view>
      </view>

      <!-- 标题 -->
      <text class="card-title">{{ matchData.title }}</text>

      <!-- 内容摘要 -->
      <view class="card-content">{{ matchData.content }}</view>

      <!-- 标签列表 -->
      <view class="tags-section" v-if="matchData.tags && matchData.tags.length">
        <view class="section-title">
          <view class="title-decorator"></view>
          <text class="title-text">标签</text>
        </view>
        <view class="tags-list">
          <text class="tag-item" v-for="(tag, index) in matchData.tags" :key="index">{{ tag }}</text>
        </view>
      </view>

      <!-- AI 关键词列表 -->
      <view class="keywords-section" v-if="matchData.aiKeywords && matchData.aiKeywords.length">
        <view class="section-title">
          <view class="title-decorator gold"></view>
          <text class="title-text ai-title">AI 关键词</text>
        </view>
        <view class="keywords-list">
          <text class="keyword-item" v-for="(keyword, index) in matchData.aiKeywords" :key="index">{{ keyword }}</text>
        </view>
      </view>

      <!-- AI 分析内容 -->
      <view class="ai-analysis-section" v-if="matchData.aiMatchDescription">
        <view class="section-title">
          <view class="title-decorator gold"></view>
          <text class="title-text ai-title">AI 匹配分析</text>
        </view>
        <view class="ai-analysis-content">
          <text class="analysis-text">{{ matchData.aiMatchDescription }}</text>
        </view>
      </view>

      <!-- 匹配原因 -->
      <view class="reasons-section" v-if="matchData.matchReasons && matchData.matchReasons.length">
        <view class="section-title">
          <view class="title-decorator"></view>
          <text class="title-text">匹配原因</text>
        </view>
        <view class="reasons-list">
          <view class="reason-item" v-for="(reason, index) in matchData.matchReasons" :key="index">
            <view class="reason-dot"></view>
            <text class="reason-text">{{ reason }}</text>
          </view>
        </view>
      </view>

      <!-- 发布者信息 -->
      <view class="publisher-section">
        <view class="publisher-info">
          <view class="publisher-avatar">
            <image v-if="matchData.publisher.avatar" class="avatar-image" :src="getAvatarUrl(matchData.publisher.avatar)" mode="aspectFill" />
            <text v-else class="avatar-letter">{{ (matchData.publisher.nickname || 'U').charAt(0) }}</text>
          </view>
          <view class="publisher-details">
            <view class="publisher-name-row">
              <text class="publisher-name">{{ matchData.publisher.nickname || '匿名用户' }}</text>
              <view class="verified-badge" v-if="matchData.publisher.isVerified">
                <uni-icons type="checkbox-filled" size="14" color="#10B981"></uni-icons>
                <text class="verified-text">已认证</text>
              </view>
            </view>
            <view class="publisher-meta">
              <text class="meta-text" v-if="matchData.publisher.college">{{ matchData.publisher.college }}</text>
              <view class="meta-dot" v-if="matchData.publisher.college && matchData.publisher.graduationYear"></view>
              <text class="meta-text" v-if="matchData.publisher.graduationYear">{{ matchData.publisher.graduationYear }}届</text>
            </view>
          </view>
        </view>
      </view>

      <!-- 操作按钮 -->
      <view class="action-buttons">
        <view class="btn btn-secondary" @click.stop="handleViewDetail">
          <text class="btn-text">查看详情</text>
        </view>
        <view class="btn btn-primary" @click.stop="handleApply">
          <text class="btn-text">申请联系</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed } from 'vue'
import { getAvatarUrl } from '@/utils/image.js'

const props = defineProps({
  matchData: {
    type: Object,
    required: true
  }
})

const emit = defineEmits(['click', 'apply', 'viewDetail'])

// 帖子类型文本
const postTypeText = computed(() => {
  return props.matchData.postType === 'need' ? '需求' : '供给'
})

// 匹配度等级
const scoreLevel = computed(() => {
  const score = props.matchData.matchScore
  if (score >= 80) return 'high'
  if (score >= 60) return 'medium'
  return 'low'
})

// 点击卡片
const handleClick = () => {
  emit('click', props.matchData)
}

// 申请联系
const handleApply = () => {
  emit('apply', props.matchData)
}

// 查看详情
const handleViewDetail = () => {
  emit('viewDetail', props.matchData)
}
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.match-card {
  background-color: $surface;
  border-radius: $radius-md;
  overflow: hidden;
  box-shadow: $shadow-base;
  margin: 0 auto $spacing-base;
  width: calc(100% - #{$page-padding * 1.5});
  max-width: calc(100% - #{$page-padding * 1.5});
  box-sizing: border-box;
  border: $border-width solid $border;
  transition: all $transition-base;

  &:active {
    transform: scale(0.98);
    box-shadow: $shadow-sm;
  }
}

.match-score-section {
  background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
  padding: $spacing-xl;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  position: relative;
  
  // 装饰性内边框
  &::before {
    content: '';
    position: absolute;
    top: $spacing-sm;
    left: $spacing-sm;
    right: $spacing-sm;
    bottom: $spacing-sm;
    border: $border-width solid rgba($gold, 0.3);
    border-radius: $radius-sm;
    pointer-events: none;
  }
}

// 装饰性边角
.decorative-corner {
  position: absolute;
  width: 24rpx;
  height: 24rpx;
  border: 2rpx solid rgba($gold, 0.4);
  
  &.top-left {
    top: 16rpx;
    left: 16rpx;
    border-right: none;
    border-bottom: none;
  }
  
  &.top-right {
    top: 16rpx;
    right: 16rpx;
    border-left: none;
    border-bottom: none;
  }
  
  &.bottom-left {
    bottom: 16rpx;
    left: 16rpx;
    border-right: none;
    border-top: none;
  }
  
  &.bottom-right {
    bottom: 16rpx;
    right: 16rpx;
    border-left: none;
    border-top: none;
  }
}

.score-circle {
  width: 120rpx;
  height: 120rpx;
  border-radius: 50%;
  background-color: rgba($text-inverse, 0.08);
  border: 4rpx solid $gold;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: $spacing-sm;
  transition: all $transition-base;

  &.high {
    background-color: rgba($success, 0.15);
    border-color: $success;
    box-shadow: 0 0 20rpx rgba($success, 0.3);
  }

  &.medium {
    background-color: rgba($gold, 0.15);
    border-color: $gold;
    box-shadow: 0 0 20rpx rgba($gold, 0.3);
  }

  &.low {
    background-color: rgba($info, 0.15);
    border-color: $info;
    box-shadow: 0 0 20rpx rgba($info, 0.3);
  }
}

.score-number {
  font-family: $font-family-serif;
  font-size: $font-size-xxl;
  font-weight: $font-weight-bold;
  color: $text-inverse;
}

.score-unit {
  font-size: $font-size-sm;
  font-weight: $font-weight-medium;
  color: $text-inverse;
  margin-left: $spacing-2xs;
}

.score-label {
  .label-text {
    font-size: $font-size-sm;
    color: $text-inverse-muted;
  }
}

// 卡片主体
.card-main {
  padding: $spacing-base;
}

.card-header-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: $spacing-sm;
}

.card-type-tag {
  padding: $spacing-xs $spacing-sm;
  border-radius: $radius-sm;
  transition: all $transition-fast;

  &.need {
    background-color: rgba($error, 0.08);
    border: $border-width solid rgba($error, 0.2);

    .type-text {
      color: $error;
    }
  }

  &.supply {
    background-color: rgba($success, 0.08);
    border: $border-width solid rgba($success, 0.2);

    .type-text {
      color: $success;
    }
  }
}

.type-text {
  font-size: $font-size-xs;
  font-weight: $font-weight-semibold;
}

.category-tag {
  padding: $spacing-xs $spacing-sm;
  border-radius: $radius-sm;
  background-color: $bg-level-3;
  border: $border-width solid $border-light;

  .category-text {
    font-size: $font-size-xs;
    color: $text-tertiary;
  }
}

.card-title {
  display: block;
  font-family: $font-family-serif;
  font-size: $font-size-lg;
  font-weight: $font-weight-semibold;
  color: $text-primary;
  margin-bottom: $spacing-sm;
  line-height: $line-height-tight;
}

.card-content {
  font-size: $font-size-base;
  color: $text-tertiary;
  line-height: $line-height-normal;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
  margin-bottom: $spacing-sm;
}

.section-title {
  margin-bottom: $spacing-sm;
  display: flex;
  align-items: center;

  .title-decorator {
    width: 4rpx;
    height: 20rpx;
    background: $primary;
    margin-right: $spacing-xs;
    border-radius: 2rpx;
    
    &.gold {
      background: $gold;
    }
  }

  .title-text {
    font-size: $font-size-sm;
    font-weight: $font-weight-semibold;
    color: $text-primary;
  }

  .ai-title {
    color: $gold;
  }
}

// 标签列表
.tags-section {
  margin-bottom: $spacing-sm;
}

.tags-list {
  display: flex;
  flex-wrap: wrap;
  gap: $spacing-xs;
}

.tag-item {
  font-size: $font-size-xs;
  color: $text-secondary;
  background-color: $bg-level-2;
  padding: $spacing-xs $spacing-sm;
  border-radius: $radius-sm;
  border: $border-width solid $border-light;
  transition: all $transition-fast;
}

// AI 关键词列表
.keywords-section {
  margin-bottom: $spacing-sm;
}

.keywords-list {
  display: flex;
  flex-wrap: wrap;
  gap: $spacing-xs;
}

.keyword-item {
  font-size: $font-size-xs;
  color: $primary;
  background-color: $primary-surface;
  padding: $spacing-xs $spacing-sm;
  border-radius: $radius-sm;
  border: $border-width solid rgba($primary, 0.15);
  transition: all $transition-fast;
}

// AI 分析内容
.ai-analysis-section {
  margin-bottom: $spacing-sm;
}

.ai-analysis-content {
  background-color: $primary-surface;
  padding: $spacing-base;
  border-radius: $radius-base;
  border-left: 4rpx solid $primary;
  position: relative;
  
  &::before {
    content: '';
    position: absolute;
    top: 0;
    right: 0;
    width: 60rpx;
    height: 60rpx;
    background: linear-gradient(135deg, transparent 50%, rgba($gold, 0.05) 50%);
    border-radius: 0 $radius-base 0 0;
  }
}

.analysis-text {
  font-size: $font-size-sm;
  color: $primary;
  line-height: $line-height-normal;
}

// 匹配原因
.reasons-section {
  margin-bottom: $spacing-sm;
}

.reasons-list {
  background-color: $bg-level-2;
  padding: $spacing-base;
  border-radius: $radius-base;
  border: $border-width solid $border-light;
}

.reason-item {
  display: flex;
  align-items: flex-start;
  margin-bottom: $spacing-sm;

  &:last-child {
    margin-bottom: 0;
  }
}

.reason-dot {
  width: 8rpx;
  height: 8rpx;
  border-radius: 50%;
  background-color: $gold;
  margin-top: 12rpx;
  margin-right: $spacing-sm;
  flex-shrink: 0;
}

.reason-text {
  font-size: $font-size-sm;
  color: $text-secondary;
  line-height: $line-height-normal;
  flex: 1;
}

// 发布者信息
.publisher-section {
  padding-top: $spacing-sm;
  border-top: $border-width solid $border;
  margin-bottom: $spacing-base;
}

.publisher-info {
  display: flex;
  align-items: center;
}

.publisher-avatar {
  width: 56rpx;
  height: 56rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: $spacing-sm;
  overflow: hidden;
  border: 2rpx solid rgba($gold, 0.3);
}

.avatar-image {
  width: 100%;
  height: 100%;
  border-radius: 50%;
}

.avatar-letter {
  font-size: $font-size-base;
  font-weight: $font-weight-semibold;
  color: $text-inverse;
}

.publisher-details {
  flex: 1;
}

.publisher-name-row {
  display: flex;
  align-items: center;
  margin-bottom: $spacing-2xs;
}

.publisher-name {
  font-size: $font-size-base;
  font-weight: $font-weight-semibold;
  color: $text-primary;
  margin-right: $spacing-xs;
}

.verified-badge {
  display: flex;
  align-items: center;
  background-color: rgba($success, 0.08);
  padding: 2rpx $spacing-xs;
  border-radius: $radius-xs;
}

.verified-text {
  font-size: $font-size-xs;
  color: $success;
  margin-left: $spacing-2xs;
}

.publisher-meta {
  display: flex;
  align-items: center;
}

.meta-text {
  font-size: $font-size-xs;
  color: $text-tertiary;
}

.meta-dot {
  width: 4rpx;
  height: 4rpx;
  border-radius: 50%;
  background-color: $text-muted;
  margin: 0 $spacing-xs;
}

// 操作按钮
.action-buttons {
  display: flex;
  gap: $spacing-sm;
  padding-top: $spacing-sm;
  border-top: $border-width solid $border;
}

.btn {
  flex: 1;
  padding: $spacing-base;
  border-radius: $radius-sm;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all $transition-fast;

  &.btn-secondary {
    background-color: $bg-level-2;
    border: $border-width solid $border;

    .btn-text {
      color: $text-secondary;
    }
    
    &:active {
      background-color: $bg-level-3;
    }
  }

  &.btn-primary {
    background: linear-gradient(135deg, $gold-light 0%, $gold 100%);
    border: none;
    box-shadow: $shadow-gold;

    .btn-text {
      color: $text-inverse;
    }
    
    &:active {
      transform: translateY(2rpx);
      box-shadow: $shadow-sm;
    }
  }
}

.btn-text {
  font-size: $font-size-base;
  font-weight: $font-weight-medium;
}
</style>
