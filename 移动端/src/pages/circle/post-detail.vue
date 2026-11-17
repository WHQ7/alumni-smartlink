<template>
  <view class="post-detail-page">
    <view v-if="loading" class="loading-state">
      <view class="loading-spinner"></view>
      <text class="loading-text">加载中</text>
    </view>

    <view v-else-if="post" class="detail-content">
      <view class="post-card">
        <view class="post-header">
          <image 
            v-if="post.userAvatar" 
            :src="getAvatarUrl(post.userAvatar)" 
            class="user-avatar avatar-image" 
            mode="aspectFill"
          />
          <view v-else class="user-avatar">
            <text class="avatar-letter">{{ (post.userNickname || post.userName || 'U').charAt(0) }}</text>
            <view class="avatar-ring"></view>
          </view>
          <view class="user-info">
            <text class="user-name">{{ post.userNickname || post.userName || '匿名校友' }}</text>
            <view class="user-meta">
              <text class="meta-time">{{ formatTime(post.createdAt) }}</text>
              <view class="meta-dot"></view>
              <text class="meta-from">{{ post.userTitle || '校友' }}</text>
            </view>
          </view>
        </view>

        <view class="post-body">
          <text class="post-content">{{ post.content }}</text>
          <view class="post-images" v-if="post.images && post.images.length">
            <image 
              v-for="(img, imgIndex) in post.images" 
              :key="imgIndex"
              class="post-image"
              :src="getImageUrl(img)"
              mode="aspectFill"
              @click="previewImage(imgIndex)"
            />
          </view>
        </view>

        <view class="post-footer">
          <view class="footer-left">
            <view class="action-btn" :class="{ active: post.isLiked }" @click="handleLike">
              <Icon :name="post.isLiked ? 'like-filled' : 'like'" size="20" :color="post.isLiked ? '#B8860B' : '#6B7280'" />
              <text class="btn-text">{{ post.likeCount || 0 }}</text>
            </view>
            <view class="action-btn">
              <Icon name="comment" size="20" color="#6B7280" />
              <text class="btn-text">{{ post.commentCount || 0 }}</text>
            </view>
          </view>
        </view>
      </view>

      <view class="comments-section">
        <view class="section-header">
          <text class="section-title">评论 ({{ comments.length }})</text>
        </view>

        <view v-if="comments.length" class="comment-list">
          <view v-for="comment in comments" :key="comment.id" class="comment-item">
            <view class="comment-avatar-wrapper">
              <image 
                v-if="comment.userAvatar" 
                :src="getAvatarUrl(comment.userAvatar)" 
                class="comment-avatar avatar-image" 
                mode="aspectFill"
              />
              <view v-else class="comment-avatar">
                <text class="avatar-letter">{{ (comment.userNickname || comment.userName || 'U').charAt(0) }}</text>
              </view>
              <view class="verified-badge-wrapper" v-if="comment.userVerified || comment.userIsVerified">
                <view class="verified-badge">
                  <text class="badge-v">V</text>
                </view>
              </view>
            </view>
            <view class="comment-content">
              <view class="comment-header">
                <text class="comment-user">{{ comment.userNickname || comment.userName || '匿名校友' }}</text>
              </view>
              <text class="comment-text">{{ comment.content }}</text>
              <text class="comment-time">{{ formatTime(comment.createdAt) }}</text>
            </view>
          </view>
        </view>

        <view v-else class="empty-comments">
          <text class="empty-text">暂无评论，快来抢沙发吧</text>
        </view>
      </view>
    </view>

    <view v-else class="error-state">
      <text class="error-text">帖子不存在或已删除</text>
      <view class="retry-btn" @click="loadPostDetail">
        <text class="retry-text">重新加载</text>
      </view>
    </view>

    <view class="comment-input-bar" v-if="post">
      <input 
        class="comment-input" 
        v-model="commentContent" 
        placeholder="写评论..."
        :adjust-position="true"
      />
      <view class="send-btn" :class="{ active: commentContent.trim() }" @click="submitComment">
        <text class="send-text">发送</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import * as communityApi from '@/api/community.js'
import { staticBaseURL } from '@/config/env.js'
import { getAvatarUrl, getImageUrl } from '@/utils/image.js'
import Icon from '@/components/common/Icon.vue'

