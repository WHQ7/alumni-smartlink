<template>
  <view class="publish-post-page">
    <view class="page-header">
      <view class="header-decoration">
        <view class="deco-line-left"></view>
        <view class="deco-line-right"></view>
      </view>
      <view class="header-content">
        <view class="header-left" @click="handleCancel">
          <text class="cancel-icon">X</text>
          <text class="cancel-text">取消</text>
        </view>
        <view class="header-center">
          <text class="header-title">发布动态</text>
          <text class="header-sub">发布动态</text>
        </view>
        <view class="header-right">
          <view 
            class="submit-btn" 
            :class="{ disabled: !canSubmit }"
            @click="handleSubmit"
          >
            <text class="submit-text">发布</text>
          </view>
        </view>
      </view>
    </view>

    <scroll-view scroll-y class="content-scroll">
      <view class="form-section">
        <view class="section-header">
          <view class="header-line"></view>
          <text class="header-label">动态内容</text>
          <text class="char-count">{{ content.length }}/500</text>
        </view>
        
        <view class="content-input-wrapper">
          <textarea
            class="content-input"
            v-model="content"
            placeholder="分享您的想法、经验或见解..."
            maxlength="500"
            :auto-height="true"
          />
        </view>
      </view>

      <view class="image-section">
        <view class="section-header">
          <view class="header-line"></view>
          <text class="header-label">添加图片</text>
          <text class="image-count">{{ images.length }}/9</text>
        </view>
        
        <view class="image-grid">
          <view class="image-item" v-for="(img, index) in images" :key="index">
            <image class="preview-image" :src="img" mode="aspectFill" />
            <view class="image-overlay"></view>
            <view class="remove-btn" @click="removeImage(index)">
              <text class="remove-icon">X</text>
            </view>
            <view class="image-index">
              <text class="index-text">{{ index + 1 }}</text>
            </view>
          </view>
          
          <view class="upload-btn" @click="chooseImage" v-if="images.length < 9">
            <view class="upload-icon-wrapper">
              <text class="upload-icon">+</text>
            </view>
            <text class="upload-text">添加图片</text>
            <text class="upload-hint">最多9张</text>
          </view>
        </view>
      </view>

      <view class="tips-section">
        <view class="section-header">
          <view class="header-line"></view>
          <text class="header-label">发布须知</text>
        </view>
        <view class="tips-list">
          <view class="tip-item">
            <view class="tip-dot"></view>
            <text class="tip-text">请发布与校友交流相关的内容</text>
          </view>
          <view class="tip-item">
            <view class="tip-dot"></view>
            <text class="tip-text">禁止发布广告、虚假信息等违规内容</text>
          </view>
          <view class="tip-item">
            <view class="tip-dot"></view>
            <text class="tip-text">尊重他人，文明交流</text>
          </view>
        </view>
      </view>

      <view class="bottom-space"></view>
    </scroll-view>

    <view class="submit-bar" v-if="content.length > 0">
      <view class="bar-left">
        <text class="bar-text">内容已编辑</text>
      </view>
      <view class="bar-right">
        <view class="bar-btn draft" @click="saveDraft">
          <text class="bar-btn-text">存草稿</text>
        </view>
        <view 
          class="bar-btn publish" 
          :class="{ disabled: !canSubmit }"
          @click="handleSubmit"
        >
          <text class="bar-btn-text">立即发布</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { navigateBack } from '@/utils/router.js'
import * as communityApi from '@/api/community.js'
import * as uploadApi from '@/api/upload.js'

const content = ref('')
const images = ref([])

const canSubmit = computed(() => {
  return content.value.trim().length > 0
})

const handleCancel = () => {
  if (content.value.trim() || images.value.length) {
    uni.showModal({
      title: '提示',
      content: '是否保存草稿？',
      confirmText: '保存',
      cancelText: '不保存',
      success: (res) => {
        if (res.confirm) {
          saveDraft()
        }
        navigateBack()
      }
    })
  } else {
    navigateBack()
  }
}

