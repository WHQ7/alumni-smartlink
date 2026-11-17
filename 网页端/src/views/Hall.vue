<template>
  <div class="hall page-container" ref="hallContainer" @scroll="handleScroll">
    <div class="container">
      <!-- 下拉刷新提示 -->
      <div class="refresh-tip" :class="{ visible: isRefreshing }">
        <el-icon class="refresh-icon" :class="{ rotating: isRefreshing }"><Refresh /></el-icon>
        <span>{{ isRefreshing ? '刷新中...' : '下拉刷新' }}</span>
      </div>
      
      <!-- 搜索框 -->
      <div class="simple-search">
        <el-input
          v-model="filters.keyword"
          placeholder="搜索职位、公司或关键词..."
          class="search-input"
          size="large"
          clearable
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

      <!-- 标签切换 -->
      <div class="tabs-wrapper">
        <div class="tabs">
          <button 
            class="tab" 
            :class="{ active: activeTab === 'demand' }"
            @click="activeTab = 'demand'"
          >
            <span class="tab-text">需求大厅</span>
            <span class="tab-count" v-if="activeTab === 'demand'">{{ total }}</span>
          </button>
          <button 
            class="tab" 
            :class="{ active: activeTab === 'supply' }"
            @click="activeTab = 'supply'"
          >
            <span class="tab-text">供给大厅</span>
            <span class="tab-count" v-if="activeTab === 'supply'">{{ total }}</span>
          </button>
        </div>
      </div>
      
      <!-- 横向标签式筛选区域 -->
      <div class="advanced-filter">
        <!-- 类别筛选 -->
        <div class="filter-row">
          <div class="filter-label">按类别筛选</div>
          <div class="filter-options">
            <span 
              class="filter-tag"
              :class="{ active: filters.category === '' }"
              @click="selectFilter('category', '')"
            >
              不限
            </span>
            <span 
              v-for="(cat, index) in displayedCategories" 
              :key="cat.id"
              class="filter-tag"
              :class="{ active: filters.category === cat.name }"
              @click="selectFilter('category', cat.id)"
            >
              {{ cat.name }}
            </span>
            <span 
              v-if="categories.length > categoryDisplayLimit"
              class="filter-more"
              @click="toggleExpand('category')"
            >
              {{ expandedFilters.category ? '收起' : `更多专业` }}
              <el-icon class="more-icon">
                <component :is="expandedFilters.category ? 'ArrowUp' : 'ArrowDown'" />
              </el-icon>
            </span>
          </div>
        </div>

        <!-- 学院筛选 -->
        <div class="filter-row">
          <div class="filter-label">所属学院</div>
          <div class="filter-options">
            <span 
              class="filter-tag"
              :class="{ active: filters.college === '' }"
              @click="selectFilter('college', '')"
            >
              不限
            </span>
            <span 
              v-for="(college, index) in displayedColleges" 
              :key="college"
              class="filter-tag"
              :class="{ active: filters.college === college }"
              @click="selectFilter('college', college)"
            >
              {{ college }}
            </span>
            <span 
              v-if="colleges.length > collegeDisplayLimit"
              class="filter-more"
              @click="toggleExpand('college')"
            >
              {{ expandedFilters.college ? '收起' : `更多学院` }}
              <el-icon class="more-icon">
                <component :is="expandedFilters.college ? 'ArrowUp' : 'ArrowDown'" />
              </el-icon>
            </span>
          </div>
        </div>

        <!-- 地区筛选 -->
        <div class="filter-row">
          <div class="filter-label">工作地区</div>
          <div class="filter-options">
            <span 
              class="filter-tag"
              :class="{ active: filters.location === '' }"
              @click="selectFilter('location', '')"
            >
              不限
            </span>
            <span 
              v-for="(loc, index) in displayedLocations" 
              :key="loc"
              class="filter-tag"
              :class="{ active: filters.location === loc }"
              @click="selectFilter('location', loc)"
            >
              {{ loc }}
            </span>
            <span 
              v-if="locations.length > locationDisplayLimit"
              class="filter-more"
              @click="toggleExpand('location')"
            >
              {{ expandedFilters.location ? '收起' : `更多城市` }}
              <el-icon class="more-icon">
                <component :is="expandedFilters.location ? 'ArrowUp' : 'ArrowDown'" />
              </el-icon>
            </span>
          </div>
        </div>

        <!-- 其他筛选 -->
        <div class="filter-row">
          <div class="filter-label">其他筛选</div>
          <div class="filter-options filter-dropdowns">
            <el-select 
              v-model="filters.year" 
              placeholder="毕业年份" 
              clearable 
              size="small"
              class="mini-select"
              @change="handleFilterChange"
            >
              <el-option label="不限" value="" />
              <el-option v-for="year in years" :key="year" :label="`${year}届`" :value="year" />
            </el-select>
            
            <el-select 
              v-model="filters.sort" 
              placeholder="排序方式" 
              size="small"
              class="mini-select"
              @change="handleFilterChange"
            >
              <el-option label="最新发布" value="newest" />
              <el-option label="最早发布" value="oldest" />
            </el-select>
          </div>
        </div>

        <!-- 已选条件栏 -->
        <div class="selected-filters" v-if="hasActiveFilters">
          <div class="selected-label">已选条件</div>
          <div class="selected-tags">
            <span 
              v-for="(value, key) in activeFilters" 
              :key="key"
              class="selected-tag"
            >
              {{ getFilterLabel(key, value) }}
              <el-icon class="remove-icon" @click="clearFilter(key)">
                <Close />
              </el-icon>
            </span>
          </div>
          <button class="clear-all-btn" @click="clearAllFilters">
            清空筛选
          </button>
        </div>
      </div>
      
      <!-- 内容列表 -->
      <div class="post-list" v-loading="loading">
        <PostCard v-for="post in posts" :key="post.id" :post="post" />
      </div>
      
      <el-empty v-if="posts.length === 0 && !loading" description="暂无内容">
        <el-button type="primary" @click="$router.push('/publish')">发布第一条</el-button>
      </el-empty>
      
      <!-- 上拉加载更多 -->
      <div class="load-more-wrapper" v-if="posts.length > 0">
        <div class="load-more" v-if="hasMore" @click="loadMore">
          <el-icon v-if="loadingMore" class="loading-icon"><Loading /></el-icon>
          <span>{{ loadingMore ? '加载中...' : '上拉加载更多' }}</span>
        </div>
        <div class="no-more" v-else>
          <span>没有更多了</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { Search, ArrowDown, ArrowUp, Close, Refresh, Loading } from '@element-plus/icons-vue'
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import api from '../api'
import PostCard from '../components/PostCard.vue'

