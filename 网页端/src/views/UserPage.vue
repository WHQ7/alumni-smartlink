<template>
  <div class="user-page page-container">
    <div class="container">
      <!-- 页面头部 -->
      <div class="page-header">
        <el-button text @click="goBack" class="back-btn">
          <el-icon><ArrowLeft /></el-icon>
          返回
        </el-button>
        <h2>用户资料</h2>
        <div class="header-actions">
          <el-button type="primary" @click="startChat" v-if="user.id && user.id !== userStore.user?.id">
            <el-icon><ChatDotRound /></el-icon>
            发私信
          </el-button>
        </div>
      </div>

      <!-- 用户信息卡片 -->
      <div class="user-profile-card" v-loading="loading">
        <!-- 装饰性背景 -->
        <div class="profile-bg">
          <div class="bg-pattern"></div>
          <div class="bg-gradient"></div>
        </div>

        <!-- 用户基本信息 -->
        <div class="profile-content">
          <div class="avatar-section">
            <div class="avatar-wrapper">
              <el-avatar :size="120" :src="getImageUrl(user.avatar)" class="user-avatar">
                {{ user.nickname?.charAt(0) || user.username?.charAt(0) }}
              </el-avatar>
              <VerifiedBadge
                v-if="user.isVerified || user.status === 'verified'"
                size="large"
                class="avatar-verified"
              />
              <div class="avatar-ring"></div>
            </div>
          </div>

          <div class="info-section">
            <div class="user-name">
              <h1>{{ user.nickname || user.username }}</h1>
              <el-tag v-if="user.isVerified || user.status === 'verified'" type="success" size="small" class="verified-tag">
                <el-icon><CircleCheck /></el-icon>
                已认证
              </el-tag>
            </div>

            <div class="user-meta" v-if="user.graduationYear || user.college || user.company || user.position">
              <span v-if="user.graduationYear && user.college" class="meta-item">
                <el-icon><Calendar /></el-icon>
                {{ user.graduationYear }}届 · {{ user.college }}
              </span>
              <span v-if="user.company && user.position" class="meta-item">
                <el-icon><Briefcase /></el-icon>
                {{ user.company }} · {{ user.position }}
              </span>
            </div>

            <div class="user-bio" v-if="user.bio">
              <p>{{ user.bio }}</p>
            </div>

            <div class="user-skills" v-if="user.skills?.length">
              <span class="skill-label">技能标签</span>
              <div class="skills-list">
                <span v-for="skill in user.skills" :key="skill" class="skill-tag">
                  {{ skill }}
                </span>
              </div>
            </div>
          </div>

          <!-- 统计数据 -->
          <div class="stats-section">
            <div class="stat-item" @click="activeTab = 'posts'">
              <div class="stat-value">{{ stats.postCount }}</div>
              <div class="stat-label">发布帖子</div>
              <div class="stat-decoration"></div>
            </div>
            <div class="stat-item" @click="activeTab = 'community'">
              <div class="stat-value">{{ stats.communityCount }}</div>
              <div class="stat-label">校友圈动态</div>
              <div class="stat-decoration"></div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ stats.likeCount }}</div>
              <div class="stat-label">获赞数</div>
              <div class="stat-decoration"></div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ stats.commentCount }}</div>
              <div class="stat-label">评论数</div>
              <div class="stat-decoration"></div>
            </div>
          </div>
        </div>
      </div>

      <!-- 标签页切换 -->
      <div class="content-tabs">
        <div class="tabs-header">
          <div
            class="tab-item"
            :class="{ active: activeTab === 'posts' }"
            @click="activeTab = 'posts'"
          >
            <el-icon><Document /></el-icon>
            <span>发布的帖子</span>
            <div class="tab-indicator"></div>
          </div>
          <div
            class="tab-item"
            :class="{ active: activeTab === 'community' }"
            @click="activeTab = 'community'"
          >
            <el-icon><ChatDotRound /></el-icon>
            <span>校友圈动态</span>
            <div class="tab-indicator"></div>
          </div>
        </div>

        <!-- 帖子列表 -->
        <div class="tab-content" v-show="activeTab === 'posts'">
          <!-- 筛选栏 -->
          <div class="filter-bar">
            <div class="filter-group">
              <span class="filter-label">类型筛选：</span>
              <el-radio-group v-model="postFilter" size="small" @change="handlePostFilterChange">
                <el-radio-button label="all">全部</el-radio-button>
                <el-radio-button label="demand">需求</el-radio-button>
                <el-radio-button label="supply">供给</el-radio-button>
              </el-radio-group>
            </div>
          </div>

          <!-- 帖子网格 -->
          <div class="posts-grid" v-loading="postsLoading">
            <div class="post-card-wrapper" v-for="post in posts" :key="post.id">
              <PostCard :post="post" />
            </div>
          </div>

          <!-- 空状态 -->
          <el-empty v-if="!postsLoading && posts.length === 0" description="暂无发布的帖子">
            <el-button type="primary" @click="retryFetchPosts">重新加载</el-button>
          </el-empty>

          <!-- 分页 -->
          <div class="pagination-wrapper" v-if="posts.length > 0">
            <el-pagination
              v-model:current-page="postsPagination.page"
              v-model:page-size="postsPagination.size"
              :total="postsPagination.total"
              :page-sizes="[6, 12, 24]"
              layout="total, sizes, prev, pager, next, jumper"
              @current-change="fetchUserPosts"
              @size-change="handlePostsSizeChange"
            />
          </div>
        </div>

        <!-- 校友圈动态列表 -->
        <div class="tab-content" v-show="activeTab === 'community'">
          <div class="community-list" v-loading="communityLoading">
            <div class="community-item" v-for="post in communityPosts" :key="post.id" @click="goToCommunityDetail(post.id)">
              <!-- 用户信息 -->
              <div class="community-header">
                <div class="community-avatar-container">
                  <el-avatar :size="44" :src="getImageUrl(post.userAvatar || user.avatar)">
                    {{ post.username?.charAt(0) || user.nickname?.charAt(0) }}
                  </el-avatar>
                  <VerifiedBadge
                    v-if="post.userVerified || post.userIsVerified || user.isVerified"
                    size="small"
                    class="community-verified"
                  />
                </div>
                <div class="community-info">
                  <div class="community-username">
                    {{ post.username || user.nickname || '校友' }}
                    <el-tag
                      v-if="post.userVerified || post.userIsVerified || user.isVerified"
                      type="success"
                      size="small"
                      class="inline-verified-tag"
                    >
                      已认证
                    </el-tag>
                  </div>
                  <div class="community-time">{{ formatTime(post.createdAt) }}</div>
                </div>
              </div>

              <!-- 动态内容 -->
              <div class="community-content">
                {{ post.content }}
              </div>

              <!-- 图片展示 -->
              <div class="community-images" v-if="post.images && post.images.length > 0">
                <div
                  class="image-item"
                  :class="{ 'single': post.images.length === 1, 'double': post.images.length === 2 }"
                  v-for="(img, index) in post.images.slice(0, 9)"
                  :key="index"
                >
                  <el-image
                    :src="getImageUrl(img.imageUrl || img)"
                    :preview-src-list="post.images.map(i => getImageUrl(i.imageUrl || i))"
                    :initial-index="index"
                    fit="cover"
                    @click.stop
                  />
                </div>
              </div>

              <!-- 互动数据 -->
              <div class="community-actions">
                <div class="action-item">
                  <el-icon><StarFilled /></el-icon>
                  <span>{{ post.likeCount || 0 }}</span>
                </div>
                <div class="action-item">
                  <el-icon><ChatDotRound /></el-icon>
                  <span>{{ post.commentCount || 0 }}</span>
                </div>
              </div>
            </div>
          </div>

          <!-- 空状态 -->
          <el-empty v-if="!communityLoading && communityPosts.length === 0" description="暂无校友圈动态">
            <el-button type="primary" @click="retryFetchCommunity">重新加载</el-button>
          </el-empty>

          <!-- 分页 -->
          <div class="pagination-wrapper" v-if="communityPosts.length > 0">
            <el-pagination
              v-model:current-page="communityPagination.page"
              v-model:page-size="communityPagination.size"
              :total="communityPagination.total"
              :page-sizes="[5, 10, 20]"
              layout="total, sizes, prev, pager, next, jumper"
              @current-change="fetchUserCommunity"
              @size-change="handleCommunitySizeChange"
            />
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import api from '../api'
import PostCard from '../components/PostCard.vue'
import VerifiedBadge from '../components/VerifiedBadge.vue'
import { ArrowLeft, ChatDotRound, CircleCheck, Calendar, Briefcase, Document, StarFilled } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getImageUrl } from '../utils/image'
import dayjs from 'dayjs'
import relativeTime from 'dayjs/plugin/relativeTime'
import 'dayjs/locale/zh-cn'

