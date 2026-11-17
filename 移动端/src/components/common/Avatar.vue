<template>
  <view class="avatar" :class="`avatar-${size}`" @click="handleClick">
    <image 
      v-if="src" 
      class="avatar-image" 
      :src="src" 
      mode="aspectFill"
    />
    <view v-else class="avatar-placeholder">
      <text class="avatar-text">{{ placeholderText }}</text>
    </view>
    <view class="avatar-border"></view>
  </view>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  src: {
    type: String,
    default: ''
  },
  name: {
    type: String,
    default: ''
  },
  size: {
    type: String,
    default: 'medium',
    validator: (value) => ['small', 'medium', 'large'].includes(value)
  }
})

const emit = defineEmits(['click'])

const placeholderText = computed(() => {
  if (props.name) {
    return props.name.substring(0, 1)
  }
  return ''
})

const handleClick = () => {
  emit('click')
}
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.avatar {
  border-radius: 50%;
  overflow: hidden;
  background-color: $bg-level-3;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  transition: all $transition-base;
  
  &:active {
    transform: scale(0.95);
  }
}

.avatar-border {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  border-radius: 50%;
  border: 2rpx solid rgba($gold, 0.3);
  pointer-events: none;
  transition: all $transition-fast;
}

.avatar:active .avatar-border {
  border-color: rgba($gold, 0.6);
}

.avatar-small {
  width: $avatar-sm;
  height: $avatar-sm;
}

.avatar-medium {
  width: $avatar-base;
  height: $avatar-base;
}

.avatar-large {
  width: $avatar-lg;
  height: $avatar-lg;
}

.avatar-image {
  width: 100%;
  height: 100%;
}

.avatar-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, $primary-light 0%, $primary 100%);
  position: relative;
  
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: linear-gradient(
      135deg,
      transparent 0%,
      rgba($text-inverse, 0.1) 50%,
      transparent 100%
    );
  }
}

.avatar-text {
  color: $text-inverse;
  font-weight: $font-weight-semibold;
  position: relative;
  z-index: 1;
}

.avatar-small .avatar-text {
  font-size: $font-size-sm;
}

.avatar-medium .avatar-text {
  font-size: $font-size-base;
}

.avatar-large .avatar-text {
  font-size: $font-size-xl;
}
</style>
