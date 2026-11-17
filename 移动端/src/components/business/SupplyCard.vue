<template>
  <view class="data-card supply" @click="handleClick">
    <!-- 装饰性边角 -->
    <view class="decorative-corner top-left"></view>
    <view class="decorative-corner top-right"></view>
    <view class="decorative-corner bottom-left"></view>
    <view class="decorative-corner bottom-right"></view>
    
    <view class="card-main">
      <view class="card-header-row">
        <view class="card-type-tag supply">
          <view class="tag-icon"></view>
          <text class="type-text">供给</text>
        </view>
      </view>

      <text class="card-title">{{ supply.title }}</text>

      <view class="card-info-row" v-if="supply.tags && supply.tags.length">
        <text class="info-tag" v-for="(tag, index) in supply.tags.slice(0, 3)" :key="index">{{ tag }}</text>
      </view>

      <view class="card-desc">{{ supply.description }}</view>

      <view class="card-footer-row">
        <view class="footer-left">
          <view class="user-avatar">
            <image v-if="hasValidAvatar(supply.publisher?.avatar)" class="avatar-image" :src="getAvatarUrl(supply.publisher.avatar)" mode="aspectFill" />
            <text v-else class="avatar-letter">{{ (supply.publisher?.nickname || supply.userName || 'U').charAt(0) }}</text>
          </view>
          <view class="user-info">
            <text class="user-name">{{ supply.publisher?.nickname || supply.userName || '匿名用户' }}</text>
          </view>
        </view>
        <view class="footer-right">
          <text class="category-text">{{ supply.category }}</text>
          <view class="footer-dot"></view>
          <text class="location-text" v-if="supply.location">
            <uni-icons type="location" size="12" color="#999"></uni-icons>
            {{ supply.location }}
          </text>
          <view class="footer-dot" v-if="supply.location"></view>
          <text class="time-text">{{ formatTime(supply.createdAt) }}</text>
        </view>
      </view>
    </view>

    <view class="card-action" v-if="supply.status === 'available'" @click.stop="handleMatch">
      <view class="action-btn">
        <text class="action-text">立即匹配</text>
        <view class="action-arrow"></view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed } from 'vue'
import { formatRelativeTime } from '@/utils/format.js'
import { POST_STATUS_TEXT } from '@/config/constants.js'
import { getAvatarUrl } from '@/utils/image.js'

const props = defineProps({
  supply: {
    type: Object,
    required: true
  }
})

const emit = defineEmits(['click', 'match'])

// 检查头像是否有效
const hasValidAvatar = (avatar) => {
  return avatar && avatar !== '/default-avatar.png'
}

const statusText = computed(() => POST_STATUS_TEXT[props.supply.status] || props.supply.status)

const formatTime = (time) => formatRelativeTime(time)

const handleClick = () => {
  emit('click', props.supply)
}

