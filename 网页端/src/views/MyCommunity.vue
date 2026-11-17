<template>
  <div class="my-community page-container">
    <div class="container">
      <div class="page-header">
        <el-button @click="$router.back()" text>
          <el-icon><ArrowLeft /></el-icon>
          返回
        </el-button>
        <h1>我的动态</h1>
      </div>

      <div class="stats-card">
        <div class="stat-item">
          <div class="stat-value">{{ myPosts.length }}</div>
          <div class="stat-label">发布动态</div>
        </div>
        <div class="stat-item">
          <div class="stat-value">{{ totalLikes }}</div>
          <div class="stat-label">获得点赞</div>
        </div>
        <div class="stat-item">
          <div class="stat-value">{{ totalComments }}</div>
          <div class="stat-label">收到评论</div>
        </div>
      </div>

      <div class="post-list" v-loading="loading">
        <div class="post-item" v-for="post in myPosts" :key="post.id">
          <div class="post-header">
            <div class="post-info">
              <div class="post-time">{{ formatTime(post.createdAt) }}</div>
            </div>
            <div class="post-actions">
              <button class="action-btn edit-btn" @click="editPost(post)" title="编辑">
                <el-icon><Edit /></el-icon>
                <span>编辑</span>
              </button>
              <button class="action-btn delete-btn" @click="deletePost(post.id)" title="删除">
                <el-icon><Delete /></el-icon>
                <span>删除</span>
              </button>
            </div>
          </div>

          <div class="post-content">{{ post.content }}</div>

          <div class="post-images" v-if="post.images && post.images.length > 0">
            <el-image
              v-for="(img, index) in post.images"
              :key="index"
              :src="getImageUrl(img.imageUrl)"
              :preview-src-list="post.images.map(i => getImageUrl(i.imageUrl))"
              :initial-index="index"
              fit="cover"
              class="post-image"
            />
          </div>

          <div class="post-stats">
            <span><el-icon><StarFilled /></el-icon> {{ post.likeCount || 0 }} 点赞</span>
            <span><el-icon><ChatDotRound /></el-icon> {{ post.commentCount || 0 }} 评论</span>
          </div>
        </div>

        <el-empty v-if="!loading && myPosts.length === 0" description="暂无动态">
          <el-button type="primary" @click="$router.push('/community')">去发布</el-button>
        </el-empty>
      </div>
    </div>

    <el-dialog v-model="editDialogVisible" title="编辑动态" width="500px">
      <el-input
        v-model="editPostData.content"
        type="textarea"
        :rows="4"
        placeholder="分享你的想法..."
      />
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="updatePost" :loading="updating">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useUserStore } from '../stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, StarFilled, ChatDotRound, Edit, Delete } from '@element-plus/icons-vue'
import api from '../api'
import dayjs from 'dayjs'
import relativeTime from 'dayjs/plugin/relativeTime'
import 'dayjs/locale/zh-cn'
import { getImageUrl } from '../utils/image'

dayjs.extend(relativeTime)
dayjs.locale('zh-cn')

const userStore = useUserStore()
const loading = ref(false)
const updating = ref(false)
const myPosts = ref([])

const editDialogVisible = ref(false)
const editPostData = reactive({
  id: null,
  content: ''
})

const totalLikes = computed(() => {
  return myPosts.value.reduce((sum, post) => sum + (post.likeCount || 0), 0)
})

const totalComments = computed(() => {
  return myPosts.value.reduce((sum, post) => sum + (post.commentCount || 0), 0)
})

const formatTime = (time) => {
  if (!time) return ''
  return dayjs(time).format('YYYY-MM-DD HH:mm')
}

const fetchMyPosts = async () => {
  loading.value = true
  try {
    const res = await api.getMyCommunityPosts()
    const posts = res.list || res || []
    myPosts.value = posts.map(post => {
      let images = post.images || []
      if (images.length > 0 && typeof images[0] === 'string') {
        images = images.map(img => ({ imageUrl: img }))
      }
      return {
        ...post,
        images
      }
    })
    
    for (const post of myPosts.value) {
      try {
        const comments = await api.getCommunityComments(post.id)
        const commentList = comments.list || comments || []
        post.commentCount = commentList.length
      } catch (e) {
        post.commentCount = 0
      }
    }
  } catch (error) {
    ElMessage.error('获取动态失败')
  } finally {
    loading.value = false
  }
}

const editPost = (post) => {
  editPostData.id = post.id
  editPostData.content = post.content
  editDialogVisible.value = true
}