dayjs.extend(relativeTime)
dayjs.locale('zh-cn')

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// 用户信息
const user = ref({})
const loading = ref(false)

// 标签页
const activeTab = ref('posts')

// 统计数据
const stats = reactive({
  postCount: 0,
  communityCount: 0,
  likeCount: 0,
  commentCount: 0
})

// 帖子相关
const posts = ref([])
const postsLoading = ref(false)
const postFilter = ref('all')
const postsPagination = reactive({
  page: 1,
  size: 6,
  total: 0
})

// 校友圈动态相关
const communityPosts = ref([])
const communityLoading = ref(false)
const communityPagination = reactive({
  page: 1,
  size: 5,
  total: 0
})

// 返回上一页
const goBack = () => {
  if (window.history.length > 1) {
    router.back()
  } else {
    router.push('/')
  }
}

// 发起私信
const startChat = async () => {
  try {
    const res = await api.createConversation(user.value.id)
    router.push(`/chat/${res.id}`)
  } catch (error) {
    ElMessage.error('创建会话失败')
  }
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return ''
  return dayjs(time).fromNow()
}

// 跳转到校友圈详情
const goToCommunityDetail = (postId) => {
  router.push(`/community/${postId}`)
}

// 获取用户信息
const fetchUser = async () => {
  loading.value = true
  try {
    const userId = route.params.id
    if (userId) {
      const res = await api.getUser(userId)
      user.value = res
    } else {
      const res = await api.getProfile()
      user.value = res
    }
  } catch (error) {
    ElMessage.error('获取用户信息失败')
  } finally {
    loading.value = false
  }
}