const handleMatch = () => {
  emit('match', props.supply)
}
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.data-card {
  background-color: $surface;
  border-radius: $radius-md;
  overflow: hidden;
  box-shadow: $shadow-base;
  margin: 0 auto $spacing-base;
  width: calc(100% - #{$page-padding * 1.5});
  max-width: calc(100% - #{$page-padding * 1.5});
  box-sizing: border-box;
  border: $border-width solid $border;
  position: relative;
  transition: all $transition-base;

  &.supply {
    border-left: 6rpx solid $gold;
  }

  &:active {
    transform: scale(0.98);
    box-shadow: $shadow-sm;
  }
}

// 装饰性边角
.decorative-corner {
  position: absolute;
  width: 20rpx;
  height: 20rpx;
  border: 2rpx solid rgba($gold, 0.25);
  pointer-events: none;
  
  &.top-left {
    top: 12rpx;
    left: 12rpx;
    border-right: none;
    border-bottom: none;
  }
  
  &.top-right {
    top: 12rpx;
    right: 12rpx;
    border-left: none;
    border-bottom: none;
  }
  
  &.bottom-left {
    bottom: 12rpx;
    left: 12rpx;
    border-right: none;
    border-top: none;
  }
  
  &.bottom-right {
    bottom: 12rpx;
    right: 12rpx;
    border-left: none;
    border-top: none;
  }
}

.card-main {
  padding: $card-padding;
}

.card-header-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: $spacing-sm;
}

.card-type-tag {
  display: flex;
  align-items: center;
  padding: $spacing-xs $spacing-sm;
  border-radius: $radius-sm;
  transition: all $transition-fast;

  &.supply {
    background-color: $gold-surface;
    border: $border-width solid rgba($gold, 0.2);

    .tag-icon {
      width: 8rpx;
      height: 8rpx;
      background: $gold;
      border-radius: 50%;
      margin-right: $spacing-xs;
    }

    .type-text { 
      color: $gold-dark; 
      font-weight: $font-weight-semibold;
    }
  }
}

.type-text {
  font-size: $font-size-xs;
  font-weight: $font-weight-semibold;
}

.card-status-tag {
  padding: $spacing-xs $spacing-sm;
  border-radius: $radius-sm;
  background-color: $bg-level-2;
  border: $border-width solid $border-light;

  &.available, &.pending {
    background-color: $gold-surface;
    border-color: rgba($gold, 0.2);

    .status-text { color: $gold-dark; }
  }

  &.processing, &.matched {
    background-color: $primary-surface;
    border-color: rgba($primary, 0.15);

    .status-text { color: $primary; }
  }

  &.completed {
    background-color: rgba($success, 0.08);
    border-color: rgba($success, 0.2);

    .status-text { color: $success; }
  }

  &.cancelled {
    background-color: rgba($error, 0.08);
    border-color: rgba($error, 0.2);

    .status-text { color: $error; }
  }
}

.status-text {
  font-size: $font-size-xs;
  font-weight: $font-weight-medium;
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

.card-info-row {
  display: flex;
  flex-wrap: wrap;
  gap: $spacing-xs;
  margin-bottom: $spacing-sm;
}

.info-tag {
  font-size: $font-size-xs;
  color: $text-secondary;
  background-color: $bg-level-2;
  padding: $spacing-xs $spacing-sm;
  border-radius: $radius-sm;
  border: $border-width solid $border-light;
  transition: all $transition-fast;
}

.card-desc {
  display: block;
  font-size: $font-size-base;
  color: $text-tertiary;
  line-height: $line-height-normal;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
  margin-bottom: $spacing-base;
}

.card-footer-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: $spacing-sm;
  border-top: $border-width solid $border;
}

.footer-left {
  display: flex;
  align-items: center;
}

.user-avatar {
  width: 52rpx;
  height: 52rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, $gold-light 0%, $gold 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: $spacing-sm;
  overflow: hidden;
  border: 2rpx solid rgba($gold, 0.3);
  transition: all $transition-fast;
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

.user-info {
  display: flex;
  flex-direction: column;
}

.user-name {
  font-size: $font-size-sm;
  color: $text-secondary;
  font-weight: $font-weight-medium;
}

.footer-right {
  display: flex;
  align-items: center;
}

.category-text {
  font-size: $font-size-xs;
  color: $text-tertiary;
}

.footer-dot {
  width: 4rpx;
  height: 4rpx;
  border-radius: 50%;
  background-color: $text-muted;
  margin: 0 $spacing-xs;
}

.location-text {
  font-size: $font-size-xs;
  color: $text-muted;
  display: flex;
  align-items: center;
}

.time-text {
  font-size: $font-size-xs;
  color: $text-muted;
}

.card-action {
  padding: $spacing-sm $card-padding;
  border-top: $border-width solid $border;
  display: flex;
  justify-content: flex-end;
}

.action-btn {
  display: flex;
  align-items: center;
  background: linear-gradient(135deg, $gold-light 0%, $gold 100%);
  padding: $spacing-sm $spacing-lg;
  border-radius: $radius-base;
  box-shadow: $shadow-gold;
  transition: all $transition-fast;

  &:active {
    transform: translateY(2rpx);
    box-shadow: $shadow-sm;
  }
}

.action-text {
  font-size: $font-size-base;
  font-weight: $font-weight-semibold;
  color: $text-inverse;
  margin-right: $spacing-xs;
}

.action-arrow {
  width: 12rpx;
  height: 12rpx;
  border-top: 2rpx solid $text-inverse;
  border-right: 2rpx solid $text-inverse;
  transform: rotate(45deg);
}
</style>
