<template>
  <view class="publish-page">
    <view class="page-header">
      <view class="header-decoration">
        <view class="deco-line-left"></view>
        <view class="deco-line-right"></view>
      </view>
      <view class="header-content">
        <text class="header-title">发布中心</text>
        <text class="header-sub">发布中心</text>
      </view>
    </view>

    <scroll-view scroll-y class="content-scroll">
      <view class="intro-section">
        <view class="intro-card">
          <view class="intro-icon">
            <Icon name="publish" size="44" color="#FFFFFF" />
          </view>
          <view class="intro-content">
            <text class="intro-title">选择发布类型</text>
            <text class="intro-desc">根据您的需求选择合适的发布类型，让校友更好地了解您的资源或需求</text>
          </view>
        </view>
      </view>

      <view class="options-section">
        <view class="section-header">
          <view class="header-line"></view>
          <text class="header-title">发布类型</text>
        </view>
        
        <view class="option-cards">
          <view class="option-card need" @click="goToEdit('need')">
            <view class="card-decoration">
              <view class="deco-corner top-left"></view>
              <view class="deco-corner top-right"></view>
            </view>
            
            <view class="card-header">
              <view class="option-icon">
                <Icon name="need" size="40" color="#1D4ED8" />
              </view>
              <view class="option-badge">
                <text class="badge-text">Need</text>
              </view>
            </view>
            
            <view class="card-body">
              <text class="option-title">发布需求</text>
              <text class="option-desc">发布您的合作需求，寻找合适的合作伙伴和资源支持</text>
            </view>
            
            <view class="card-footer">
              <view class="footer-item">
                <view class="item-dot"></view>
                <text class="item-text">寻找资源</text>
              </view>
              <view class="footer-item">
                <view class="item-dot"></view>
                <text class="item-text">合作机会</text>
              </view>
              <view class="footer-item">
                <view class="item-dot"></view>
                <text class="item-text">项目对接</text>
              </view>
            </view>
            
            <view class="card-action">
              <text class="action-text">立即发布</text>
              <Icon name="chevron-right" size="24" color="#FFFFFF" />
            </view>
          </view>

          <view class="option-card supply" @click="goToEdit('supply')">
            <view class="card-decoration">
              <view class="deco-corner top-left"></view>
              <view class="deco-corner top-right"></view>
            </view>
            
            <view class="card-header">
              <view class="option-icon">
                <Icon name="supply" size="40" color="#166534" />
              </view>
              <view class="option-badge">
                <text class="badge-text">Supply</text>
              </view>
            </view>
            
            <view class="card-body">
              <text class="option-title">发布供给</text>
              <text class="option-desc">展示您的资源和服务，帮助其他校友解决问题</text>
            </view>
            
            <view class="card-footer">
              <view class="footer-item">
                <view class="item-dot"></view>
                <text class="item-text">资源展示</text>
              </view>
              <view class="footer-item">
                <view class="item-dot"></view>
                <text class="item-text">服务提供</text>
              </view>
              <view class="footer-item">
                <view class="item-dot"></view>
                <text class="item-text">专业支持</text>
              </view>
            </view>
            
            <view class="card-action">
              <text class="action-text">立即发布</text>
              <Icon name="chevron-right" size="24" color="#FFFFFF" />
            </view>
          </view>
        </view>
      </view>

      <view class="tips-section">
        <view class="section-header">
          <view class="header-line"></view>
          <text class="header-title">发布指南</text>
        </view>
        
        <view class="tips-card">
          <view class="tip-item">
            <view class="tip-number">
              <text class="number-text">1</text>
            </view>
            <view class="tip-content">
              <text class="tip-title">明确需求或供给</text>
              <text class="tip-desc">清晰描述您需要的资源或能够提供的服务</text>
            </view>
          </view>
          
          <view class="tip-item">
            <view class="tip-number">
              <text class="number-text">2</text>
            </view>
            <view class="tip-content">
              <text class="tip-title">添加详细标签</text>
              <text class="tip-desc">选择合适的分类和标签，提高匹配精准度</text>
            </view>
          </view>
          
          <view class="tip-item">
            <view class="tip-number">
              <text class="number-text">3</text>
            </view>
            <view class="tip-content">
              <text class="tip-title">保持信息真实</text>
              <text class="tip-desc">真实可靠的信息有助于建立信任关系</text>
            </view>
          </view>
        </view>
      </view>

      <view class="bottom-space"></view>
    </scroll-view>
  </view>
</template>

<script setup>
import { navigateTo } from '@/utils/router.js'
import Icon from '@/components/common/Icon.vue'

const goToEdit = (type) => {
  navigateTo(`/pages/publish/${type}-edit`)
}
</script>

<style lang="scss" scoped>
.publish-page {
  min-height: 100vh;
  background-color: #FAFAF8;
  display: flex;
  flex-direction: column;
}