// 获取统计数据
const fetchStats = async () => {
  const userId = route.params.id || userStore.user?.id
  if (!userId) return

  try {
    // 获取帖子统计
    const postsRes = await api.getUserPosts(userId, { page: 0, size: 1 })
    stats.postCount = postsRes.totalElements || postsRes.total || 0

    // 获取校友圈统计
    const communityRes = await api.getUserCommunityPosts(userId)
    const communityData = Array.isArray(communityRes) ? communityRes : (communityRes.content || communityRes.list || [])
    stats.communityCount = communityData.length || 0

    // 计算点赞数和评论数
    let totalLikes = 0
    let totalComments = 0

    // 从帖子中统计
    const allPostsRes = await api.getUserPosts(userId, { page: 0, size: 100 })
    const allPosts = allPostsRes.content || allPostsRes.list || []
    allPosts.forEach(post => {
      totalLikes += post.likeCount || 0
      totalComments += post.commentCount || 0
    })

    // 从校友圈中统计
    communityData.forEach(post => {
      totalLikes += post.likeCount || 0
      totalComments += post.commentCount || 0
    })

    stats.likeCount = totalLikes
    stats.commentCount = totalComments
  } catch (error) {
  }
}

// 获取用户帖子
const fetchUserPosts = async () => {
  const userId = route.params.id || userStore.user?.id
  if (!userId) return

  postsLoading.value = true
  try {
    const params = {
      page: postsPagination.page - 1,
      size: postsPagination.size
    }

    if (postFilter.value !== 'all') {
      params.type = postFilter.value
    }

    const res = await api.getUserPosts(userId, params)
    posts.value = res.content || res.list || []
    postsPagination.total = res.totalElements || res.total || 0
  } catch (error) {
    ElMessage.error('获取用户帖子失败')
  } finally {
    postsLoading.value = false
  }
}