const postId = ref(null)
const post = ref(null)
const comments = ref([])
const loading = ref(true)
const commentContent = ref('')

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date
  const minutes = Math.floor(diff / 60000)
  const hours = Math.floor(diff / 3600000)
  const days = Math.floor(diff / 86400000)
  
  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  if (hours < 24) return `${hours}小时前`
  if (days < 7) return `${days}天前`
  return `${date.getMonth() + 1}月${date.getDate()}日`
}

const loadPostDetail = async () => {
  if (!postId.value) return
  
  loading.value = true
  try {
    const res = await communityApi.getPostById(postId.value)
    if (res.code === 200 && res.data) {
      post.value = res.data
      loadComments()
    }
  } catch (error) {
    uni.showToast({ title: '加载失败', icon: 'none' })
  } finally {
    loading.value = false
  }
}

const loadComments = async () => {
  if (!postId.value) return
  
  try {
    const res = await communityApi.getComments(postId.value, { page: 0, size: 100 })
    if (res.code === 200 && res.data) {
      comments.value = res.data.list || res.data.content || res.data || []
    }
  } catch (error) {
  }
}

const handleLike = async () => {
  if (!post.value) return
  
  try {
    await communityApi.toggleLike(post.value.id)
    post.value.isLiked = !post.value.isLiked
    post.value.likeCount = post.value.isLiked 
      ? post.value.likeCount + 1 
      : post.value.likeCount - 1
  } catch (error) {
    uni.showToast({ title: error.message || '操作失败', icon: 'none' })
  }
}

const submitComment = async () => {
  if (!commentContent.value.trim() || !postId.value) return
  
  try {
    await communityApi.addComment(postId.value, commentContent.value.trim())
    commentContent.value = ''
    uni.showToast({ title: '评论成功', icon: 'success' })
    loadComments()
    if (post.value) {
      post.value.commentCount = (post.value.commentCount || 0) + 1
    }
  } catch (error) {
    uni.showToast({ title: error.message || '评论失败', icon: 'none' })
  }
}

const previewImage = (index) => {
  if (!post.value?.images) return
  const fullUrls = post.value.images.map(img => getImageUrl(img))
  uni.previewImage({
    urls: fullUrls,
    current: index
  })
}

onLoad((options) => {
  postId.value = options.id
  loadPostDetail()
})
</script>

<style lang="scss" scoped>
.post-detail-page {
  min-height: 100vh;
  background-color: #FAFAF8;
  padding-bottom: 120rpx;
}

.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 200rpx 0;
}

.loading-spinner {
  width: 48rpx;
  height: 48rpx;
  border: 3rpx solid #E8E6E1;
  border-top-color: #1E3A5F;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.loading-text {
  font-size: 26rpx;
  color: #6B7280;
  margin-top: 16rpx;
}

.detail-content {
  padding: 24rpx;
}

.post-card {
  background-color: #FFFFFF;
  border-radius: 12rpx;
  padding: 28rpx;
  box-shadow: 0 2rpx 12rpx rgba(26, 31, 44, 0.04);
  border: 1rpx solid #F0EEE9;
}

.post-header {
  display: flex;
  align-items: center;
  margin-bottom: 20rpx;
}

.user-avatar {
  width: 72rpx;
  height: 72rpx;
  border-radius: 50%;
  background-color: #1E3A5F;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  
  &.avatar-image {
    background-color: transparent;
  }
}

.avatar-letter {
  font-size: 32rpx;
  color: #FFFFFF;
  font-weight: 500;
}

.avatar-ring {
  position: absolute;
  top: -4rpx;
  left: -4rpx;
  right: -4rpx;
  bottom: -4rpx;
  border: 2rpx solid #B8860B;
  border-radius: 50%;
  opacity: 0.3;
}

.user-info {
  margin-left: 20rpx;
  display: flex;
  flex-direction: column;
}

.user-name {
  font-size: 30rpx;
  font-weight: 600;
  color: #1A1F2C;
}

.user-meta {
  display: flex;
  align-items: center;
  margin-top: 6rpx;
}

.meta-time {
  font-size: 24rpx;
  color: #9CA3AF;
}

.meta-dot {
  width: 6rpx;
  height: 6rpx;
  border-radius: 50%;
  background-color: #D4D1C9;
  margin: 0 12rpx;
}

.meta-from {
  font-size: 24rpx;
  color: #6B7280;
}

.post-body {
  margin-bottom: 20rpx;
}

.post-content {
  font-size: 28rpx;
  color: #1A1F2C;
  line-height: 1.7;
  letter-spacing: 0.5rpx;
}

.post-images {
  display: flex;
  flex-wrap: wrap;
  margin-top: 16rpx;
  margin-left: -8rpx;
}

