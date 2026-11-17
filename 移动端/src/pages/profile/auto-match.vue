<template>
  <view class="auto-match-page">
    <view class="page-header">
      <view class="header-decoration">
        <view class="deco-line"></view>
        <view class="deco-corner top-left"></view>
        <view class="deco-corner top-right"></view>
        <view class="deco-corner bottom-left"></view>
        <view class="deco-corner bottom-right"></view>
      </view>
      <view class="header-content">
        <view class="header-badge">
          <view class="badge-dot"></view>
          <text class="badge-text">AI智能提取</text>
        </view>
        <text class="header-title">关键词匹配</text>
        <text class="header-sub">输入您的需求描述，AI将自动提取关键词标签</text>
      </view>
    </view>

    <scroll-view scroll-y class="content-scroll">
      <view class="input-section">
        <view class="section-header">
          <view class="header-line"></view>
          <text class="section-title">输入描述</text>
        </view>
        
        <view class="input-card">
          <textarea 
            class="keyword-input"
            v-model="keyword"
            placeholder="请输入您的需求描述，例如：我想找一个有前端开发经验的合作伙伴..."
            :maxlength="500"
          />
          <view class="char-count">
            <text class="count-text">{{ keyword.length }}/500</text>
          </view>
        </view>

        <view class="match-btn" :class="{ disabled: !keyword.trim() || loading }" @click="handleMatch">
          <view class="btn-content" v-if="!loading">
            <text class="btn-text">开始提取关键词</text>
          </view>
          <view class="btn-loading" v-else>
            <view class="loading-spinner"></view>
            <text class="loading-text">提取中...</text>
          </view>
        </view>
      </view>

      <view class="quick-tags-section">
        <view class="section-header">
          <view class="header-line"></view>
          <text class="section-title">快捷标签</text>
        </view>
        <view class="quick-tags">
          <view 
            class="quick-tag" 
            v-for="tag in quickTags" 
            :key="tag"
            @click="handleQuickTag(tag)"
          >
            <text class="tag-text">{{ tag }}</text>
          </view>
        </view>
      </view>

      <view class="result-section" v-if="searched">
        <view class="section-header">
          <view class="header-line"></view>
          <text class="section-title">提取结果</text>
        </view>
        
        <view class="result-card" v-if="keywords.length > 0">
          <view class="result-decoration">
            <view class="deco-line"></view>
          </view>
          <view class="result-content">
            <view class="result-info">
              <text class="info-icon">AI</text>
              <text class="info-text">已为您提取 {{ keywords.length }} 个关键词</text>
            </view>
            <view class="keyword-tags">
              <view 
                class="keyword-tag" 
                v-for="(kw, index) in keywords" 
                :key="index"
                @click="handleKeywordClick(kw)"
              >
                <text class="tag-icon">#</text>
                <text class="tag-text">{{ kw }}</text>
              </view>
            </view>
            <view class="result-tip">
              <text class="tip-text">点击关键词可搜索相关帖子</text>
            </view>
          </view>
        </view>
        
        <view class="empty-card" v-else>
          <view class="empty-icon">
            <view class="icon-circle"></view>
          </view>
          <text class="empty-title">未能提取到关键词</text>
          <text class="empty-desc">请尝试更详细的描述</text>
        </view>
      </view>

      <view class="bottom-space"></view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { navigateTo } from '@/utils/router.js'
import * as matchApi from '@/api/match.js'

const keyword = ref('')
const loading = ref(false)
const searched = ref(false)
const keywords = ref([])

const quickTags = [
  '前端开发', '后端开发', 'UI设计', '项目管理',
  '创业合作', '投资融资', '技术指导', '职业发展',
  '学习交流', '资源共享'
]

const handleMatch = async () => {
  if (!keyword.value.trim()) {
    uni.showToast({ title: '请输入描述内容', icon: 'none' })
    return
  }

  loading.value = true
  searched.value = true

  try {
    const res = await matchApi.autoMatch(keyword.value)
    if (res.code === 200 && res.data) {
      keywords.value = res.data.keywords || []
      if (keywords.value.length > 0) {
        uni.showToast({ title: `成功提取 ${keywords.value.length} 个关键词`, icon: 'success' })
      }
    } else {
      keywords.value = []
    }
  } catch (error) {
    uni.showToast({ title: '关键词提取失败，请重试', icon: 'none' })
    keywords.value = []
  } finally {
    loading.value = false
  }
}

