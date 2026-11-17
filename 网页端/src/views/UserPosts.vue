<template>
  <div class="user-posts page-container">
    <div class="container">
      <div class="page-header">
        <div class="header-decoration">
          <div class="deco-line-left"></div>
          <div class="deco-line-right"></div>
        </div>
        <div class="header-content">
          <h1 class="header-title">{{ pageTitle }}</h1>
          <span class="header-sub">User Posts</span>
        </div>
      </div>

      <div class="user-info-card" v-if="userInfo">
        <div class="card-decoration">
          <div class="deco-corner top-left"></div>
          <div class="deco-corner top-right"></div>
          <div class="deco-corner bottom-left"></div>
          <div class="deco-corner bottom-right"></div>
        </div>
        <div class="user-header">
          <div class="user-avatar">
            <span class="avatar-letter">{{ (userInfo.nickname || 'U').charAt(0) }}</span>
            <div class="avatar-ring"></div>
          </div>
          <div class="user-info">
            <div class="user-name-row">
              <span class="user-name">{{ userInfo.nickname || '未知用户' }}</span>
              <el-tag v-if="userInfo.isVerified || userInfo.status === 'verified'" type="success" size="small" class="verified-tag">
                已认证
              </el-tag>
            </div>
            <div class="user-meta">
              <span class="meta-text" v-if="userInfo.college">{{ userInfo.college }}</span>
              <span class="meta-dot" v-if="userInfo.college && userInfo.graduationYear">·</span>
              <span class="meta-text" v-if="userInfo.graduationYear">{{ userInfo.graduationYear }}届</span>
            </div>
          </div>
        </div>
        <div class="user-stats">
          <div class="stat-item">
            <span class="stat-value">{{ demandCount }}</span>
            <span class="stat-label">需求</span>
          </div>
          <div class="stat-divider"></div>
          <div class="stat-item">
            <span class="stat-value">{{ supplyCount }}</span>
            <span class="stat-label">供给</span>
          </div>
        </div>
      </div>

      <div class="filter-section">
        <div class="filter-tabs">
          <div 
            class="filter-tab" 
            :class="{ active: currentType === null }"
            @click="currentType = null"
          >
            全部
          </div>
          <div 
            class="filter-tab" 
            :class="{ active: currentType === 'demand' }"
            @click="currentType = 'demand'"
          >
            需求
          </div>
          <div 
            class="filter-tab" 
            :class="{ active: currentType === 'supply' }"
            @click="currentType = 'supply'"
          >
            供给
          </div>
        </div>
      </div>

      <div class="posts-section">
        <div v-if="loading" class="loading-block">
          <el-icon class="loading-icon"><Loading /></el-icon>
          <span class="loading-text">加载中...</span>
        </div>

        <div v-else-if="posts.length > 0" class="post-list">
          <PostCard 
            v-for="post in posts" 
            :key="post.id" 
            :post="post" 
            :showDelete="isCurrentUser"
            @deleted="handlePostDeleted"
          />
        </div>

        <el-empty v-else description="暂无发布内容" />

        <div class="pagination" v-if="total > pageSize">
          <el-pagination
            v-model:current-page="currentPage"
            :page-size="pageSize"
            :total="total"
            layout="prev, pager, next"
            @current-change="handlePageChange"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '../stores/user'
import api from '../api'
import PostCard from '../components/PostCard.vue'
import { Loading } from '@element-plus/icons-vue'

const route = useRoute()
const userStore = useUserStore()

const loading = ref(false)
const posts = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const currentType = ref(null)
const userInfo = ref(null)
const demandCount = ref(0)
const supplyCount = ref(0)

const userId = computed(() => route.params.id)

const isCurrentUser = computed(() => {
  return userStore.user?.id && String(userStore.user.id) === String(userId.value)
})

const pageTitle = computed(() => {
  if (userInfo.value) {
    return `${userInfo.value.nickname || '用户'}的帖子`
  }
  return '用户帖子'
})

const fetchUserInfo = async () => {
  if (!userId.value) return
  try {
    const res = await api.getUser(userId.value)
    userInfo.value = res
  } catch (error) {
  }
}

const fetchPosts = async () => {
  if (!userId.value) return
  
  loading.value = true
  try {
    const params = {
      page: currentPage.value - 1,
      size: pageSize.value
    }
    if (currentType.value) {
      params.type = currentType.value
    }
    
    const res = await api.getUserPosts(userId.value, params)
    posts.value = res.list || []
    total.value = res.total || 0
    
    if (!currentType.value) {
      demandCount.value = posts.value.filter(p => p.type === 'demand').length
      supplyCount.value = posts.value.filter(p => p.type === 'supply').length
    }
  } catch (error) {
  } finally {
    loading.value = false
  }
}

const handlePageChange = (page) => {
  currentPage.value = page
  fetchPosts()
}

