<template>
  <view class="verified-badge" :class="`badge-${size}`" v-if="verified">
    <view class="badge-inner">
      <text class="badge-v">V</text>
      <view class="badge-shine"></view>
    </view>
  </view>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  verified: {
    type: Boolean,
    default: false
  },
  size: {
    type: String,
    default: 'small',
    validator: (value) => ['small', 'medium', 'large'].includes(value)
  }
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.verified-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  position: relative;
}

.badge-inner {
  background: linear-gradient(135deg, $gold-light 0%, $gold 50%, $gold-dark 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: $shadow-gold;
  border: 2rpx solid $surface;
  position: relative;
  overflow: hidden;
  animation: shimmer 3s ease-in-out infinite;
}

@keyframes shimmer {
  0%, 100% {
    box-shadow: $shadow-gold;
  }
  50% {
    box-shadow: 0 0 20rpx rgba($gold, 0.6);
  }
}

.badge-shine {
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: linear-gradient(
    45deg,
    transparent 30%,
    rgba($text-inverse, 0.3) 50%,
    transparent 70%
  );
  animation: shine 3s ease-in-out infinite;
}

@keyframes shine {
  0% {
    transform: translateX(-100%) rotate(45deg);
  }
  100% {
    transform: translateX(100%) rotate(45deg);
  }
}

.badge-v {
  color: $text-inverse;
  font-weight: $font-weight-bold;
  font-style: italic;
  position: relative;
  z-index: 1;
}

.badge-small {
  .badge-inner {
    width: 28rpx;
    height: 28rpx;
  }
  
  .badge-v {
    font-size: $font-size-xs;
  }
}

.badge-medium {
  .badge-inner {
    width: 36rpx;
    height: 36rpx;
  }
  
  .badge-v {
    font-size: $font-size-sm;
  }
}

.badge-large {
  .badge-inner {
    width: 44rpx;
    height: 44rpx;
  }
  
  .badge-v {
    font-size: $font-size-base;
  }
}
</style>
