<template>
  <div class="recommendation-section" v-if="recommendations.length > 0">
    <!-- 装饰背景 -->
    <div class="section-decoration">
      <div class="deco-line"></div>
    </div>

    <!-- 标题区域 -->
    <div class="section-header">
      <div class="header-left">
        <div class="title-wrapper">
          <div class="title-icon">
            <el-icon :size="20"><Star /></el-icon>
          </div>
          <h3 class="section-title">为您推荐</h3>
        </div>
        <span class="section-subtitle">基于您的偏好智能推荐</span>
      </div>
      <el-radio-group v-model="currentType" size="small" @change="loadRecommendations" class="type-switcher">
        <el-radio-button label="demand">
          <el-icon class="btn-icon"><TrendCharts /></el-icon>
          需求
        </el-radio-button>
        <el-radio-button label="supply">
          <el-icon class="btn-icon"><Goods /></el-icon>
          供给
        </el-radio-button>
      </el-radio-group>
    </div>
    
    <!-- 推荐列表 -->
    <div class="recommendation-list">
      <div 
        v-for="(item, index) in recommendations" 
        :key="item.id" 
        class="recommendation-card"
        :style="{ animationDelay: `${index * 0.05}s` }"
        @click="goToPost(item.id)"
      >
        <!-- 卡片装饰 -->
        <div class="card-decoration">
          <div class="deco-corner top-left"></div>
          <div class="deco-corner bottom-right"></div>
        </div>

        <!-- 卡片头部 -->
        <div class="card-header">
          <span class="post-type-badge" :class="item.type">
            {{ item.type === 'demand' ? '需求' : '供给' }}
          </span>
          <div class="view-count">
            <el-icon :size="12"><View /></el-icon>
            <span>{{ item.viewCount || 0 }}</span>
          </div>
        </div>

        <!-- 卡片标题 -->
        <h4 class="card-title">{{ item.title }}</h4>

        <!-- 卡片描述 -->
        <p class="card-desc">{{ truncate(item.description, 80) }}</p>

        <!-- 卡片底部 -->
        <div class="card-footer">
          <div class="publisher">
            <el-avatar :src="getImageUrl(item.publisher?.avatar)" :size="28" class="publisher-avatar">
              {{ item.publisher?.nickname?.charAt(0) }}
            </el-avatar>
            <span class="publisher-name">{{ item.publisher?.nickname }}</span>
          </div>
          <span class="time">{{ formatTime(item.createdAt) }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Star, TrendCharts, Goods, View } from '@element-plus/icons-vue'
import api from '@/api'
import { getImageUrl } from '@/utils/image'

const router = useRouter()
const recommendations = ref([])
const currentType = ref('demand')
const loading = ref(false)

const loadRecommendations = async () => {
  loading.value = true
  try {
    const result = await api.getRecommendations(currentType.value, 6)
    recommendations.value = result
  } catch (error) {
  } finally {
    loading.value = false
  }
}

const goToPost = (postId) => {
  router.push(`/hall?postId=${postId}`)
}

const truncate = (text, length) => {
  if (!text) return ''
  return text.length > length ? text.slice(0, length) + '...' : text
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))
  
  if (days === 0) return '今天'
  if (days === 1) return '昨天'
  if (days < 7) return `${days}天前`
  return date.toLocaleDateString('zh-CN')
}

onMounted(() => {
  loadRecommendations()
})
</script>

<style scoped>
.recommendation-section {
  margin: 32px 0;
  position: relative;
}

/* 装饰背景 */
.section-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
  overflow: hidden;
}

.deco-line {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 1px;
  background: linear-gradient(90deg, transparent, var(--border-color), transparent);
}

/* 标题区域 */
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header-left {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.title-wrapper {
  display: flex;
  align-items: center;
  gap: 10px;
}

.title-icon {
  width: 36px;
  height: 36px;
  border-radius: var(--radius-md);
  background: var(--gold-surface);
  border: 1px solid rgba(184, 134, 11, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--gold);
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
  font-family: 'Noto Serif SC', Georgia, serif;
}

.section-subtitle {
  font-size: 12px;
  color: var(--text-muted);
  margin-left: 46px;
}

/* 类型切换 */
.type-switcher {
  display: flex;
}

:deep(.el-radio-button__inner) {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  border-color: var(--border-color) !important;
  color: var(--text-secondary) !important;
  background: var(--bg-secondary) !important;
  border-radius: 0 !important;
  font-weight: 500;
  font-size: 13px;
  transition: all 0.2s ease;
}

:deep(.el-radio-button:first-child .el-radio-button__inner) {
  border-radius: var(--radius-md) 0 0 var(--radius-md) !important;
}

:deep(.el-radio-button:last-child .el-radio-button__inner) {
  border-radius: 0 var(--radius-md) var(--radius-md) 0 !important;
}

:deep(.el-radio-button__inner:hover) {
  color: var(--primary-color) !important;
  border-color: var(--primary-color) !important;
}

:deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
  background: var(--gradient-primary) !important;
  border-color: transparent !important;
  color: white !important;
  box-shadow: var(--shadow-primary);
}

.btn-icon {
  font-size: 14px;
}

/* 推荐列表 */
.recommendation-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

/* 推荐卡片 */
.recommendation-card {
  position: relative;
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-lg);
  padding: 20px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  overflow: hidden;
  animation: fadeInUp 0.5s ease both;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.recommendation-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-lg);
  border-color: transparent;
}

/* 卡片装饰 */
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
  width: 14px;
  height: 14px;
  border-color: var(--border-color);
  border-style: solid;
  transition: border-color 0.3s ease;
}

.deco-corner.top-left {
  top: 10px;
  left: 10px;
  border-width: 2px 0 0 2px;
}

.deco-corner.bottom-right {
  bottom: 10px;
  right: 10px;
  border-width: 0 2px 2px 0;
}

.recommendation-card:hover .card-decoration .deco-corner {
  border-color: var(--gold);
}

/* 卡片头部 */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.post-type-badge {
  padding: 4px 12px;
  border-radius: var(--radius-sm);
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 0.5px;
}

.post-type-badge.demand {
  background: linear-gradient(135deg, #EFF6FF 0%, #DBEAFE 100%);
  color: #1D4ED8;
  border: 1px solid #BFDBFE;
}

.post-type-badge.supply {
  background: linear-gradient(135deg, #ECFDF5 0%, #D1FAE5 100%);
  color: #166534;
  border: 1px solid #A7F3D0;
}

.view-count {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: var(--text-muted);
}

/* 卡片标题 */
.card-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 8px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  transition: color 0.2s ease;
}

.recommendation-card:hover .card-title {
  color: var(--primary-color);
}

/* 卡片描述 */
.card-desc {
  color: var(--text-secondary);
  font-size: 13px;
  line-height: 1.6;
  margin: 0 0 14px 0;
  height: 42px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

/* 卡片底部 */
.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 14px;
  border-top: 1px solid var(--border-light);
}

.publisher {
  display: flex;
  align-items: center;
  gap: 10px;
}

.publisher-avatar {
  background: var(--primary-color) !important;
  color: white !important;
  font-weight: 600;
}

.publisher-name {
  font-size: 13px;
  color: var(--text-secondary);
  font-weight: 500;
}

.time {
  font-size: 12px;
  color: var(--text-muted);
}

/* 响应式 */
@media (max-width: 768px) {
  .section-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }

  .recommendation-list {
    grid-template-columns: 1fr;
  }
}
</style>
