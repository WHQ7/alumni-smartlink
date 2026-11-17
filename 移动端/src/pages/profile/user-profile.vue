<template>
  <view class="user-profile-page">
    <view class="page-header">
      <view class="header-left" @click="navigateBack">
        <Icon name="back" size="28" color="#6B7280" />
        <text class="back-text">返回</text>
      </view>
      <view class="header-center">
        <text class="header-title">用户主页</text>
        <text class="header-sub">用户主页</text>
      </view>
      <view class="header-right"></view>
    </view>

    <scroll-view
      scroll-y
      class="content-scroll"
      v-if="userProfile"
      @scrolltolower="handleScrollToLower"
    >
      <view class="user-section">
        <view class="user-card">
          <view class="card-decoration">
            <view class="deco-corner top-left"></view>
            <view class="deco-corner top-right"></view>
            <view class="deco-corner bottom-left"></view>
            <view class="deco-corner bottom-right"></view>
          </view>

          <view class="user-header">
            <view class="user-avatar-wrapper">
              <view class="user-avatar">
                <image v-if="userProfile.avatar" class="avatar-image" :src="getAvatarUrl(userProfile.avatar)" mode="aspectFill" />
                <text v-else class="avatar-letter">{{ (userProfile.nickname || userProfile.username || 'U').charAt(0) }}</text>
                <view class="avatar-ring"></view>
              </view>
              <view class="verified-badge-wrapper" v-if="userProfile.isVerified || userProfile.status === 'verified'">
                <view class="verified-badge">
                  <Icon name="verified" size="16" color="#FFFFFF" />
                </view>
              </view>
            </view>
            <view class="user-info">
              <view class="user-name-row">
                <text class="user-name">{{ userProfile.nickname || userProfile.username || '用户' }}</text>
                <view class="verified-tag" v-if="userProfile.isVerified || userProfile.status === 'verified'">
                  <text class="tag-text">已认证</text>
                </view>
              </view>
              <view class="user-meta">
                <view class="meta-item" v-if="userProfile.email">
                  <text class="meta-label">邮箱：</text>
                  <text class="meta-value">{{ userProfile.email }}</text>
                </view>
                <view class="meta-item" v-if="userProfile.phone">
                  <text class="meta-label">电话：</text>
                  <text class="meta-value">{{ userProfile.phone }}</text>
                </view>
              </view>
            </view>
          </view>

          <view class="user-bio" v-if="userProfile.background">
            <view class="bio-header">
              <view class="bio-line"></view>
              <text class="bio-title">个人简介</text>
            </view>
            <text class="bio-content">{{ userProfile.background }}</text>
          </view>

          <view class="user-stats">
            <view class="stat-item">
              <text class="stat-value">{{ stats.postCount }}</text>
              <text class="stat-label">帖子</text>
            </view>
            <view class="stat-divider"></view>
            <view class="stat-item">
              <text class="stat-value">{{ stats.dynamicCount }}</text>
              <text class="stat-label">动态</text>
            </view>
            <view class="stat-divider"></view>
            <view class="stat-item">
              <text class="stat-value">{{ stats.likeCount }}</text>
              <text class="stat-label">点赞</text>
            </view>
            <view class="stat-divider"></view>
            <view class="stat-item">
              <text class="stat-value">{{ stats.commentCount }}</text>
              <text class="stat-label">评论</text>
            </view>
          </view>
        </view>
      </view>

      <view class="action-section">
        <view class="contact-btn" @click="handleContact">
          <view class="btn-icon">
            <Icon name="contact" size="20" color="#FFFFFF" />
          </view>
          <text class="btn-text">{{ contactLoading ? '检查中...' : '联系TA' }}</text>
        </view>
      </view>

      <view class="content-section">
        <view class="tabs-wrapper">
          <view class="tabs-container">
            <view
              class="tab-item"
              :class="{ active: activeTab === 'posts' }"
              @click="switchTab('posts')"
            >
              <text class="tab-text">发布的帖子</text>
              <view class="tab-indicator" v-if="activeTab === 'posts'"></view>
            </view>
            <view
              class="tab-item"
              :class="{ active: activeTab === 'dynamics' }"
              @click="switchTab('dynamics')"
            >
              <text class="tab-text">校友圈动态</text>
              <view class="tab-indicator" v-if="activeTab === 'dynamics'"></view>
            </view>
          </view>
        </view>

        <!-- 发布的帖子 -->
        <view v-show="activeTab === 'posts'" class="tab-content">
          <view class="filter-section">
            <view class="filter-tabs">
              <view
                class="filter-tab"
                :class="{ active: postFilter === 'all' }"
                @click="changePostFilter('all')"
              >
                <text class="filter-text">全部</text>
              </view>
              <view
                class="filter-tab"
                :class="{ active: postFilter === 'demand' }"
                @click="changePostFilter('demand')"
              >
                <text class="filter-text">需求</text>
              </view>
              <view
                class="filter-tab"
                :class="{ active: postFilter === 'supply' }"
                @click="changePostFilter('supply')"
              >
                <text class="filter-text">供给</text>
              </view>
            </view>
          </view>

          <view class="posts-list" v-if="posts.length">
            <view
              class="post-item"
              v-for="(post, index) in posts"
              :key="post.id"
              :style="{ animationDelay: index * 0.05 + 's' }"
              @click="goToPostDetail(post)"
            >
              <view class="item-decoration">
                <view class="deco-corner top-left"></view>
                <view class="deco-corner top-right"></view>
              </view>

              <view class="item-main">
                <view class="post-header">
                  <view class="post-type-badge" :class="post.type">
                    <text class="type-text">{{ post.type === 'demand' ? '需求' : '供给' }}</text>
                  </view>
                  <text class="post-time">{{ formatTime(post.createdAt) }}</text>
                </view>
                <text class="post-title">{{ post.title || '无标题' }}</text>
                <text class="post-content">{{ post.description || '暂无描述' }}</text>
                <view class="post-tags" v-if="post.tags && post.tags.length">
                  <view class="tag" v-for="(tag, tagIndex) in post.tags.slice(0, 3)" :key="tagIndex">
                    <text class="tag-text">{{ tag }}</text>
                  </view>
                </view>
                <view class="post-footer">
                  <view class="post-stats">
                    <view class="stat">
                      <Icon name="eye" size="18" color="#9CA3AF" />
                      <text class="stat-num">{{ post.viewCount || 0 }}</text>
                    </view>
                    <view class="stat">
                      <Icon name="like" size="18" color="#9CA3AF" />
                      <text class="stat-num">{{ post.likeCount || 0 }}</text>
                    </view>
                    <view class="stat">
                      <Icon name="comment" size="18" color="#9CA3AF" />
                      <text class="stat-num">{{ post.commentCount || 0 }}</text>
                    </view>
                  </view>
                  <view class="action-arrow">
                    <Icon name="arrow-right" size="18" color="#9CA3AF" />
                  </view>
                </view>
              </view>
            </view>
          </view>

          <view class="empty-state" v-else-if="!postsLoading">
            <view class="empty-card">
              <view class="empty-icon">
                <view class="icon-circle"></view>
                <view class="icon-dot"></view>
              </view>
              <text class="empty-title">暂无帖子</text>
              <text class="empty-desc">该用户还没有发布任何帖子</text>
            </view>
          </view>

          <view class="loading-more" v-if="postsLoading">
            <view class="loading-spinner"></view>
            <text class="loading-text">加载中...</text>
          </view>

          <view class="no-more" v-if="!postsHasMore && posts.length && !postsLoading">
            <text class="no-more-text">没有更多了</text>
          </view>
        </view>

        <!-- 校友圈动态 -->
        <view v-show="activeTab === 'dynamics'" class="tab-content">
          <view class="dynamics-list" v-if="dynamics.length">
            <view
              class="dynamic-item"
              v-for="(dynamic, index) in dynamics"
              :key="dynamic.id"
              :style="{ animationDelay: index * 0.05 + 's' }"
              @click="goToDynamicDetail(dynamic)"
            >
              <view class="item-decoration">
                <view class="deco-corner top-left"></view>
                <view class="deco-corner top-right"></view>
              </view>

              <view class="dynamic-main">
                <text class="dynamic-content">{{ dynamic.content || '暂无内容' }}</text>
                <view class="dynamic-images" v-if="dynamic.images && dynamic.images.length">
                  <view
                    class="image-item"
                    v-for="(img, imgIndex) in dynamic.images.slice(0, 9)"
                    :key="imgIndex"
                    @click.stop="previewImage(dynamic.images, imgIndex)"
                  >
                    <image class="dynamic-image" :src="img" mode="aspectFill" />
                  </view>
                </view>
                <view class="dynamic-footer">
                  <text class="dynamic-time">{{ formatTime(dynamic.createdAt) }}</text>
                  <view class="dynamic-stats">
                    <view class="stat">
                      <Icon name="like" size="18" color="#9CA3AF" />
                      <text class="stat-num">{{ dynamic.likeCount || 0 }}</text>
                    </view>
                    <view class="stat">
                      <Icon name="comment" size="18" color="#9CA3AF" />
                      <text class="stat-num">{{ dynamic.commentCount || 0 }}</text>
                    </view>
                  </view>
                </view>
              </view>
            </view>
          </view>

          <view class="empty-state" v-else-if="!dynamicsLoading">
            <view class="empty-card">
              <view class="empty-icon">
                <view class="icon-circle"></view>
                <view class="icon-dot"></view>
              </view>
              <text class="empty-title">暂无动态</text>
              <text class="empty-desc">该用户还没有发布任何动态</text>
            </view>
          </view>

          <view class="loading-more" v-if="dynamicsLoading">
            <view class="loading-spinner"></view>
            <text class="loading-text">加载中...</text>
          </view>

          <view class="no-more" v-if="!dynamicsHasMore && dynamics.length && !dynamicsLoading">
            <text class="no-more-text">没有更多了</text>
          </view>
        </view>
      </view>

      <view class="bottom-space"></view>
    </scroll-view>

    <view class="loading-state" v-if="loading">
      <view class="loading-card">
        <view class="loading-spinner"></view>
        <text class="loading-text">加载中...</text>
      </view>
    </view>

    <view class="error-state" v-if="error && !loading">
      <view class="error-card">
        <view class="error-icon">
          <text class="icon-text">!</text>
        </view>
        <text class="error-title">加载失败</text>
        <text class="error-desc">{{ error }}</text>
        <view class="retry-btn" @click="loadData">
          <text class="retry-text">重新加载</text>
        </view>
      </view>
    </view>

    <ContactRequestDialog
      v-model:visible="showContactDialog"
      :targetUserId="userId"
      @success="handleContactSuccess"
    />
  </view>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { navigateTo, navigateBack, getCurrentPageOptions } from '@/utils/router.js'
