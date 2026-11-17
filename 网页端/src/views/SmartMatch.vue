<template>
  <div class="smart-match page-container">
    <div class="container">
      <div class="match-header">
        <div class="header-icon"><el-icon :size="48"><Aim /></el-icon></div>
        <h1>智能匹配推荐</h1>
        <p class="subtitle">AI驱动的智能匹配，为你找到最合适的校友资源</p>
      </div>

      <div class="match-controls">
        <div class="type-selector">
          <button 
            class="type-btn" 
            :class="{ active: matchType === 'demand' }"
            @click="matchType = 'demand'; fetchRecommendations()"
          >
            <span class="btn-icon"><el-icon :size="18"><Search /></el-icon></span>
            我需要资源
          </button>
          <button 
            class="type-btn" 
            :class="{ active: matchType === 'supply' }"
            @click="matchType = 'supply'; fetchRecommendations()"
          >
            <span class="btn-icon"><el-icon :size="18"><Sunny /></el-icon></span>
            我能提供资源
          </button>
        </div>
        
        <el-button type="primary" @click="forceRefreshRecommendations" :loading="loading" class="refresh-btn">
          <el-icon><Refresh /></el-icon>
          重新匹配
        </el-button>
      </div>

      <div v-if="isFromCache && matches.length > 0" class="cache-indicator">
        <el-icon><Clock /></el-icon>
        <span>使用缓存数据，点击"重新匹配"获取最新推荐</span>
      </div>

      <div class="match-results">
        <div v-if="loading && matches.length === 0" class="loading-state">
          <div class="skeleton-cards">
            <div class="skeleton-card" v-for="i in 3" :key="i">
              <div class="skeleton-score"></div>
              <div class="skeleton-content">
                <div class="skeleton-title"></div>
                <div class="skeleton-text"></div>
                <div class="skeleton-text short"></div>
              </div>
            </div>
          </div>
          <p class="loading-text">{{ streamingProgress || '正在分析匹配...' }}</p>
        </div>
        
        <div v-else-if="matches.length === 0 && !loading" class="empty-state">
          <el-empty description="暂无匹配推荐">
            <template #description>
              <p>请先发布你的需求或供给，系统将为你智能匹配</p>
            </template>
            <el-button type="primary" @click="$router.push('/publish')">去发布</el-button>
          </el-empty>
        </div>

        <div v-else class="match-cards">
          <transition-group name="match-fade">
            <MatchCard 
              v-for="match in matches" 
              :key="match.postId"
              :match="match"
              @click="viewDetail(match)"
              @apply="applyContact(match)"
              @detail="viewDetail(match)"
            />
          </transition-group>
          <div v-if="loading" class="loading-skeleton-area">
            <div class="skeleton-card" v-for="i in 2" :key="'loading-' + i">
              <div class="skeleton-score"></div>
              <div class="skeleton-content">
                <div class="skeleton-title"></div>
                <div class="skeleton-text"></div>
                <div class="skeleton-text short"></div>
              </div>
            </div>
            <p class="loading-more-text">
              <el-icon class="loading-icon-small"><Refresh /></el-icon>
              {{ streamingProgress || '正在加载更多...' }}
            </p>
          </div>
        </div>
      </div>

      <el-dialog v-model="showDetail" title="匹配详情分析" width="900px" class="match-dialog">
        <div v-if="selectedMatch" class="match-detail">
          <div class="detail-header">
            <el-progress 
              type="dashboard" 
              :percentage="selectedMatch.matchScore"
              :color="getScoreColor(selectedMatch.matchScore)"
              :width="140"
            >
              <template #default="{ percentage }">
                <span class="detail-score">{{ percentage }}</span>
                <span class="detail-score-label">匹配度</span>
              </template>
            </el-progress>
          </div>

          <!-- 双方帖子对比展示 -->
          <div class="detail-section">
            <h4><el-icon :size="18"><TrendCharts /></el-icon> 帖子信息对比</h4>
            <div class="post-comparison">
              <!-- 我的帖子 -->
              <div class="post-card my-post">
                <div class="post-card-header">
                  <el-icon :size="20"><User /></el-icon>
                  <span class="post-label">我的帖子</span>
                  <el-tag 
                    :type="selectedMatch.sourcePostType === 'need' ? 'danger' : 'success'" 
                    size="small"
                  >
                    {{ selectedMatch.sourcePostType === 'need' ? '需求' : '供给' }}
                  </el-tag>
                </div>
                <div class="post-card-body">
                  <div class="post-field">
                    <div class="field-label">
                      <el-icon :size="14"><Document /></el-icon>
                      <span>标题</span>
                    </div>
                    <div class="field-value">{{ selectedMatch.sourcePostTitle || '暂无标题' }}</div>
                  </div>
                  <div class="post-field">
                    <div class="field-label">
                      <el-icon :size="14"><Document /></el-icon>
                      <span>内容</span>
                    </div>
                    <div class="field-value content-text">{{ selectedMatch.sourcePostContent || '暂无内容' }}</div>
                  </div>
                  <div class="post-field">
                    <div class="field-label">
                      <el-icon :size="14"><Folder /></el-icon>
                      <span>类别</span>
                    </div>
                    <div class="field-value">{{ selectedMatch.sourcePostCategory || '未分类' }}</div>
                  </div>
                  <div class="post-field" v-if="selectedMatch.sourcePostTags && selectedMatch.sourcePostTags.length">
                    <div class="field-label">
                      <el-icon :size="14"><PriceTag /></el-icon>
                      <span>标签</span>
                    </div>
                    <div class="field-value">
                      <div class="tag-list">
                        <el-tag 
                          v-for="(tag, idx) in selectedMatch.sourcePostTags" 
                          :key="idx"
                          size="small"
                          class="post-tag"
                        >
                          {{ tag }}
                        </el-tag>
                      </div>
                    </div>
                  </div>
                </div>
              </div>

              <!-- 匹配指示器 -->
              <div class="match-indicator">
                <div class="match-arrow">
                  <el-icon :size="32"><ArrowRight /></el-icon>
                </div>
                <div class="match-score-mini">
                  <span class="score-value">{{ selectedMatch.matchScore }}</span>
                  <span class="score-label">匹配</span>
                </div>
              </div>

              <!-- 对方帖子 -->
              <div class="post-card other-post">
                <div class="post-card-header">
                  <el-icon :size="20"><User /></el-icon>
                  <span class="post-label">对方帖子</span>
                  <el-tag 
                    :type="selectedMatch.postType === 'need' ? 'danger' : 'success'" 
                    size="small"
                  >
                    {{ selectedMatch.postType === 'need' ? '需求' : '供给' }}
                  </el-tag>
                </div>
                <div class="post-card-body">
                  <div class="post-field">
                    <div class="field-label">
                      <el-icon :size="14"><Document /></el-icon>
                      <span>标题</span>
                    </div>
                    <div class="field-value">{{ selectedMatch.title || '暂无标题' }}</div>
                  </div>
                  <div class="post-field">
                    <div class="field-label">
                      <el-icon :size="14"><Document /></el-icon>
                      <span>内容</span>
                    </div>
                    <div class="field-value content-text">{{ selectedMatch.content || '暂无内容' }}</div>
                  </div>
                  <div class="post-field">
                    <div class="field-label">
                      <el-icon :size="14"><Folder /></el-icon>
                      <span>类别</span>
                    </div>
                    <div class="field-value">{{ selectedMatch.category || '未分类' }}</div>
                  </div>
                  <div class="post-field" v-if="selectedMatch.tags && selectedMatch.tags.length">
                    <div class="field-label">
                      <el-icon :size="14"><PriceTag /></el-icon>
                      <span>标签</span>
                    </div>
                    <div class="field-value">
                      <div class="tag-list">
                        <el-tag 
                          v-for="(tag, idx) in selectedMatch.tags" 
                          :key="idx"
                          size="small"
                          class="post-tag"
                        >
                          {{ tag }}
                        </el-tag>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div class="detail-section">
            <h4><el-icon :size="18"><Cpu /></el-icon> 匹配理由</h4>
            <ul class="reason-list">
              <li v-for="(reason, idx) in selectedMatch.matchReasons" :key="idx">
                <el-icon class="reason-icon" :size="16"><Sunny /></el-icon>
                <span>{{ reason }}</span>
              </li>
            </ul>
          </div>

          <div class="detail-section" v-if="selectedMatch.topsisInfo?.dimensionScores">
            <h4>维度得分分析</h4>
            <div class="dimension-scores">
              <div 
                v-for="(score, name) in selectedMatch.topsisInfo.dimensionScores" 
                :key="name"
                class="dimension-item"
              >
                <div class="dimension-header">
                  <span class="dimension-name">{{ name }}</span>
                  <span class="dimension-value">{{ (score * 100).toFixed(0) }}%</span>
                </div>
                <el-progress 
                  :percentage="score * 100" 
                  :color="getDimensionColor(score)"
                  :show-text="false"
                />
              </div>
            </div>
          </div>

          <div class="detail-section" v-if="selectedMatch.aiMatchDescription">
            <h4>AI撮合建议</h4>
            <div class="ai-description-box">
              <div class="ai-badge"><el-icon :size="14"><Cpu /></el-icon> AI分析</div>
              <p class="ai-description-text">{{ selectedMatch.aiMatchDescription }}</p>
            </div>
          </div>

          <div class="detail-section" v-if="selectedMatch.keyMatches?.length">
            <h4>关键匹配点</h4>
            <div class="key-matches">
              <span v-for="(key, idx) in selectedMatch.keyMatches" :key="idx" class="key-tag">
                {{ key }}
              </span>
            </div>
          </div>

          <div class="detail-section" v-if="selectedMatch.suggestions?.length">
            <h4>AI建议</h4>
            <ul class="suggestions">
              <li v-for="(sug, idx) in selectedMatch.suggestions" :key="idx">
                <span class="sug-icon"><el-icon :size="16"><Sunny /></el-icon></span>
                {{ sug }}
              </li>
            </ul>
          </div>
        </div>
      </el-dialog>

      <ContactRequestDialog 
        v-model="showContactDialog" 
        :postId="selectedPostId"
        @success="handleRequestSuccess"
      />
    </div>
  </div>
