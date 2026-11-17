<template>
  <view class="loading-wrapper" v-if="loading">
    <view class="loading-spinner">
      <view class="spinner-ring ring-1"></view>
      <view class="spinner-ring ring-2"></view>
      <view class="spinner-ring ring-3"></view>
      <view class="spinner-dot"></view>
    </view>
    <text class="loading-text" v-if="text">{{ text }}</text>
  </view>
</template>

<script setup>
defineProps({
  loading: {
    type: Boolean,
    default: true
  },
  text: {
    type: String,
    default: ''
  }
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.loading-wrapper {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: $spacing-2xl;
}

.loading-spinner {
  width: 64rpx;
  height: 64rpx;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
}

.spinner-ring {
  position: absolute;
  width: 100%;
  height: 100%;
  border-radius: 50%;
  border: 3rpx solid transparent;
  
  &.ring-1 {
    border-top-color: $gold;
    animation: spin 1.2s linear infinite;
  }
  
  &.ring-2 {
    width: 80%;
    height: 80%;
    border-right-color: $gold-light;
    animation: spin 1s linear infinite reverse;
  }
  
  &.ring-3 {
    width: 60%;
    height: 60%;
    border-bottom-color: $gold-dark;
    animation: spin 0.8s linear infinite;
  }
}

.spinner-dot {
  width: 12rpx;
  height: 12rpx;
  background: linear-gradient(135deg, $gold-light 0%, $gold 100%);
  border-radius: 50%;
  animation: pulse 1s ease-in-out infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
    opacity: 1;
  }
  50% {
    transform: scale(0.8);
    opacity: 0.6;
  }
}

.loading-text {
  margin-top: $spacing-base;
  font-size: $font-size-sm;
  color: $text-muted;
}
</style>
