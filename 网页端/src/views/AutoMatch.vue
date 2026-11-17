<template>
  <div class="auto-match page-container">
    <div class="container">
      <!-- 页面标题区域 -->
      <div class="page-header">
        <div class="header-decoration">
          <div class="deco-line"></div>
          <div class="deco-corner top-left"></div>
          <div class="deco-corner top-right"></div>
          <div class="deco-corner bottom-left"></div>
          <div class="deco-corner bottom-right"></div>
        </div>
        <div class="header-content">
          <div class="header-badge">
            <span class="badge-dot"></span>
            AI智能提取
          </div>
          <h1>关键词匹配</h1>
          <p>输入您的需求描述，AI将自动提取关键词标签</p>
        </div>
      </div>

      <!-- 输入区域 -->
      <div class="input-section">
        <div class="section-header">
          <div class="section-title">
            <div class="title-line"></div>
            <h2>输入描述</h2>
          </div>
        </div>
        <div class="input-card">
          <el-input
            v-model="keyword"
            type="textarea"
            :rows="4"
            placeholder="请输入您的需求描述，例如：我想找一个有前端开发经验的合作伙伴..."
            class="keyword-input"
          />
          <div class="input-actions">
            <el-button 
              type="primary" 
              class="match-btn"
              :loading="loading"
              @click="handleMatch"
            >
              <el-icon class="btn-icon"><MagicStick /></el-icon>
              开始提取关键词
            </el-button>
          </div>
        </div>
      </div>

      <!-- 快捷标签 -->
      <div class="quick-tags-section">
        <div class="section-header">
          <div class="section-title">
            <div class="title-line"></div>
            <h2>快捷标签</h2>
          </div>
        </div>
        <div class="quick-tags">
          <el-tag
            v-for="tag in quickTags"
            :key="tag"
            class="quick-tag"
            @click="handleQuickTag(tag)"
          >
            {{ tag }}
          </el-tag>
        </div>
      </div>

      <!-- 关键词结果展示 -->
      <div class="result-section" v-if="searched">
        <div class="section-header">
          <div class="section-title">
            <div class="title-line"></div>
            <h2>提取结果</h2>
          </div>
        </div>
        
        <div class="result-card" v-if="keywords.length > 0">
          <div class="result-decoration">
            <div class="deco-line"></div>
          </div>
          <div class="result-content">
            <div class="result-info">
              <el-icon class="info-icon"><CollectionTag /></el-icon>
              <span>AI已为您提取 {{ keywords.length }} 个关键词</span>
            </div>
            <div class="keyword-tags">
              <el-tag
                v-for="(kw, index) in keywords"
                :key="index"
                class="keyword-tag"
                effect="dark"
                @click="handleKeywordClick(kw)"
              >
                <el-icon class="tag-icon"><PriceTag /></el-icon>
                {{ kw }}
              </el-tag>
            </div>
            <div class="result-tip">
              <el-icon><InfoFilled /></el-icon>
              <span>点击关键词可搜索相关帖子</span>
            </div>
          </div>
        </div>
        
        <el-empty v-else description="未能提取到关键词，请尝试更详细的描述" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import api from '../api'
import { MagicStick, CollectionTag, PriceTag, InfoFilled } from '@element-plus/icons-vue'

const router = useRouter()
const keyword = ref('')
const loading = ref(false)
const searched = ref(false)
const keywords = ref([])

const quickTags = [
  '前端开发', '后端开发', 'UI设计', '项目管理',
  '创业合作', '投资融资', '技术指导', '职业发展',
  '学习交流', '资源共享'
]

const handleMatch = async () => {
  if (!keyword.value.trim()) {
    ElMessage.warning('请输入描述内容')
    return
  }
  
  loading.value = true
  searched.value = true
  
  try {
    const res = await api.autoMatch(keyword.value)
    keywords.value = res.keywords || []
    if (keywords.value.length > 0) {
      ElMessage.success(`成功提取 ${keywords.value.length} 个关键词`)
    }
  } catch (error) {
    ElMessage.error('关键词提取失败，请重试')
    keywords.value = []
  } finally {
    loading.value = false
  }
}

const handleQuickTag = (tag) => {
  keyword.value = tag
  handleMatch()
}

const handleKeywordClick = (kw) => {
  router.push(`/hall?keyword=${encodeURIComponent(kw)}`)
}
</script>

<style scoped>
.auto-match {
  padding-bottom: 60px;
}

