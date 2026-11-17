<template>
  <view class="preferences-page">
    <view class="page-header">
      <view class="header-left" @click="goBack">
        <text class="back-icon"><</text>
        <text class="back-text">返回</text>
      </view>
      <view class="header-content">
        <text class="header-title">偏好设置</text>
        <text class="header-sub">偏好设置</text>
      </view>
    </view>

    <scroll-view scroll-y class="content-scroll">
      <view class="intro-section">
        <view class="intro-card">
          <view class="intro-icon">
            <text class="icon-letter">⚙</text>
          </view>
          <view class="intro-content">
            <text class="intro-title">个性化推荐设置</text>
            <text class="intro-desc">设置您的偏好，获得更精准的匹配推荐</text>
          </view>
        </view>
      </view>

      <view class="preference-section">
        <view class="section-header">
          <view class="header-line"></view>
          <text class="header-title">长期偏好</text>
          <view class="header-tag">
            <text class="tag-text">手动设置</text>
          </view>
        </view>

        <view class="preference-card">
          <view class="preference-item">
            <view class="item-header">
              <text class="item-label">行业领域</text>
              <text class="item-hint">选择感兴趣的行业</text>
            </view>
            <view class="item-content">
              <view class="tag-list">
                <view 
                  class="tag-item" 
                  :class="{ active: longTerm.industries.includes(item) }"
                  v-for="item in industryOptions" 
                  :key="item"
                  @click="toggleIndustry(item)"
                >
                  <text class="tag-text">{{ item }}</text>
                </view>
              </view>
            </view>
          </view>

          <view class="preference-item">
            <view class="item-header">
              <text class="item-label">合作类型</text>
              <text class="item-hint">选择感兴趣的合作方式</text>
            </view>
            <view class="item-content">
              <view class="tag-list">
                <view 
                  class="tag-item" 
                  :class="{ active: longTerm.cooperationTypes.includes(item) }"
                  v-for="item in cooperationOptions" 
                  :key="item"
                  @click="toggleCooperation(item)"
                >
                  <text class="tag-text">{{ item }}</text>
                </view>
              </view>
            </view>
          </view>

          <view class="preference-item">
            <view class="item-header">
              <text class="item-label">地域偏好</text>
              <text class="item-hint">选择关注的城市</text>
            </view>
            <view class="item-content">
              <view class="tag-list">
                <view 
                  class="tag-item small" 
                  :class="{ active: longTerm.regions.includes(item) }"
                  v-for="item in regionOptions" 
                  :key="item"
                  @click="toggleRegion(item)"
                >
                  <text class="tag-text">{{ item }}</text>
                </view>
              </view>
            </view>
          </view>

          <view class="preference-item">
            <view class="item-header">
              <text class="item-label">校友优先</text>
              <text class="item-hint">优先展示校友发布的内容</text>
            </view>
            <view class="item-content">
              <view class="switch-row">
                <view 
                  class="switch-btn" 
                  :class="{ active: longTerm.preferAlumni }"
                  @click="longTerm.preferAlumni = !longTerm.preferAlumni"
                >
                  <view class="switch-track">
                    <view class="switch-thumb"></view>
                  </view>
                </view>
                <text class="switch-text">{{ longTerm.preferAlumni ? '已开启' : '已关闭' }}</text>
              </view>
            </view>
          </view>

          <view class="save-btn" @click="saveLongTermPreference">
            <text class="btn-text">保存设置</text>
          </view>
        </view>
      </view>

      <view class="short-term-section">
        <view class="section-header">
          <view class="header-line"></view>
          <text class="header-title">短期需求</text>
          <view class="header-tag warning">
            <text class="tag-text">自动学习</text>
          </view>
        </view>

        <view class="short-term-card">
          <text class="card-desc">系统根据您的近期行为自动分析，7天后逐渐衰减</text>

          <view class="keyword-section" v-if="shortTerm.recentKeywords && shortTerm.recentKeywords.length > 0">
            <text class="section-title">近期关注关键词</text>
            <view class="keyword-list">
              <view class="keyword-item" v-for="item in shortTerm.recentKeywords" :key="item.keyword">
                <text class="keyword-name">{{ item.keyword }}</text>
                <view class="keyword-progress">
                  <view class="progress-bar">
                    <view class="progress-fill" :style="{ width: Math.round(item.weight * 100) + '%' }"></view>
                  </view>
                  <text class="progress-text">{{ Math.round(item.weight * 100) }}%</text>
                </view>
              </view>
            </view>
          </view>

          <view class="empty-keywords" v-else>
            <text class="empty-text">暂无短期偏好数据，浏览更多内容后系统将自动分析</text>
          </view>
        </view>
      </view>

      <view class="exploration-section">
        <view class="section-header">
          <view class="header-line"></view>
          <text class="header-title">探索新领域</text>
          <view class="header-tag success">
            <text class="tag-text">AI 推荐</text>
          </view>
        </view>

        <view class="exploration-card">
          <text class="card-desc">系统推荐您可能感兴趣但尚未探索的领域</text>

          <view class="exploration-list" v-if="exploration.suggestions && exploration.suggestions.length > 0">
            <view class="exploration-item" v-for="item in exploration.suggestions" :key="item.categoryId">
              <view class="item-info">
                <text class="item-name">{{ item.categoryName }}</text>
                <view class="item-reason">
                  <text class="reason-text">{{ item.reason }}</text>
                </view>
              </view>
              <view class="item-actions">
                <view class="action-btn dislike" @click="feedbackExploration(item.categoryId, false)">
                  <text class="btn-text">不感兴趣</text>
                </view>
                <view class="action-btn like" @click="feedbackExploration(item.categoryId, true)">
                  <text class="btn-text">感兴趣</text>
                </view>
              </view>
            </view>
          </view>

          <view class="empty-exploration" v-else>
            <text class="empty-text">您已经探索了大部分领域，继续保持！</text>
          </view>
        </view>
      </view>

      <view class="bottom-space"></view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { navigateBack } from '@/utils/router.js'
