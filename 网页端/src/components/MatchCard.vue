<template>
  <div class="match-card" @click="$emit('click')">
    <!-- 装饰元素 -->
    <div class="card-decoration">
      <div class="deco-corner top-left"></div>
      <div class="deco-corner bottom-right"></div>
      <div class="deco-line"></div>
    </div>

    <!-- 匹配度分数 -->
    <div class="match-score">
      <div class="score-ring">
        <el-progress 
          type="circle" 
          :percentage="match.matchScore" 
          :width="70"
          :color="getScoreColor(match.matchScore)"
        >
          <template #default="{ percentage }">
            <span class="score-text">{{ percentage }}</span>
            <span class="score-unit">%</span>
          </template>
        </el-progress>
      </div>
      <span class="score-label">匹配度</span>
    </div>

    <!-- 内容区域 -->
    <div class="match-content">
      <!-- 来源标签 -->
      <div class="match-source" v-if="match.sourcePostTitle">
        <div class="source-icon">
          <el-icon :size="12"><Link /></el-icon>
        </div>
        <span class="source-text">匹配自：{{ match.sourcePostTitle }}</span>
      </div>

      <!-- 标题区域 -->
      <div class="match-title">
        <span class="post-type-badge" :class="match.postType">
          {{ match.postType === 'demand' ? '需求' : '供给' }}
        </span>
        <h3>{{ match.title }}</h3>
      </div>
      
      <!-- 描述 -->
      <p class="match-desc">{{ match.content || match.description }}</p>

      <!-- 匹配原因 -->
      <div class="match-reasons" v-if="match.matchReasons?.length">
        <span 
          v-for="(reason, idx) in match.matchReasons.slice(0, 3)" 
          :key="idx"
          class="reason-tag"
        >
          <el-icon class="tag-icon"><Check /></el-icon>
          {{ reason }}
        </span>
      </div>

      <!-- 关键词 -->
      <div class="match-keywords" v-if="getTagsArray(match.tags).length || getTagsArray(match.aiKeywords).length">
        <div class="keyword-section" v-if="getTagsArray(match.tags).length">
          <span class="keyword-label">标签</span>
          <div class="keyword-list">
            <span 
              v-for="(tag, idx) in getTagsArray(match.tags)" 
              :key="'tag-'+idx"
              class="keyword-tag"
            >
              {{ tag.trim() }}
            </span>
          </div>
        </div>
        <div class="keyword-section ai-keywords" v-if="getTagsArray(match.aiKeywords).length">
          <span class="keyword-label">
            <el-icon :size="12"><Cpu /></el-icon>
            AI关键词
          </span>
          <div class="keyword-list">
            <span 
              v-for="(keyword, idx) in getTagsArray(match.aiKeywords)" 
              :key="'ai-'+idx"
              class="keyword-tag ai-tag"
            >
              {{ keyword.trim() }}
            </span>
          </div>
        </div>
      </div>

      <!-- AI匹配说明 -->
      <div class="ai-match-description" v-if="match.aiMatchDescription">
        <div class="ai-icon-wrapper">
          <el-icon :size="16"><Cpu /></el-icon>
        </div>
        <div class="ai-text">{{ match.aiMatchDescription }}</div>
      </div>

      <!-- 发布者信息 -->
      <div class="match-publisher" v-if="match.publisher">
        <div class="publisher-avatar-container">
          <el-avatar :size="36" :src="match.publisher.avatar" class="publisher-avatar">
            {{ match.publisher.nickname?.charAt(0) }}
          </el-avatar>
          <VerifiedBadge 
            v-if="match.publisher.isVerified || match.publisher.status === 'verified'" 
            size="small"
            class="matchcard-verified"
          />
          <div class="avatar-ring"></div>
        </div>
        <div class="publisher-info">
          <span class="publisher-name">
            {{ match.publisher.nickname }}
            <span 
              v-if="match.publisher.isVerified || match.publisher.status === 'verified'" 
              class="verified-tag"
            >
              已认证
            </span>
          </span>
          <span class="publisher-meta">
            {{ match.publisher.graduationYear }}届 · {{ match.publisher.college }}
          </span>
        </div>
      </div>
    </div>

    <!-- 操作按钮 -->
    <div class="match-actions">
      <el-button type="primary" size="small" class="action-btn primary-btn" @click.stop="$emit('apply')">
        <el-icon><UserFilled /></el-icon>
        申请联系
      </el-button>
      <el-button size="small" class="action-btn secondary-btn" @click.stop="$emit('detail')">
        查看详情
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { Cpu, UserFilled, Check, Link } from '@element-plus/icons-vue'
import VerifiedBadge from './VerifiedBadge.vue'

