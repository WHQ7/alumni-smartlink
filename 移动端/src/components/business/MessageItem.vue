<template>
  <view class="message-item" @click="handleClick">
    <view class="message-avatar">
      <Avatar :src="message.userAvatar" :name="message.userName" size="medium" />
      <view class="unread-badge" v-if="message.unreadCount > 0">
        <text class="badge-text">{{ message.unreadCount > 99 ? '99+' : message.unreadCount }}</text>
      </view>
    </view>
    <view class="message-content">
      <view class="message-header">
        <view class="user-info">
          <text class="user-name">{{ message.userName }}</text>
          <view class="online-dot" v-if="message.isOnline"></view>
        </view>
        <text class="message-time">{{ formatTime(message.lastMessageTime) }}</text>
      </view>
      <text class="message-preview">{{ message.lastMessage }}</text>
    </view>
    <view class="message-arrow">
      <view class="arrow-icon"></view>
    </view>
  </view>
</template>

<script setup>
import Avatar from '@/components/common/Avatar.vue'
import { formatRelativeTime } from '@/utils/format.js'

const props = defineProps({
  message: {
    type: Object,
    required: true
  }
})

const emit = defineEmits(['click'])

const formatTime = (time) => formatRelativeTime(time)

const handleClick = () => {
  emit('click', props.message)
}
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.message-item {
  display: flex;
  align-items: center;
  padding: $spacing-base $page-padding;
  background-color: $surface;
  position: relative;
  transition: all $transition-base;
  
  &:active {
    background-color: $bg-level-2;
    transform: scale(0.99);
  }
  
  // 分隔线装饰
  &::after {
    content: '';
    position: absolute;
    bottom: 0;
    left: $page-padding + $avatar-base + $spacing-sm;
    right: $page-padding;
    height: $border-width;
    background: linear-gradient(90deg, $border 0%, transparent 100%);
  }
  
  &:last-child::after {
    display: none;
  }
}

.message-avatar {
  position: relative;
  margin-right: $spacing-sm;
}

.unread-badge {
  position: absolute;
  top: -8rpx;
  right: -8rpx;
  min-width: 32rpx;
  height: 32rpx;
  background: linear-gradient(135deg, $error 0%, darken($error, 10%) 100%);
  border-radius: $radius-full;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 $spacing-xs;
  border: 2rpx solid $surface;
  box-shadow: 0 2rpx 8rpx rgba($error, 0.4);
  animation: pulse 2s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.05);
  }
}

.badge-text {
  font-size: $font-size-xs;
  color: $text-inverse;
  font-weight: $font-weight-semibold;
}

.message-content {
  flex: 1;
  overflow: hidden;
}

.message-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: $spacing-xs;
}

.user-info {
  display: flex;
  align-items: center;
  gap: $spacing-xs;
}

.user-name {
  font-size: $font-size-md;
  font-weight: $font-weight-semibold;
  color: $text-primary;
}

.online-dot {
  width: 12rpx;
  height: 12rpx;
  border-radius: 50%;
  background: $success;
  border: 2rpx solid $surface;
  box-shadow: 0 0 8rpx rgba($success, 0.5);
}

.message-time {
  font-size: $font-size-sm;
  color: $text-muted;
}

.message-preview {
  font-size: $font-size-base;
  color: $text-tertiary;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  line-height: $line-height-normal;
}

.message-arrow {
  margin-left: $spacing-sm;
  display: flex;
  align-items: center;
}

.arrow-icon {
  width: 12rpx;
  height: 12rpx;
  border-top: 2rpx solid $text-muted;
  border-right: 2rpx solid $text-muted;
  transform: rotate(45deg);
  transition: all $transition-fast;
}

.message-item:active .arrow-icon {
  border-color: $primary;
  transform: rotate(45deg) translateX(2rpx);
}
</style>