/* ==================== 页面标题区域 ==================== */
.page-header {
  position: relative;
  padding: 60px 0 40px;
  margin: 0 -24px 30px;
  background: var(--gradient-hero);
  overflow: hidden;
}

.header-decoration {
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

.header-content {
  position: relative;
  z-index: 1;
  text-align: center;
  color: #fff;
}

.header-badge {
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

.header-content h1 {
  font-family: 'Noto Serif SC', 'Source Han Serif SC', Georgia, serif;
  font-size: 36px;
  font-weight: 700;
  margin-bottom: 16px;
  letter-spacing: 2px;
}

.header-content p {
  font-size: 16px;
  opacity: 0.85;
  max-width: 400px;
  margin: 0 auto;
  line-height: 1.6;
}

/* ==================== Section 通用样式 ==================== */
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

/* ==================== 输入区域 ==================== */
.input-section {
  margin-bottom: 32px;
}

.input-card {
  background: var(--bg-secondary);
  border-radius: var(--radius-lg);
  border: 1px solid var(--border-color);
  padding: 24px;
}

.keyword-input :deep(.el-textarea__inner) {
  border-radius: var(--radius-md);
  border-color: var(--border-color);
  font-size: 15px;
  line-height: 1.6;
  resize: none;
}

.keyword-input :deep(.el-textarea__inner:focus) {
  border-color: var(--primary-color);
  box-shadow: 0 0 0 2px var(--primary-surface);
}

.input-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.match-btn {
  background: var(--gold) !important;
  border-color: var(--gold) !important;
  color: #fff !important;
  height: 44px;
  padding: 0 28px;
  font-size: 15px;
  font-weight: 600;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  gap: 8px;
  transition: all 0.2s ease;
}

.match-btn:hover {
  background: var(--gold-light) !important;
  border-color: var(--gold-light) !important;
  transform: translateY(-2px);
  box-shadow: var(--shadow-gold);
}

.btn-icon {
  font-size: 18px;
}

/* ==================== 快捷标签 ==================== */
.quick-tags-section {
  margin-bottom: 32px;
}

.quick-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.quick-tag {
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  color: var(--text-primary);
  padding: 10px 18px;
  font-size: 14px;
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all 0.2s ease;
}

.quick-tag:hover {
  background: var(--primary-surface);
  border-color: var(--gold);
  color: var(--gold);
}

/* ==================== 结果展示 ==================== */
.result-section {
  margin-bottom: 32px;
}

.result-card {
  position: relative;
  background: var(--gradient-hero);
  border-radius: var(--radius-lg);
  padding: 28px 32px;
  overflow: hidden;
}

.result-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
}

.result-decoration .deco-line {
  position: absolute;
  top: 14px;
  left: 14px;
  right: 14px;
  bottom: 14px;
  border: 1px solid rgba(184, 134, 11, 0.2);
  border-radius: var(--radius-md);
}

.result-content {
  position: relative;
  z-index: 1;
}

.result-info {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #fff;
  margin-bottom: 24px;
  font-size: 15px;
}

.info-icon {
  font-size: 20px;
  color: var(--gold);
}

.keyword-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 20px;
}

.keyword-tag {
  background: var(--gold) !important;
  border-color: var(--gold) !important;
  color: #fff !important;
  padding: 12px 20px;
  font-size: 15px;
  font-weight: 500;
  border-radius: var(--radius-md);
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 8px;
  transition: all 0.2s ease;
}

.keyword-tag:hover {
  background: var(--gold-light) !important;
  border-color: var(--gold-light) !important;
  transform: translateY(-2px);
  box-shadow: var(--shadow-gold);
}

.tag-icon {
  font-size: 16px;
}

.result-tip {
  display: flex;
  align-items: center;
  gap: 6px;
  color: rgba(255, 255, 255, 0.6);
  font-size: 13px;
}

/* ==================== 响应式 ==================== */
@media (max-width: 768px) {
  .page-header {
    padding: 40px 0 30px;
  }
  
  .header-content h1 {
    font-size: 28px;
  }
  
  .header-content p {
    font-size: 14px;
  }
  
  .input-card {
    padding: 16px;
  }
  
  .result-card {
    padding: 20px;
  }
  
  .keyword-tags {
    gap: 10px;
  }
  
  .keyword-tag {
    padding: 10px 16px;
    font-size: 14px;
  }
}
</style>
