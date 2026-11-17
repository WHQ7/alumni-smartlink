<template>
  <view class="edit-profile-page">
    <scroll-view scroll-y class="content-scroll">
      <view class="avatar-section">
        <view class="avatar-card">
          <view class="card-decoration">
            <view class="deco-corner top-left"></view>
            <view class="deco-corner top-right"></view>
            <view class="deco-corner bottom-left"></view>
            <view class="deco-corner bottom-right"></view>
          </view>
          
          <view class="avatar-wrapper" @click="changeAvatar">
            <view class="user-avatar">
              <image v-if="formData.avatar" class="avatar-image" :src="getAvatarUrl(formData.avatar)" mode="aspectFill" />
              <text v-else class="avatar-letter">{{ (formData.nickname || 'U').charAt(0) }}</text>
              <view class="avatar-ring"></view>
            </view>
            <view class="avatar-edit">
              <text class="edit-icon">E</text>
            </view>
          </view>
          <text class="avatar-hint">点击更换头像</text>
        </view>
      </view>

      <view class="form-section">
        <view class="section-header">
          <view class="header-line"></view>
          <text class="header-title">基本信息</text>
        </view>

        <view class="form-card">
          <view class="form-item">
            <view class="item-header">
              <view class="item-icon">
                <text class="icon-letter">N</text>
              </view>
              <text class="item-label">昵称</text>
            </view>
            <view class="item-input">
              <input 
                class="form-input"
                v-model="formData.nickname"
                placeholder="请输入昵称"
                placeholder-class="input-placeholder"
              />
            </view>
          </view>

          <view class="form-divider"></view>

          <view class="form-item">
            <view class="item-header">
              <view class="item-icon">
                <text class="icon-letter">E</text>
              </view>
              <text class="item-label">邮箱</text>
            </view>
            <view class="item-input">
              <input 
                class="form-input"
                v-model="formData.email"
                placeholder="请输入邮箱"
                placeholder-class="input-placeholder"
                type="email"
              />
            </view>
          </view>

          <view class="form-divider"></view>

          <view class="form-item">
            <view class="item-header">
              <view class="item-icon">
                <text class="icon-letter">P</text>
              </view>
              <text class="item-label">电话</text>
            </view>
            <view class="item-input">
              <input 
                class="form-input"
                v-model="formData.phone"
                placeholder="请输入联系电话"
                placeholder-class="input-placeholder"
                type="number"
              />
            </view>
          </view>
        </view>
      </view>

      <view class="form-section">
        <view class="section-header">
          <view class="header-line"></view>
          <text class="header-title">校友信息</text>
        </view>

        <view class="form-card">
          <view class="form-item">
            <view class="item-header">
              <view class="item-icon">
                <text class="icon-letter">Y</text>
              </view>
              <text class="item-label">毕业年份</text>
            </view>
            <view class="item-input">
              <input 
                class="form-input disabled"
                v-model="formData.graduationYear"
                placeholder="暂无"
                placeholder-class="input-placeholder"
                disabled
              />
            </view>
          </view>

          <view class="form-divider"></view>

          <view class="form-item">
            <view class="item-header">
              <view class="item-icon">
                <text class="icon-letter">C</text>
              </view>
              <text class="item-label">学院</text>
            </view>
            <view class="item-input">
              <input 
                class="form-input disabled"
                v-model="formData.college"
                placeholder="暂无"
                placeholder-class="input-placeholder"
                disabled
              />
            </view>
          </view>

          <view class="form-divider"></view>

          <view class="form-item">
            <view class="item-header">
              <view class="item-icon">
                <text class="icon-letter">M</text>
              </view>
              <text class="item-label">专业</text>
            </view>
            <view class="item-input">
              <input 
                class="form-input"
                v-model="formData.major"
                placeholder="请输入专业"
                placeholder-class="input-placeholder"
              />
            </view>
          </view>
        </view>
      </view>

      <view class="form-section">
        <view class="section-header">
          <view class="header-line"></view>
          <text class="header-title">职业信息</text>
        </view>

        <view class="form-card">
          <view class="form-item">
            <view class="item-header">
              <view class="item-icon">
                <text class="icon-letter">O</text>
              </view>
              <text class="item-label">公司</text>
            </view>
            <view class="item-input">
              <input 
                class="form-input"
                v-model="formData.company"
                placeholder="请输入公司名称"
                placeholder-class="input-placeholder"
              />
            </view>
          </view>

          <view class="form-divider"></view>

          <view class="form-item">
            <view class="item-header">
              <view class="item-icon">
                <text class="icon-letter">J</text>
              </view>
              <text class="item-label">职位</text>
            </view>
            <view class="item-input">
              <input 
                class="form-input"
                v-model="formData.position"
                placeholder="请输入职位"
                placeholder-class="input-placeholder"
              />
            </view>
          </view>
        </view>
      </view>

      <view class="form-section">
        <view class="section-header">
          <view class="header-line"></view>
          <text class="header-title">个人简介</text>
        </view>

        <view class="form-card">
          <view class="form-item textarea">
            <view class="item-header">
              <view class="item-icon">
                <text class="icon-letter">I</text>
              </view>
              <text class="item-label">个人介绍</text>
              <text class="char-count">{{ formData.bio?.length || 0 }}/200</text>
            </view>
            <view class="item-textarea">
              <textarea 
                class="form-textarea"
                v-model="formData.bio"
                placeholder="介绍一下自己，让校友更了解您"
                placeholder-class="input-placeholder"
                maxlength="200"
              />
            </view>
          </view>
        </view>
      </view>

      <view class="tips-section">
        <view class="tips-card">
          <view class="tips-header">
            <view class="tips-icon">
              <text class="icon-letter">T</text>
            </view>
            <text class="tips-title">完善资料提示</text>
          </view>
          <view class="tips-list">
            <view class="tip-item">
              <view class="tip-dot"></view>
              <text class="tip-text">真实的个人信息有助于建立信任</text>
            </view>
            <view class="tip-item">
              <view class="tip-dot"></view>
              <text class="tip-text">详细的简介能提高匹配成功率</text>
            </view>
            <view class="tip-item">
              <view class="tip-dot"></view>
              <text class="tip-text">联系方式便于其他校友与您沟通</text>
            </view>
          </view>
        </view>
      </view>

      <view class="save-section">
        <view class="save-btn" @click="handleSave" :class="{ loading: saving }">
          <text class="save-text">{{ saving ? '保存中...' : '保存修改' }}</text>
        </view>
      </view>

      <view class="bottom-space"></view>
    </scroll-view>
  </view>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useAuthStore } from '@/stores/auth.js'
