<template>
  <button 
    class="custom-btn" 
    :class="[`btn-${type}`, `btn-${size}`, { 'btn-block': block, 'btn-disabled': disabled }]"
    :disabled="disabled"
    @click="handleClick"
  >
    <text class="btn-text"><slot></slot></text>
    <view class="btn-shine"></view>
  </button>
</template>

<script setup>
const props = defineProps({
  type: {
    type: String,
    default: 'primary',
    validator: (value) => ['primary', 'secondary', 'gold', 'text'].includes(value)
  },
  size: {
    type: String,
    default: 'medium',
    validator: (value) => ['small', 'medium', 'large'].includes(value)
  },
  block: {
    type: Boolean,
    default: false
  },
  disabled: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['click'])

const handleClick = () => {
  if (!props.disabled) {
    emit('click')
  }
}
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.custom-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border: none;
  border-radius: $radius-base;
  transition: all $transition-fast;
  position: relative;
  overflow: hidden;
  
  &::after {
    display: none;
  }
}

.btn-text {
  font-weight: $font-weight-medium;
  position: relative;
  z-index: 1;
}

.btn-shine {
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(
    90deg,
    transparent 0%,
    rgba($text-inverse, 0.2) 50%,
    transparent 100%
  );
  transition: left 0.5s ease;
}

.custom-btn:active .btn-shine {
  left: 100%;
}

.btn-primary {
  background: linear-gradient(135deg, $primary-light 0%, $primary 100%);
  color: $text-inverse;
  box-shadow: $shadow-primary;
  
  &:active {
    background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
    transform: translateY(2rpx);
    box-shadow: $shadow-sm;
  }
}

.btn-secondary {
  background-color: $surface;
  color: $primary;
  border: $border-width solid $primary;
  
  &:active {
    background-color: $primary-surface;
    transform: translateY(2rpx);
  }
}

.btn-gold {
  background: linear-gradient(135deg, $gold-light 0%, $gold 50%, $gold-dark 100%);
  color: $text-inverse;
  box-shadow: $shadow-gold;
  
  &:active {
    transform: translateY(2rpx);
    box-shadow: $shadow-sm;
  }
}

.btn-text-style {
  background-color: transparent;
  color: $primary;
  
  &:active {
    opacity: $opacity-active;
  }
}

.btn-small {
  padding: $spacing-xs $spacing-base;
  font-size: $font-size-sm;
  height: $btn-height-sm;
}

.btn-medium {
  padding: $spacing-sm $spacing-lg;
  font-size: $font-size-base;
  height: $btn-height-base;
}

.btn-large {
  padding: $spacing-base $spacing-xl;
  font-size: $font-size-md;
  height: $btn-height-lg;
}

.btn-block {
  width: 100%;
}

.btn-disabled {
  opacity: $opacity-disabled;
  cursor: not-allowed;
  box-shadow: none;
  
  &:active {
    transform: none;
  }
}
</style>