// 获取用户校友圈动态
const fetchUserCommunity = async () => {
  const userId = route.params.id || userStore.user?.id
  if (!userId) return

  communityLoading.value = true
  try {
    const res = await api.getUserCommunityPosts(userId)
    let data = Array.isArray(res) ? res : (res.content || res.list || [])

    // 处理图片数据
    data = data.map(post => {
      if (post.images && Array.isArray(post.images)) {
        post.images = post.images.map(img => {
          if (typeof img === 'string') {
            return { imageUrl: img }
          }
          return img
        })
      }
      return {
        ...post,
        username: post.userNickname || post.username || user.value.nickname || '校友'
      }
    })

    // 客户端分页
    const start = (communityPagination.page - 1) * communityPagination.size
    const end = start + communityPagination.size
    communityPosts.value = data.slice(start, end)
    communityPagination.total = data.length
  } catch (error) {
    ElMessage.error('获取校友圈动态失败')
  } finally {
    communityLoading.value = false
  }
}

// 帖子筛选变化
const handlePostFilterChange = () => {
  postsPagination.page = 1
  fetchUserPosts()
}

// 帖子分页大小变化
const handlePostsSizeChange = () => {
  postsPagination.page = 1
  fetchUserPosts()
}

// 校友圈分页大小变化
const handleCommunitySizeChange = () => {
  communityPagination.page = 1
  fetchUserCommunity()
}

// 重试获取帖子
const retryFetchPosts = () => {
  fetchUserPosts()
}

// 重试获取校友圈动态
const retryFetchCommunity = () => {
  fetchUserCommunity()
}

// 监听标签页切换
watch(activeTab, (newTab) => {
  if (newTab === 'posts' && posts.value.length === 0) {
    fetchUserPosts()
  } else if (newTab === 'community' && communityPosts.value.length === 0) {
    fetchUserCommunity()
  }
})

onMounted(async () => {
  await fetchUser()
  await fetchStats()
  fetchUserPosts()
})
</script>

<style scoped>
.user-page {
  padding-bottom: 60px;
}

/* 页面头部 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding: 16px 0;
}

.page-header h2 {
  margin: 0;
  font-family: 'Noto Serif SC', 'Source Han Serif SC', Georgia, serif;
  font-size: 20px;
  font-weight: 600;
  color: var(--text-primary);
  letter-spacing: 1px;
}

.back-btn {
  font-size: 14px;
  color: var(--text-secondary);
  transition: all 0.2s ease;
}

.back-btn:hover {
  color: var(--primary-color);
}

.header-actions {
  display: flex;
  gap: 10px;
}

/* 用户信息卡片 */
.user-profile-card {
  position: relative;
  background: var(--bg-secondary);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-md);
  border: 1px solid var(--border-color);
  overflow: hidden;
  margin-bottom: 24px;
}

.profile-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 200px;
  overflow: hidden;
}

.bg-pattern {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image:
    radial-gradient(circle at 20% 50%, rgba(30, 58, 95, 0.08) 0%, transparent 50%),
    radial-gradient(circle at 80% 50%, rgba(184, 134, 11, 0.08) 0%, transparent 50%);
  opacity: 0.6;
}

.bg-gradient {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-light) 100%);
  opacity: 0.95;
}

.profile-content {
  position: relative;
  padding: 32px;
  display: grid;
  grid-template-columns: auto 1fr auto;
  gap: 32px;
  align-items: start;
}

/* 头像区域 */
.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.avatar-wrapper {
  position: relative;
  display: inline-block;
}

.user-avatar {
  border: 4px solid rgba(255, 255, 255, 0.9);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
  background: var(--primary-color) !important;
  color: #fff !important;
  font-weight: 600;
  font-size: 48px;
}

.avatar-verified {
  position: absolute;
  bottom: 4px;
  right: 4px;
  z-index: 10;
}

.avatar-ring {
  position: absolute;
  top: -8px;
  left: -8px;
  right: -8px;
  bottom: -8px;
  border: 2px solid var(--gold);
  border-radius: 50%;
  opacity: 0.3;
  animation: pulse-ring 2s ease-in-out infinite;
}

@keyframes pulse-ring {
  0%, 100% {
    transform: scale(1);
    opacity: 0.3;
  }
  50% {
    transform: scale(1.05);
    opacity: 0.5;
  }
}

