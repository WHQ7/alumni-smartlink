<template>
  <view class="verification-page">
    <view class="page-header">
      <view class="header-decoration">
        <view class="deco-line-left"></view>
        <view class="deco-line-right"></view>
      </view>
      <view class="header-content">
        <text class="header-title">校友认证</text>
        <text class="header-sub">校友身份认证</text>
      </view>
    </view>

    <scroll-view scroll-y class="content-scroll">
      <view class="status-card" v-if="verificationStatus">
        <view class="card-decoration">
          <view class="deco-corner top-left"></view>
          <view class="deco-corner top-right"></view>
          <view class="deco-corner bottom-left"></view>
          <view class="deco-corner bottom-right"></view>
        </view>
        
        <view class="status-content">
          <view class="status-icon" :class="statusClass">
            <text class="icon-letter">{{ statusIconLetter }}</text>
          </view>
          <text class="status-title">{{ statusTitle }}</text>
          <text class="status-desc">{{ statusDesc }}</text>
          
          <view class="status-detail" v-if="(verificationStatus.status === 'rejected' || verificationStatus.status === 'REJECTED') && verificationStatus.reviewNote">
            <text class="detail-label">驳回原因：</text>
            <text class="detail-text">{{ verificationStatus.reviewNote }}</text>
          </view>
        </view>
      </view>

      <view class="history-section" v-if="verificationStatus && (verificationStatus.status === 'approved' || verificationStatus.status === 'APPROVED' || verificationStatus.status === 'rejected' || verificationStatus.status === 'REJECTED')">
        <view class="section-header">
          <view class="header-line"></view>
          <text class="header-title">认证记录</text>
        </view>
        
        <view class="history-card">
          <view class="history-item" v-if="verificationStatus">
            <view class="history-header">
              <text class="history-id">申请单 #{{ verificationStatus.id }}</text>
              <view class="history-status" :class="statusClass">
                <text class="status-text">{{ statusTitle }}</text>
              </view>
            </view>
            
            <view class="history-body">
              <view class="history-image" v-if="verificationStatus.idCardImage" @click="previewImage(verificationStatus.idCardImage)">
                <image class="proof-img" :src="getImageUrl(verificationStatus.idCardImage)" mode="aspectFill" />
                <text class="preview-hint">点击查看大图</text>
              </view>
              
              <view class="history-info">
                <view class="info-row">
                  <text class="info-label">提交时间</text>
                  <text class="info-value">{{ formatDate(verificationStatus.createdAt) }}</text>
                </view>
                <view class="info-row" v-if="verificationStatus.reviewedAt">
                  <text class="info-label">审核时间</text>
                  <text class="info-value">{{ formatDate(verificationStatus.reviewedAt) }}</text>
                </view>
                <view class="info-row" v-if="verificationStatus.reviewNote">
                  <text class="info-label">审核备注</text>
                  <text class="info-value">{{ verificationStatus.reviewNote }}</text>
                </view>
              </view>
            </view>
          </view>
        </view>
      </view>

      <view class="form-section" v-if="canApply">
        <view class="section-header">
          <view class="header-line"></view>
          <text class="header-title">提交认证材料</text>
        </view>

        <view class="form-card">
          <view class="form-item">
            <text class="form-label">证明图片</text>
            <text class="form-hint">请上传校友证、毕业证、学位证或其他能证明校友身份的材料</text>
            
            <view class="upload-area">
              <view class="image-preview" v-if="proofImageUrl">
                <image class="preview-img" :src="proofImageUrl" mode="aspectFill" />
                <view class="remove-btn" @click="removeImage">
                  <text class="remove-icon">x</text>
                </view>
              </view>
              
              <view class="upload-btn" v-else @click="chooseImage">
                <view class="upload-icon">
                  <text class="icon-plus">+</text>
                </view>
                <text class="upload-text">上传证明图片</text>
                <text class="upload-hint">支持拍照或从相册选择</text>
              </view>
            </view>
          </view>

          <view class="form-item">
            <text class="form-label">认证说明</text>
            <textarea 
              class="form-textarea" 
              v-model="description"
              placeholder="请简要说明您的校友身份（选填）"
              :maxlength="200"
            />
            <text class="char-count">{{ description.length }}/200</text>
          </view>
        </view>

        <view class="submit-section">
          <button class="submit-btn" :disabled="!canSubmit || submitting" @click="handleSubmit">
            <text class="btn-text" v-if="!submitting">提交认证申请</text>
            <text class="btn-text" v-else>提交中...</text>
          </button>
        </view>
      </view>

      <view class="info-section">
        <view class="section-header">
          <view class="header-line"></view>
          <text class="header-title">认证说明</text>
        </view>
        
        <view class="info-card">
          <view class="info-item">
            <view class="info-num">1</view>
            <text class="info-text">上传有效的校友身份证明材料</text>
          </view>
          <view class="info-item">
            <view class="info-num">2</view>
            <text class="info-text">管理员将在1-3个工作日内审核</text>
          </view>
          <view class="info-item">
            <view class="info-num">3</view>
            <text class="info-text">审核通过后，您的个人主页将显示认证标识</text>
          </view>
        </view>
      </view>

      <view class="bottom-space"></view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { navigateBack } from '@/utils/router.js'
