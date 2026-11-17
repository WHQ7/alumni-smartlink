<template>
  <div class="home page-container">
    <div class="container">
      <!-- 搜索栏 - 与匹配大厅对齐 -->
      <div class="simple-search">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索需求、供给、校友..."
          size="large"
          class="search-input"
          @keyup.enter="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-button type="primary" size="large" class="search-btn" @click="handleSearch">
          搜索
        </el-button>
      </div>
    </div>

    <!-- 未登录时的 Hero 区域 -->
    <div class="hero-section" v-if="!userStore.isLoggedIn">
      <div class="hero-decoration">
        <div class="deco-line"></div>
        <div class="deco-corner top-left"></div>
        <div class="deco-corner top-right"></div>
        <div class="deco-corner bottom-left"></div>
        <div class="deco-corner bottom-right"></div>
      </div>
      <div class="container">
        <div class="hero-content">
          <div class="hero-badge">
            <span class="badge-dot"></span>
            校友专属平台
          </div>
          <h1>连接校友，共创未来</h1>
          <p>在这里发现合作机会，分享资源，建立有价值的校友关系网络</p>
          <div class="hero-buttons">
            <el-button type="primary" size="large" class="hero-btn-primary" @click="$router.push('/register')">
              立即加入
            </el-button>
            <el-button size="large" class="hero-btn-secondary" @click="$router.push('/hall')">
              浏览大厅
            </el-button>
          </div>
          <div class="hero-stats">
            <div class="stat">
              <span class="stat-value">1000+</span>
              <span class="stat-label">活跃校友</span>
            </div>
            <div class="stat-divider"></div>
            <div class="stat">
              <span class="stat-value">500+</span>
              <span class="stat-label">成功对接</span>
            </div>
            <div class="stat-divider"></div>
            <div class="stat">
              <span class="stat-value">50+</span>
              <span class="stat-label">合作领域</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="container">
      <!-- 左右分栏布局 -->
      <div class="main-layout">
        <!-- 左侧边栏 - 分类筛选 -->
        <aside class="sidebar">
          <div class="filter-section">
            <div class="filter-header">
              <el-icon><Filter /></el-icon>
              <span>筛选</span>
            </div>
            
            <!-- 按类型筛选 -->
            <div class="filter-group">
              <div class="filter-title">按类型</div>
              <div class="filter-options">
                <div 
                  class="filter-option" 
                  :class="{ active: selectedType === 'all' }"
                  @click="selectedType = 'all'"
                >
                  <span class="option-icon all">全</span>
                  <span class="option-text">全部</span>
                </div>
                <div 
                  class="filter-option" 
                  :class="{ active: selectedType === 'demand' }"
                  @click="selectedType = 'demand'"
                >
                  <span class="option-icon demand">需</span>
                  <span class="option-text">需求</span>
                </div>
                <div 
                  class="filter-option" 
                  :class="{ active: selectedType === 'supply' }"
                  @click="selectedType = 'supply'"
                >
                  <span class="option-icon supply">供</span>
                  <span class="option-text">供给</span>
                </div>
              </div>
            </div>

            <!-- 按类别筛选 -->
            <div class="filter-group">
              <div class="filter-title">按类别</div>
              <div class="filter-options">
                <div 
                  v-for="category in categories" 
                  :key="category.id"
                  class="filter-option"
                  :class="{ active: selectedCategory === category.id }"
                  @click="selectedCategory = selectedCategory === category.id ? null : category.id"
                >
                  <el-icon class="option-icon"><component :is="getIconComponent(category.icon)" /></el-icon>
                  <span class="option-text">{{ category.name }}</span>
                </div>
              </div>
            </div>
          </div>

          <!-- 快捷入口 -->
          <div class="quick-links">
            <div class="quick-link" @click="$router.push('/hall?type=demand')">
              <el-icon><Search /></el-icon>
              <span>浏览需求</span>
            </div>
            <div class="quick-link" @click="$router.push('/hall?type=supply')">
              <el-icon><Goods /></el-icon>
              <span>浏览供给</span>
            </div>
            <div class="quick-link" @click="$router.push('/smart-match')">
              <el-icon><MagicStick /></el-icon>
              <span>智能匹配</span>
            </div>
            <div class="quick-link" @click="$router.push('/community')">
              <el-icon><UserFilled /></el-icon>
              <span>校友圈</span>
            </div>
          </div>
        </aside>

        <!-- 右侧主内容区 -->
        <main class="main-content">
          <!-- 登录后的欢迎卡片 -->
          <div class="welcome-card" v-if="userStore.isLoggedIn">
            <div class="welcome-decoration">
              <div class="deco-line"></div>
            </div>
            <div class="welcome-content">
              <div class="welcome-left">
                <div class="user-avatar">
                  <span class="avatar-letter">{{ userStore.user?.nickname?.charAt(0) || 'A' }}</span>
                  <div class="avatar-ring"></div>
                </div>
                <div class="welcome-text">
                  <span class="greeting">{{ greetingText }}</span>
                  <h1>{{ userStore.user?.nickname || '校友' }}</h1>
                </div>
              </div>
              <div class="welcome-actions">
                <el-button type="primary" class="action-btn" @click="$router.push('/publish?type=demand')">
                  <el-icon class="btn-icon"><Edit /></el-icon>
                  发布需求
                </el-button>
                <el-button class="action-btn action-btn-outline" @click="$router.push('/publish?type=supply')">
                  <el-icon class="btn-icon"><Upload /></el-icon>
                  发布供给
                </el-button>
              </div>
            </div>
            <div class="welcome-stats">
              <div class="stat-item" @click="goToMyPosts('demand')">
                <span class="stat-number">{{ myPostsCount.demand }}</span>
                <span class="stat-label">我的需求</span>
                <span class="stat-indicator demand"></span>
              </div>
              <div class="stat-item" @click="goToMyPosts('supply')">
                <span class="stat-number">{{ myPostsCount.supply }}</span>
                <span class="stat-label">我的供给</span>
                <span class="stat-indicator supply"></span>
              </div>
              <div class="stat-item" @click="$router.push('/messages')">
                <span class="stat-number">{{ friendsCount }}</span>
                <span class="stat-label">好友数目</span>
                <span class="stat-indicator match"></span>
              </div>
            </div>
          </div>

          <!-- 最新发布 -->
          <div class="section">
            <div class="section-header">
              <div class="section-title">
                <div class="title-line"></div>
                <h2>最新发布</h2>
              </div>
              <el-button text class="more-btn" @click="$router.push('/hall')">
                查看更多
                <el-icon><ArrowRight /></el-icon>
              </el-button>
            </div>
            <div class="post-list">
              <PostCard v-for="post in filteredPosts" :key="post.id" :post="post" />
            </div>
            <el-empty v-if="filteredPosts.length === 0" description="暂无发布内容" />
          </div>

          <!-- 热门类别 -->
          <div class="section">
            <div class="section-header">
              <div class="section-title">
                <div class="title-line"></div>
                <h2>热门类别</h2>
              </div>
            </div>
            <div class="category-grid">
              <div 
                class="category-card" 
                v-for="category in categories" 
                :key="category.id"
                @click="$router.push(`/hall?category=${category.id}`)"
              >
                <span class="category-icon">
                  <el-icon :size="28"><component :is="getIconComponent(category.icon)" /></el-icon>
                </span>
                <span class="category-name">{{ category.name }}</span>
              </div>
            </div>
          </div>
        </main>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import api from '../api'