import * as uploadApi from '@/api/upload.js'
import { getAvatarUrl } from '@/utils/image.js'

const authStore = useAuthStore()
const saving = ref(false)

const formData = reactive({
  avatar: '',
  nickname: '',
  email: '',
  phone: '',
  graduationYear: '',
  college: '',
  major: '',
  company: '',
  position: '',
  bio: ''
})

const changeAvatar = () => {
  uni.chooseImage({
    count: 1,
    sizeType: ['compressed'],
    sourceType: ['album', 'camera'],
    success: async (res) => {
      try {
        uni.showLoading({ title: '上传中...' })
        const result = await uploadApi.uploadFile(res.tempFilePaths[0])
        if (result.code === 200) {
          formData.avatar = result.data.url
          uni.hideLoading()
          uni.showToast({ title: '头像已更新，请保存', icon: 'none' })
        }
      } catch (error) {
        uni.hideLoading()
        uni.showToast({ title: '上传失败', icon: 'none' })
      }
    }
  })
}

const handleSave = async () => {
  if (!formData.nickname?.trim()) {
    uni.showToast({ title: '请输入昵称', icon: 'none' })
    return
  }
  
  saving.value = true
  try {
    await authStore.updateUserInfo(formData)
    uni.showToast({ title: '保存成功', icon: 'success' })
    setTimeout(() => {
      uni.navigateBack()
    }, 1500)
  } catch (error) {
    uni.showToast({ title: error.message || '保存失败', icon: 'none' })
  } finally {
    saving.value = false
  }
}