</template>

<script setup>
import { Aim, Clock, Refresh, Search, Sunny, Cpu, Document, User, PriceTag, Folder, TrendCharts, ArrowRight } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { onMounted, onUnmounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useAIAssistantStore } from '../stores/aiAssistant'
import ContactRequestDialog from '../components/ContactRequestDialog.vue'
import MatchCard from '../components/MatchCard.vue'

const router = useRouter()
const aiStore = useAIAssistantStore()
const matchType = ref('demand')
const matches = ref([])
const loading = ref(false)
const streamingProgress = ref('')
const showDetail = ref(false)
const selectedMatch = ref(null)
const showContactDialog = ref(false)
const selectedPostId = ref(null)
const isFromCache = ref(false)
let abortController = null

const fetchRecommendations = async (forceRefresh = false) => {
  if (abortController) {
    abortController.abort()
  }
  abortController = new AbortController()

  matches.value = []
  loading.value = true
  streamingProgress.value = '正在分析匹配...'
  isFromCache.value = false

  const token = localStorage.getItem('token')
  const url = `/api/match/recommend/stream?type=${matchType.value}&forceRefresh=${forceRefresh}`

  try {
    const response = await fetch(url, {
      headers: token ? { 'Authorization': `Bearer ${token}` } : {},
      signal: abortController.signal
    })
    
    if (!response.ok) {
      throw new Error('请求失败')
    }
    
    const reader = response.body.getReader()
    const decoder = new TextDecoder()
    let buffer = ''
    
    while (true) {
      const { done, value } = await reader.read()
      if (done) break
      
      buffer += decoder.decode(value, { stream: true })
      const lines = buffer.split('\n')
      buffer = lines.pop() || ''
      
      for (const line of lines) {
        if (line.startsWith('data:')) {
          const data = line.slice(5).trim()
          if (data && data !== '{"done":true}') {
            try {
              const match = JSON.parse(data)
              matches.value.push(match)
              streamingProgress.value = `已找到 ${matches.value.length} 个匹配`
              if (matches.value.length === 1) {
                isFromCache.value = true
              }
            } catch (e) {
            }
          }
        }
      }
    }
    
    streamingProgress.value = `共找到 ${matches.value.length} 个匹配`
  } catch (error) {
    if (error.name === 'AbortError') {
      return
    }
    ElMessage.error('获取推荐失败')
  } finally {
    loading.value = false
  }
}

