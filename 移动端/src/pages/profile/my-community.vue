<template>
  <view class="my-community-page">
    <view class="nav-bar">
      <view class="nav-left" @click="goBack">
        <view class="back-icon"></view>
      </view>
      <view class="nav-title">
        <text class="title-text">我的动态</text>
      </view>
      <view class="nav-right"></view>
    </view>
    
    <view class="page-header">
      <view class="header-decoration">
        <view class="deco-line-left"></view>
        <view class="deco-line-right"></view>
      </view>
      <view class="header-content">
        <text class="header-title">我的动态</text>
        <text class="header-sub">我的动态</text>
      </view>
    </view>

    <scroll-view scroll-y class="content-scroll" @scrolltolower="loadMore">
      <view class="stats-section">
        <view class="stats-card">
          <view class="stat-item">
            <text class="stat-value">{{ myPosts.length }}</text>
            <text class="stat-label">发布动态</text>
          </view>
          <view class="stat-divider"></view>
          <view class="stat-item">
            <text class="stat-value">{{ totalLikes }}</text>
            <text class="stat-label">获得点赞</text>
          </view>
          <view class="stat-divider"></view>
          <view class="stat-item">
            <text class="stat-value">{{ totalComments }}</text>
            <text class="stat-label">收到评论</text>
          </view>
        </view>
      </view>

      <view class="posts-section" v-if="myPosts.length > 0">
        <view class="section-header">
          <view class="header-line"></view>
          <text class="header-title">全部动态</text>
        </view>

        <view class="post-list">
          <view 
            class="post-card" 
            v-for="(post, index) in myPosts" 
            :key="post.id"
            :style="{ animationDelay: index * 0.05 + 's' }"
          >
            <view class="card-decoration">
              <view class="deco-corner top-left"></view>
              <view class="deco-corner top-right"></view>
            </view>

            <view class="post-header">
              <text class="post-time">{{ formatTime(post.createdAt) }}</text>
              <view class="post-actions">
                <view class="action-btn" @click="editPost(post)">
                  <text class="action-text">编辑</text>
                </view>
                <view class="action-btn delete" @click="deletePost(post.id)">
                  <text class="action-text">删除</text>
                </view>
              </view>
            </view>

            <view class="post-content">
              <text class="content-text">{{ post.content }}</text>
            </view>

            <view class="post-images" v-if="post.images && post.images.length > 0">
              <image 
                v-for="(img, imgIndex) in post.images.slice(0, 3)" 
                :key="imgIndex"
                :src="typeof img === 'string' ? img : img.imageUrl"
                mode="aspectFill"
                class="post-image"
                @click="previewImage(post.images, imgIndex)"
              />
              <view class="more-images" v-if="post.images.length > 3">
                <text class="more-text">+{{ post.images.length - 3 }}</text>
              </view>
            </view>

            <view class="post-stats">
              <view class="stat-item">
                <Icon name="like" size="18" color="#9CA3AF" />
                <text class="stat-num">{{ post.likeCount || 0 }}</text>
              </view>
              <view class="stat-item">
                <Icon name="comment" size="18" color="#9CA3AF" />
                <text class="stat-num">{{ post.commentCount || 0 }}</text>
              </view>
            </view>
          </view>
        </view>

        <view class="loading-more" v-if="loading">
          <view class="loading-spinner"></view>
          <text class="loading-text">加载中...</text>
        </view>
      </view>

      <view class="empty-section" v-else-if="!loading">
        <view class="empty-card">
          <view class="empty-icon">
            <view class="icon-circle"></view>
            <view class="icon-line"></view>
          </view>
          <text class="empty-title">暂无动态</text>
          <text class="empty-desc">分享您的想法，与校友互动交流</text>
          <view class="empty-action" @click="goToPublish">
            <text class="action-text">去发布</text>
          </view>
        </view>
      </view>

      <view class="bottom-space"></view>
    </scroll-view>

    <view class="edit-dialog" v-if="editDialogVisible">
      <view class="dialog-mask" @click="editDialogVisible = false"></view>
      <view class="dialog-content">
        <view class="dialog-header">
          <text class="dialog-title">编辑动态</text>
          <view class="dialog-close" @click="editDialogVisible = false">
            <text class="close-text">×</text>
          </view>
        </view>
        <view class="dialog-body">
          <textarea 
            class="edit-input"
            v-model="editPostData.content"
            placeholder="分享你的想法..."
            :maxlength="500"
          />
        </view>
        <view class="dialog-footer">
          <view class="dialog-btn cancel" @click="editDialogVisible = false">
            <text class="btn-text">取消</text>
          </view>
          <view class="dialog-btn confirm" @click="updatePost">
            <text class="btn-text">保存</text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { navigateTo } from '@/utils/router.js'
