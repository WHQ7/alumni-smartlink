<template>
  <view class="post-card" @click="handleClick">
    <!-- 装饰性边角 -->
    <view class="decorative-corner top-left"></view>
    <view class="decorative-corner top-right"></view>
    
    <view class="post-header">
      <Avatar :src="post.userAvatar" :name="post.userName" size="medium" />
      <view class="user-info">
        <view class="user-name-row">
          <text class="user-name">{{ post.userName }}</text>
          <view class="verified-tag" v-if="post.userVerified">
            <view class="verified-icon"></view>
            <text class="tag-text">已认证</text>
          </view>
        </view>
        <text class="post-time">{{ formatTime(post.createdAt) }}</text>
      </view>
    </view>
    
    <view class="post-body">
      <text class="post-content">{{ post.content }}</text>
      <view class="post-images" v-if="post.images && post.images.length">
        <image 
          v-for="(img, index) in post.images.slice(0, 3)" 
          :key="index"
          class="post-image"
          :src="img"
          mode="aspectFill"
          @click.stop="previewImage(index)"
        />
        <view class="image-more" v-if="post.images.length > 3">
          <text class="more-text">+{{ post.images.length - 3 }}</text>
        </view>
      </view>
    </view>
    
    <view class="post-footer">
      <view class="action-item" :class="{ active: post.isLiked }" @click.stop="handleLike">
        <view class="action-icon like-icon">
          <view class="heart-shape"></view>
        </view>
        <text class="action-text">{{ post.likeCount || 0 }}</text>
      </view>
      <view class="action-item" @click.stop="handleComment">
        <view class="action-icon comment-icon">
          <view class="comment-shape"></view>
        </view>
        <text class="action-text">{{ post.commentCount || 0 }}</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import Avatar from '@/components/common/Avatar.vue'
import Icon from '@/components/common/Icon.vue'
import { formatRelativeTime } from '@/utils/format.js'

const props = defineProps({
  post: {
    type: Object,
    required: true
  }
})

const emit = defineEmits(['click', 'like', 'comment'])

const formatTime = (time) => formatRelativeTime(time)

const handleClick = () => {
  emit('click', props.post)
}

const handleLike = () => {
  emit('like', props.post)
}

const handleComment = () => {
  emit('comment', props.post)
}

const previewImage = (index) => {
  uni.previewImage({
    urls: props.post.images,
    current: index
  })
}
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.post-card {
  background-color: $surface;
  padding: $spacing-base $page-padding;
  margin-bottom: $spacing-sm;
  border-bottom: $border-width solid $border-light;
  transition: all $transition-base;
  position: relative;

  &:active {
    background-color: $bg-level-2;
  }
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
}

.post-header {
  display: flex;
  align-items: center;
  margin-bottom: $spacing-sm;
}

.user-info {
  margin-left: $spacing-sm;
  display: flex;
  flex-direction: column;
}

.user-name-row {
  display: flex;
  align-items: center;
}

.user-name {
  font-size: $font-size-base;
  font-weight: $font-weight-semibold;
  color: $text-primary;
}

.verified-tag {
  margin-left: $spacing-xs;
  display: flex;
  align-items: center;
  padding: 2rpx $spacing-xs;
  background-color: $gold-surface;
  border-radius: $radius-xs;
  border: $border-width solid rgba($gold, 0.2);
  
  .verified-icon {
    width: 12rpx;
    height: 12rpx;
    background: $gold;
    border-radius: 50%;
    margin-right: 4rpx;
    position: relative;
    
    &::after {
      content: '';
      position: absolute;
      top: 3rpx;
      left: 4rpx;
      width: 4rpx;
      height: 6rpx;
      border: 2rpx solid $text-inverse;
      border-top: none;
      border-left: none;
      transform: rotate(45deg);
    }
  }
  
  .tag-text {
    font-size: $font-size-xs;
    color: $gold-dark;
    font-weight: $font-weight-medium;
  }
}

.post-time {
  font-size: $font-size-sm;
  color: $text-muted;
  margin-top: $spacing-2xs;
}

.post-body {
  margin-bottom: $spacing-sm;
}

.post-content {
  font-size: $font-size-base;
  color: $text-primary;
  line-height: $line-height-normal;
}

.post-images {
  display: flex;
  flex-wrap: wrap;
  margin-top: $spacing-sm;
  margin-left: -$spacing-xs;
  position: relative;
}

.post-image {
  width: 200rpx;
  height: 200rpx;
  margin-left: $spacing-xs;
  margin-bottom: $spacing-xs;
  border-radius: $radius-base;
  transition: all $transition-fast;
  
  &:active {
    transform: scale(0.95);
  }
}

.image-more {
  position: absolute;
  right: 0;
  bottom: $spacing-xs;
  width: 200rpx;
  height: 200rpx;
  margin-left: $spacing-xs;
  background: rgba($text-primary, 0.6);
  border-radius: $radius-base;
  display: flex;
  align-items: center;
  justify-content: center;
}

.more-text {
  font-size: $font-size-lg;
  color: $text-inverse;
  font-weight: $font-weight-semibold;
}

.post-footer {
  display: flex;
  align-items: center;
  padding-top: $spacing-sm;
  border-top: $border-width solid $border-light;
}

.action-item {
  display: flex;
  align-items: center;
  gap: $spacing-xs;
  margin-right: $spacing-xl;
  padding: $spacing-xs $spacing-sm;
  border-radius: $radius-sm;
  transition: all $transition-fast;

  &:active {
    background-color: $bg-level-2;
    transform: scale(0.95);
  }
  
  &.active {
    .like-icon .heart-shape {
      background: $error;
      transform: scale(1.1);
    }
    
    .action-text {
      color: $error;
    }
  }
}

.action-icon {
  width: 36rpx;
  height: 36rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

// 心形图标
.like-icon .heart-shape {
  width: 24rpx;
  height: 24rpx;
  background: $text-muted;
  position: relative;
  transform: rotate(-45deg);
  transition: all $transition-fast;
  
  &::before,
  &::after {
    content: '';
    position: absolute;
    width: 24rpx;
    height: 24rpx;
    background: inherit;
    border-radius: 50%;
  }
  
  &::before {
    top: -12rpx;
    left: 0;
  }
  
  &::after {
    top: 0;
    left: 12rpx;
  }
}

// 评论图标
.comment-icon .comment-shape {
  width: 24rpx;
  height: 20rpx;
  background: transparent;
  border: 3rpx solid $text-muted;
  border-radius: $radius-sm;
  position: relative;
  
  &::after {
    content: '';
    position: absolute;
    bottom: -6rpx;
    left: 4rpx;
    width: 0;
    height: 0;
    border-left: 6rpx solid transparent;
    border-right: 6rpx solid transparent;
    border-top: 6rpx solid $text-muted;
  }
}

.action-text {
  font-size: $font-size-sm;
  color: $text-secondary;
  transition: all $transition-fast;
}
</style>
