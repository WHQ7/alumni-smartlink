<template>
  <div class="post-card" @click="handleClick">
    <!-- 装饰元素 -->
    <div class="card-decoration">
      <div class="deco-corner top-left"></div>
      <div class="deco-corner bottom-right"></div>
      <div class="deco-line-left"></div>
      <div class="deco-shine"></div>
    </div>

    <!-- 卡片头部 -->
    <div class="post-header">
      <div class="post-type-wrapper">
        <span class="post-type" :class="post.type">
          {{ post.type === 'demand' ? '需求' : '供给' }}
        </span>
        <span class="post-category" v-if="post.category">
          {{ typeof post.category === 'string' ? post.category : post.category.name }}
        </span>
      </div>
      <div class="post-header-right">
        <span class="post-time">{{ formatTime(post.createdAt) }}</span>
        <el-button 
          v-if="showDelete" 
          type="danger" 
          size="small" 
          class="delete-btn"
          @click.stop="handleDelete"
          :loading="deleting"
        >
          删除
        </el-button>
      </div>
    </div>

    <!-- 卡片标题 -->
    <h3 class="post-title">{{ post.title }}</h3>

    <!-- 卡片描述 -->
    <p class="post-desc">{{ post.description?.substring(0, 100) }}...</p>

    <!-- 标签 -->
    <div class="post-tags" v-if="post.tags">
      <span 
        v-for="tag in (Array.isArray(post.tags) ? post.tags : (post.tags || '').split(',').filter(tag => tag)).slice(0, 3)" 
        :key="tag" 
        class="tag"
      >
        {{ tag }}
      </span>
    </div>

    <!-- 卡片底部 -->
    <div class="post-footer">
      <div class="publisher-info">
        <div class="publisher-avatar">
          <el-avatar :size="32" :src="getImageUrl(post.publisher?.avatar)">
            {{ post.publisher?.nickname?.charAt(0) }}
          </el-avatar>
          <VerifiedBadge 
            v-if="post.publisher?.isVerified || post.publisher?.status === 'verified'" 
            size="small"
            class="postcard-verified"
          />
          <div class="avatar-ring"></div>
        </div>
        <div class="publisher-detail">
          <span class="publisher-name">
            {{ post.publisher?.nickname }}
            <span 
              v-if="post.publisher?.isVerified || post.publisher?.status === 'verified'" 
              class="verified-tag"
            >
              已认证
            </span>
          </span>
          <span class="publisher-meta">
            {{ post.publisher?.graduationYear }}届 · {{ post.publisher?.college }}
            <span v-if="post.location" class="location-separator">|</span>
            <span v-if="post.location" class="location-text">
              <el-icon class="location-icon"><Location /></el-icon>
              {{ post.location }}
            </span>
          </span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import { Location } from '@element-plus/icons-vue'
import VerifiedBadge from './VerifiedBadge.vue'
import api from '../api'
import { getImageUrl } from '../utils/image'

const router = useRouter()
const deleting = ref(false)

const props = defineProps({
  post: {
    type: Object,
    required: true
  },
  showDelete: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['deleted'])

const handleClick = () => {
  router.push(`/post/${props.post.id}`)
}

const handleDelete = async () => {
  try {
    await ElMessageBox.confirm('确定要删除这篇帖子吗？删除后无法恢复。', '删除确认', {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    deleting.value = true
    await api.deletePost(props.post.id, props.post.type)
    ElMessage.success('删除成功')
    emit('deleted', props.post.id)
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  } finally {
    deleting.value = false
  }
}

const formatTime = (time) => {
  const date = new Date(time)
  const now = new Date()
  const diff = now - date
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))
  if(days<0){
      return '刚刚';
  }
  else if (days === 0) {
    const hours = Math.floor(diff / (1000 * 60 * 60))
    if (hours === 0) {
      const minutes = Math.floor(diff / (1000 * 60))
      return minutes <= 1 ? '刚刚' : `${minutes}分钟前`
    }
    return `${hours}小时前`
  } else if (days < 7) {
    return `${days}天前`
  } else {
    return date.toLocaleDateString()
  }
}
</script>

<style scoped>
.post-card {
  position: relative;
  background: var(--bg-secondary);
  border-radius: var(--radius-lg);
  padding: 24px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-color);
  height: 100%;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.post-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-lg);
  border-color: transparent;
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
  width: 16px;
  height: 16px;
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