import { formatRelativeTime } from '@/utils/format.js'
import * as communityApi from '@/api/community.js'
import Icon from '@/components/common/Icon.vue'

const loading = ref(false)
const myPosts = ref([])
const page = ref(0)
const hasMore = ref(true)

const editDialogVisible = ref(false)
const editPostData = reactive({
  id: null,
  content: ''
})

const totalLikes = computed(() => {
  return myPosts.value.reduce((sum, post) => sum + (post.likeCount || 0), 0)
})

const totalComments = computed(() => {
  return myPosts.value.reduce((sum, post) => sum + (post.commentCount || 0), 0)
})

const formatTime = (time) => formatRelativeTime(time)

const goBack = () => {
  uni.navigateBack()
}

const goToPublish = () => {
  uni.switchTab({
    url: '/pages/circle/circle'
  })
}

const fetchMyPosts = async () => {
  if (loading.value || !hasMore.value) return
  
  loading.value = true
  try {
    const res = await communityApi.getMyPosts({ page: page.value, size: 10 })
    if (res.code === 200 && res.data) {
      const posts = res.data.list || res.data || []
      const processedPosts = posts.map(post => {
        let images = post.images || []
        if (images.length > 0 && typeof images[0] === 'string') {
          images = images.map(img => ({ imageUrl: img }))
        }
        return { ...post, images }
      })
      
      if (page.value === 0) {
        myPosts.value = processedPosts
      } else {
        myPosts.value = [...myPosts.value, ...processedPosts]
      }
      
      hasMore.value = processedPosts.length >= 10
      page.value++
    }
  } catch (error) {
    uni.showToast({ title: '获取动态失败', icon: 'none' })
  } finally {
    loading.value = false
  }
}

const loadMore = () => {
  fetchMyPosts()
}

const editPost = (post) => {
  editPostData.id = post.id
  editPostData.content = post.content
  editDialogVisible.value = true
}

const updatePost = async () => {
  if (!editPostData.content.trim()) {
    uni.showToast({ title: '请输入内容', icon: 'none' })
    return
  }

  try {
    uni.showLoading({ title: '保存中...' })
    await communityApi.updatePost(editPostData.id, { content: editPostData.content })
    const post = myPosts.value.find(p => p.id === editPostData.id)
    if (post) {
      post.content = editPostData.content
    }
    editDialogVisible.value = false
    uni.hideLoading()
    uni.showToast({ title: '更新成功', icon: 'success' })
  } catch (error) {
    uni.hideLoading()
    uni.showToast({ title: '更新失败', icon: 'none' })
  }
}

const deletePost = async (postId) => {
  uni.showModal({
    title: '提示',
    content: '确定删除这条动态吗？',
    confirmColor: '#C53030',
    success: async (res) => {
      if (res.confirm) {
        try {
          uni.showLoading({ title: '删除中...' })
          await communityApi.deletePost(postId)
          myPosts.value = myPosts.value.filter(p => p.id !== postId)
          uni.hideLoading()
          uni.showToast({ title: '删除成功', icon: 'success' })
        } catch (error) {
          uni.hideLoading()
          uni.showToast({ title: '删除失败', icon: 'none' })
        }
      }
    }
  })
}