const chooseImage = () => {
  uni.chooseImage({
    count: 9 - images.value.length,
    sizeType: ['compressed'],
    sourceType: ['album', 'camera'],
    success: (res) => {
      images.value.push(...res.tempFilePaths)
    }
  })
}

const removeImage = (index) => {
  images.value.splice(index, 1)
}

const saveDraft = () => {
  uni.setStorageSync('post_draft', {
    content: content.value,
    images: images.value,
    savedAt: new Date().toISOString()
  })
  uni.showToast({ title: '草稿已保存', icon: 'success' })
}

const handleSubmit = async () => {
  if (!canSubmit.value) {
    uni.showToast({ title: '请输入内容', icon: 'none' })
    return
  }

  uni.showLoading({ title: '发布中...' })
  
  try {
    let uploadedImages = []
    if (images.value.length > 0) {
      const results = await uploadApi.uploadFiles(images.value)
      uploadedImages = results.map(r => r.data.url)
    }

    await communityApi.createPost({
      content: content.value,
      images: uploadedImages
    })

    uni.removeStorageSync('post_draft')
    uni.hideLoading()
    uni.showToast({ title: '发布成功', icon: 'success' })
    setTimeout(() => navigateBack(), 1000)
  } catch (error) {
    uni.hideLoading()
    uni.showToast({ title: error.message || '发布失败', icon: 'none' })
  }
}
</script>

<style lang="scss" scoped>
.publish-post-page {
  min-height: 100vh;
  background-color: #FAFAF8;
  display: flex;
  flex-direction: column;
}

.page-header {
  background-color: #FFFFFF;
  padding: 0 32rpx 20rpx;
  position: relative;
  border-bottom: 1rpx solid #E8E6E1;
}

.header-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4rpx;
  display: flex;
  justify-content: space-between;
  padding: 0 32rpx;
  
  .deco-line-left,
  .deco-line-right {
    width: 80rpx;
    height: 4rpx;
    background-color: #B8860B;
  }
}

.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 24rpx;
}

.header-left {
  display: flex;
  align-items: center;
  
  &:active {
    opacity: 0.6;
  }
}

.cancel-icon {
  font-size: 24rpx;
  color: #6B7280;
  margin-right: 4rpx;
}

.cancel-text {
  font-size: 28rpx;
  color: #6B7280;
}

.header-center {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.header-title {
  font-family: 'Noto Serif SC', serif;
  font-size: 34rpx;
  font-weight: 600;
  color: #1A1F2C;
}

.header-sub {
  font-size: 20rpx;
  color: #9CA3AF;
  margin-top: 2rpx;
}

.header-right {
  min-width: 120rpx;
  display: flex;
  justify-content: flex-end;
}

.submit-btn {
  padding: 14rpx 32rpx;
  background-color: #1E3A5F;
  border-radius: 8rpx;
  
  &:active {
    background-color: #152A45;
  }
  
  &.disabled {
    background-color: #D4D1C9;
  }
}

.submit-text {
  font-size: 26rpx;
  color: #FFFFFF;
  font-weight: 500;
}

.content-scroll {
  flex: 1;
  height: 0;
}

.form-section {
  background-color: #FFFFFF;
  margin: 24rpx;
  border-radius: 12rpx;
  padding: 28rpx;
  border: 1rpx solid #F0EEE9;
}

.section-header {
  display: flex;
  align-items: center;
  margin-bottom: 20rpx;
}

.header-line {
  width: 4rpx;
  height: 24rpx;
  background-color: #B8860B;
  margin-right: 12rpx;
}

.header-label {
  font-size: 28rpx;
  font-weight: 600;
  color: #1A1F2C;
  flex: 1;
}

.char-count {
  font-size: 24rpx;
  color: #9CA3AF;
}

.content-input-wrapper {
  background-color: #FAFAF8;
  border-radius: 8rpx;
  padding: 20rpx;
  min-height: 200rpx;
}

.content-input {
  width: 100%;
  min-height: 200rpx;
  font-size: 30rpx;
  color: #1A1F2C;
  line-height: 1.7;
  letter-spacing: 0.5rpx;
}

.image-section {
  background-color: #FFFFFF;
  margin: 0 24rpx 24rpx;
  border-radius: 12rpx;
  padding: 28rpx;
  border: 1rpx solid #F0EEE9;
}

.image-count {
  font-size: 24rpx;
  color: #9CA3AF;
}

.image-grid {
  display: flex;
  flex-wrap: wrap;
  margin-left: -12rpx;
}

.image-item {
  position: relative;
  width: 200rpx;
  height: 200rpx;
  margin-left: 12rpx;
  margin-bottom: 12rpx;
  border-radius: 8rpx;
  overflow: hidden;
}

.preview-image {
  width: 100%;
  height: 100%;
}

.image-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(to bottom, rgba(0,0,0,0.1) 0%, transparent 30%);
}