import PostCard from '../components/PostCard.vue'
import { 
  Box, Briefcase, Coin, Collection, Connection, 
  Promotion, Refresh, User, Monitor, ChatDotRound,
  Reading, Money, More, Edit, Upload, Search, Goods, ArrowRight,
  Filter, MagicStick, UserFilled
} from '@element-plus/icons-vue'

const userStore = useUserStore()
const router = useRouter()
const latestPosts = ref([])
const categories = ref([])
const searchKeyword = ref('')
const selectedType = ref('all')
const selectedCategory = ref(null)

const myPostsCount = ref({
  demand: 0,
  supply: 0,
  match: 0
})

const friendsCount = ref(0)

const greetingText = computed(() => {
  const hour = new Date().getHours()
  if (hour < 12) return '上午好'
  if (hour < 18) return '下午好'
  return '晚上好'
})

// 根据筛选条件过滤帖子
const filteredPosts = computed(() => {
  let posts = latestPosts.value
  
  if (selectedType.value !== 'all') {
    posts = posts.filter(p => p.type === selectedType.value)
  }
  
  if (selectedCategory.value) {
    posts = posts.filter(p => p.categoryId === selectedCategory.value)
  }
  
  return posts
})

const iconMap = {
  Promotion,
  Briefcase,
  Connection,
  Refresh,
  Box,
  Coin,
  User,
  Collection,
  Monitor,
  ChatDotRound,
  Reading,
  Money,
  More,
  tech: Monitor,
  job: Briefcase,
  project: Connection,
  resource: Box,
  consult: ChatDotRound,
  education: Reading,
  invest: Money,
  other: More
}