const route = useRoute()
const router = useRouter()

const hallContainer = ref(null)
const activeTab = ref('demand')
const posts = ref([])
const categories = ref([])
const colleges = ref([])
const locations = ref([])
const loading = ref(false)
const loadingMore = ref(false)
const isRefreshing = ref(false)
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)
const hasMore = ref(true)
const scrollTop = ref(0)
let startY = 0
let isPulling = false

const filters = reactive({
  category: '',
  college: '',
  location: '',
  year: '',
  keyword: '',
  sort: 'newest'
})

const expandedFilters = reactive({
  category: false,
  college: false,
  location: false
})

const categoryDisplayLimit = ref(8)
const collegeDisplayLimit = ref(8)
const locationDisplayLimit = ref(10)

const displayedCategories = computed(() => {
  if (expandedFilters.category) {
    return categories.value
  }
  return categories.value.slice(0, categoryDisplayLimit.value)
})

const displayedColleges = computed(() => {
  if (expandedFilters.college) {
    return colleges.value
  }
  return colleges.value.slice(0, collegeDisplayLimit.value)
})

const displayedLocations = computed(() => {
  if (expandedFilters.location) {
    return locations.value
  }
  return locations.value.slice(0, locationDisplayLimit.value)
})

const activeFilters = computed(() => {
  const result = {}
  if (filters.category) result.category = filters.category
  if (filters.college) result.college = filters.college
  if (filters.location) result.location = filters.location
  if (filters.year) result.year = filters.year
  return result
})