const forceRefreshRecommendations = () => {
  fetchRecommendations(true)
}

const getScoreColor = (score) => {
  if (score >= 80) return '#10b981'
  if (score >= 60) return '#1e3a5f'
  if (score >= 40) return '#f59e0b'
  return '#ef4444'
}

const getDimensionColor = (score) => {
  if (score >= 0.8) return '#10b981'
  if (score >= 0.6) return '#3b82f6'
  if (score >= 0.4) return '#f59e0b'
  return '#ef4444'
}

const viewDetail = async (match) => {
  selectedMatch.value = match
  showDetail.value = true
}

const applyContact = (match) => {
  selectedPostId.value = match.postId
  showContactDialog.value = true
}

const handleRequestSuccess = (result) => {
  if (result.status === 'approved') {
    ElMessage.success('申请已通过，您现在可以联系对方了')
  }
}

onMounted(() => {
  fetchRecommendations()
})

onUnmounted(() => {
  if (abortController) {
    abortController.abort()
  }
})

watch(matches, (newMatches) => {
  aiStore.setMatchContext(newMatches)
}, { deep: true })
</script>

<style scoped>
.smart-match {
  padding-bottom: 60px;
}

.match-header {
  text-align: center;
  padding: 40px 0 30px;
}

.header-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.match-header h1 {
  font-size: 28px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.subtitle {
  color: var(--text-secondary);
  font-size: 15px;
}

.match-controls {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 28px;
  padding: 20px 24px;
  background: var(--bg-secondary);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-light);
  flex-wrap: wrap;
  gap: 16px;
}