const getIconComponent = (iconName) => {
  return iconMap[iconName] || Collection
}

const goToMyPosts = (type) => {
  if (userStore.user?.id) {
    router.push(`/user/${userStore.user.id}/posts?type=${type}`)
  }
}

const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push(`/hall?keyword=${encodeURIComponent(searchKeyword.value.trim())}`)
  }
}

watch(selectedCategory, async (newCategory) => {
  if (newCategory) {
    const categoryName = categories.value.find(c => c.id === newCategory)?.name
    if (categoryName) {
      try {
        const postsRes = await api.getPosts({ 
          category: categoryName,
          page: 0, 
          size: 6 
        })
        latestPosts.value = postsRes.list || []
      } catch (error) {
      }
    }
  } else {
    fetchData()
  }
})

const fetchData = async () => {
  try {
    const [postsRes, categoriesRes] = await Promise.all([
      api.getPosts({ page: 0, size: 6 }),
      api.getCategories()
    ])
    latestPosts.value = postsRes.list || []
    categories.value = categoriesRes || []
    
    if (userStore.isLoggedIn && userStore.user?.id) {
      try {
        const myPostsRes = await api.getMyPosts()
        const myPosts = myPostsRes.list || []
        myPostsCount.value = {
          demand: myPosts.filter(p => p.type === 'demand').length,
          supply: myPosts.filter(p => p.type === 'supply').length,
          match: 0
        }
      } catch (e) {
      }
      
      try {
        const contacts = await api.getContacts()
        friendsCount.value = contacts?.length || 0
      } catch (e) {
      }
    }
  } catch (error) {
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.home {
  padding-bottom: 60px;
}

/* ==================== 搜索栏 - 与匹配大厅统一 ==================== */
.simple-search {
  display: flex;
  gap: 12px;
  max-width: 700px;
  padding: 16px 0;
  margin-bottom: 0;
}

.search-input {
  flex: 1;
}

.search-input :deep(.el-input__wrapper) {
  border-radius: var(--radius-md);
  box-shadow: 0 0 0 1px var(--border-color) inset;
  padding-left: 12px;
}

.search-input :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px var(--primary-color) inset;
}

.search-input :deep(.el-input__inner) {
  font-size: 15px;
}

.search-btn {
  background: var(--primary-color) !important;
  border-color: var(--primary-color) !important;
  padding: 0 32px;
  font-size: 15px;
  font-weight: 500;
  border-radius: var(--radius-md);
}

.search-btn:hover {
  background: var(--primary-light) !important;
  border-color: var(--primary-light) !important;
}

/* ==================== Hero Section ==================== */
.hero-section {
  position: relative;
  padding: 80px 0 60px;
  margin: 0 -24px 30px;
  background: var(--gradient-hero);
  overflow: hidden;
}

.hero-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
}

