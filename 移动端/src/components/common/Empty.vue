<template>
  <view class="empty-state">
    <view class="empty-icon">
      <view class="icon-box">
        <view class="icon-line line-1"></view>
        <view class="icon-line line-2"></view>
        <view class="icon-line line-3"></view>
        <view class="icon-dot"></view>
      </view>
    </view>
    <text class="empty-text">{{ text }}</text>
    <slot name="action"></slot>
  </view>
</template>

<script setup>
defineProps({
  text: {
    type: String,
    default: '暂无数据'
  }
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: $spacing-3xl $page-padding;
}

.empty-icon {
  margin-bottom: $spacing-base;
}

.icon-box {
  width: 160rpx;
  height: 160rpx;
  background: linear-gradient(135deg, $bg-level-2 0%, $bg-level-3 100%);
  border-radius: $radius-lg;
  border: $border-width solid $border;
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: $spacing-sm;
  
  &::before {
    content: '';
    position: absolute;
    top: -8rpx;
    right: -8rpx;
    width: 24rpx;
    height: 24rpx;
    background: linear-gradient(135deg, $gold-light 0%, $gold 100%);
    border-radius: 50%;
    border: 2rpx solid $surface;
    box-shadow: $shadow-gold;
  }
}

.icon-line {
  width: 80rpx;
  height: 8rpx;
  background: $border;
  border-radius: 4rpx;
  opacity: 0.6;
  
  &.line-1 {
    width: 60rpx;
  }
  
  &.line-2 {
    width: 100rpx;
  }
  
  &.line-3 {
    width: 70rpx;
  }
}

.icon-dot {
  width: 16rpx;
  height: 16rpx;
  background: $gold;
  border-radius: 50%;
  opacity: 0.5;
  margin-top: $spacing-xs;
}

.empty-text {
  font-size: $font-size-base;
  color: $text-muted;
  margin-bottom: $spacing-base;
  text-align: center;
  line-height: $line-height-normal;
}
</style>