const hasActiveFilters = computed(() => {
  return Object.keys(activeFilters.value).length > 0
})

const toggleExpand = (filterType) => {
  expandedFilters[filterType] = !expandedFilters[filterType]
}

const selectFilter = (type, value) => {
  if (type === 'category' && value) {
    const category = categories.value.find(c => c.id === value)
    filters[type] = category ? category.name : value
  } else {
    filters[type] = value
  }
  handleFilterChange()
}

const handleFilterChange = () => {
  currentPage.value = 1
  hasMore.value = true
  fetchPosts()
}

const clearFilter = (key) => {
  filters[key] = ''
  handleFilterChange()
}

const clearAllFilters = () => {
  Object.keys(filters).forEach(key => {
    if (key !== 'sort' && key !== 'keyword') {
      filters[key] = ''
    }
  })
  handleFilterChange()
}

const getFilterLabel = (key, value) => {
  const labels = {
    category: '类别',
    college: '学院',
    location: '地区',
    year: '年份'
  }
  
  let displayValue = value
  
  if (key === 'year') {
    displayValue = `${value}届`
  }
  
  return `${labels[key]}: ${displayValue}`
}

const currentYear = new Date().getFullYear()
const years = computed(() => {
  return Array.from({ length: 20 }, (_, i) => currentYear - i)
})

const fetchCategories = async () => {
  try {
    const res = await api.getCategories()
    categories.value = res
  } catch (error) {
  }
}

const fetchColleges = async () => {
  try {
    const res = await api.getColleges()
    colleges.value = res
  } catch (error) {
  }
}

const fetchLocations = async () => {
  try {
    const res = await api.getLocations()
    locations.value = res
  } catch (error) {
  }
}

const handleSearch = () => {
  currentPage.value = 1
  // 更新 URL 参数
  const query = {}
  if (filters.keyword) {
    query.keyword = filters.keyword
  }
  router.replace({ query })
  fetchPosts()
}

const fetchPosts = async (append = false) => {
  if (append) {
    loadingMore.value = true
  } else {
    loading.value = true
  }
  try {
    const params = {
      type: activeTab.value,
      page: currentPage.value - 1,
      size: pageSize.value
    }
    if (filters.category) params.category = filters.category
    if (filters.college) params.college = filters.college
    if (filters.location) params.location = filters.location
    if (filters.year) params.year = filters.year
    if (filters.keyword) params.keyword = filters.keyword
    if (filters.sort) params.sort = filters.sort
    
    const res = await api.getPosts(params)
    
    const newPosts = res.list || res.content || []
    if (append) {
      posts.value = [...posts.value, ...newPosts]
    } else {
      posts.value = newPosts
    }
    total.value = res.total ?? res.totalElements ?? 0
    
    hasMore.value = posts.value.length < total.value
  } catch (error) {
    if (!append) {
      posts.value = []
    }
  } finally {
    loading.value = false
    loadingMore.value = false
    isRefreshing.value = false
  }
}

const handleRefresh = async () => {
  isRefreshing.value = true
  currentPage.value = 1
  await fetchPosts(false)
}

const loadMore = async () => {
  if (loadingMore.value || !hasMore.value) return
  currentPage.value++
  await fetchPosts(true)
}