.deco-line {
  position: absolute;
  top: 24px;
  left: 24px;
  right: 24px;
  bottom: 24px;
  border: 1px solid rgba(184, 134, 11, 0.2);
  border-radius: var(--radius-lg);
}

.deco-corner {
  position: absolute;
  width: 24px;
  height: 24px;
  border-color: var(--gold);
  border-style: solid;
}

.deco-corner.top-left {
  top: 16px;
  left: 16px;
  border-width: 2px 0 0 2px;
}

.deco-corner.top-right {
  top: 16px;
  right: 16px;
  border-width: 2px 2px 0 0;
}

.deco-corner.bottom-left {
  bottom: 16px;
  left: 16px;
  border-width: 0 0 2px 2px;
}

.deco-corner.bottom-right {
  bottom: 16px;
  right: 16px;
  border-width: 0 2px 2px 0;
}

.hero-content {
  position: relative;
  z-index: 1;
  text-align: center;
  color: #fff;
}

.hero-badge {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 8px 20px;
  background: rgba(255, 255, 255, 0.08);
  backdrop-filter: blur(10px);
  border-radius: var(--radius-full);
  font-size: 13px;
  font-weight: 500;
  margin-bottom: 28px;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.badge-dot {
  width: 6px;
  height: 6px;
  background: var(--gold);
  border-radius: 50%;
}

.hero-content h1 {
  font-family: 'Noto Serif SC', 'Source Han Serif SC', Georgia, serif;
  font-size: 42px;
  font-weight: 700;
  margin-bottom: 16px;
  letter-spacing: 2px;
}

.hero-content p {
  font-size: 17px;
  opacity: 0.85;
  margin-bottom: 32px;
  max-width: 480px;
  margin-left: auto;
  margin-right: auto;
  line-height: 1.6;
}

.hero-buttons {
  display: flex;
  gap: 16px;
  justify-content: center;
  margin-bottom: 40px;
}

.hero-btn-primary {
  background: var(--gold) !important;
  border-color: var(--gold) !important;
  color: #fff !important;
  height: 46px;
  padding: 0 28px;
  font-size: 15px;
  font-weight: 600;
  border-radius: var(--radius-md);
  transition: all 0.2s ease;
}

.hero-btn-primary:hover {
  background: var(--gold-light) !important;
  border-color: var(--gold-light) !important;
  transform: translateY(-2px);
  box-shadow: var(--shadow-gold);
}

.hero-btn-secondary {
  background: transparent !important;
  color: #fff !important;
  border: 1px solid rgba(255, 255, 255, 0.3);
  height: 46px;
  padding: 0 28px;
  font-size: 15px;
  font-weight: 500;
  border-radius: var(--radius-md);
  transition: all 0.2s ease;
}

.hero-btn-secondary:hover {
  background: rgba(255, 255, 255, 0.1) !important;
  border-color: rgba(255, 255, 255, 0.5);
}

.hero-stats {
  display: flex;
  gap: 40px;
  justify-content: center;
}

.stat {
  text-align: center;
}

.stat-value {
  display: block;
  font-family: 'Noto Serif SC', serif;
  font-size: 32px;
  font-weight: 700;
  margin-bottom: 4px;
  color: var(--gold);
}

.stat-label {
  font-size: 13px;
  opacity: 0.7;
}

.stat-divider {
  width: 1px;
  height: 40px;
  background: rgba(255, 255, 255, 0.15);
  align-self: center;
}

/* ==================== 主布局 - 左右分栏 ==================== */
.main-layout {
  display: grid;
  grid-template-columns: 240px 1fr;
  gap: 24px;
  margin-top: 24px;
}

/* ==================== 左侧边栏 ==================== */
.sidebar {
  position: sticky;
  top: 90px;
  height: fit-content;
}

.filter-section {
  background: var(--bg-secondary);
  border-radius: var(--radius-lg);
  border: 1px solid var(--border-color);
  overflow: hidden;
  margin-bottom: 16px;
}

.filter-header {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 16px 20px;
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  border-bottom: 1px solid var(--border-color);
}

.filter-group {
  padding: 16px 20px;
  border-bottom: 1px solid var(--border-light);
}

.filter-group:last-child {
  border-bottom: none;
}

.filter-title {
  font-size: 13px;
  font-weight: 500;
  color: var(--text-secondary);
  margin-bottom: 12px;
}

.filter-options {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.filter-option {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all 0.2s ease;
}

.filter-option:hover {
  background: var(--bg-tertiary);
}

.filter-option.active {
  background: var(--primary-surface);
}

.filter-option.active .option-text {
  color: var(--primary-color);
  font-weight: 500;
}

.option-icon {
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--radius-sm);
  font-size: 12px;
  font-weight: 600;
  flex-shrink: 0;
}

.option-icon.all {
  background: linear-gradient(135deg, #E8EEF4 0%, #C5D1E0 100%);
  color: var(--primary-color);
}

.option-icon.demand {
  background: linear-gradient(135deg, #EFF6FF 0%, #DBEAFE 100%);
  color: #1D4ED8;
}

.option-icon.supply {
  background: linear-gradient(135deg, #ECFDF5 0%, #D1FAE5 100%);
  color: #166534;
}

.filter-option .option-icon {
  background: var(--bg-tertiary);
  color: var(--text-secondary);
  font-size: 14px;
}

.filter-option.active .option-icon {
  background: var(--primary-color);
  color: #fff;
}

.option-text {
  font-size: 14px;
  color: var(--text-primary);
}

/* 快捷入口 */
.quick-links {
  background: var(--bg-secondary);
  border-radius: var(--radius-lg);
  border: 1px solid var(--border-color);
  overflow: hidden;
}

.quick-link {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 20px;
  cursor: pointer;
  transition: all 0.2s ease;
  border-bottom: 1px solid var(--border-light);
}

.quick-link:last-child {
  border-bottom: none;
}

.quick-link:hover {
  background: var(--primary-surface);
}

.quick-link:hover .el-icon {
  color: var(--primary-color);
}

.quick-link .el-icon {
  font-size: 18px;
  color: var(--text-secondary);
  transition: color 0.2s ease;
}

.quick-link span {
  font-size: 14px;
  color: var(--text-primary);
}

/* ==================== 右侧主内容区 ==================== */
.main-content {
  min-width: 0;
}

/* ==================== Welcome Card ==================== */
.welcome-card {
  position: relative;
  background: var(--gradient-hero);
  border-radius: var(--radius-lg);
  padding: 28px 32px;
  margin-bottom: 24px;
  overflow: hidden;
}

.welcome-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
}

.welcome-decoration .deco-line {
  position: absolute;
  top: 14px;
  left: 14px;
  right: 14px;
  bottom: 14px;
  border: 1px solid rgba(184, 134, 11, 0.2);
  border-radius: var(--radius-md);
}

.welcome-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  position: relative;
  z-index: 1;
  margin-bottom: 24px;
}

.welcome-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-avatar {
  position: relative;
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;
}

.avatar-letter {
  font-family: 'Noto Serif SC', serif;
  font-size: 24px;
  font-weight: 600;
  color: #fff;
}

.avatar-ring {
  position: absolute;
  top: -3px;
  left: -3px;
  right: -3px;
  bottom: -3px;
  border: 2px solid var(--gold);
  border-radius: 50%;
}

.welcome-text {
  display: flex;
  flex-direction: column;
}

.greeting {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.6);
  margin-bottom: 2px;
}

.welcome-text h1 {
  font-family: 'Noto Serif SC', serif;
  font-size: 22px;
  color: #fff;
  font-weight: 600;
}

.welcome-actions {
  display: flex;
  gap: 10px;
}

.action-btn {
  height: 40px;
  padding: 0 20px;
  font-weight: 500;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  gap: 6px;
}

.action-btn.btn-icon {
  font-size: 15px;
}

.action-btn.el-button--primary {
  background: var(--gold) !important;
  border-color: var(--gold) !important;
  color: #fff !important;
}

.action-btn.el-button--primary:hover {
  background: var(--gold-light) !important;
  border-color: var(--gold-light) !important;
}

.action-btn-outline {
  background: rgba(255, 255, 255, 0.1) !important;
  border: 1px solid rgba(255, 255, 255, 0.2) !important;
  color: #fff !important;
}

.action-btn-outline:hover {
  background: rgba(255, 255, 255, 0.15) !important;
  border-color: rgba(255, 255, 255, 0.3) !important;
}

.welcome-stats {
  display: flex;
  background: rgba(255, 255, 255, 0.06);
  border-radius: var(--radius-md);
  padding: 16px 20px;
  border: 1px solid rgba(255, 255, 255, 0.08);
  position: relative;
  z-index: 1;
}

.stat-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
  cursor: pointer;
  transition: all 0.2s ease;
}