const previewImage = (images, index) => {
  const urls = images.map(img => typeof img === 'string' ? img : img.imageUrl)
  uni.previewImage({
    urls,
    current: index
  })
}

onMounted(() => {
  fetchMyPosts()
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.my-community-page {
  min-height: 100vh;
  background-color: $background;
}

.nav-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 88rpx;
  padding: 0 $page-padding;
  background: $surface;
  border-bottom: 1rpx solid $border-light;
  
  .nav-left {
    width: 72rpx;
    height: 72rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    
    .back-icon {
      width: 24rpx;
      height: 24rpx;
      border-left: 4rpx solid $text-primary;
      border-bottom: 4rpx solid $text-primary;
      transform: rotate(45deg);
    }
    
    &:active {
      opacity: 0.6;
    }
  }
  
  .nav-title {
    .title-text {
      font-size: $font-size-lg;
      font-weight: $font-weight-semibold;
      color: $text-primary;
    }
  }
  
  .nav-right {
    width: 72rpx;
  }
}

.page-header {
  position: relative;
  padding: $spacing-xl $page-padding;
  background: linear-gradient(180deg, $surface 0%, $bg-level-2 100%);
  
  .header-decoration {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 4rpx;
    display: flex;
    justify-content: space-between;
    padding: 0 $spacing-2xl;
    
    .deco-line-left,
    .deco-line-right {
      width: 80rpx;
      height: 4rpx;
      background: $gold;
    }
  }
  
  .header-content {
    text-align: center;
    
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
  height: calc(100vh - 260rpx);
}

.stats-section {
  padding: $spacing-md $page-padding;
}

.stats-card {
  display: flex;
  background: linear-gradient(135deg, $primary 0%, $primary-light 100%);
  border-radius: $radius-md;
  padding: $spacing-lg;
  
  .stat-item {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
    
    .stat-value {
      font-family: $font-family-serif;
      font-size: $font-size-xxl;
      font-weight: $font-weight-bold;
      color: $text-inverse;
    }
    
    .stat-label {
      font-size: $font-size-sm;
      color: $text-inverse-muted;
      margin-top: $spacing-xs;
    }
  }
  
  .stat-divider {
    width: 1rpx;
    height: 56rpx;
    background: rgba(255, 255, 255, 0.2);
    align-self: center;
  }
}

.posts-section {
  padding: 0 $page-padding;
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

.post-list {
  .post-card {
    position: relative;
    background: $surface;
    border-radius: $radius-md;
    padding: $spacing-base;
    margin-bottom: $spacing-base;
    box-shadow: $shadow-xs;
    overflow: hidden;
    animation: slideUp 0.4s ease forwards;
    opacity: 0;
    transform: translateY(20rpx);
    
    @keyframes slideUp {
      to {
        opacity: 1;
        transform: translateY(0);
      }
    }
    
    .card-decoration {
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      height: 3rpx;
      display: flex;
      justify-content: space-between;
      
      .deco-corner {
        width: 40rpx;
        height: 3rpx;
        background: $gold;
      }
    }
  }
}

.post-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: $spacing-sm;
  
  .post-time {
    font-size: $font-size-sm;
    color: $text-muted;
  }
  
  .post-actions {
    display: flex;
    gap: $spacing-base;
    
    .action-btn {
      padding: $spacing-2xs $spacing-sm;
      border-radius: $radius-sm;
      background: $bg-level-3;
      
      &.delete {
        background: rgba($error, 0.1);
        .action-text { color: $error; }
      }
      
      &:active {
        opacity: 0.7;
      }
      
      .action-text {
        font-size: $font-size-xs;
        color: $text-secondary;
      }
    }
  }
}

.post-content {
  margin-bottom: $spacing-base;
  
  .content-text {
    font-size: $font-size-base;
    color: $text-primary;
    line-height: $line-height-relaxed;
  }
}

.post-images {
  display: flex;
  gap: $spacing-sm;
  margin-bottom: $spacing-base;
  
  .post-image {
    width: 180rpx;
    height: 180rpx;
    border-radius: $radius-sm;
    object-fit: cover;
  }
  
  .more-images {
    width: 180rpx;
    height: 180rpx;
    border-radius: $radius-sm;
    background: $bg-level-3;
    display: flex;
    align-items: center;
    justify-content: center;
    
    .more-text {
      font-size: $font-size-md;
      color: $text-muted;
    }
  }
}

.post-stats {
  display: flex;
  gap: $spacing-lg;
  padding-top: $spacing-sm;
  border-top: 1rpx solid $border-light;
  
  .stat-item {
    display: flex;
    align-items: center;
    gap: $spacing-xs;
    
    .stat-icon {
      font-size: $font-size-base;
    }
    
    .stat-num {
      font-size: $font-size-sm;
      color: $text-tertiary;
    }
  }
}

.loading-more {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: $spacing-lg;
  
  .loading-spinner {
    width: 32rpx;
    height: 32rpx;
    border: 3rpx solid $border;
    border-top-color: $primary;
    border-radius: 50%;
    animation: spin 0.8s linear infinite;
    margin-right: $spacing-sm;
  }
  
  .loading-text {
    font-size: $font-size-sm;
    color: $text-muted;
  }
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.empty-section {
  padding: $spacing-3xl $page-padding;
}

.empty-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: $spacing-2xl;
  background: $surface;
  border-radius: $radius-lg;
  box-shadow: $shadow-sm;
  
  .empty-icon {
    position: relative;
    width: 120rpx;
    height: 120rpx;
    margin-bottom: $spacing-lg;
    
    .icon-circle {
      width: 120rpx;
      height: 120rpx;
      border: 4rpx solid $border;
      border-radius: 50%;
    }
    
    .icon-line {
      position: absolute;
      top: 50%;
      left: 50%;
      width: 50rpx;
      height: 4rpx;
      background: $border;
      transform: translate(-50%, -50%);
    }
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
    text-align: center;
    margin-bottom: $spacing-lg;
  }
  
  .empty-action {
    padding: $spacing-sm $spacing-xl;
    background: $primary;
    border-radius: $radius-full;
    
    &:active {
      opacity: 0.9;
    }
    
    .action-text {
      font-size: $font-size-sm;
      color: $text-inverse;
    }
  }
}

.edit-dialog {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 1000;
  display: flex;
  align-items: center;
  justify-content: center;
  
  .dialog-mask {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: rgba(0, 0, 0, 0.5);
  }
  
  .dialog-content {
    position: relative;
    width: 90%;
    max-width: 600rpx;
    background: $surface;
    border-radius: $radius-lg;
    overflow: hidden;
  }
  
  .dialog-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: $spacing-base $spacing-md;
    border-bottom: 1rpx solid $border-light;
    
    .dialog-title {
      font-size: $font-size-md;
      font-weight: $font-weight-medium;
      color: $text-primary;
    }
    
    .dialog-close {
      width: 48rpx;
      height: 48rpx;
      display: flex;
      align-items: center;
      justify-content: center;
      
      .close-text {
        font-size: $font-size-xl;
        color: $text-muted;
      }
    }
  }
  
  .dialog-body {
    padding: $spacing-md;
    
    .edit-input {
      width: 100%;
      min-height: 200rpx;
      font-size: $font-size-base;
      color: $text-primary;
      line-height: $line-height-normal;
    }
  }
  
  .dialog-footer {
    display: flex;
    border-top: 1rpx solid $border-light;
    
    .dialog-btn {
      flex: 1;
      padding: $spacing-base;
      display: flex;
      align-items: center;
      justify-content: center;
      
      &.cancel {
        border-right: 1rpx solid $border-light;
        .btn-text { color: $text-secondary; }
      }
      
      &.confirm {
        .btn-text { color: $primary; }
      }
      
      &:active {
        background: $bg-level-2;
      }
      
      .btn-text {
        font-size: $font-size-base;
        font-weight: $font-weight-medium;
      }
    }
  }
}

.bottom-space {
  height: $spacing-3xl;
}
</style>