/* 信息区域 */
.info-section {
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding-top: 8px;
}

.user-name {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.user-name h1 {
  margin: 0;
  font-family: 'Noto Serif SC', 'Source Han Serif SC', Georgia, serif;
  font-size: 28px;
  font-weight: 700;
  color: var(--text-primary);
  letter-spacing: 1px;
}

.verified-tag {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 12px;
  border-radius: var(--radius-sm);
  font-size: 12px;
  font-weight: 600;
}

.user-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
}

.meta-item {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: var(--text-secondary);
  font-size: 14px;
}

.meta-item .el-icon {
  color: var(--gold);
  font-size: 16px;
}

.user-bio {
  max-width: 600px;
}

.user-bio p {
  margin: 0;
  color: var(--text-secondary);
  font-size: 14px;
  line-height: 1.7;
}

.user-skills {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.skill-label {
  font-size: 13px;
  font-weight: 600;
  color: var(--text-secondary);
}

.skills-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.skill-tag {
  padding: 6px 14px;
  background: var(--bg-tertiary);
  color: var(--text-secondary);
  border-radius: var(--radius-sm);
  font-size: 12px;
  transition: all 0.2s ease;
  border: 1px solid var(--border-light);
}

.skill-tag:hover {
  background: var(--gold-surface);
  color: var(--gold-dark);
  border-color: var(--gold);
}

/* 统计区域 */
.stats-section {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  padding: 16px;
  background: var(--bg-tertiary);
  border-radius: var(--radius-md);
  height: fit-content;
}

.stat-item {
  position: relative;
  text-align: center;
  padding: 16px 12px;
  background: var(--bg-secondary);
  border-radius: var(--radius-sm);
  cursor: pointer;
  transition: all 0.2s ease;
  border: 1px solid var(--border-light);
  overflow: hidden;
}

.stat-item:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-sm);
  border-color: var(--gold);
}

.stat-item:hover .stat-decoration {
  opacity: 1;
}

.stat-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: var(--gradient-gold);
  opacity: 0;
  transition: opacity 0.2s ease;
}

.stat-value {
  font-family: 'Noto Serif SC', 'Source Han Serif SC', Georgia, serif;
  font-size: 28px;
  font-weight: 700;
  color: var(--primary-color);
  margin-bottom: 4px;
}

.stat-label {
  font-size: 12px;
  color: var(--text-secondary);
  font-weight: 500;
}

/* 标签页 */
.content-tabs {
  background: var(--bg-secondary);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-color);
  overflow: hidden;
}

.tabs-header {
  display: flex;
  border-bottom: 1px solid var(--border-light);
  background: var(--bg-tertiary);
}

.tab-item {
  position: relative;
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 18px 24px;
  cursor: pointer;
  color: var(--text-secondary);
  font-size: 15px;
  font-weight: 500;
  transition: all 0.2s ease;
  border-bottom: 2px solid transparent;
}

.tab-item:hover {
  color: var(--primary-color);
  background: var(--bg-secondary);
}

.tab-item.active {
  color: var(--primary-color);
  font-weight: 600;
  background: var(--bg-secondary);
}

.tab-indicator {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: var(--gradient-gold);
  transform: scaleX(0);
  transition: transform 0.3s ease;
}

.tab-item.active .tab-indicator {
  transform: scaleX(1);
}

.tab-content {
  padding: 24px;
}

/* 筛选栏 */
.filter-bar {
  margin-bottom: 20px;
  padding: 16px;
  background: var(--bg-tertiary);
  border-radius: var(--radius-md);
  border: 1px solid var(--border-light);
}

.filter-group {
  display: flex;
  align-items: center;
  gap: 12px;
}

.filter-label {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-secondary);
}

.filter-bar :deep(.el-radio-button__inner) {
  border-radius: var(--radius-sm);
  font-weight: 500;
  transition: all 0.2s ease;
}

.filter-bar :deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
  background: var(--primary-color);
  border-color: var(--primary-color);
  box-shadow: none;
}

/* 帖子网格 */
.posts-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 20px;
  min-height: 200px;
}

.post-card-wrapper {
  height: 100%;
}

/* 校友圈列表 */
.community-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-height: 200px;
}