.page-header {
  background-color: #FFFFFF;
  padding: 0 32rpx 24rpx;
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
  padding-top: 24rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.header-title {
  font-family: 'Noto Serif SC', serif;
  font-size: 36rpx;
  font-weight: 600;
  color: #1A1F2C;
  letter-spacing: 2rpx;
}

.header-sub {
  font-size: 20rpx;
  color: #9CA3AF;
  letter-spacing: 1rpx;
  margin-top: 4rpx;
}

.content-scroll {
  flex: 1;
  height: 0;
}

.intro-section {
  padding: 24rpx;
}

.intro-card {
  background-color: #FFFFFF;
  border-radius: 12rpx;
  padding: 28rpx;
  display: flex;
  align-items: flex-start;
  border: 1rpx solid #F0EEE9;
}

.intro-icon {
  width: 56rpx;
  height: 56rpx;
  border-radius: 10rpx;
  background-color: #1E3A5F;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20rpx;
  flex-shrink: 0;
}

.icon-letter {
  font-size: 28rpx;
  color: #FFFFFF;
  font-weight: 500;
}

.intro-content {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.intro-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #1A1F2C;
  margin-bottom: 8rpx;
}

.intro-desc {
  font-size: 24rpx;
  color: #6B7280;
  line-height: 1.6;
}

.options-section {
  padding: 0 24rpx;
}

.section-header {
  display: flex;
  align-items: center;
  margin-bottom: 16rpx;
  padding-left: 8rpx;
}

.header-line {
  width: 4rpx;
  height: 24rpx;
  background-color: #B8860B;
  margin-right: 12rpx;
}

.header-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #1A1F2C;
}

.option-cards {
  display: flex;
  flex-direction: column;
}

.option-card {
  background-color: #FFFFFF;
  border-radius: 16rpx;
  padding: 28rpx;
  margin-bottom: 20rpx;
  position: relative;
  border: 1rpx solid #F0EEE9;
  box-shadow: 0 4rpx 20rpx rgba(26, 31, 44, 0.04);
  
  &:active {
    transform: scale(0.98);
  }
  
  &.need {
    .option-icon {
      background-color: #1E3A5F;
    }
    
    .option-badge {
      background-color: rgba(30, 58, 95, 0.1);
      
      .badge-text {
        color: #1E3A5F;
      }
    }
    
    .card-action {
      background-color: #1E3A5F;
    }
  }
  
  &.supply {
    .option-icon {
      background-color: #2D7D46;
    }
    
    .option-badge {
      background-color: rgba(45, 125, 70, 0.1);
      
      .badge-text {
        color: #2D7D46;
      }
    }
    
    .card-action {
      background-color: #2D7D46;
    }
  }
}

.card-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 24rpx;
  overflow: hidden;
  
  .deco-corner {
    position: absolute;
    top: 0;
    width: 40rpx;
    height: 24rpx;
    
    &.top-left {
      left: 0;
      border-left: 2rpx solid #B8860B;
      border-top: 2rpx solid #B8860B;
      border-top-left-radius: 16rpx;
    }
    
    &.top-right {
      right: 0;
      border-right: 2rpx solid #B8860B;
      border-top: 2rpx solid #B8860B;
      border-top-right-radius: 16rpx;
    }
  }
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20rpx;
}

.option-icon {
  width: 64rpx;
  height: 64rpx;
  border-radius: 12rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  
  .icon-letter {
    font-size: 32rpx;
    color: #FFFFFF;
    font-weight: 600;
  }
}

.option-badge {
  padding: 6rpx 16rpx;
  border-radius: 6rpx;
}

.badge-text {
  font-size: 22rpx;
  font-weight: 500;
}

.card-body {
  margin-bottom: 20rpx;
}

.option-title {
  font-size: 32rpx;
  font-weight: 600;
  color: #1A1F2C;
  margin-bottom: 12rpx;
  display: block;
}

.option-desc {
  font-size: 26rpx;
  color: #6B7280;
  line-height: 1.6;
  display: block;
}

.card-footer {
  display: flex;
  flex-wrap: wrap;
  margin-bottom: 20rpx;
  padding-top: 16rpx;
  border-top: 1rpx solid #F0EEE9;
}

.footer-item {
  display: flex;
  align-items: center;
  margin-right: 24rpx;
  margin-bottom: 8rpx;
}

.item-dot {
  width: 8rpx;
  height: 8rpx;
  border-radius: 50%;
  background-color: #B8860B;
  margin-right: 8rpx;
}

.item-text {
  font-size: 24rpx;
  color: #6B7280;
}

.card-action {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20rpx;
  border-radius: 10rpx;
  
  &:active {
    opacity: 0.9;
  }
}

.action-text {
  font-size: 28rpx;
  color: #FFFFFF;
  font-weight: 500;
  margin-right: 8rpx;
}

.action-arrow {
  font-size: 24rpx;
  color: #FFFFFF;
  font-weight: 300;
}

.tips-section {
  padding: 24rpx;
}

.tips-card {
  background-color: #FFFFFF;
  border-radius: 12rpx;
  padding: 24rpx;
  border: 1rpx solid #F0EEE9;
}

.tip-item {
  display: flex;
  align-items: flex-start;
  padding: 16rpx 0;
  border-bottom: 1rpx solid #F0EEE9;
  
  &:first-child {
    padding-top: 0;
  }
  
  &:last-child {
    padding-bottom: 0;
    border-bottom: none;
  }
}

.tip-number {
  width: 40rpx;
  height: 40rpx;
  border-radius: 50%;
  background-color: #1E3A5F;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16rpx;
  flex-shrink: 0;
}

.number-text {
  font-size: 22rpx;
  color: #FFFFFF;
  font-weight: 500;
}

.tip-content {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.tip-title {
  font-size: 26rpx;
  font-weight: 500;
  color: #1A1F2C;
  margin-bottom: 4rpx;
}

.tip-desc {
  font-size: 24rpx;
  color: #6B7280;
  line-height: 1.5;
}

.bottom-space {
  height: 40rpx;
}
</style>