defineProps({
  match: { type: Object, required: true }
})

const getTagsArray = (tags) => {
  if (!tags) return []
  if (Array.isArray(tags)) return tags.filter(t => t && t.trim())
  if (typeof tags === 'string') return tags.split(',').filter(t => t.trim())
  return []
}

defineEmits(['click', 'apply', 'detail'])

const getScoreColor = (score) => {
  if (score >= 80) return 'var(--success-color)'
  if (score >= 60) return 'var(--primary-color)'
  if (score >= 40) return 'var(--warning-color)'
  return 'var(--danger-color)'
}
</script>

<style scoped>
.match-card {
  position: relative;
  display: flex;
  gap: 24px;
  padding: 24px;
  background: var(--bg-secondary);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-sm);
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border: 1px solid var(--border-color);
  overflow: hidden;
}

.match-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-lg);
  border-color: transparent;
}

.match-card:hover .card-decoration .deco-corner {
  border-color: var(--gold);
}

.match-card:hover .card-decoration .deco-line {
  background: var(--gradient-gold);
}

/* 装饰元素 */
.card-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
  overflow: hidden;
}

.deco-corner {
  position: absolute;
  width: 20px;
  height: 20px;
  border-color: var(--border-color);
  border-style: solid;
  transition: border-color 0.3s ease;
}

.deco-corner.top-left {
  top: 12px;
  left: 12px;
  border-width: 2px 0 0 2px;
}

.deco-corner.bottom-right {
  bottom: 12px;
  right: 12px;
  border-width: 0 2px 2px 0;
}

.deco-line {
  position: absolute;
  top: 0;
  left: 0;
  width: 4px;
  height: 100%;
  background: var(--primary-color);
  transition: background 0.3s ease;
}

/* 匹配度分数 */
.match-score {
  display: flex;
  flex-direction: column;
  align-items: center;
  min-width: 100px;
  padding: 16px;
  background: var(--bg-tertiary);
  border-radius: var(--radius-md);
  position: relative;
}

.score-ring {
  position: relative;
}

.score-text {
  font-size: 22px;
  font-weight: 700;
  color: var(--text-primary);
  font-family: 'Noto Serif SC', Georgia, serif;
}

.score-unit {
  font-size: 12px;
  color: var(--text-muted);
  margin-left: 1px;
}

.score-label {
  font-size: 12px;
  color: var(--text-muted);
  margin-top: 8px;
  font-weight: 500;
  letter-spacing: 0.5px;
}

/* 内容区域 */
.match-content {
  flex: 1;
  min-width: 0;
}

.match-source {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 12px;
  padding: 6px 12px;
  background: var(--gold-surface);
  border-radius: var(--radius-sm);
  border: 1px solid rgba(184, 134, 11, 0.2);
  width: fit-content;
}

.source-icon {
  color: var(--gold);
}

.source-text {
  font-size: 12px;
  color: var(--gold-dark);
  font-weight: 500;
}