.community-item {
  position: relative;
  background: var(--bg-secondary);
  border-radius: var(--radius-md);
  padding: 20px;
  border: 1px solid var(--border-light);
  cursor: pointer;
  transition: all 0.2s ease;
}

.community-item:hover {
  border-color: var(--gold);
  box-shadow: var(--shadow-sm);
}

.community-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 14px;
}

.community-avatar-container {
  position: relative;
  display: inline-block;
}

.community-verified {
  position: absolute;
  bottom: 0;
  right: 0;
  z-index: 10;
}

.community-info {
  flex: 1;
}

.community-username {
  font-weight: 600;
  color: var(--text-primary);
  font-size: 15px;
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.inline-verified-tag {
  font-size: 10px;
  padding: 0 6px;
  height: 18px;
  line-height: 16px;
}

.community-time {
  font-size: 12px;
  color: var(--text-muted);
  margin-top: 4px;
}

.community-content {
  font-size: 14px;
  line-height: 1.7;
  color: var(--text-primary);
  margin-bottom: 14px;
  white-space: pre-wrap;
}

.community-images {
  display: grid;
  gap: 6px;
  margin-bottom: 14px;
}

.community-images .image-item {
  aspect-ratio: 1;
  border-radius: var(--radius-sm);
  overflow: hidden;
}

.community-images .single {
  aspect-ratio: 16/9;
  max-width: 450px;
}

.community-images .double {
  grid-template-columns: repeat(2, 1fr);
}

.community-images:not(.single):not(.double) {
  grid-template-columns: repeat(3, 1fr);
  max-width: 500px;
}

.community-images :deep(.el-image) {
  width: 100%;
  height: 100%;
}

.community-actions {
  display: flex;
  gap: 20px;
  padding-top: 12px;
  border-top: 1px solid var(--border-light);
}

.action-item {
  display: flex;
  align-items: center;
  gap: 6px;
  color: var(--text-secondary);
  font-size: 13px;
}

/* 分页 */
.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 24px;
  padding-top: 24px;
  border-top: 1px solid var(--border-light);
}

.pagination-wrapper :deep(.el-pagination) {
  gap: 8px;
}

.pagination-wrapper :deep(.el-pagination button),
.pagination-wrapper :deep(.el-pager li) {
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-sm);
  font-weight: 500;
  transition: all 0.2s ease;
}

.pagination-wrapper :deep(.el-pagination button:hover),
.pagination-wrapper :deep(.el-pager li:hover) {
  border-color: var(--primary-color);
  color: var(--primary-color);
}

.pagination-wrapper :deep(.el-pager li.is-active) {
  background: var(--primary-color);
  border-color: var(--primary-color);
  color: #fff;
}

/* 空状态 */
.el-empty {
  padding: 40px 0;
}

/* 响应式布局 */
@media (max-width: 992px) {
  .profile-content {
    grid-template-columns: 1fr;
    gap: 24px;
    text-align: center;
  }

  .avatar-section {
    order: 1;
  }

  .info-section {
    order: 2;
    align-items: center;
    padding-top: 0;
  }

  .stats-section {
    order: 3;
    grid-template-columns: repeat(4, 1fr);
  }

  .user-meta {
    justify-content: center;
  }

  .user-bio {
    max-width: 100%;
    text-align: center;
  }

  .user-skills {
    align-items: center;
  }

  .skills-list {
    justify-content: center;
  }
}

@media (max-width: 768px) {
  .page-header {
    flex-wrap: wrap;
    gap: 12px;
  }

  .page-header h2 {
    order: 2;
    width: 100%;
    text-align: center;
  }

  .back-btn {
    order: 1;
  }

  .header-actions {
    order: 3;
    width: 100%;
    justify-content: center;
  }

  .profile-content {
    padding: 24px 16px;
  }

  .user-name h1 {
    font-size: 24px;
  }

  .stats-section {
    grid-template-columns: repeat(2, 1fr);
  }

  .stat-value {
    font-size: 24px;
  }

  .posts-grid {
    grid-template-columns: 1fr;
  }

  .tab-item {
    padding: 14px 16px;
    font-size: 14px;
  }

  .filter-group {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