import * as profileApi from '@/api/profile.js'

const goBack = () => {
  navigateBack()
}

const longTerm = reactive({
  industries: [],
  cooperationTypes: [],
  regions: [],
  preferAlumni: true,
  identityTags: []
})

const shortTerm = reactive({
  recentKeywords: [],
  currentNeeds: [],
  temporaryInterests: []
})

const exploration = reactive({
  suggestions: [],
  lastExplorationAt: null
})

const industryOptions = [
  '互联网', '金融', '教育', '医疗健康', '制造业', '房地产', '零售', '传媒',
  '法律', '咨询', '能源', '环保', '农业', '物流', '旅游', '文化娱乐'
]

const cooperationOptions = [
  '资源对接', '项目合作', '求职招聘', '投资融资', '技术交流', '商务合作'
]

const regionOptions = [
  '北京', '上海', '广州', '深圳', '杭州', '南京', '成都', '武汉',
  '西安', '苏州', '天津', '重庆', '长沙', '郑州', '青岛', '厦门'
]

const toggleIndustry = (item) => {
  const index = longTerm.industries.indexOf(item)
  if (index > -1) {
    longTerm.industries.splice(index, 1)
  } else {
    longTerm.industries.push(item)
  }
}

const toggleCooperation = (item) => {
  const index = longTerm.cooperationTypes.indexOf(item)
  if (index > -1) {
    longTerm.cooperationTypes.splice(index, 1)
  } else {
    longTerm.cooperationTypes.push(item)
  }
}

const toggleRegion = (item) => {
  const index = longTerm.regions.indexOf(item)
  if (index > -1) {
    longTerm.regions.splice(index, 1)
  } else {
    longTerm.regions.push(item)
  }
}

const loadData = async () => {
  try {
    const res = await profileApi.getFullPreference?.()
    if (res?.code === 200 && res?.data) {
      const result = res.data
      
      if (result.longTerm) {
        Object.assign(longTerm, {
          industries: result.longTerm.industries || [],
          cooperationTypes: result.longTerm.cooperationTypes || [],
          regions: result.longTerm.regions || [],
          preferAlumni: result.longTerm.preferAlumni !== false,
          identityTags: result.longTerm.identityTags || []
        })
      }

      if (result.shortTerm) {
        Object.assign(shortTerm, result.shortTerm)
      }

      if (result.exploration) {
        Object.assign(exploration, result.exploration)
      }
    }
  } catch (error) {
  }
}

