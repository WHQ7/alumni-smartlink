<template>
  <view class="search-picker">
    <view class="picker-trigger" @click="openPicker">
      <text class="input-icon">{{ icon }}</text>
      <text class="picker-text" :class="{ placeholder: !selectedItem }">
        {{ selectedItem ? selectedItem.name : placeholder }}
      </text>
      <view class="picker-arrow">
        <view class="arrow-icon"></view>
      </view>
    </view>
    
    <view class="picker-popup" v-if="showPopup" @click.self="closePicker">
      <view class="popup-content" @click.stop>
        <view class="popup-header">
          <text class="popup-title">{{ title }}</text>
          <view class="popup-close" @click="closePicker">
            <view class="close-icon"></view>
          </view>
        </view>
        
        <view class="search-box">
          <view class="search-icon-wrapper">
            <view class="search-icon"></view>
          </view>
          <input
            class="search-input"
            v-model="searchKeyword"
            :placeholder="searchPlaceholder"
            @input="onSearch"
          />
          <view class="clear-icon" v-if="searchKeyword" @click="clearSearch">
            <view class="clear-shape"></view>
          </view>
        </view>
        
        <scroll-view scroll-y class="options-list">
          <view v-if="loading" class="loading-wrapper">
            <Loading :loading="true" />
          </view>
          
          <view v-else-if="filteredOptions.length === 0" class="empty-wrapper">
            <Empty :text="searchKeyword ? '未找到匹配项' : '暂无数据'" />
          </view>
          
          <template v-else>
            <template v-if="grouped">
              <view v-for="category in groupedOptions" :key="category.name" class="option-group">
                <view class="group-header">
                  <view class="group-decoration"></view>
                  <text class="group-title">{{ category.name }}</text>
                </view>
                <view 
                  v-for="item in category.items" 
                  :key="item.id" 
                  class="option-item"
                  :class="{ selected: item.id === modelValue }"
                  @click="selectItem(item)"
                >
                  <text class="option-text">{{ item.name }}</text>
                  <view class="check-icon" v-if="item.id === modelValue">
                    <view class="check-shape"></view>
                  </view>
                </view>
              </view>
            </template>
            
            <template v-else>
              <view 
                v-for="item in filteredOptions" 
                :key="item.id" 
                class="option-item"
                :class="{ selected: item.id === modelValue }"
                @click="selectItem(item)"
              >
                <text class="option-text">{{ item.name }}</text>
                <view class="check-icon" v-if="item.id === modelValue">
                  <view class="check-shape"></view>
                </view>
              </view>
            </template>
          </template>
        </scroll-view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import Loading from '@/components/common/Loading.vue'
import Empty from '@/components/common/Empty.vue'

const props = defineProps({
  modelValue: {
    type: [Number, String],
    default: null
  },
  options: {
    type: Array,
    default: () => []
  },
  title: {
    type: String,
    default: '请选择'
  },
  placeholder: {
    type: String,
    default: '请选择'
  },
  searchPlaceholder: {
    type: String,
    default: '输入关键词搜索'
  },
  icon: {
    type: String,
    default: ''
  },
  loading: {
    type: Boolean,
    default: false
  },
  grouped: {
    type: Boolean,
    default: false
  },
  groupKey: {
    type: String,
    default: 'category'
  }
})

const emit = defineEmits(['update:modelValue', 'change'])

const showPopup = ref(false)
const searchKeyword = ref('')

const selectedItem = computed(() => {
  if (!props.modelValue) return null
  return props.options.find(item => item.id === props.modelValue)
})

const filteredOptions = computed(() => {
  if (!searchKeyword.value) {
    return props.options
  }
  const keyword = searchKeyword.value.toLowerCase()
  return props.options.filter(item => 
    item.name.toLowerCase().includes(keyword)
  )
})

const groupedOptions = computed(() => {
  if (!props.grouped) return []
  
  const groups = {}
  filteredOptions.value.forEach(item => {
    const category = item[props.groupKey] || '其他'
    if (!groups[category]) {
      groups[category] = []
    }
    groups[category].push(item)
  })
  
  return Object.keys(groups).sort().map(name => ({
    name,
    items: groups[name]
  }))
})

const openPicker = () => {
  showPopup.value = true
  searchKeyword.value = ''
}

const closePicker = () => {
  showPopup.value = false
  searchKeyword.value = ''
}

const selectItem = (item) => {
  emit('update:modelValue', item.id)
  emit('change', item)
  closePicker()
}

const onSearch = () => {
}

const clearSearch = () => {
  searchKeyword.value = ''
}
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.search-picker {
  width: 100%;
}

.picker-trigger {
  display: flex;
  align-items: center;
  height: $input-height;
  background-color: $bg-level-2;
  border: $border-width solid $border;
  border-radius: $radius-base;
  padding: 0 $spacing-base;
  transition: all $transition-fast;
  
  &:active {
    background-color: $bg-level-3;
    border-color: $primary;
  }
}

.input-icon {
  font-size: $font-size-base;
  color: $text-muted;
  margin-right: $spacing-sm;
  font-weight: $font-weight-medium;
}

.picker-text {
  flex: 1;
  font-size: $font-size-base;
  color: $text-primary;
  
  &.placeholder {
    color: $text-placeholder;
  }
}