const handlePostDeleted = (postId) => {
  posts.value = posts.value.filter(p => p.id !== postId)
  total.value--
  fetchPosts()
}

watch(currentType, () => {
  currentPage.value = 1
  fetchPosts()
})

watch(userId, () => {
  fetchUserInfo()
  fetchPosts()
})

onMounted(() => {
  fetchUserInfo()
  fetchPosts()
})
</script>

<style scoped>
.user-posts {
  padding-bottom: 60px;
}

.page-header {
  background-color: var(--bg-secondary);
  padding: 24px 0;
  margin: -80px -24px 24px;
  position: relative;
  border-bottom: 1px solid var(--border-color);
}

.header-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  display: flex;
  justify-content: space-between;
  padding: 0 24px;
}

.deco-line-left,
.deco-line-right {
  width: 80px;
  height: 4px;
  background: var(--gradient-gold);
}

.header-content {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.header-title {
  font-family: 'Noto Serif SC', serif;
  font-size: 28px;
  font-weight: 600;
  color: var(--text-primary);
  letter-spacing: 2px;
  margin: 0;
}

.header-sub {
  font-size: 12px;
  color: var(--text-muted);
  letter-spacing: 1px;
  margin-top: 4px;
}

.user-info-card {
  background: var(--bg-secondary);
  border-radius: var(--radius-lg);
  padding: 28px;
  position: relative;
  border: 1px solid var(--border-color);
  box-shadow: var(--shadow-sm);
  margin-bottom: 24px;
}

.card-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
}

.deco-corner {
  position: absolute;
  width: 20px;
  height: 20px;
  border-color: var(--gold);
  border-style: solid;
}

.deco-corner.top-left {
  top: 0;
  left: 0;
  border-width: 2px 0 0 2px;
  border-top-left-radius: var(--radius-lg);
}

.deco-corner.top-right {
  top: 0;
  right: 0;
  border-width: 2px 2px 0 0;
  border-top-right-radius: var(--radius-lg);
}

.deco-corner.bottom-left {
  bottom: 0;
  left: 0;
  border-width: 0 0 2px 2px;
  border-bottom-left-radius: var(--radius-lg);
}

.deco-corner.bottom-right {
  bottom: 0;
  right: 0;
  border-width: 0 2px 2px 0;
  border-bottom-right-radius: var(--radius-lg);
}

.user-header {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
}

.user-avatar {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  background: var(--gradient-hero);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}

.avatar-letter {
  font-family: 'Noto Serif SC', serif;
  font-size: 28px;
  color: #fff;
  font-weight: 600;
}

.avatar-ring {
  position: absolute;
  top: -4px;
  left: -4px;
  right: -4px;
  bottom: -4px;
  border: 2px solid var(--gold);
  border-radius: 50%;
  opacity: 0.4;
}

.user-info {
  flex: 1;
  margin-left: 20px;
  display: flex;
  flex-direction: column;
}

.user-name-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.user-name {
  font-family: 'Noto Serif SC', serif;
  font-size: 22px;
  font-weight: 600;
  color: var(--text-primary);
}

.verified-tag {
  font-size: 12px;
}

.user-meta {
  margin-top: 6px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.meta-text {
  font-size: 14px;
  color: var(--text-tertiary);
}

.meta-dot {
  color: var(--text-muted);
}

.user-stats {
  display: flex;
  align-items: center;
  padding-top: 20px;
  border-top: 1px solid var(--border-light);
}

.stat-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-value {
  font-family: 'Noto Serif SC', serif;
  font-size: 24px;
  font-weight: 600;
  color: var(--primary-color);
}

.stat-label {
  font-size: 13px;
  color: var(--text-tertiary);
  margin-top: 4px;
}

.stat-divider {
  width: 1px;
  height: 40px;
  background: var(--border-light);
}

.filter-section {
  margin-bottom: 24px;
}

.filter-tabs {
  display: flex;
  gap: 12px;
  background: var(--bg-secondary);
  padding: 8px;
  border-radius: var(--radius-md);
  border: 1px solid var(--border-color);
}

.filter-tab {
  padding: 10px 24px;
  border-radius: var(--radius-sm);
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  color: var(--text-secondary);
  transition: all 0.2s ease;
}

.filter-tab:hover {
  color: var(--primary-color);
  background: var(--bg-tertiary);
}

.filter-tab.active {
  background: var(--primary-color);
  color: #fff;
}

.posts-section {
  min-height: 300px;
}

.loading-block {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 0;
}

.loading-icon {
  font-size: 32px;
  color: var(--primary-color);
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.loading-text {
  margin-top: 12px;
  font-size: 14px;
  color: var(--text-muted);
}

.post-list {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}

@media (max-width: 992px) {
  .post-list {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .post-list {
    grid-template-columns: 1fr;
  }
  
  .filter-tabs {
    flex-wrap: wrap;
  }
  
  .filter-tab {
    flex: 1;
    text-align: center;
  }
}
</style>
