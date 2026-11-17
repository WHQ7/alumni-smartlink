<template>
  <view class="tag" :class="`tag-${type}`">
    <view class="tag-decoration" v-if="type === 'gold' || type === 'primary'"></view>
    <text class="tag-text"><slot></slot></text>
  </view>
</template>

<script setup>
defineProps({
  type: {
    type: String,
    default: 'default',
    validator: (value) => ['default', 'primary', 'success', 'warning', 'error', 'gold'].includes(value)
  }
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.tag {
  display: inline-flex;
  align-items: center;
  padding: $spacing-xs $spacing-sm;
  border-radius: $radius-sm;
  position: relative;
  transition: all $transition-fast;
}

.tag-decoration {
  position: absolute;
  left: $spacing-xs;
  width: 4rpx;
  height: 16rpx;
  border-radius: 2rpx;
  background: currentColor;
  opacity: 0.6;
}

.tag-text {
  font-size: $font-size-xs;
  font-weight: $font-weight-medium;
  line-height: 1;
}

.tag-default {
  background-color: $bg-level-3;
  border: $border-width solid $border;
  
  .tag-text {
    color: $text-secondary;
  }
}

.tag-primary {
  background-color: $primary-surface;
  border: $border-width solid rgba($primary, 0.15);
  
  .tag-text {
    color: $primary;
  }
  
  .tag-decoration {
    background: $primary;
  }
}

.tag-success {
  background-color: rgba($success, 0.08);
  border: $border-width solid rgba($success, 0.2);
  
  .tag-text {
    color: $success;
  }
}

.tag-warning {
  background-color: rgba($warning, 0.08);
  border: $border-width solid rgba($warning, 0.2);
  
  .tag-text {
    color: $warning;
  }
}

.tag-error {
  background-color: rgba($error, 0.08);
  border: $border-width solid rgba($error, 0.2);
  
  .tag-text {
    color: $error;
  }
}

.tag-gold {
  background: linear-gradient(135deg, rgba($gold-light, 0.1) 0%, rgba($gold, 0.08) 100%);
  border: $border-width solid rgba($gold, 0.25);
  
  .tag-text {
    color: $gold-dark;
    font-weight: $font-weight-semibold;
  }
  
  .tag-decoration {
    background: linear-gradient(180deg, $gold-light 0%, $gold 100%);
    opacity: 1;
  }
}
</style>