.post-image {
  width: 200rpx;
  height: 200rpx;
  margin-left: 8rpx;
  margin-bottom: 8rpx;
  border-radius: 8rpx;
  border: 1rpx solid #E8E6E1;
}

.post-footer {
  display: flex;
  align-items: center;
  padding-top: 20rpx;
  border-top: 1rpx solid #F0EEE9;
}

.footer-left {
  display: flex;
  align-items: center;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 12rpx 20rpx;
  border-radius: 6rpx;
  background-color: #F5F3EE;
  margin-right: 16rpx;
  
  &:active {
    background-color: #EDEAE3;
  }
  
  &.active {
    background-color: rgba(184, 134, 11, 0.1);
    
    .btn-icon, .btn-text {
      color: #B8860B;
    }
  }
}

.btn-icon {
  font-size: 26rpx;
  color: #6B7280;
  margin-right: 8rpx;
  font-weight: 500;
}

.btn-text {
  font-size: 24rpx;
  color: #6B7280;
}

.comments-section {
  margin-top: 24rpx;
  background-color: #FFFFFF;
  border-radius: 12rpx;
  padding: 24rpx;
  border: 1rpx solid #F0EEE9;
}

.section-header {
  padding-bottom: 20rpx;
  border-bottom: 1rpx solid #F0EEE9;
}

.section-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #1A1F2C;
}

.comment-list {
  padding-top: 16rpx;
}

.comment-item {
  display: flex;
  padding: 16rpx 0;
  border-bottom: 1rpx solid #F5F3EE;
  
  &:last-child {
    border-bottom: none;
  }
}

.comment-avatar-wrapper {
  position: relative;
  flex-shrink: 0;
}

.comment-avatar {
  width: 56rpx;
  height: 56rpx;
  border-radius: 50%;
  background-color: #1E3A5F;
  display: flex;
  align-items: center;
  justify-content: center;
  
  .avatar-letter {
    font-size: 24rpx;
  }
  
  &.avatar-image {
    background-color: transparent;
  }
}

.verified-badge-wrapper {
  position: absolute;
  bottom: -4rpx;
  right: -4rpx;
}

.verified-badge {
  width: 24rpx;
  height: 24rpx;
  background: linear-gradient(135deg, #3182CE 0%, #2B6CB0 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 2rpx solid #FFFFFF;
  box-shadow: 0 2rpx 6rpx rgba(49, 130, 206, 0.4);
}

.badge-v {
  font-size: 14rpx;
  font-weight: 700;
  font-style: italic;
  color: #FFFFFF;
}

.comment-content {
  flex: 1;
  margin-left: 16rpx;
}

.comment-header {
  margin-bottom: 8rpx;
}

.comment-user {
  font-size: 26rpx;
  font-weight: 500;
  color: #1A1F2C;
}

.comment-text {
  font-size: 26rpx;
  color: #4A5568;
  line-height: 1.6;
  display: block;
  margin-bottom: 8rpx;
}

.comment-time {
  font-size: 22rpx;
  color: #9CA3AF;
  display: block;
}

.empty-comments {
  padding: 60rpx 0;
  text-align: center;
}

.empty-text {
  font-size: 26rpx;
  color: #9CA3AF;
}

.error-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 200rpx 48rpx;
}

.error-text {
  font-size: 28rpx;
  color: #6B7280;
  margin-bottom: 32rpx;
}

.retry-btn {
  padding: 20rpx 48rpx;
  background-color: #1E3A5F;
  border-radius: 8rpx;
  
  &:active {
    background-color: #152A45;
  }
}

.retry-text {
  font-size: 28rpx;
  color: #FFFFFF;
}

.comment-input-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  align-items: center;
  padding: 16rpx 24rpx;
  background-color: #FFFFFF;
  border-top: 1rpx solid #E8E6E1;
  box-shadow: 0 -4rpx 12rpx rgba(0, 0, 0, 0.04);
}

.comment-input {
  flex: 1;
  height: 72rpx;
  padding: 0 24rpx;
  background-color: #F5F3EE;
  border-radius: 36rpx;
  font-size: 28rpx;
}

.send-btn {
  margin-left: 16rpx;
  padding: 16rpx 32rpx;
  background-color: #E8E6E1;
  border-radius: 36rpx;
  
  &.active {
    background-color: #1E3A5F;
    
    .send-text {
      color: #FFFFFF;
    }
  }
}

.send-text {
  font-size: 28rpx;
  color: #9CA3AF;
}
</style>