const handleQuickTag = (tag) => {
  keyword.value = tag
  handleMatch()
}

const handleKeywordClick = (kw) => {
  navigateTo(`/pages/match-hall/index?keyword=${encodeURIComponent(kw)}`)
}
</script>

<style lang="scss" scoped>
@use 'sass:color';
@import '@/styles/variables.scss';

.auto-match-page {
  min-height: 100vh;
  background-color: $background;
}

.page-header {
  position: relative;
  padding: 80rpx $page-padding 60rpx;
  background: linear-gradient(180deg, $primary 0%, color.adjust($primary, $lightness: -10%) 100%);
  overflow: hidden;
  
  .header-decoration {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    pointer-events: none;
    
    .deco-line {
      position: absolute;
      top: 48rpx;
      left: 48rpx;
      right: 48rpx;
      bottom: 48rpx;
      border: 1rpx solid rgba($gold, 0.2);
      border-radius: $radius-lg;
    }
    
    .deco-corner {
      position: absolute;
      width: 48rpx;
      height: 48rpx;
      border-color: $gold;
      border-style: solid;
      
      &.top-left {
        top: 32rpx;
        left: 32rpx;
        border-width: 4rpx 0 0 4rpx;
      }
      
      &.top-right {
        top: 32rpx;
        right: 32rpx;
        border-width: 4rpx 4rpx 0 0;
      }
      
      &.bottom-left {
        bottom: 32rpx;
        left: 32rpx;
        border-width: 0 0 4rpx 4rpx;
      }
      
      &.bottom-right {
        bottom: 32rpx;
        right: 32rpx;
        border-width: 0 4rpx 4rpx 0;
      }
    }
  }
  
  .header-content {
    position: relative;
    z-index: 1;
    text-align: center;
    
    .header-badge {
      display: inline-flex;
      align-items: center;
      gap: 16rpx;
      padding: 16rpx 40rpx;
      background: rgba(255, 255, 255, 0.08);
      backdrop-filter: blur(10px);
      border-radius: $radius-full;
      margin-bottom: 32rpx;
      border: 1rpx solid rgba(255, 255, 255, 0.1);
      
      .badge-dot {
        width: 12rpx;
        height: 12rpx;
        background: $gold;
        border-radius: 50%;
      }
      
      .badge-text {
        font-size: $font-size-sm;
        color: #fff;
        font-weight: $font-weight-medium;
      }
    }
    
    .header-title {
      display: block;
      font-family: $font-family-serif;
      font-size: 56rpx;
      font-weight: $font-weight-bold;
      color: #fff;
      letter-spacing: 4rpx;
      margin-bottom: 16rpx;
    }
    
    .header-sub {
      display: block;
      font-size: $font-size-base;
      color: rgba(255, 255, 255, 0.85);
      line-height: 1.6;
    }
  }
}

.content-scroll {
  height: calc(100vh - 280rpx);
}

.section-header {
  display: flex;
  align-items: center;
  margin-bottom: $spacing-base;
  
  .header-line {
    width: 8rpx;
    height: 44rpx;
    background: $gold;
    border-radius: 4rpx;
    margin-right: $spacing-base;
  }
  
  .section-title {
    font-family: $font-family-serif;
    font-size: $font-size-lg;
    font-weight: $font-weight-semibold;
    color: $text-primary;
  }
}