const handleScroll = (e) => {
  const target = e.target
  scrollTop.value = target.scrollTop
  
  if (target.scrollTop === 0 && !isRefreshing.value && !loading.value) {
    isRefreshing.value = true
    setTimeout(() => {
      handleRefresh()
    }, 300)
  }
  
  const scrollHeight = target.scrollHeight
  const clientHeight = target.clientHeight
  const scrollBottom = scrollHeight - clientHeight - scrollTop.value
  
  if (scrollBottom < 100 && !loadingMore.value && hasMore.value && !loading.value) {
    loadMore()
  }
}

watch(activeTab, () => {
  currentPage.value = 1
  hasMore.value = true
  fetchPosts()
})

onMounted(() => {
  // 从 URL 读取搜索关键词
  if (route.query.keyword) {
    filters.keyword = decodeURIComponent(route.query.keyword)
  }
  
  fetchCategories()
  fetchColleges()
  fetchLocations()
  fetchPosts()
})
</script>

<style scoped>
.hall {
  padding-bottom: 60px;
  overflow-y: auto;
  height: calc(100vh - 60px);
}

.refresh-tip {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 12px 0;
  color: var(--text-secondary);
  font-size: 14px;
  opacity: 0;
  transform: translateY(-20px);
  transition: all 0.3s ease;
}

.refresh-tip.visible {
  opacity: 1;
  transform: translateY(0);
}

.refresh-icon {
  font-size: 16px;
}

.refresh-icon.rotating {
  animation: rotate 1s linear infinite;
}

@keyframes rotate {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

/* ==================== 简洁搜索框 ==================== */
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
  transition: all var(--transition-normal);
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
  transition: all var(--transition-normal);
}

.search-btn:hover {
  background: var(--primary-light) !important;
  border-color: var(--primary-light) !important;
}

/* ==================== 标签切换 ==================== */
.tabs-wrapper {
  margin-bottom: 24px;
}

.tabs {
  display: flex;
  gap: 12px;
  background: var(--bg-secondary);
  padding: 6px;
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-color);
  width: fit-content;
}

.tab {
  position: relative;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 24px;
  border: none;
  background: transparent;
  border-radius: var(--radius-md);
  font-size: 15px;
  font-weight: 500;
  color: var(--text-secondary);
  cursor: pointer;
  transition: all var(--transition-normal);
}

.tab:hover {
  color: var(--primary-color);
  background: var(--bg-tertiary);
}

.tab.active {
  background: var(--primary-color);
  color: #fff;
  box-shadow: var(--shadow-primary);
}

.tab.active::after {
  content: '';
  position: absolute;
  bottom: -6px;
  left: 50%;
  transform: translateX(-50%);
  width: 20px;
  height: 2px;
  background: var(--gold);
  border-radius: 1px;
}

.tab-text {
  font-size: 15px;
}

.tab-count {
  background: rgba(255, 255, 255, 0.2);
  padding: 2px 8px;
  border-radius: var(--radius-sm);
  font-size: 12px;
}

/* ==================== 横向标签式筛选区域 ==================== */
.advanced-filter {
  background: var(--bg-secondary);
  border-radius: var(--radius-lg);
  padding: 24px 28px;
  margin-bottom: 28px;
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-color);
}

.advanced-filter .filter-row {
  display: flex;
  align-items: flex-start;
  padding: 16px 0;
  border-bottom: 1px solid var(--border-light);
  gap: 20px;
}

.advanced-filter .filter-row:last-of-type {
  border-bottom: none;
  padding-bottom: 0;
}

.advanced-filter .filter-row:first-of-type {
  padding-top: 0;
}

.filter-label {
  flex-shrink: 0;
  width: 100px;
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
  line-height: 32px;
}

.filter-options {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  align-items: center;
  flex: 1;
}

.filter-tag {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 6px 18px;
  background: var(--bg-tertiary);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-full);
  font-size: 13px;
  color: var(--text-secondary);
  cursor: pointer;
  transition: all var(--transition-normal);
  white-space: nowrap;
  user-select: none;
}

.filter-tag:hover {
  border-color: var(--primary-color);
  color: var(--primary-color);
  background: var(--primary-surface);
  transform: translateY(-1px);
}