.type-selector {
  display: flex;
  gap: 12px;
}

.type-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 24px;
  border: 2px solid var(--border-color);
  background: transparent;
  border-radius: var(--radius-md);
  font-size: 14px;
  font-weight: 500;
  color: var(--text-secondary);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.type-btn:hover {
  border-color: var(--primary-light);
  color: var(--primary-color);
}

.type-btn.active {
  border-color: var(--primary-color);
  background: linear-gradient(135deg, rgba(30, 58, 95, 0.05) 0%, rgba(30, 58, 95, 0.1) 100%);
  color: var(--primary-color);
}

.btn-icon {
  font-size: 18px;
}

.refresh-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 24px;
  border-radius: var(--radius-md);
  font-weight: 500;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-light) 100%);
  border: none;
  transition: all var(--transition-normal);
}

.refresh-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(30, 58, 95, 0.3);
}

.match-results {
  min-height: 400px;
}

.cache-indicator {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 16px;
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.1) 0%, rgba(59, 130, 246, 0.05) 100%);
  border-radius: var(--radius-md);
  margin-bottom: 16px;
  font-size: 14px;
  color: #3b82f6;
  border: 1px solid rgba(59, 130, 246, 0.2);
}

.cache-indicator .el-icon {
  font-size: 16px;
}

.empty-state {
  padding: 60px 20px;
}

.loading-state {
  padding: 40px 20px;
  text-align: center;
}

.loading-text {
  margin-top: 20px;
  color: var(--text-secondary);
  font-size: 14px;
}

.skeleton-cards {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.skeleton-card {
  display: flex;
  gap: 20px;
  padding: 20px;
  background: var(--bg-secondary);
  border-radius: var(--radius-lg);
  border: 1px solid var(--border-light);
}

.skeleton-score {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
  flex-shrink: 0;
}

.skeleton-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.skeleton-title {
  height: 20px;
  width: 60%;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
  border-radius: 4px;
}

.skeleton-text {
  height: 14px;
  width: 100%;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
  border-radius: 4px;
}

.skeleton-text.short {
  width: 70%;
}

@keyframes shimmer {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}

.loading-skeleton-area {
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px dashed var(--border-light);
}

.loading-more-text {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 16px;
  color: var(--text-secondary);
  font-size: 14px;
  background: var(--bg-secondary);
  border-radius: var(--radius-md);
}

.loading-icon-small {
  font-size: 16px;
  animation: spin 1s linear infinite;
}

.loading-icon {
  font-size: 32px;
  animation: spin 1s linear infinite;
  color: var(--primary-color);
  margin-bottom: 16px;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.match-fade-enter-active {
  transition: all 0.3s ease-out;
}

.match-fade-enter-from {
  opacity: 0;
  transform: translateY(20px);
}

.match-fade-enter-to {
  opacity: 1;
  transform: translateY(0);
}

.match-cards {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.match-detail {
  padding: 20px;
}

.detail-header {
  text-align: center;
  margin-bottom: 32px;
}

.detail-score {
  font-size: 42px;
  font-weight: 700;
  display: block;
  color: var(--text-primary);
}

.detail-score-label {
  font-size: 14px;
  color: var(--text-muted);
}

.detail-section {
  margin-bottom: 24px;
}

.detail-section h4 {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 12px;
}

/* 帖子对比样式 */
.post-comparison {
  display: flex;
  gap: 16px;
  align-items: stretch;
}

.post-card {
  flex: 1;
  background: var(--bg-secondary);
  border-radius: var(--radius-lg);
  border: 1px solid var(--border-light);
  overflow: hidden;
  transition: all var(--transition-fast);
}

.post-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  transform: translateY(-2px);
}

.post-card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 14px 16px;
  background: linear-gradient(135deg, rgba(30, 58, 95, 0.05) 0%, rgba(30, 58, 95, 0.1) 100%);
  border-bottom: 1px solid var(--border-light);
}

.my-post .post-card-header {
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.1) 0%, rgba(59, 130, 246, 0.15) 100%);
}