const updatePost = async () => {
  if (!editPostData.content.trim()) {
    ElMessage.warning('请输入内容')
    return
  }

  updating.value = true
  try {
    await api.updateCommunityPost(editPostData.id, { content: editPostData.content })
    const post = myPosts.value.find(p => p.id === editPostData.id)
    if (post) {
      post.content = editPostData.content
    }
    editDialogVisible.value = false
    ElMessage.success('更新成功')
  } catch (error) {
    ElMessage.error('更新失败')
  } finally {
    updating.value = false
  }
}

const deletePost = async (postId) => {
  try {
    await ElMessageBox.confirm('确定删除这条动态吗？', '提示', {
      type: 'warning'
    })
    await api.deleteCommunityPost(postId)
    myPosts.value = myPosts.value.filter(p => p.id !== postId)
    ElMessage.success('删除成功')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  fetchMyPosts()
})
</script>

<style scoped>
.my-community {
  padding-bottom: 40px;
}

.page-header {
  position: relative;
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 24px;
  padding-bottom: 20px;
}

.page-header::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 1px;
  background: linear-gradient(90deg, var(--gold) 0%, transparent 100%);
}

.page-header :deep(.el-button) {
  color: var(--text-secondary);
  font-weight: 500;
}

.page-header :deep(.el-button:hover) {
  color: var(--primary-color);
}

.page-header h1 {
  font-family: 'Noto Serif SC', 'Source Han Serif SC', Georgia, serif;
  font-size: 24px;
  font-weight: 700;
  color: var(--text-primary);
  letter-spacing: 2px;
}

.stats-card {
  position: relative;
  display: flex;
  justify-content: space-around;
  background: var(--gradient-primary);
  border-radius: var(--radius-lg);
  padding: 32px;
  margin-bottom: 24px;
  color: #fff;
  overflow: hidden;
}

.stats-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: var(--gradient-gold);
}

.stats-card::after {
  content: '';
  position: absolute;
  top: 16px;
  right: 16px;
  width: 80px;
  height: 80px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 50%;
}

.stats-card .stat-item {
  position: relative;
  text-align: center;
  z-index: 1;
}

.stats-card .stat-value {
  font-family: 'Noto Serif SC', 'Source Han Serif SC', Georgia, serif;
  font-size: 36px;
  font-weight: 700;
}

.stats-card .stat-label {
  font-size: 13px;
  opacity: 0.9;
  margin-top: 8px;
  letter-spacing: 1px;
}

.post-list {
  min-height: 300px;
}

.post-item {
  position: relative;
  background: var(--bg-secondary);
  border-radius: var(--radius-lg);
  padding: 24px;
  margin-bottom: 16px;
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-color);
  transition: all 0.25s ease;
  overflow: hidden;
}

.post-item::before {
  content: '';
  position: absolute;
  top: 12px;
  left: 12px;
  width: 16px;
  height: 16px;
  border-top: 2px solid var(--border-color);
  border-left: 2px solid var(--border-color);
  transition: border-color 0.2s ease;
}

.post-item::after {
  content: '';
  position: absolute;
  bottom: 12px;
  right: 12px;
  width: 16px;
  height: 16px;
  border-bottom: 2px solid var(--border-color);
  border-right: 2px solid var(--border-color);
  transition: border-color 0.2s ease;
}

.post-item:hover {
  box-shadow: var(--shadow-lg);
  border-color: transparent;
}

.post-item:hover::before,
.post-item:hover::after {
  border-color: var(--gold);
}

.post-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.post-time {
  font-size: 13px;
  color: var(--text-muted);
}

.post-actions {
  display: flex;
  gap: 8px;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 6px 12px;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-sm);
  background: var(--bg-secondary);
  color: var(--text-secondary);
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
}

.action-btn:hover {
  transform: translateY(-1px);
}

.action-btn .el-icon {
  font-size: 14px;
}

.edit-btn:hover {
  border-color: var(--primary-color);
  color: var(--primary-color);
  background: var(--primary-surface);
}

.delete-btn:hover {
  border-color: var(--danger-color);
  color: var(--danger-color);
  background: rgba(197, 48, 48, 0.08);
}

.post-content {
  font-size: 15px;
  line-height: 1.7;
  color: var(--text-primary);
  margin-bottom: 16px;
  white-space: pre-wrap;
}

.post-images {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-bottom: 16px;
}

.post-image {
  width: 120px;
  height: 120px;
  border-radius: var(--radius-md);
}

.post-stats {
  display: flex;
  gap: 24px;
  padding-top: 16px;
  border-top: 1px solid var(--border-light);
  font-size: 14px;
  color: var(--text-secondary);
}

.post-stats span {
  display: flex;
  align-items: center;
  gap: 6px;
  transition: color 0.2s ease;
}

.post-stats span:hover {
  color: var(--gold);
}

.post-stats .el-icon {
  font-size: 16px;
}
</style>