.input-section {
  padding: $spacing-lg $page-padding;
  
  .input-card {
    background: $surface;
    border-radius: $radius-md;
    padding: $spacing-base;
    border: 1rpx solid $border-light;
    margin-bottom: $spacing-lg;
    
    .keyword-input {
      width: 100%;
      min-height: 200rpx;
      font-size: $font-size-base;
      color: $text-primary;
      line-height: $line-height-normal;
    }
    
    .char-count {
      text-align: right;
      margin-top: $spacing-sm;
      
      .count-text {
        font-size: $font-size-xs;
        color: $text-muted;
      }
    }
  }
  
  .match-btn {
    background: $gold;
    border-radius: $radius-md;
    padding: $spacing-base;
    display: flex;
    align-items: center;
    justify-content: center;
    
    &.disabled {
      opacity: 0.5;
    }
    
    &:active:not(.disabled) {
      opacity: 0.9;
      transform: translateY(2rpx);
    }
    
    .btn-content {
      .btn-text {
        font-size: $font-size-md;
        font-weight: $font-weight-semibold;
        color: #fff;
      }
    }
    
    .btn-loading {
      display: flex;
      align-items: center;
      
      .loading-spinner {
        width: 32rpx;
        height: 32rpx;
        border: 3rpx solid rgba(255, 255, 255, 0.3);
        border-top-color: #fff;
        border-radius: 50%;
        animation: spin 0.8s linear infinite;
        margin-right: $spacing-sm;
      }
      
      .loading-text {
        font-size: $font-size-md;
        color: #fff;
      }
    }
  }
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.quick-tags-section {
  padding: 0 $page-padding $spacing-lg;
  
  .quick-tags {
    display: flex;
    flex-wrap: wrap;
    gap: $spacing-base;
    
    .quick-tag {
      padding: $spacing-sm $spacing-lg;
      background: $surface;
      border: 1rpx solid $border-light;
      border-radius: $radius-md;
      
      &:active {
        background: $gold-surface;
        border-color: $gold;
        
        .tag-text {
          color: $gold;
        }
      }
      
      .tag-text {
        font-size: $font-size-sm;
        color: $text-primary;
      }
    }
  }
}

.result-section {
  padding: 0 $page-padding;
  
  .result-card {
    position: relative;
    background: linear-gradient(180deg, $primary 0%, color.adjust($primary, $lightness: -10%) 100%);
    border-radius: $radius-lg;
    padding: $spacing-lg;
    overflow: hidden;
    
    .result-decoration {
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      pointer-events: none;
      
      .deco-line {
        position: absolute;
        top: 28rpx;
        left: 28rpx;
        right: 28rpx;
        bottom: 28rpx;
        border: 1rpx solid rgba($gold, 0.2);
        border-radius: $radius-md;
      }
    }
    
    .result-content {
      position: relative;
      z-index: 1;
      
      .result-info {
        display: flex;
        align-items: center;
        gap: $spacing-sm;
        margin-bottom: $spacing-lg;
        
        .info-icon {
          width: 48rpx;
          height: 48rpx;
          background: $gold;
          border-radius: $radius-sm;
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: $font-size-sm;
          font-weight: $font-weight-bold;
          color: #fff;
        }
        
        .info-text {
          font-size: $font-size-base;
          color: #fff;
        }
      }
      
      .keyword-tags {
        display: flex;
        flex-wrap: wrap;
        gap: $spacing-base;
        margin-bottom: $spacing-lg;
        
        .keyword-tag {
          display: flex;
          align-items: center;
          gap: 8rpx;
          padding: $spacing-sm $spacing-lg;
          background: $gold;
          border-radius: $radius-md;
          
          &:active {
            opacity: 0.9;
            transform: translateY(2rpx);
          }
          
          .tag-icon {
            font-size: $font-size-base;
            color: #fff;
            font-weight: $font-weight-bold;
          }
          
          .tag-text {
            font-size: $font-size-base;
            font-weight: $font-weight-medium;
            color: #fff;
          }
        }
      }
      
      .result-tip {
        .tip-text {
          font-size: $font-size-sm;
          color: rgba(255, 255, 255, 0.6);
        }
      }
    }
  }
  
  .empty-card {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: $spacing-2xl;
    background: $surface;
    border-radius: $radius-lg;
    
    .empty-icon {
      width: 120rpx;
      height: 120rpx;
      border: 4rpx solid $border;
      border-radius: 50%;
      margin-bottom: $spacing-lg;
    }
    
    .empty-title {
      font-size: $font-size-lg;
      font-weight: $font-weight-medium;
      color: $text-primary;
      margin-bottom: $spacing-sm;
    }
    
    .empty-desc {
      font-size: $font-size-sm;
      color: $text-tertiary;
    }
  }
}

.bottom-space {
  height: $spacing-3xl;
}
</style>