import { formatRelativeTime } from '@/utils/format.js'
import { useAuthStore } from '@/stores/auth.js'
import * as profileApi from '@/api/profile.js'
import * as communityApi from '@/api/community.js'
import * as needApi from '@/api/need.js'
import * as contactApi from '@/api/contact.js'
import ContactRequestDialog from '@/components/business/ContactRequestDialog.vue'
import Icon from '@/components/common/Icon.vue'
import { getAvatarUrl } from '@/utils/image.js'

const authStore = useAuthStore()
const options = getCurrentPageOptions()
const userId = ref(options.userId)

// 用户信息
const userProfile = ref(null)
const loading = ref(true)
const error = ref('')

// 统计数据
const stats = ref({
  postCount: 0,
  dynamicCount: 0,
  likeCount: 0,
  commentCount: 0
})

// 标签切换
const activeTab = ref('posts')

// 帖子相关
const posts = ref([])
const postsLoading = ref(false)
const postsPage = ref(0)
const postsHasMore = ref(true)
const postFilter = ref('all')
const POSTS_PAGE_SIZE = 10

// 动态相关
const dynamics = ref([])
const dynamicsLoading = ref(false)
const dynamicsPage = ref(0)
const dynamicsHasMore = ref(true)
const DYNAMICS_PAGE_SIZE = 10