.other-post .post-card-header {
  background: linear-gradient(135deg, rgba(16, 185, 129, 0.1) 0%, rgba(16, 185, 129, 0.15) 100%);
}

.post-label {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
  flex: 1;
}

.post-card-body {
  padding: 16px;
}

.post-field {
  margin-bottom: 14px;
}

.post-field:last-child {
  margin-bottom: 0;
}

.field-label {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: var(--text-muted);
  margin-bottom: 6px;
  font-weight: 500;
}

.field-value {
  font-size: 14px;
  color: var(--text-primary);
  line-height: 1.6;
}

.field-value.content-text {
  max-height: 80px;
  overflow-y: auto;
  padding: 8px 10px;
  background: var(--bg-tertiary);
  border-radius: var(--radius-sm);
  font-size: 13px;
  line-height: 1.5;
}

.tag-list {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.post-tag {
  margin: 0;
}

/* 匹配指示器 */
.match-indicator {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-width: 80px;
  gap: 8px;
}

.match-arrow {
  color: var(--primary-color);
  opacity: 0.6;
}

.match-score-mini {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 8px 12px;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-light) 100%);
  border-radius: var(--radius-md);
  color: white;
}

.score-value {
  font-size: 20px;
  font-weight: 700;
  line-height: 1;
}

.score-label {
  font-size: 11px;
  opacity: 0.9;
  margin-top: 2px;
}

.reason-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.reason-list li {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 10px 0;
  color: var(--text-secondary);
  border-bottom: 1px solid var(--border-light);
}

.reason-list li:last-child {
  border-bottom: none;
}

.reason-icon {
  color: var(--success-color);
  font-weight: 600;
  flex-shrink: 0;
}

.key-matches {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.key-tag {
  padding: 8px 16px;
  background: linear-gradient(135deg, rgba(16, 185, 129, 0.1) 0%, rgba(16, 185, 129, 0.2) 100%);
  color: var(--success-color);
  border-radius: var(--radius-full);
  font-size: 13px;
  font-weight: 500;
  border: 1px solid rgba(16, 185, 129, 0.3);
}

.dimension-scores {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.dimension-item {
  background: var(--bg-tertiary);
  padding: 12px 16px;
  border-radius: var(--radius-md);
}

.dimension-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.dimension-name {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-primary);
}

.dimension-value {
  font-size: 14px;
  font-weight: 600;
  color: var(--primary-color);
}

.ai-description-box {
  background: linear-gradient(135deg, #f0f9ff 0%, #e0f2fe 100%);
  border-radius: var(--radius-md);
  padding: 16px;
  border-left: 4px solid #3b82f6;
}

.ai-badge {
  display: inline-block;
  font-size: 12px;
  font-weight: 600;
  color: #1e40af;
  margin-bottom: 8px;
}

.ai-description-text {
  font-size: 15px;
  color: #1e3a8a;
  line-height: 1.6;
  margin: 0;
}

.suggestions {
  list-style: none;
  padding: 0;
  margin: 0;
}

.suggestions li {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 12px;
  background: linear-gradient(135deg, rgba(30, 58, 95, 0.05) 0%, rgba(30, 58, 95, 0.1) 100%);
  border-radius: var(--radius-md);
  margin-bottom: 8px;
  color: var(--primary-color);
}

.sug-icon {
  flex-shrink: 0;
}

.match-dialog :deep(.el-dialog__header) {
  padding: 20px 24px;
  border-bottom: 1px solid var(--border-light);
}

.match-dialog :deep(.el-dialog__body) {
  padding: 24px;
}

@media (max-width: 768px) {
  .match-controls {
    flex-direction: column;
    align-items: stretch;
  }
  
  .type-selector {
    flex-direction: column;
  }
  
  .type-btn {
    justify-content: center;
  }
  
  .match-dialog :deep(.el-dialog) {
    width: 95% !important;
    margin: 5vh auto !important;
  }
  
  .post-comparison {
    flex-direction: column;
    gap: 12px;
  }
  
  .match-indicator {
    flex-direction: row;
    min-width: auto;
    padding: 12px;
    background: var(--bg-tertiary);
    border-radius: var(--radius-md);
    justify-content: center;
  }
  
  .match-arrow {
    transform: rotate(90deg);
  }
  
  .match-score-mini {
    flex-direction: row;
    gap: 8px;
    padding: 6px 12px;
  }
  
  .score-label {
    margin-top: 0;
  }
  
  .field-value.content-text {
    max-height: 60px;
  }
}
</style>