.match-title {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.post-type-badge {
  padding: 4px 12px;
  border-radius: var(--radius-sm);
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 0.5px;
  flex-shrink: 0;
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

.match-title h3 {
  margin: 0;
  font-size: 18px;
  font-family: 'Noto Serif SC', 'Source Han Serif SC', Georgia, serif;
  color: var(--text-primary);
  font-weight: 600;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  transition: color 0.2s ease;
}

.match-card:hover .match-title h3 {
  color: var(--primary-color);
}

.match-desc {
  color: var(--text-secondary);
  font-size: 14px;
  line-height: 1.6;
  margin-bottom: 12px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.match-reasons {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 12px;
}

.reason-tag {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 12px;
  background: var(--primary-surface);
  color: var(--primary-color);
  border-radius: var(--radius-sm);
  font-size: 12px;
  border: 1px solid rgba(30, 58, 95, 0.15);
  max-width: 150px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  transition: all 0.2s ease;
}

.reason-tag:hover {
  background: var(--primary-color);
  color: white;
  border-color: transparent;
}

.tag-icon {
  font-size: 12px;
}

.match-keywords {
  margin-bottom: 12px;
  padding: 12px;
  background: var(--bg-tertiary);
  border-radius: var(--radius-md);
  border: 1px solid var(--border-light);
}

.keyword-section {
  margin-bottom: 8px;
}

.keyword-section:last-child {
  margin-bottom: 0;
}

.keyword-label {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 11px;
  color: var(--text-muted);
  font-weight: 500;
  margin-bottom: 6px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.keyword-list {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.keyword-tag {
  padding: 3px 10px;
  background: var(--bg-secondary);
  color: var(--text-secondary);
  border-radius: var(--radius-sm);
  font-size: 12px;
  border: 1px solid var(--border-color);
  transition: all 0.2s ease;
}

.keyword-tag:hover {
  border-color: var(--gold);
  color: var(--gold-dark);
}

.keyword-tag.ai-tag {
  background: var(--gold-surface);
  color: var(--gold-dark);
  border-color: rgba(184, 134, 11, 0.2);
}

.ai-match-description {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 14px;
  background: linear-gradient(135deg, rgba(30, 58, 95, 0.04) 0%, rgba(30, 58, 95, 0.08) 100%);
  border-radius: var(--radius-md);
  margin-bottom: 12px;
  border-left: 3px solid var(--primary-color);
  position: relative;
  overflow: hidden;
}

.ai-match-description::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255,255,255,0.3), transparent);
  transform: translateX(-100%);
  animation: shimmer 2s infinite;
}

@keyframes shimmer {
  100% {
    transform: translateX(100%);
  }
}

.ai-icon-wrapper {
  width: 28px;
  height: 28px;
  border-radius: 8px;
  background: var(--primary-color);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  flex-shrink: 0;
}

.ai-text {
  font-size: 14px;
  color: var(--primary-color);
  line-height: 1.6;
}

.match-publisher {
  display: flex;
  align-items: center;
  gap: 12px;
  padding-top: 12px;
  border-top: 1px solid var(--border-light);
}

.publisher-avatar-container {
  position: relative;
  display: inline-block;
}

.publisher-avatar {
  background: var(--primary-color) !important;
  color: #fff !important;
  font-weight: 600;
}

.avatar-ring {
  position: absolute;
  top: -2px;
  left: -2px;
  right: -2px;
  bottom: -2px;
  border: 2px solid transparent;
  border-radius: 50%;
  transition: border-color 0.2s ease;
}

.match-card:hover .avatar-ring {
  border-color: var(--gold);
}

.matchcard-verified {
}

.publisher-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.publisher-name {
  font-weight: 500;
  font-size: 14px;
  color: var(--text-primary);
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.verified-tag {
  font-size: 10px;
  padding: 2px 8px;
  background: linear-gradient(135deg, #ECFDF5 0%, #D1FAE5 100%);
  color: #166534;
  border-radius: var(--radius-sm);
  border: 1px solid #A7F3D0;
  font-weight: 500;
}

.publisher-meta {
  font-size: 12px;
  color: var(--text-muted);
}

/* 操作按钮 */
.match-actions {
  display: flex;
  flex-direction: column;
  gap: 10px;
  justify-content: center;
  min-width: 100px;
}

.action-btn {
  border-radius: var(--radius-md);
  font-weight: 500;
  transition: all 0.2s ease;
}

.primary-btn {
  background: var(--primary-color) !important;
  border-color: var(--primary-color) !important;
}

.primary-btn:hover {
  background: var(--primary-light) !important;
  border-color: var(--primary-light) !important;
  transform: translateY(-1px);
  box-shadow: var(--shadow-primary);
}

.secondary-btn {
  background: var(--bg-tertiary) !important;
  border: 1px solid var(--border-color) !important;
  color: var(--text-secondary) !important;
}

.secondary-btn:hover {
  border-color: var(--gold) !important;
  color: var(--gold-dark) !important;
  background: var(--gold-surface) !important;
  transform: translateY(-1px);
}

/* 响应式 */
@media (max-width: 768px) {
  .match-card {
    flex-direction: column;
    gap: 16px;
  }
  
  .match-score {
    flex-direction: row;
    justify-content: flex-start;
    gap: 16px;
    min-width: auto;
    width: 100%;
  }
  
  .match-actions {
    flex-direction: row;
    justify-content: flex-start;
    min-width: auto;
    width: 100%;
  }
  
  .action-btn {
    flex: 1;
  }
}
</style>