const saveLongTermPreference = async () => {
  try {
    uni.showLoading({ title: '保存中...' })
    await profileApi.updateLongTermPreference?.({
      industries: longTerm.industries,
      cooperationTypes: longTerm.cooperationTypes,
      regions: longTerm.regions,
      preferAlumni: longTerm.preferAlumni,
      identityTags: longTerm.identityTags
    })
    uni.hideLoading()
    uni.showToast({ title: '保存成功', icon: 'success' })
  } catch (error) {
    uni.hideLoading()
    uni.showToast({ title: '保存失败', icon: 'none' })
  }
}

const feedbackExploration = async (categoryId, interested) => {
  try {
    await profileApi.recordExplorationFeedback?.(categoryId, interested)
    uni.showToast({ title: interested ? '已记录您的兴趣' : '感谢反馈', icon: 'success' })
    loadData()
  } catch (error) {
    uni.showToast({ title: '反馈失败', icon: 'none' })
  }
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.preferences-page {
  min-height: 100vh;
  background-color: $background;
}

.page-header {
  position: relative;
  display: flex;
  align-items: center;
  padding: $spacing-base $page-padding;
  background: $surface;
  box-shadow: $shadow-xs;
  z-index: 10;
  
  .header-left {
    display: flex;
    align-items: center;
    padding: $spacing-sm;
    margin-left: -$spacing-sm;
    
    .back-icon {
      font-size: $font-size-lg;
      color: $primary;
      margin-right: $spacing-xs;
    }
    
    .back-text {
      font-size: $font-size-sm;
      color: $primary;
    }
  }
  
  .header-content {
    flex: 1;
    text-align: center;
    margin-right: 80rpx;
    
    .header-title {
      display: block;
      font-family: $font-family-serif;
      font-size: $font-size-xxl;
      font-weight: $font-weight-semibold;
      color: $text-primary;
      letter-spacing: 4rpx;
    }
    
    .header-sub {
      display: block;
      font-size: $font-size-sm;
      color: $text-muted;
      margin-top: $spacing-xs;
      letter-spacing: 2rpx;
    }
  }
}

.content-scroll {
  height: calc(100vh - 100rpx);
}

.intro-section {
  padding: $spacing-md $page-padding;
}

.intro-card {
  display: flex;
  align-items: center;
  padding: $spacing-md;
  background: $surface;
  border-radius: $radius-md;
  box-shadow: $shadow-sm;
  
  .intro-icon {
    width: 72rpx;
    height: 72rpx;
    background: $primary;
    border-radius: $radius-base;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: $spacing-base;
    
    .icon-letter {
      font-size: $font-size-lg;
      color: $text-inverse;
    }
  }
  
  .intro-content {
    flex: 1;
    
    .intro-title {
      display: block;
      font-size: $font-size-md;
      font-weight: $font-weight-medium;
      color: $text-primary;
    }
    
    .intro-desc {
      display: block;
      font-size: $font-size-sm;
      color: $text-tertiary;
      margin-top: $spacing-2xs;
    }
  }
}

.preference-section,
.short-term-section,
.exploration-section {
  padding: 0 $page-padding;
  margin-bottom: $spacing-lg;
}

.section-header {
  display: flex;
  align-items: center;
  margin-bottom: $spacing-base;
  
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
  
  .header-tag {
    margin-left: $spacing-sm;
    padding: $spacing-2xs $spacing-sm;
    border-radius: $radius-full;
    background: $primary-surface;
    
    &.warning {
      background: rgba($warning, 0.1);
      .tag-text { color: $warning; }
    }
    
    &.success {
      background: rgba($success, 0.1);
      .tag-text { color: $success; }
    }
    
    .tag-text {
      font-size: $font-size-xs;
      color: $primary;
    }
  }
}

.preference-card {
  background: $surface;
  border-radius: $radius-md;
  padding: $spacing-base;
  box-shadow: $shadow-xs;
}

.preference-item {
  padding: $spacing-base 0;
  border-bottom: 1rpx solid $border-light;
  
  &:last-of-type {
    border-bottom: none;
  }
  
  .item-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: $spacing-sm;
    
    .item-label {
      font-size: $font-size-md;
      font-weight: $font-weight-medium;
      color: $text-primary;
    }
    
    .item-hint {
      font-size: $font-size-sm;
      color: $text-muted;
    }
  }
}