.picker-arrow {
  display: flex;
  align-items: center;
  padding: $spacing-xs;
}

.arrow-icon {
  width: 12rpx;
  height: 12rpx;
  border-top: 2rpx solid $text-muted;
  border-right: 2rpx solid $text-muted;
  transform: rotate(45deg);
  transition: all $transition-fast;
}

.picker-popup {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba($text-primary, 0.5);
  backdrop-filter: blur(4rpx);
  z-index: $z-modal;
  display: flex;
  align-items: flex-end;
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

.popup-content {
  width: 100%;
  max-height: 80vh;
  background-color: $surface;
  border-radius: $radius-xl $radius-xl 0 0;
  display: flex;
  flex-direction: column;
  animation: slideUp 0.3s ease;
}

@keyframes slideUp {
  from {
    transform: translateY(40rpx);
    opacity: 0;
  }
  to {
    transform: translateY(0);
    opacity: 1;
  }
}

.popup-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: $spacing-lg $page-padding;
  border-bottom: $border-width solid $border;
  position: relative;
  
  &::after {
    content: '';
    position: absolute;
    bottom: 0;
    left: $page-padding;
    right: $page-padding;
    height: 2rpx;
    background: linear-gradient(
      90deg,
      transparent 0%,
      rgba($gold, 0.3) 50%,
      transparent 100%
    );
  }
}

.popup-title {
  font-family: $font-family-serif;
  font-size: $font-size-lg;
  font-weight: $font-weight-semibold;
  color: $text-primary;
}

.popup-close {
  padding: $spacing-xs;
  transition: all $transition-fast;
  
  &:active {
    opacity: $opacity-active;
  }
}

.close-icon {
  width: 24rpx;
  height: 24rpx;
  position: relative;
  
  &::before,
  &::after {
    content: '';
    position: absolute;
    width: 24rpx;
    height: 3rpx;
    background: $text-muted;
    border-radius: 2rpx;
    top: 50%;
    left: 0;
  }
  
  &::before {
    transform: rotate(45deg);
  }
  
  &::after {
    transform: rotate(-45deg);
  }
}

.search-box {
  display: flex;
  align-items: center;
  height: $input-height-sm;
  background-color: $bg-level-2;
  border-radius: $radius-md;
  margin: $spacing-base $page-padding;
  padding: 0 $spacing-base;
  border: $border-width solid $border-light;
  transition: all $transition-fast;
  
  &:focus-within {
    border-color: $primary;
    background-color: $surface;
  }
}

.search-icon-wrapper {
  margin-right: $spacing-sm;
}

.search-icon {
  width: 24rpx;
  height: 24rpx;
  border: 3rpx solid $text-muted;
  border-radius: 50%;
  position: relative;
  
  &::after {
    content: '';
    position: absolute;
    bottom: -6rpx;
    right: -6rpx;
    width: 8rpx;
    height: 3rpx;
    background: $text-muted;
    transform: rotate(45deg);
  }
}

.search-input {
  flex: 1;
  height: 100%;
  font-size: $font-size-base;
  color: $text-primary;
}

.clear-icon {
  padding: $spacing-xs;
  transition: all $transition-fast;
  
  &:active {
    opacity: $opacity-active;
  }
}

.clear-shape {
  width: 20rpx;
  height: 20rpx;
  border-radius: 50%;
  background: $text-muted;
  position: relative;
  
  &::before,
  &::after {
    content: '';
    position: absolute;
    width: 12rpx;
    height: 2rpx;
    background: $text-inverse;
    border-radius: 1rpx;
    top: 50%;
    left: 50%;
  }
  
  &::before {
    transform: translate(-50%, -50%) rotate(45deg);
  }
  
  &::after {
    transform: translate(-50%, -50%) rotate(-45deg);
  }
}

.options-list {
  flex: 1;
  max-height: 60vh;
  padding: 0 $page-padding $spacing-lg;
}

.loading-wrapper,
.empty-wrapper {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: $spacing-2xl 0;
}

.option-group {
  margin-bottom: $spacing-base;
}

.group-header {
  padding: $spacing-sm 0;
  display: flex;
  align-items: center;
}

.group-decoration {
  width: 4rpx;
  height: 16rpx;
  background: linear-gradient(180deg, $gold-light 0%, $gold 100%);
  margin-right: $spacing-xs;
  border-radius: 2rpx;
}

.group-title {
  font-size: $font-size-sm;
  color: $text-tertiary;
  font-weight: $font-weight-medium;
}

.option-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 88rpx;
  border-bottom: $border-width solid $border-light;
  transition: all $transition-fast;
  
  &:last-child {
    border-bottom: none;
  }
  
  &:active {
    background-color: $bg-level-2;
  }
  
  &.selected {
    background-color: $primary-surface;
  }
}

.option-text {
  font-size: $font-size-base;
  color: $text-primary;
}

.check-icon {
  padding: $spacing-xs;
}

.check-shape {
  width: 20rpx;
  height: 12rpx;
  border-left: 3rpx solid $primary;
  border-bottom: 3rpx solid $primary;
  transform: rotate(-45deg);
}
</style>