// 联系相关
const contactLoading = ref(false)
const showContactDialog = ref(false)

const formatTime = (time) => formatRelativeTime(time)

// 加载用户信息
const loadUserProfile = async () => {
  try {
    const userRes = await profileApi.getUserProfile(userId.value)
    if (userRes.code === 200 && userRes.data) {
      userProfile.value = userRes.data
      // 更新统计数据
      stats.value = {
        postCount: userRes.data.postCount || 0,
        dynamicCount: userRes.data.dynamicCount || 0,
        likeCount: userRes.data.likeCount || 0,
        commentCount: userRes.data.commentCount || 0
      }
    }
  } catch (err) {
    error.value = '加载用户信息失败，请稍后重试'
  }
}

// 加载帖子列表
const loadPosts = async (isRefresh = false) => {
  if (postsLoading.value) return
  if (!isRefresh && !postsHasMore.value) return

  postsLoading.value = true
  try {
    const page = isRefresh ? 0 : postsPage.value
    const params = {
      page,
      size: POSTS_PAGE_SIZE
    }

    // 根据筛选条件设置类型
    if (postFilter.value !== 'all') {
      params.type = postFilter.value
    }

    const res = await needApi.getUserPostsByUserId(userId.value, params)
    if (res.code === 200 && res.data) {
      const newPosts = res.data.content || res.data.list || []

      if (isRefresh) {
        posts.value = newPosts
        postsPage.value = 0
      } else {
        posts.value = [...posts.value, ...newPosts]
      }

      postsHasMore.value = newPosts.length === POSTS_PAGE_SIZE
      postsPage.value++
    }
  } catch (err) {
    uni.showToast({ title: '加载帖子失败', icon: 'none' })
  } finally {
    postsLoading.value = false
  }
}