.tag-list {
  display: flex;
  flex-wrap: wrap;
  gap: $spacing-sm;
  
  .tag-item {
    padding: $spacing-xs $spacing-base;
    background: $bg-level-3;
    border: 1rpx solid $border-light;
    border-radius: $radius-full;
    
    &.small {
      padding: $spacing-2xs $spacing-sm;
    }
    
    &.active {
      background: $primary-surface;
      border-color: $primary;
      .tag-text { color: $primary; }
    }
    
    &:active {
      opacity: 0.8;
    }
    
    .tag-text {
      font-size: $font-size-sm;
      color: $text-secondary;
    }
  }
}

.switch-row {
  display: flex;
  align-items: center;
  
  .switch-btn {
    width: 80rpx;
    height: 44rpx;
    
    .switch-track {
      width: 100%;
      height: 100%;
      background: $border;
      border-radius: $radius-full;
      position: relative;
      transition: background 0.3s;
      
      .switch-thumb {
        position: absolute;
        top: 4rpx;
        left: 4rpx;
        width: 36rpx;
        height: 36rpx;
        background: $surface;
        border-radius: 50%;
        transition: transform 0.3s;
      }
    }
    
    &.active .switch-track {
      background: $primary;
      
      .switch-thumb {
        transform: translateX(36rpx);
      }
    }
  }
  
  .switch-text {
    margin-left: $spacing-base;
    font-size: $font-size-sm;
    color: $text-tertiary;
  }
}

.save-btn {
  margin-top: $spacing-base;
  padding: $spacing-base;
  background: $primary;
  border-radius: $radius-md;
  display: flex;
  align-items: center;
  justify-content: center;
  
  &:active {
    opacity: 0.9;
  }
  
  .btn-text {
    font-size: $font-size-md;
    font-weight: $font-weight-medium;
    color: $text-inverse;
  }
}

.short-term-card,
.exploration-card {
  background: $surface;
  border-radius: $radius-md;
  padding: $spacing-base;
  box-shadow: $shadow-xs;
  
  .card-desc {
    display: block;
    font-size: $font-size-sm;
    color: $text-tertiary;
    margin-bottom: $spacing-base;
  }
}

.keyword-section {
  .section-title {
    display: block;
    font-size: $font-size-sm;
    font-weight: $font-weight-medium;
    color: $text-secondary;
    margin-bottom: $spacing-sm;
  }
}

.keyword-list {
  .keyword-item {
    display: flex;
    align-items: center;
    margin-bottom: $spacing-sm;
    
    .keyword-name {
      min-width: 120rpx;
      font-size: $font-size-sm;
      color: $text-primary;
    }
    
    .keyword-progress {
      flex: 1;
      display: flex;
      align-items: center;
      
      .progress-bar {
        flex: 1;
        height: 8rpx;
        background: $bg-level-3;
        border-radius: $radius-full;
        overflow: hidden;
        
        .progress-fill {
          height: 100%;
          background: $gold;
          border-radius: $radius-full;
        }
      }
      
      .progress-text {
        width: 60rpx;
        text-align: right;
        font-size: $font-size-xs;
        color: $text-muted;
      }
    }
  }
}

.empty-keywords,
.empty-exploration {
  padding: $spacing-lg;
  text-align: center;
  
  .empty-text {
    font-size: $font-size-sm;
    color: $text-muted;
  }
}

.exploration-list {
  .exploration-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: $spacing-base;
    background: $bg-level-2;
    border-radius: $radius-base;
    margin-bottom: $spacing-sm;
    
    .item-info {
      flex: 1;
      
      .item-name {
        display: block;
        font-size: $font-size-md;
        font-weight: $font-weight-medium;
        color: $text-primary;
      }
      
      .item-reason {
        margin-top: $spacing-2xs;
        
        .reason-text {
          font-size: $font-size-xs;
          color: $text-tertiary;
        }
      }
    }
    
    .item-actions {
      display: flex;
      gap: $spacing-sm;
      
      .action-btn {
        padding: $spacing-xs $spacing-base;
        border-radius: $radius-base;
        
        &.dislike {
          background: $bg-level-3;
          .btn-text { color: $text-secondary; }
        }
        
        &.like {
          background: $primary;
          .btn-text { color: $text-inverse; }
        }
        
        &:active {
          opacity: 0.8;
        }
        
        .btn-text {
          font-size: $font-size-xs;
        }
      }
    }
  }
}

.bottom-space {
  height: $spacing-3xl;
}
</style>