onMounted(() => {
  const user = authStore.userInfo
  if (user) {
    formData.avatar = user.avatar || ''
    formData.nickname = user.nickname || user.username || ''
    formData.email = user.email || ''
    formData.phone = user.phone || ''
    formData.graduationYear = user.graduationYear || ''
    formData.college = user.college || ''
    formData.major = user.major || ''
    formData.company = user.company || ''
    formData.position = user.position || ''
    formData.bio = user.bio || user.background || ''
  }
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.edit-profile-page {
  min-height: 100vh;
  background-color: $background;
}

.content-scroll {
  height: 100vh;
}

.avatar-section {
  padding: $spacing-lg $page-padding;
}

.avatar-card {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: $spacing-xl;
  background: $surface;
  border-radius: $radius-lg;
  box-shadow: $shadow-sm;
  
  .card-decoration {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    pointer-events: none;
    
    .deco-corner {
      position: absolute;
      width: 24rpx;
      height: 24rpx;
      border-color: $gold;
      border-style: solid;
      border-width: 0;
      
      &.top-left {
        top: 0;
        left: 0;
        border-top-width: 3rpx;
        border-left-width: 3rpx;
        border-top-left-radius: $radius-md;
      }
      
      &.top-right {
        top: 0;
        right: 0;
        border-top-width: 3rpx;
        border-right-width: 3rpx;
        border-top-right-radius: $radius-md;
      }
      
      &.bottom-left {
        bottom: 0;
        left: 0;
        border-bottom-width: 3rpx;
        border-left-width: 3rpx;
        border-bottom-left-radius: $radius-md;
      }
      
      &.bottom-right {
        bottom: 0;
        right: 0;
        border-bottom-width: 3rpx;
        border-right-width: 3rpx;
        border-bottom-right-radius: $radius-md;
      }
    }
  }
  
  .avatar-wrapper {
    position: relative;
    
    .user-avatar {
      width: 140rpx;
      height: 140rpx;
      background: linear-gradient(135deg, $primary-light 0%, $primary 100%);
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      position: relative;
      
      .avatar-letter {
        font-size: $font-size-xxl;
        font-weight: $font-weight-semibold;
        color: $text-inverse;
      }
      
      .avatar-ring {
        position: absolute;
        top: -6rpx;
        left: -6rpx;
        right: -6rpx;
        bottom: -6rpx;
        border: 2rpx solid $gold;
        border-radius: 50%;
      }
    }
    
    .avatar-edit {
      position: absolute;
      bottom: 0;
      right: 0;
      width: 44rpx;
      height: 44rpx;
      background: $gold;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      border: 3rpx solid $surface;
      
      .edit-icon {
        font-size: $font-size-sm;
        font-weight: $font-weight-bold;
        color: $text-inverse;
      }
    }
  }
  
  .avatar-hint {
    font-size: $font-size-sm;
    color: $text-muted;
    margin-top: $spacing-base;
  }
}

.form-section {
  padding: 0 $page-padding $spacing-md;
}

.section-header {
  display: flex;
  align-items: center;
  padding: $spacing-base 0;
  
  .header-line {
    width: 4rpx;
    height: 24rpx;
    background: $gold;
    margin-right: $spacing-sm;
  }
  
  .header-title {
    font-size: $font-size-base;
    font-weight: $font-weight-medium;
    color: $text-secondary;
  }
}

.form-card {
  background: $surface;
  border-radius: $radius-md;
  box-shadow: $shadow-xs;
  overflow: hidden;
}

.form-item {
  padding: $spacing-base;
  
  &.textarea {
    .item-header {
      margin-bottom: $spacing-sm;
    }
  }
  
  .item-header {
    display: flex;
    align-items: center;
    margin-bottom: $spacing-sm;
    
    .item-icon {
      width: 36rpx;
      height: 36rpx;
      background: $primary;
      border-radius: $radius-xs;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: $spacing-sm;
      
      .icon-letter {
        font-size: $font-size-xs;
        font-weight: $font-weight-bold;
        color: $text-inverse;
      }
    }
    
    .item-label {
      font-size: $font-size-base;
      font-weight: $font-weight-medium;
      color: $text-primary;
    }
    
    .char-count {
      margin-left: auto;
      font-size: $font-size-xs;
      color: $text-muted;
    }
  }
  
  .item-input {
    padding-left: 52rpx;
  }
  
  .item-textarea {
    padding-left: 52rpx;
  }
}

.form-divider {
  height: 1rpx;
  background: $border-light;
  margin: 0 $spacing-base;
}

.form-input {
  width: 100%;
  height: 80rpx;
  padding: 0 $spacing-base;
  font-size: $font-size-base;
  color: $text-primary;
  background: $bg-level-2;
  border: 1rpx solid $border-light;
  border-radius: $radius-base;
  
  &.disabled {
    background: $bg-level-1;
    color: $text-tertiary;
  }
}

.form-textarea {
  width: 100%;
  height: 200rpx;
  padding: $spacing-base;
  font-size: $font-size-base;
  color: $text-primary;
  background: $bg-level-2;
  border: 1rpx solid $border-light;
  border-radius: $radius-base;
  line-height: $line-height-normal;
}

.input-placeholder {
  color: $text-placeholder;
}

.tips-section {
  padding: 0 $page-padding;
}

.tips-card {
  padding: $spacing-base;
  background: $surface;
  border-radius: $radius-md;
  box-shadow: $shadow-xs;
  
  .tips-header {
    display: flex;
    align-items: center;
    margin-bottom: $spacing-sm;
    
    .tips-icon {
      width: 36rpx;
      height: 36rpx;
      background: $gold;
      border-radius: $radius-xs;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: $spacing-sm;
      
      .icon-letter {
        font-size: $font-size-xs;
        font-weight: $font-weight-bold;
        color: $text-inverse;
      }
    }
    
    .tips-title {
      font-size: $font-size-base;
      font-weight: $font-weight-medium;
      color: $text-primary;
    }
  }
  
  .tips-list {
    padding-left: 52rpx;
    
    .tip-item {
      display: flex;
      align-items: flex-start;
      margin-bottom: $spacing-xs;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .tip-dot {
        width: 8rpx;
        height: 8rpx;
        background: $gold;
        border-radius: 50%;
        margin-top: 12rpx;
        margin-right: $spacing-sm;
        flex-shrink: 0;
      }
      
      .tip-text {
        font-size: $font-size-sm;
        color: $text-tertiary;
        line-height: $line-height-normal;
      }
    }
  }
}

.save-section {
  padding: $spacing-lg $page-padding;
}

.save-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: $spacing-base $spacing-xl;
  background: $primary;
  border-radius: $radius-md;
  box-shadow: $shadow-primary;
  
  &.loading {
    opacity: 0.7;
    pointer-events: none;
  }
  
  .save-text {
    font-size: $font-size-md;
    font-weight: $font-weight-medium;
    color: $text-inverse;
  }
}

.avatar-image {
  width: 100%;
  height: 100%;
  border-radius: 50%;
}

.bottom-space {
  height: $spacing-3xl;
}
</style>