import * as verificationApi from '@/api/verification.js'
import { chooseAndUploadImage } from '@/api/upload.js'
import config from '@/config/index.js'
import { getImageUrl } from '@/utils/image.js'

const verificationStatus = ref(null)
const proofImageUrl = ref('')
const description = ref('')
const submitting = ref(false)
const loading = ref(true)

const statusClass = computed(() => {
  const status = verificationStatus.value?.status
  if (status === 'approved' || status === 'APPROVED') return 'approved'
  if (status === 'rejected' || status === 'REJECTED') return 'rejected'
  if (status === 'pending' || status === 'PENDING') return 'pending'
  return ''
})

const statusIconLetter = computed(() => {
  const status = verificationStatus.value?.status
  if (status === 'approved' || status === 'APPROVED') return 'V'
  if (status === 'rejected' || status === 'REJECTED') return '!'
  if (status === 'pending' || status === 'PENDING') return '...'
  return ''
})

const statusTitle = computed(() => {
  const status = verificationStatus.value?.status
  if (status === 'approved' || status === 'APPROVED') return '已认证'
  if (status === 'rejected' || status === 'REJECTED') return '认证失败'
  if (status === 'pending' || status === 'PENDING') return '审核中'
  return ''
})

const statusDesc = computed(() => {
  const status = verificationStatus.value?.status
  if (status === 'approved' || status === 'APPROVED') return '恭喜您已通过校友认证'
  if (status === 'rejected' || status === 'REJECTED') return '您的认证申请未通过审核，请重新提交'
  if (status === 'pending' || status === 'PENDING') return '您的认证申请正在审核中，请耐心等待'
  return ''
})

const canApply = computed(() => {
  const status = verificationStatus.value?.status
  return !verificationStatus.value || status === 'rejected' || status === 'REJECTED'
})

const canSubmit = computed(() => {
  return proofImageUrl.value
})

const fetchVerificationStatus = async () => {
  loading.value = true
  try {
    const res = await verificationApi.getMyVerificationStatus()
    if (res.code === 200 && res.data) {
      verificationStatus.value = res.data
    }
  } catch (error) {
  } finally {
    loading.value = false
  }
}

const chooseImage = async () => {
  try {
    uni.showLoading({ title: '上传中...' })
    const results = await chooseAndUploadImage(1)
    if (results && results[0] && results[0].data) {
      proofImageUrl.value = results[0].data.url || results[0].data
    }
    uni.hideLoading()
  } catch (error) {
    uni.hideLoading()
    uni.showToast({
      title: error.message || '上传失败',
      icon: 'none'
    })
  }
}

const removeImage = () => {
  proofImageUrl.value = ''
}

const handleSubmit = async () => {
  if (!canSubmit.value || submitting.value) return
  
  submitting.value = true
  try {
    const res = await verificationApi.applyForVerification({
      proofImageUrl: proofImageUrl.value,
      description: description.value
    })
    
    if (res.code === 200) {
      uni.showToast({
        title: '提交成功',
        icon: 'success'
      })
      
      await fetchVerificationStatus()
    }
  } catch (error) {
    uni.showToast({
      title: error.message || '提交失败',
      icon: 'none'
    })
  } finally {
    submitting.value = false
  }
}

