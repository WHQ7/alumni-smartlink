<template>
  <view class="card" :class="{ 'card-clickable': clickable }" @click="handleClick">
    <!-- 装饰性边角 -->
    <view class="decorative-corner top-left"></view>
    <view class="decorative-corner top-right"></view>
    <view class="decorative-corner bottom-left"></view>
    <view class="decorative-corner bottom-right"></view>
    
    <view class="card-header" v-if="title || $slots.header">
      <view class="header-decoration"></view>
      <text class="card-title" v-if="title">{{ title }}</text>
      <slot name="header"></slot>
    </view>
    <view class="card-body">
      <slot></slot>
    </view>
    <view class="card-footer" v-if="$slots.footer">
      <slot name="footer"></slot>
    </view>
  </view>
</template>

<script setup>
const props = defineProps({
  title: {
    type: String,
    default: ''
  },
  clickable: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['click'])

const handleClick = () => {
  if (props.clickable) {
    emit('click')
  }
}
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.card {
  background-color: $surface;
  border-radius: $radius-md;
  padding: $card-padding;
  box-shadow: $shadow-base;
  margin-bottom: $spacing-base;
  position: relative;
  border: $border-width solid $border;
  transition: all $transition-base;
}

// 装饰性边角
.decorative-corner {
  position: absolute;
  width: 16rpx;
  height: 16rpx;
  border: 2rpx solid rgba($gold, 0.2);
  pointer-events: none;
  
  &.top-left {
    top: 8rpx;
    left: 8rpx;
    border-right: none;
    border-bottom: none;
  }
  
  &.top-right {
    top: 8rpx;
    right: 8rpx;
    border-left: none;
    border-bottom: none;
  }
  
  &.bottom-left {
    bottom: 8rpx;
    left: 8rpx;
    border-right: none;
    border-top: none;
  }
  
  &.bottom-right {
    bottom: 8rpx;
    right: 8rpx;
    border-left: none;
    border-top: none;
  }
}

.card-clickable {
  cursor: pointer;
  
  &:active {
    opacity: $opacity-active;
    transform: scale(0.98);
    box-shadow: $shadow-sm;
  }
}

.card-header {
  display: flex;
  align-items: center;
  margin-bottom: $spacing-sm;
  padding-bottom: $spacing-sm;
  border-bottom: $border-width solid $border;
  position: relative;
}

.header-decoration {
  width: 4rpx;
  height: 24rpx;
  background: linear-gradient(180deg, $gold-light 0%, $gold 100%);
  margin-right: $spacing-sm;
  border-radius: 2rpx;
}

.card-title {
  font-family: $font-family-serif;
  font-size: $font-size-lg;
  font-weight: $font-weight-semibold;
  color: $text-primary;
}

.card-body {
  color: $text-secondary;
  font-size: $font-size-base;
  line-height: $line-height-normal;
}

.card-footer {
  margin-top: $spacing-sm;
  padding-top: $spacing-sm;
  border-top: $border-width solid $border;
}
</style>