// 加载动态列表
const loadDynamics = async (isRefresh = false) => {
  if (dynamicsLoading.value) return
  if (!isRefresh && !dynamicsHasMore.value) return

  dynamicsLoading.value = true
  try {
    const page = isRefresh ? 0 : dynamicsPage.value
    const params = {
      page,
      size: DYNAMICS_PAGE_SIZE
    }

    const res = await communityApi.getUserPosts(userId.value, params)
    if (res.code === 200 && res.data) {
      const newDynamics = res.data.content || res.data.list || []

      if (isRefresh) {
        dynamics.value = newDynamics
        dynamicsPage.value = 0
      } else {
        dynamics.value = [...dynamics.value, ...newDynamics]
      }

      dynamicsHasMore.value = newDynamics.length === DYNAMICS_PAGE_SIZE
      dynamicsPage.value++
    }
  } catch (err) {
    uni.showToast({ title: '加载动态失败', icon: 'none' })
  } finally {
    dynamicsLoading.value = false
  }
}

// 加载所有数据
const loadData = async () => {
  loading.value = true
  error.value = ''
  try {
    await loadUserProfile()
    await loadPosts(true)
    await loadDynamics(true)
  } catch (err) {
    error.value = '加载数据失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

// 切换标签
const switchTab = (tab) => {
  if (activeTab.value === tab) return
  activeTab.value = tab

  // 切换到帖子标签时，如果还没有加载过，则加载
  if (tab === 'posts' && posts.value.length === 0) {
    loadPosts(true)
  }
  // 切换到动态标签时，如果还没有加载过，则加载
  if (tab === 'dynamics' && dynamics.value.length === 0) {
    loadDynamics(true)
  }
}

// 切换帖子筛选
const changePostFilter = (filter) => {
  if (postFilter.value === filter) return
  postFilter.value = filter
  loadPosts(true)
}

// 滚动到底部加载更多
const handleScrollToLower = () => {
  if (activeTab.value === 'posts') {
    loadPosts()
  } else {
    loadDynamics()
  }
}

// 联系用户
const handleContact = async () => {
  if (contactLoading.value) return

  const currentUserId = authStore.userInfo?.id
  if (!currentUserId) {
    uni.showToast({ title: '请先登录', icon: 'none' })
    return
  }

  if (currentUserId == userId.value) {
    uni.showToast({ title: '不能联系自己', icon: 'none' })
    return
  }

  contactLoading.value = true
  try {
    const res = await contactApi.checkUserPermission(userId.value)
    if (res.code === 200 && res.data === true) {
      navigateTo('/pages/profile/chat-detail', {
        userId: userId.value,
        userName: userProfile.value?.username
      })
    } else {
      showContactDialog.value = true
    }
  } catch (error) {
    showContactDialog.value = true
  } finally {
    contactLoading.value = false
  }
}

const handleContactSuccess = () => {
  uni.showToast({ title: '申请已提交，等待审批', icon: 'success' })
}

// 跳转到帖子详情
const goToPostDetail = (post) => {
  if (post.type === 'demand') {
    navigateTo('/pages/need/detail', { id: post.id })
  } else {
    navigateTo('/pages/supply/detail', { id: post.id })
  }
}

// 跳转到动态详情
const goToDynamicDetail = (dynamic) => {
  navigateTo('/pages/circle/post-detail', { id: dynamic.id })
}

// 预览图片
const previewImage = (images, index) => {
  uni.previewImage({
    urls: images,
    current: index
  })
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.user-profile-page {
  min-height: 100vh;
  background-color: $background;
}

.page-header {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: $spacing-base $page-padding;
  background: $surface;
  box-shadow: $shadow-xs;
  z-index: 10;

  .header-left {
    display: flex;
    align-items: center;
    gap: $spacing-xs;
    padding: $spacing-sm;
    margin-left: -$spacing-sm;

    .back-icon {
      font-size: $font-size-lg;
      color: #6B7280;
      margin-right: $spacing-xs;
    }

    .back-text {
      font-size: $font-size-sm;
      color: #6B7280;
    }
  }

  .header-center {
    text-align: center;

    .header-title {
      display: block;
      font-family: $font-family-serif;
      font-size: $font-size-lg;
      font-weight: $font-weight-semibold;
      color: $text-primary;
    }

    .header-sub {
      display: block;
      font-size: $font-size-xs;
      color: $text-muted;
      margin-top: $spacing-2xs;
    }
  }

  .header-right {
    width: 80rpx;
  }
}

.content-scroll {
  height: calc(100vh - 100rpx);
}

.user-section {
  padding: $spacing-lg $page-padding;
}

.user-card {
  position: relative;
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
        border-top-left-radius: $radius-lg;
      }

      &.top-right {
        top: 0;
        right: 0;
        border-top-width: 3rpx;
        border-right-width: 3rpx;
        border-top-right-radius: $radius-lg;
      }

      &.bottom-left {
        bottom: 0;
        left: 0;
        border-bottom-width: 3rpx;
        border-left-width: 3rpx;
        border-bottom-left-radius: $radius-lg;
      }

      &.bottom-right {
        bottom: 0;
        right: 0;
        border-bottom-width: 3rpx;
        border-right-width: 3rpx;
        border-bottom-right-radius: $radius-lg;
      }
    }
  }

  .user-header {
    display: flex;
    align-items: center;
    margin-bottom: $spacing-base;

    .user-avatar-wrapper {
      position: relative;
      margin-right: $spacing-lg;
    }

    .user-avatar {
      width: 120rpx;
      height: 120rpx;
      background: linear-gradient(135deg, $primary-light 0%, $primary 100%);
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      position: relative;
      overflow: hidden;

      .avatar-letter {
        font-size: $font-size-xxl;
        font-weight: $font-weight-semibold;
        color: $text-inverse;
      }

      .avatar-image {
        width: 100%;
        height: 100%;
        border-radius: 50%;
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

    .verified-badge-wrapper {
      position: absolute;
      bottom: -4rpx;
      right: -4rpx;
    }

    .verified-badge {
      width: 36rpx;
      height: 36rpx;
      background: linear-gradient(135deg, #3182CE 0%, #2B6CB0 100%);
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      border: 2rpx solid $surface;
      box-shadow: 0 2rpx 6rpx rgba(49, 130, 206, 0.4);
    }

    .badge-v {
      font-size: 20rpx;
      font-weight: 700;
      font-style: italic;
      color: $text-inverse;
    }

    .user-info {
      flex: 1;

      .user-name-row {
        display: flex;
        align-items: center;
        margin-bottom: $spacing-xs;
      }

      .user-name {
        display: block;
        font-size: $font-size-xl;
        font-weight: $font-weight-semibold;
        color: $text-primary;
      }

      .verified-tag {
        margin-left: $spacing-sm;
        padding: 4rpx 12rpx;
        background-color: rgba(49, 130, 206, 0.1);
        border-radius: $radius-xs;

        .tag-text {
          font-size: $font-size-xs;
          color: #3182CE;
          font-weight: $font-weight-medium;
        }
      }

      .user-meta {
        .meta-item {
          display: flex;
          align-items: center;
          margin-bottom: $spacing-2xs;

          &:last-child {
            margin-bottom: 0;
          }

          .meta-label {
            font-size: $font-size-sm;
            color: $text-muted;
          }

          .meta-value {
            font-size: $font-size-sm;
            color: $text-secondary;
          }
        }
      }
    }
  }

  .user-bio {
    margin-bottom: $spacing-base;
    padding: $spacing-base;
    background: $bg-level-2;
    border-radius: $radius-base;

    .bio-header {
      display: flex;
      align-items: center;
      margin-bottom: $spacing-sm;

      .bio-line {
        width: 4rpx;
        height: 20rpx;
        background: $gold;
        margin-right: $spacing-sm;
      }

      .bio-title {
        font-size: $font-size-sm;
        font-weight: $font-weight-medium;
        color: $text-secondary;
      }
    }

    .bio-content {
      font-size: $font-size-sm;
      color: $text-tertiary;
      line-height: $line-height-relaxed;
    }
  }

  .user-stats {
    display: flex;
    align-items: center;
    justify-content: space-around;
    padding-top: $spacing-base;
    border-top: 1rpx solid $border-light;

    .stat-item {
      display: flex;
      flex-direction: column;
      align-items: center;

      .stat-value {
        font-size: $font-size-xl;
        font-weight: $font-weight-bold;
        color: $primary;
      }

      .stat-label {
        font-size: $font-size-xs;
        color: $text-muted;
        margin-top: $spacing-2xs;
      }
    }

    .stat-divider {
      width: 1rpx;
      height: 48rpx;
      background: $border-light;
    }
  }
}

.action-section {
  padding: 0 $page-padding $spacing-md;
}

.contact-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: $spacing-base;
  background: $primary;
  border-radius: $radius-md;
  box-shadow: $shadow-primary;

  .btn-icon {
    width: 40rpx;
    height: 40rpx;
    background: rgba(255, 255, 255, 0.2);
    border-radius: $radius-xs;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: $spacing-sm;

    .icon-letter {
      font-size: $font-size-base;
      font-weight: $font-weight-bold;
      color: $text-inverse;
    }
  }

  .btn-text {
    font-size: $font-size-md;
    font-weight: $font-weight-medium;
    color: $text-inverse;
  }
}

.content-section {
  padding: 0 $page-padding;
}

.tabs-wrapper {
  margin-bottom: $spacing-base;
}

.tabs-container {
  display: flex;
  background: $surface;
  border-radius: $radius-md;
  padding: $spacing-2xs;
  box-shadow: $shadow-xs;

  .tab-item {
    flex: 1;
    position: relative;
    padding: $spacing-sm 0;
    text-align: center;
    border-radius: $radius-sm;
    transition: all $transition-base;

    &.active {
      background: $primary;

      .tab-text {
        color: $text-inverse;
        font-weight: $font-weight-semibold;
      }
    }

    .tab-text {
      font-size: $font-size-base;
      color: $text-secondary;
      transition: color $transition-base;
    }

    .tab-indicator {
      position: absolute;
      bottom: 0;
      left: 50%;
      transform: translateX(-50%);
      width: 40rpx;
      height: 4rpx;
      background: $gold;
      border-radius: $radius-full;
    }
  }
}

.tab-content {
  min-height: 400rpx;
}

.filter-section {
  margin-bottom: $spacing-base;
}

.filter-tabs {
  display: flex;
  gap: $spacing-sm;

  .filter-tab {
    flex: 1;
    padding: $spacing-sm 0;
    text-align: center;
    background: $surface;
    border-radius: $radius-sm;
    border: 1rpx solid $border-light;
    transition: all $transition-base;

    &.active {
      background: $primary-surface;
      border-color: $primary;

      .filter-text {
        color: $primary;
        font-weight: $font-weight-medium;
      }
    }

    .filter-text {
      font-size: $font-size-sm;
      color: $text-secondary;
    }
  }
}

.posts-list {
  .post-item {
    position: relative;
    background: $surface;
    border-radius: $radius-md;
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

    &:active {
      transform: scale(0.98);
    }

    .item-decoration {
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

    .item-main {
      padding: $spacing-base;
    }
  }
}

.post-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: $spacing-sm;

  .post-type-badge {
    padding: 4rpx 12rpx;
    border-radius: $radius-xs;
    font-size: $font-size-xs;

    &.demand {
      background: rgba(205, 92, 92, 0.1);

      .type-text {
        color: #CD5C5C;
      }
    }

    &.supply {
      background: rgba(45, 125, 70, 0.1);

      .type-text {
        color: #2D7D46;
      }
    }

    .type-text {
      font-size: $font-size-xs;
      font-weight: $font-weight-medium;
    }
  }

  .post-time {
    font-size: $font-size-xs;
    color: $text-muted;
  }
}

.post-title {
  display: block;
  font-size: $font-size-md;
  font-weight: $font-weight-medium;
  color: $text-primary;
  margin-bottom: $spacing-xs;
}

.post-content {
  font-size: $font-size-sm;
  color: $text-tertiary;
  line-height: $line-height-normal;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
  margin-bottom: $spacing-sm;
}

.post-tags {
  display: flex;
  flex-wrap: wrap;
  gap: $spacing-xs;
  margin-bottom: $spacing-sm;

  .tag {
    padding: 4rpx 12rpx;
    background: $bg-level-2;
    border-radius: $radius-xs;

    .tag-text {
      font-size: $font-size-xs;
      color: $text-secondary;
    }
  }
}

.post-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: $spacing-sm;
  border-top: 1rpx solid $border-light;

  .post-stats {
    display: flex;
    align-items: center;
    gap: $spacing-base;

    .stat {
      display: flex;
      align-items: center;
      gap: $spacing-xs;

      .stat-icon {
        font-size: $font-size-xs;
        color: $text-muted;
        margin-right: $spacing-xs;
      }

      .stat-num {
        font-size: $font-size-xs;
        color: $text-muted;
      }
    }
  }

  .action-arrow {
    .arrow-char {
      font-size: $font-size-md;
      color: $text-muted;
    }
  }
}

.dynamics-list {
  .dynamic-item {
    position: relative;
    background: $surface;
    border-radius: $radius-md;
    margin-bottom: $spacing-base;
    box-shadow: $shadow-xs;
    overflow: hidden;
    animation: slideUp 0.4s ease forwards;
    opacity: 0;
    transform: translateY(20rpx);

    &:active {
      transform: scale(0.98);
    }

    .item-decoration {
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

    .dynamic-main {
      padding: $spacing-base;
    }
  }
}

.dynamic-content {
  display: block;
  font-size: $font-size-base;
  color: $text-primary;
  line-height: $line-height-relaxed;
  margin-bottom: $spacing-sm;
}

.dynamic-images {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: $spacing-xs;
  margin-bottom: $spacing-sm;

  .image-item {
    position: relative;
    padding-top: 100%;
    border-radius: $radius-sm;
    overflow: hidden;

    .dynamic-image {
      position: absolute;
      top: 0;
      left: 0;
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
  }
}

.dynamic-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: $spacing-sm;
  border-top: 1rpx solid $border-light;

  .dynamic-time {
    font-size: $font-size-xs;
    color: $text-muted;
  }

  .dynamic-stats {
    display: flex;
    align-items: center;
    gap: $spacing-base;

    .stat {
      display: flex;
      align-items: center;
      gap: $spacing-xs;

      .stat-icon {
        font-size: $font-size-xs;
        color: $text-muted;
        margin-right: $spacing-xs;
      }

      .stat-num {
        font-size: $font-size-xs;
        color: $text-muted;
      }
    }
  }
}

.empty-state {
  padding: $spacing-xl 0;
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
    width: 100rpx;
    height: 100rpx;
    margin-bottom: $spacing-lg;

    .icon-circle {
      width: 100rpx;
      height: 100rpx;
      border: 4rpx solid $border;
      border-radius: 50%;
    }

    .icon-dot {
      position: absolute;
      top: 50%;
      left: 50%;
      width: 16rpx;
      height: 16rpx;
      background: $border;
      border-radius: 50%;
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
  }
}

.loading-more {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: $spacing-lg 0;

  .loading-spinner {
    width: 48rpx;
    height: 48rpx;
    border: 3rpx solid $border-light;
    border-top-color: $primary;
    border-radius: 50%;
    animation: spin 1s linear infinite;

    @keyframes spin {
      to {
        transform: rotate(360deg);
      }
    }
  }

  .loading-text {
    font-size: $font-size-sm;
    color: $text-tertiary;
    margin-top: $spacing-sm;
  }
}

.no-more {
  text-align: center;
  padding: $spacing-lg 0;

  .no-more-text {
    font-size: $font-size-sm;
    color: $text-muted;
  }
}

.loading-state {
  display: flex;
  align-items: center;
  justify-content: center;
  height: calc(100vh - 100rpx);
}

.loading-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: $spacing-2xl;
  background: $surface;
  border-radius: $radius-lg;
  box-shadow: $shadow-sm;

  .loading-spinner {
    width: 64rpx;
    height: 64rpx;
    border: 4rpx solid $border-light;
    border-top-color: $primary;
    border-radius: 50%;
    animation: spin 1s linear infinite;

    @keyframes spin {
      to {
        transform: rotate(360deg);
      }
    }
  }

  .loading-text {
    font-size: $font-size-sm;
    color: $text-tertiary;
    margin-top: $spacing-base;
  }
}

.error-state {
  display: flex;
  align-items: center;
  justify-content: center;
  height: calc(100vh - 100rpx);
  padding: $page-padding;
}

.error-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: $spacing-2xl;
  background: $surface;
  border-radius: $radius-lg;
  box-shadow: $shadow-sm;
  text-align: center;

  .error-icon {
    width: 80rpx;
    height: 80rpx;
    background: rgba(197, 48, 48, 0.1);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-bottom: $spacing-lg;

    .icon-text {
      font-size: $font-size-xxl;
      font-weight: $font-weight-bold;
      color: $error;
    }
  }

  .error-title {
    font-size: $font-size-lg;
    font-weight: $font-weight-medium;
    color: $text-primary;
    margin-bottom: $spacing-sm;
  }

  .error-desc {
    font-size: $font-size-sm;
    color: $text-tertiary;
    margin-bottom: $spacing-lg;
  }

  .retry-btn {
    padding: $spacing-sm $spacing-xl;
    background: $primary;
    border-radius: $radius-md;

    .retry-text {
      font-size: $font-size-base;
      font-weight: $font-weight-medium;
      color: $text-inverse;
    }
  }
}

.bottom-space {
  height: $spacing-3xl;
}
</style>