.remove-btn {
  position: absolute;
  top: 8rpx;
  right: 8rpx;
  width: 44rpx;
  height: 44rpx;
  background-color: rgba(30, 58, 95, 0.8);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  
  &:active {
    background-color: rgba(30, 58, 95, 1);
  }
}

.remove-icon {
  font-size: 22rpx;
  color: #FFFFFF;
}

.image-index {
  position: absolute;
  bottom: 8rpx;
  left: 8rpx;
  padding: 4rpx 12rpx;
  background-color: rgba(30, 58, 95, 0.7);
  border-radius: 4rpx;
}

.index-text {
  font-size: 22rpx;
  color: #FFFFFF;
}

.upload-btn {
  width: 200rpx;
  height: 200rpx;
  margin-left: 12rpx;
  margin-bottom: 12rpx;
  border: 2rpx dashed #D4D1C9;
  border-radius: 8rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background-color: #FAFAF8;
  
  &:active {
    background-color: #F5F3EE;
  }
}

.upload-icon-wrapper {
  width: 56rpx;
  height: 56rpx;
  border-radius: 50%;
  background-color: #EDEAE3;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 12rpx;
}

.upload-icon {
  font-size: 36rpx;
  color: #6B7280;
  font-weight: 300;
}

.upload-text {
  font-size: 26rpx;
  color: #4A5060;
  margin-bottom: 4rpx;
}

.upload-hint {
  font-size: 22rpx;
  color: #9CA3AF;
}

.tips-section {
  background-color: #FFFFFF;
  margin: 0 24rpx 24rpx;
  border-radius: 12rpx;
  padding: 28rpx;
  border: 1rpx solid #F0EEE9;
}

.tips-list {
  padding-left: 8rpx;
}

.tip-item {
  display: flex;
  align-items: flex-start;
  margin-bottom: 16rpx;
  
  &:last-child {
    margin-bottom: 0;
  }
}

.tip-dot {
  width: 8rpx;
  height: 8rpx;
  border-radius: 50%;
  background-color: #B8860B;
  margin-top: 14rpx;
  margin-right: 16rpx;
  flex-shrink: 0;
}

.tip-text {
  font-size: 26rpx;
  color: #6B7280;
  line-height: 1.6;
}

.bottom-space {
  height: 160rpx;
}

.submit-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background-color: #FFFFFF;
  padding: 20rpx 32rpx;
  padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
  border-top: 1rpx solid #E8E6E1;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.bar-left {
  display: flex;
  align-items: center;
}

.bar-text {
  font-size: 26rpx;
  color: #6B7280;
}

.bar-right {
  display: flex;
  align-items: center;
}

.bar-btn {
  padding: 16rpx 32rpx;
  border-radius: 8rpx;
  margin-left: 16rpx;
  
  &.draft {
    background-color: #F5F3EE;
    
    &:active {
      background-color: #EDEAE3;
    }
  }
  
  &.publish {
    background-color: #1E3A5F;
    
    &:active {
      background-color: #152A45;
    }
    
    &.disabled {
      background-color: #D4D1C9;
    }
  }
}

.bar-btn-text {
  font-size: 26rpx;
  font-weight: 500;
  color: #1A1F2C;
  
  .publish & {
    color: #FFFFFF;
  }
  
  .disabled & {
    color: #9CA3AF;
  }
}
</style>
