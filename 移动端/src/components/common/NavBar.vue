<template>
  <view class="nav-bar" :style="{ background: bgColor }">
    <!-- 装饰性底部线条 -->
    <view class="nav-decoration"></view>
    
    <view class="nav-left" @click="handleBack" v-if="showBack">
      <view class="back-icon">
        <view class="icon-line"></view>
      </view>
    </view>
    <view class="nav-title">
      <text class="title-text">{{ title }}</text>
    </view>
    <view class="nav-right">
      <slot name="right"></slot>
    </view>
  </view>
</template>

<script setup>
const props = defineProps({
  title: {
    type: String,
    default: ''
  },
  showBack: {
    type: Boolean,
    default: true
  },
  bgColor: {
    type: String,
    default: '#FFFFFF'
  }
})

const emit = defineEmits(['back'])

const handleBack = () => {
  emit('back')
  uni.navigateBack({
    fail: () => {
      uni.switchTab({ url: '/pages/index/index' })
    }
  })
}
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.nav-bar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: $z-fixed;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: $nav-height;
  padding: 0 $page-padding;
  padding-top: var(--status-bar-height, 44rpx);
  box-shadow: $shadow-sm;
  position: relative;
}

.nav-decoration {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 2rpx;
  background: linear-gradient(
    90deg,
    transparent 0%,
    rgba($gold, 0.3) 20%,
    rgba($gold, 0.5) 50%,
    rgba($gold, 0.3) 80%,
    transparent 100%
  );
}

.nav-left {
  width: 80rpx;
  display: flex;
  align-items: center;
  transition: all $transition-fast;
  
  &:active {
    opacity: $opacity-active;
  }
}

.back-icon {
  width: 24rpx;
  height: 24rpx;
  position: relative;
  transition: all $transition-fast;
}

.icon-line {
  position: absolute;
  width: 16rpx;
  height: 3rpx;
  background: $primary;
  border-radius: 2rpx;
  
  &::before,
  &::after {
    content: '';
    position: absolute;
    width: 12rpx;
    height: 3rpx;
    background: $primary;
    border-radius: 2rpx;
  }
  
  &::before {
    top: -4rpx;
    left: 0;
    transform: rotate(-45deg);
    transform-origin: left bottom;
  }
  
  &::after {
    top: 4rpx;
    left: 0;
    transform: rotate(45deg);
    transform-origin: left top;
  }
}

.nav-left:active .icon-line {
  transform: translateX(-2rpx);
}

.nav-title {
  flex: 1;
  text-align: center;
}

.title-text {
  font-family: $font-family-serif;
  font-size: $font-size-lg;
  font-weight: $font-weight-semibold;
  color: $text-primary;
}

.nav-right {
  width: 80rpx;
  display: flex;
  align-items: center;
  justify-content: flex-end;
}
</style>