.stat-item:hover {
  opacity: 0.85;
}

.stat-number {
  font-family: 'Noto Serif SC', serif;
  font-size: 28px;
  font-weight: 700;
  color: #fff;
  margin-bottom: 2px;
}

.stat-label {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
}

.stat-indicator {
  position: absolute;
  bottom: -6px;
  left: 50%;
  transform: translateX(-50%);
  width: 18px;
  height: 3px;
  border-radius: 2px;
}

.stat-indicator.demand { background: #60A5FA; }
.stat-indicator.supply { background: #34D399; }
.stat-indicator.match { background: var(--gold); }

/* ==================== Section ==================== */
.section {
  margin-bottom: 32px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 16px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 10px;
}

.title-line {
  width: 4px;
  height: 22px;
  background: var(--gold);
  border-radius: 2px;
}

.section-title h2 {
  font-family: 'Noto Serif SC', serif;
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
}

.more-btn {
  color: var(--text-secondary) !important;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
}

.more-btn:hover {
  color: var(--primary-color) !important;
}

.post-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

/* ==================== Category Grid ==================== */
.category-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
  gap: 12px;
}

.category-card {
  background: var(--bg-secondary);
  border-radius: var(--radius-md);
  padding: 20px 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  transition: all 0.2s ease;
  border: 1px solid var(--border-color);
}

.category-card:hover {
  transform: translateY(-3px);
  box-shadow: var(--shadow-md);
  border-color: var(--primary-light);
}

.category-card:hover .category-icon {
  color: var(--primary-color);
}

.category-icon {
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--primary-surface);
  border-radius: var(--radius-md);
  color: var(--primary-color);
  transition: all 0.2s ease;
}

.category-name {
  font-size: 13px;
  color: var(--text-primary);
  font-weight: 500;
}

/* ==================== 响应式 ==================== */
@media (max-width: 1200px) {
  .main-layout {
    grid-template-columns: 200px 1fr;
  }
}

@media (max-width: 992px) {
  .main-layout {
    grid-template-columns: 1fr;
  }
  
  .sidebar {
    position: static;
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 16px;
  }
  
  .filter-section,
  .quick-links {
    margin-bottom: 0;
  }
}

@media (max-width: 768px) {
  .hero-section {
    padding: 50px 0 40px;
  }
  
  .hero-content h1 {
    font-size: 28px;
  }
  
  .hero-content p {
    font-size: 15px;
  }
  
  .hero-buttons {
    flex-direction: column;
    align-items: center;
  }
  
  .hero-stats {
    gap: 24px;
  }
  
  .stat-value {
    font-size: 24px;
  }
  
  .sidebar {
    grid-template-columns: 1fr;
  }
  
  .post-list {
    grid-template-columns: 1fr;
  }
  
  .welcome-content {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .welcome-actions {
    width: 100%;
  }
  
  .action-btn {
    flex: 1;
    justify-content: center;
  }
}
</style>