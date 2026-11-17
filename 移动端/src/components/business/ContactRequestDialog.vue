<template>
  <view class="contact-dialog" v-if="visible">
    <view class="dialog-mask" @click="handleCancel"></view>
    <view class="dialog-content">
      <view class="dialog-header">
        <view class="header-decoration"></view>
        <text class="header-title">申请联系</text>
        <view class="header-line"></view>
      </view>
      
      <view class="dialog-body">
        <view class="form-item">
          <view class="item-label">
            <view class="label-decorator"></view>
            <text class="label-text">联系原因</text>
            <text class="label-required">*</text>
          </view>
          <textarea 
            class="item-input"
            v-model="form.reason"
            placeholder="请说明您想要联系对方的原因..."
            :maxlength="500"
          />
          <text class="item-count">{{ form.reason.length }}/500</text>
        </view>
        
        <view class="form-item">
          <view class="item-label">
            <view class="label-decorator"></view>
            <text class="label-text">自我介绍</text>
            <text class="label-required">*</text>
          </view>
          <textarea 
            class="item-input"
            v-model="form.selfIntro"
            placeholder="请简要介绍您的背景和情况..."
            :maxlength="500"
          />
          <text class="item-count">{{ form.selfIntro.length }}/500</text>
        </view>
      </view>
      
      <view class="dialog-footer">
        <view class="btn-cancel" @click="handleCancel">
          <text class="btn-text">取消</text>
        </view>
        <view class="btn-submit" :class="{ disabled: !canSubmit || loading }" @click="handleSubmit">
          <text class="btn-text">{{ loading ? '提交中...' : '提交' }}</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import * as contactApi from '@/api/contact.js'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  targetUserId: {
    type: [Number, String],
    default: null
  },
  postId: {
    type: [Number, String],
    default: null
  },
  postType: {
    type: String,
    default: null
  }
})

const emit = defineEmits(['update:visible', 'success'])

const form = ref({
  reason: '',
  selfIntro: ''
})

const loading = ref(false)

const canSubmit = computed(() => {
  return form.value.reason.trim().length >= 10 && form.value.selfIntro.trim().length >= 10
})

watch(() => props.visible, (val) => {
  if (!val) {
    form.value = { reason: '', selfIntro: '' }
  }
})

const handleCancel = () => {
  emit('update:visible', false)
}

const handleSubmit = async () => {
  if (!canSubmit.value || loading.value) return
  
  loading.value = true
  try {
    const data = {
      targetUserId: props.targetUserId,
      reason: form.value.reason,
      selfIntro: form.value.selfIntro
    }
    
    if (props.postId) {
      data.postId = props.postId
    }
    
    if (props.postType) {
      data.postType = props.postType
    }
    
    const res = await contactApi.createContactRequest(data)
    
    if (res.code === 200) {
      uni.showToast({ title: '申请已提交', icon: 'success' })
      emit('success', res.data)
      handleCancel()
    } else {
      uni.showToast({ title: res.message || '提交失败', icon: 'none' })
    }
  } catch (error) {
    uni.showToast({ title: error.message || '提交失败', icon: 'none' })
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.contact-dialog {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: $z-modal;
  display: flex;
  align-items: center;
  justify-content: center;
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

.dialog-mask {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  backdrop-filter: blur(4rpx);
}

.dialog-content {
  position: relative;
  width: 90%;
  max-width: 640rpx;
  background: $surface;
  border-radius: $radius-lg;
  overflow: hidden;
  box-shadow: $shadow-xl;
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

.dialog-header {
  padding: $spacing-lg $spacing-lg $spacing-base;
  text-align: center;
  position: relative;
  
  .header-decoration {
    position: absolute;
    top: 0;
    left: 50%;
    transform: translateX(-50%);
    width: 80rpx;
    height: 4rpx;
    background: linear-gradient(90deg, transparent, $gold, transparent);
  }
  
  .header-title {
    font-family: $font-family-serif;
    font-size: $font-size-xl;
    font-weight: $font-weight-semibold;
    color: $text-primary;
  }
  
  .header-line {
    width: 60rpx;
    height: 4rpx;
    background: linear-gradient(90deg, $gold-light, $gold, $gold-dark);
    margin: $spacing-sm auto 0;
    border-radius: 2rpx;
  }
}

.dialog-body {
  padding: $spacing-base $spacing-lg;
}

.form-item {
  margin-bottom: $spacing-lg;
  
  &:last-child {
    margin-bottom: 0;
  }
  
  .item-label {
    display: flex;
    align-items: center;
    margin-bottom: $spacing-sm;
    
    .label-decorator {
      width: 4rpx;
      height: 20rpx;
      background: $primary;
      margin-right: $spacing-xs;
      border-radius: 2rpx;
    }
    
    .label-text {
      font-size: $font-size-base;
      font-weight: $font-weight-medium;
      color: $text-primary;
    }
    
    .label-required {
      font-size: $font-size-base;
      color: $error;
      margin-left: $spacing-xs;
    }
  }
  
  .item-input {
    width: 100%;
    min-height: 160rpx;
    padding: $spacing-base;
    font-size: $font-size-base;
    color: $text-primary;
    background: $bg-level-2;
    border: $border-width solid $border-light;
    border-radius: $radius-base;
    line-height: $line-height-normal;
    transition: all $transition-fast;
    
    &:focus {
      border-color: $primary;
      background: $surface;
      box-shadow: 0 0 0 4rpx rgba($primary, 0.05);
    }
  }
  
  .item-count {
    display: block;
    text-align: right;
    font-size: $font-size-xs;
    color: $text-muted;
    margin-top: $spacing-xs;
  }
}

.dialog-footer {
  display: flex;
  padding: $spacing-base $spacing-lg $spacing-lg;
  gap: $spacing-base;
}

.btn-cancel,
.btn-submit {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: $spacing-base 0;
  border-radius: $radius-base;
  transition: all $transition-fast;
  
  .btn-text {
    font-size: $font-size-base;
    font-weight: $font-weight-medium;
  }
}

.btn-cancel {
  background: $bg-level-3;
  border: $border-width solid $border-light;
  
  .btn-text {
    color: $text-secondary;
  }
  
  &:active {
    background: $border;
    transform: scale(0.98);
  }
}

.btn-submit {
  background: linear-gradient(135deg, $primary-light 0%, $primary 100%);
  box-shadow: $shadow-primary;
  
  .btn-text {
    color: $text-inverse;
  }
  
  &:active {
    transform: translateY(2rpx);
    box-shadow: $shadow-sm;
  }
  
  &.disabled {
    opacity: $opacity-disabled;
    cursor: not-allowed;
    box-shadow: none;
  }
}
</style>