.filter-tag.active {
  background: var(--primary-color);
  border-color: var(--primary-color);
  color: #fff;
  box-shadow: var(--shadow-primary);
}

.filter-more {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 6px 16px;
  background: transparent;
  border: 1px dashed var(--primary-color);
  border-radius: var(--radius-full);
  font-size: 13px;
  color: var(--primary-color);
  cursor: pointer;
  transition: all var(--transition-normal);
  white-space: nowrap;
}

.filter-more:hover {
  background: var(--primary-surface);
  border-style: solid;
  transform: translateX(2px);
}

.more-icon {
  font-size: 12px;
  transition: transform var(--transition-normal);
}

.filter-dropdowns {
  gap: 12px;
}

.mini-select {
  width: 140px;
}

.mini-select :deep(.el-input__wrapper) {
  border-radius: var(--radius-full);
  box-shadow: none;
  border: 1px solid var(--border-color);
  background: var(--bg-tertiary);
}

.mini-select :deep(.el-input__wrapper:hover) {
  border-color: var(--primary-color);
}

/* ==================== 已选条件栏 ==================== */
.selected-filters {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid var(--border-color);
  flex-wrap: wrap;
}

.selected-label {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
  flex-shrink: 0;
}

.selected-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  flex: 1;
}

.selected-tag {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  background: var(--gold-surface);
  border: 1px solid var(--gold);
  border-radius: var(--radius-full);
  font-size: 12px;
  color: var(--gold-dark);
  animation: slideIn 0.3s ease;
}

@keyframes slideIn {
  from {
    opacity: 0;
    transform: scale(0.9);
  }
  to {
    opacity: 1;
    transform: scale(1);
  }
}

.remove-icon {
  cursor: pointer;
  font-size: 10px;
  transition: transform var(--transition-fast);
}

.remove-icon:hover {
  transform: scale(1.2);
}

.clear-all-btn {
  padding: 6px 16px;
  background: transparent;
  border: 1px solid var(--danger-color);
  border-radius: var(--radius-full);
  font-size: 12px;
  color: var(--danger-color);
  cursor: pointer;
  transition: all var(--transition-normal);
  white-space: nowrap;
}

.clear-all-btn:hover {
  background: var(--danger-color);
  color: #fff;
}

/* ==================== 内容列表 ==================== */
.post-list {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  min-height: 400px;
}

.load-more-wrapper {
  margin-top: 40px;
  text-align: center;
}

.load-more {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 16px 0;
  color: var(--primary-color);
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.load-more:hover {
  color: var(--primary-light);
}

.loading-icon {
  animation: rotate 1s linear infinite;
}

.no-more {
  padding: 16px 0;
  color: var(--text-hint);
  font-size: 14px;
}

/* ==================== 响应式设计 ==================== */
@media (max-width: 1200px) {
  .filter-label {
    width: 90px;
    font-size: 13px;
  }
  
  .filter-tag {
    padding: 5px 14px;
    font-size: 12px;
  }
  
  .post-list {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 992px) {
  .advanced-filter {
    padding: 20px;
  }
  
  .advanced-filter .filter-row {
    flex-direction: column;
    gap: 12px;
  }
  
  .filter-label {
    width: auto;
    line-height: normal;
  }
  
  .filter-options {
    width: 100%;
  }
  
  .post-list {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .simple-search {
    flex-direction: column;
  }
  
  .search-btn {
    width: 100%;
  }
}

@media (max-width: 768px) {
  .post-list {
    grid-template-columns: 1fr;
  }
  
  .tabs {
    width: 100%;
  }
  
  .tab {
    flex: 1;
    justify-content: center;
  }
  
  .selected-filters {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .selected-tags {
    width: 100%;
  }
  
  .clear-all-btn {
    align-self: flex-end;
  }
  
  .mini-select {
    width: 100%;
  }
}
</style>