const previewImage = (path) => {
  uni.previewImage({
    urls: [getImageUrl(path)]
  })
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}`
}

onMounted(() => {
  fetchVerificationStatus()
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.verification-page {
  min-height: 100vh;
  background-color: $background;
  display: flex;
  flex-direction: column;
}

.page-header {
  background-color: $surface;
  padding: 0 $page-padding $spacing-base;
  position: relative;
  border-bottom: 1rpx solid $border-light;
}

.header-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4rpx;
  display: flex;
  justify-content: space-between;
  padding: 0 $page-padding;
  
  .deco-line-left,
  .deco-line-right {
    width: 80rpx;
    height: 4rpx;
    background-color: $gold;
  }
}

.header-content {
  padding-top: $spacing-base;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.header-title {
  font-family: $font-family-serif;
  font-size: $font-size-lg;
  font-weight: $font-weight-semibold;
  color: $text-primary;
  letter-spacing: 2rpx;
}

.header-sub {
  font-size: $font-size-xs;
  color: $text-muted;
  letter-spacing: 1rpx;
  margin-top: $spacing-2xs;
}

.content-scroll {
  flex: 1;
  height: 0;
}

.status-card {
  margin: $spacing-lg $page-padding;
  background-color: $surface;
  border-radius: $radius-lg;
  padding: $spacing-xl;
  position: relative;
  border: 1rpx solid $border-light;
  box-shadow: $shadow-sm;
}

.card-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
  
  .deco-corner {
    position: absolute;
    width: 32rpx;
    height: 32rpx;
    border-color: $gold;
    border-style: solid;
    border-width: 0;
    
    &.top-left {
      top: 0;
      left: 0;
      border-top-width: 2rpx;
      border-left-width: 2rpx;
      border-top-left-radius: $radius-lg;
    }
    
    &.top-right {
      top: 0;
      right: 0;
      border-top-width: 2rpx;
      border-right-width: 2rpx;
      border-top-right-radius: $radius-lg;
    }
    
    &.bottom-left {
      bottom: 0;
      left: 0;
      border-bottom-width: 2rpx;
      border-left-width: 2rpx;
      border-bottom-left-radius: $radius-lg;
    }
    
    &.bottom-right {
      bottom: 0;
      right: 0;
      border-bottom-width: 2rpx;
      border-right-width: 2rpx;
      border-bottom-right-radius: $radius-lg;
    }
  }
}

.status-content {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.status-icon {
  width: 100rpx;
  height: 100rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: $spacing-base;
  
  &.pending {
    background-color: $warning;
  }
  
  &.approved {
    background-color: $success;
  }
  
  &.rejected {
    background-color: $error;
  }
  
  .icon-letter {
    font-size: $font-size-xl;
    font-weight: $font-weight-bold;
    color: $text-inverse;
  }
}

.status-title {
  font-size: $font-size-lg;
  font-weight: $font-weight-semibold;
  color: $text-primary;
  margin-bottom: $spacing-xs;
}

.status-desc {
  font-size: $font-size-sm;
  color: $text-tertiary;
  text-align: center;
}

.status-detail {
  margin-top: $spacing-base;
  padding: $spacing-base;
  background-color: $bg-level-2;
  border-radius: $radius-base;
  width: 100%;
  
  .detail-label {
    font-size: $font-size-sm;
    color: $text-secondary;
  }
  
  .detail-text {
    font-size: $font-size-sm;
    color: $error;
  }
}

.history-section {
  margin: 0 $page-padding $spacing-lg;
}

.section-header {
  display: flex;
  align-items: center;
  margin-bottom: $spacing-base;
  padding-left: $spacing-xs;
}

.header-line {
  width: 4rpx;
  height: 24rpx;
  background-color: $gold;
  margin-right: $spacing-sm;
}

.history-card {
  background-color: $surface;
  border-radius: $radius-lg;
  padding: $spacing-lg;
  border: 1rpx solid $border-light;
}

.history-item {
  display: flex;
  flex-direction: column;
}

.history-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: $spacing-base;
  padding-bottom: $spacing-sm;
  border-bottom: 1rpx solid $border-light;
}

.history-id {
  font-size: $font-size-base;
  font-weight: $font-weight-semibold;
  color: $text-primary;
}

.history-status {
  padding: 8rpx 20rpx;
  border-radius: $radius-full;
  
  &.pending {
    background-color: rgba($warning, 0.1);
    .status-text { color: $warning; }
  }
  
  &.approved {
    background-color: rgba($success, 0.1);
    .status-text { color: $success; }
  }
  
  &.rejected {
    background-color: rgba($error, 0.1);
    .status-text { color: $error; }
  }
  
  .status-text {
    font-size: $font-size-xs;
    font-weight: $font-weight-medium;
  }
}

.history-body {
  display: flex;
  flex-direction: column;
  gap: $spacing-base;
}

.history-image {
  position: relative;
  border-radius: $radius-md;
  overflow: hidden;
  
  .proof-img {
    width: 100%;
    height: 300rpx;
    border-radius: $radius-md;
  }
  
  .preview-hint {
    position: absolute;
    bottom: 0;
    left: 0;
    right: 0;
    background: rgba(0, 0, 0, 0.6);
    color: #fff;
    font-size: $font-size-xs;
    text-align: center;
    padding: 16rpx 0;
  }
}

.history-info {
  display: flex;
  flex-direction: column;
  gap: $spacing-sm;
}

.info-row {
  display: flex;
  align-items: flex-start;
}

.info-label {
  font-size: $font-size-sm;
  color: $text-tertiary;
  width: 140rpx;
  flex-shrink: 0;
}

.info-value {
  font-size: $font-size-sm;
  color: $text-primary;
  flex: 1;
}

.form-section {
  margin: 0 $page-padding $spacing-lg;
}

.form-card {
  background-color: $surface;
  border-radius: $radius-lg;
  padding: $spacing-lg;
  border: 1rpx solid $border-light;
}

.form-item {
  margin-bottom: $spacing-lg;
  
  &:last-child {
    margin-bottom: 0;
  }
}

.form-label {
  display: block;
  font-size: $font-size-base;
  font-weight: $font-weight-medium;
  color: $text-primary;
  margin-bottom: $spacing-xs;
}

.form-hint {
  display: block;
  font-size: $font-size-sm;
  color: $text-tertiary;
  margin-bottom: $spacing-base;
}

.upload-area {
  margin-top: $spacing-sm;
}

.image-preview {
  position: relative;
  width: 300rpx;
  height: 300rpx;
  border-radius: $radius-md;
  overflow: hidden;
  
  .preview-img {
    width: 100%;
    height: 100%;
  }
  
  .remove-btn {
    position: absolute;
    top: $spacing-xs;
    right: $spacing-xs;
    width: 48rpx;
    height: 48rpx;
    background-color: rgba(0, 0, 0, 0.5);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    
    .remove-icon {
      color: $text-inverse;
      font-size: $font-size-base;
    }
  }
}

.upload-btn {
  width: 300rpx;
  height: 300rpx;
  border: 2rpx dashed $border;
  border-radius: $radius-md;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background-color: $bg-level-2;
  
  &:active {
    background-color: $bg-level-3;
  }
}

.upload-icon {
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
  background-color: $primary-surface;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: $spacing-sm;
  
  .icon-plus {
    font-size: $font-size-xl;
    color: $primary;
    font-weight: $font-weight-light;
  }
}

.upload-text {
  font-size: $font-size-base;
  color: $text-secondary;
  margin-bottom: $spacing-xs;
}

.upload-hint {
  font-size: $font-size-xs;
  color: $text-muted;
}

.form-textarea {
  width: 100%;
  min-height: 160rpx;
  padding: $spacing-base;
  background-color: $bg-level-2;
  border-radius: $radius-base;
  border: 1rpx solid $border-light;
  font-size: $font-size-base;
  color: $text-primary;
  line-height: $line-height-normal;
}

.char-count {
  display: block;
  text-align: right;
  font-size: $font-size-xs;
  color: $text-muted;
  margin-top: $spacing-xs;
}

.submit-section {
  margin-top: $spacing-lg;
}

.submit-btn {
  width: 100%;
  height: 96rpx;
  background-color: $primary;
  border-radius: $radius-md;
  display: flex;
  align-items: center;
  justify-content: center;
  border: none;
  
  &:active {
    background-color: $primary-dark;
  }
  
  &[disabled] {
    background-color: $border;
    opacity: $opacity-disabled;
  }
  
  .btn-text {
    font-size: $font-size-md;
    font-weight: $font-weight-medium;
    color: $text-inverse;
  }
}

.info-section {
  margin: 0 $page-padding $spacing-lg;
}

.info-card {
  background-color: $surface;
  border-radius: $radius-lg;
  padding: $spacing-lg;
  border: 1rpx solid $border-light;
}

.info-item {
  display: flex;
  align-items: flex-start;
  margin-bottom: $spacing-base;
  
  &:last-child {
    margin-bottom: 0;
  }
}

.info-num {
  width: 40rpx;
  height: 40rpx;
  border-radius: 50%;
  background-color: $primary-surface;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: $font-size-sm;
  font-weight: $font-weight-semibold;
  color: $primary;
  margin-right: $spacing-sm;
  flex-shrink: 0;
}

.info-text {
  font-size: $font-size-sm;
  color: $text-secondary;
  line-height: $line-height-normal;
  padding-top: 6rpx;
}

.bottom-space {
  height: $spacing-3xl;
}
</style>