.deco-line-left {
  position: absolute;
  top: 0;
  left: 0;
  width: 3px;
  height: 100%;
  background: var(--primary-color);
  transition: background 0.3s ease;
}

.deco-shine {
  position: absolute;
  top: 0;
  left: -100%;
  width: 50%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.1), transparent);
  transition: left 0.5s ease;
}

.post-card:hover .card-decoration .deco-corner {
  border-color: var(--gold);
}

.post-card:hover .card-decoration .deco-line-left {
  background: var(--gradient-gold);
}

.post-card:hover .card-decoration .deco-shine {
  left: 150%;
}

/* 卡片头部 */
.post-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 14px;
}

.post-type-wrapper {
  display: flex;
  align-items: center;
  gap: 8px;
}

.post-category {
  padding: 4px 10px;
  background: var(--primary-surface);
  color: var(--primary-color);
  border-radius: var(--radius-sm);
  font-size: 11px;
  font-weight: 500;
}

.post-type {
  padding: 5px 12px;
  border-radius: var(--radius-sm);
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 0.5px;
}

.post-type.demand {
  background: linear-gradient(135deg, #EFF6FF 0%, #DBEAFE 100%);
  color: #1D4ED8;
  border: 1px solid #BFDBFE;
}

.post-type.supply {
  background: linear-gradient(135deg, #ECFDF5 0%, #D1FAE5 100%);
  color: #166534;
  border: 1px solid #A7F3D0;
}

.post-time {
  font-size: 12px;
  color: var(--text-muted);
}

.post-header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.delete-btn {
  padding: 4px 12px;
  font-size: 12px;
  border-radius: var(--radius-sm);
}

/* 卡片标题 */
.post-title {
  font-family: 'Noto Serif SC', 'Source Han Serif SC', Georgia, serif;
  font-size: 17px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  line-height: 1.4;
  transition: color 0.2s ease;
}

.post-card:hover .post-title {
  color: var(--primary-color);
}

/* 卡片描述 */
.post-desc {
  font-size: 14px;
  color: var(--text-secondary);
  line-height: 1.6;
  margin-bottom: 14px;
  flex: 1;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* 标签 */
.post-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 16px;
}

.tag {
  padding: 4px 12px;
  background: var(--bg-tertiary);
  color: var(--text-secondary);
  border-radius: var(--radius-sm);
  font-size: 12px;
  transition: all 0.2s ease;
  border: 1px solid transparent;
}

.post-card:hover .tag {
  background: var(--gold-surface);
  color: var(--gold-dark);
  border-color: rgba(184, 134, 11, 0.2);
}

/* 卡片底部 */
.post-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 14px;
  border-top: 1px solid var(--border-light);
  margin-top: auto;
}

.publisher-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.publisher-avatar {
  position: relative;
}

.publisher-avatar :deep(.el-avatar) {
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

.post-card:hover .avatar-ring {
  border-color: var(--gold);
}

.postcard-verified {
}

.publisher-detail {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.publisher-name {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-primary);
  display: flex;
  align-items: center;
  gap: 6px;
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
  display: flex;
  align-items: center;
  gap: 4px;
}

.location-separator {
  margin: 0 4px;
  color: var(--border-color);
}

.location-text {
  display: inline-flex;
  align-items: center;
  gap: 2px;
}

.location-icon {
  font-size: 12px;
  color: var(--text-muted);
  vertical-align: middle;
}
</style>
