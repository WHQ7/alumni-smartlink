<template>
  <div class="admin-community">
    <AdminSidebar />
    <div class="admin-content">
      <div class="page-header">
        <div class="header-content">
          <h1 class="page-title">校友圈管理</h1>
          <p class="page-subtitle">管理校友圈的帖子和评论</p>
        </div>
      </div>

      <div class="tabs-container">
        <el-tabs v-model="activeTab" @tab-change="handleTabChange" class="modern-tabs">
          <el-tab-pane label="帖子管理" name="posts">
            <div class="table-container">
              <el-table :data="posts" v-loading="loading" class="modern-table">
                <el-table-column prop="id" label="ID" width="80" />
                <el-table-column prop="username" label="发布者" width="120">
                  <template #default="{ row }">
                    {{ row.nickname || row.username || `用户${row.userId}` }}
                  </template>
                </el-table-column>
                <el-table-column prop="content" label="内容" min-width="300">
                  <template #default="{ row }">
                    <div class="content-cell">
                      {{ row.content.length > 100 ? row.content.substring(0, 100) + '...' : row.content }}
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="likeCount" label="点赞数" width="80" />
                <el-table-column prop="createdAt" label="发布时间" width="180">
                  <template #default="{ row }">
                    {{ new Date(row.createdAt).toLocaleString() }}
                  </template>
                </el-table-column>
                <el-table-column label="状态" width="100">
                  <template #default="{ row }">
                    <span class="status-tag" :class="row.deleted ? 'danger' : 'success'">
                      {{ row.deleted ? '已删除' : '正常' }}
                    </span>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="200">
                  <template #default="{ row }">
                    <div class="action-buttons">
                      <button class="action-btn small" @click="viewPost(row)">
                        <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                          <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/>
                          <circle cx="12" cy="12" r="3"/>
                        </svg>
                        <span>查看</span>
                      </button>
                      <button 
                        v-if="!row.deleted"
                        class="action-btn small danger"
                        @click="deletePost(row.id)"
                      >
                        <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                          <polyline points="3 6 5 6 21 6"/>
                          <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/>
                        </svg>
                        <span>删除</span>
                      </button>
                    </div>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <div class="pagination-container">
              <el-pagination 
                v-model:current-page="postPage"
                :page-size="pageSize"
                :total="postTotal"
                layout="prev, pager, next"
                @current-change="fetchPosts"
                class="modern-pagination"
              />
            </div>
          </el-tab-pane>

          <el-tab-pane label="评论管理" name="comments">
            <div class="table-container">
              <el-table :data="comments" v-loading="commentLoading" class="modern-table">
                <el-table-column prop="id" label="ID" width="80" />
                <el-table-column prop="postId" label="帖子ID" width="100" />
                <el-table-column prop="username" label="评论者" width="120">
                  <template #default="{ row }">
                    {{ row.nickname || row.username || `用户${row.userId}` }}
                  </template>
                </el-table-column>
                <el-table-column prop="content" label="评论内容" min-width="300" />
                <el-table-column prop="createdAt" label="评论时间" width="180">
                  <template #default="{ row }">
                    {{ new Date(row.createdAt).toLocaleString() }}
                  </template>
                </el-table-column>
                <el-table-column label="状态" width="100">
                  <template #default="{ row }">
                    <span class="status-tag" :class="row.deleted ? 'danger' : 'success'">
                      {{ row.deleted ? '已删除' : '正常' }}
                    </span>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="120">
                  <template #default="{ row }">
                    <button 
                      v-if="!row.deleted"
                      class="action-btn small danger"
                      @click="deleteComment(row.id)"
                    >
                      <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <polyline points="3 6 5 6 21 6"/>
                        <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/>
                      </svg>
                      <span>删除</span>
                    </button>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <div class="pagination-container">
              <el-pagination 
                v-model:current-page="commentPage"
                :page-size="pageSize"
                :total="commentTotal"
                layout="prev, pager, next"
                @current-change="fetchComments"
                class="modern-pagination"
              />
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>

    <el-dialog v-model="dialogVisible" title="帖子详情" width="600px" class="modern-dialog">
      <div class="post-detail" v-if="currentPost">
        <div class="detail-item">
          <label>发布者：</label>
          <span>{{ currentPost.nickname || currentPost.username || `用户${currentPost.userId}` }}</span>
        </div>
        <div class="detail-item">
          <label>发布时间：</label>
          <span>{{ new Date(currentPost.createdAt).toLocaleString() }}</span>
        </div>
        <div class="detail-item">
          <label>点赞数：</label>
          <span>{{ currentPost.likeCount || 0 }}</span>
        </div>
        <div class="detail-item">
          <label>内容：</label>
          <p class="content-text">{{ currentPost.content }}</p>
        </div>
        <div class="detail-item" v-if="currentPost.images && currentPost.images.length > 0">
          <label>图片：</label>
          <div class="images-list">
            <el-image
              v-for="(img, index) in currentPost.images"
              :key="index"
              :src="getImageUrl(img.imageUrl)"
              :preview-src-list="currentPost.images.map(i => getImageUrl(i.imageUrl))"
              :initial-index="index"
              fit="cover"
              class="post-image"
            />
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../../api'
import { ElMessage, ElMessageBox } from 'element-plus'
import AdminSidebar from '../../components/AdminSidebar.vue'
import { getImageUrl } from '../../utils/image'

const activeTab = ref('posts')
const loading = ref(false)
const commentLoading = ref(false)
const posts = ref([])
const comments = ref([])
const postPage = ref(1)
const commentPage = ref(1)
const pageSize = ref(10)
const postTotal = ref(0)
const commentTotal = ref(0)
const dialogVisible = ref(false)
const currentPost = ref(null)

const fetchPosts = async () => {
  loading.value = true
  try {
    const res = await api.getAdminCommunityPosts({
      page: postPage.value - 1,
      size: pageSize.value
    })
    posts.value = res.content || []
    postTotal.value = res.totalElements || 0
  } catch (error) {
    ElMessage.error('获取帖子数据失败')
  } finally {
    loading.value = false
  }
}

const fetchComments = async () => {
  commentLoading.value = true
  try {
    const res = await api.getAdminCommunityComments({
      page: commentPage.value - 1,
      size: pageSize.value
    })
    comments.value = res.content || []
    commentTotal.value = res.totalElements || 0
  } catch (error) {
    ElMessage.error('获取评论数据失败')
  } finally {
    commentLoading.value = false
  }
}

const handleTabChange = (tab) => {
  if (tab === 'posts') {
    fetchPosts()
  } else if (tab === 'comments') {
    fetchComments()
  }
}

const viewPost = (post) => {
  currentPost.value = post
  dialogVisible.value = true
}

const deletePost = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这条帖子吗？', '提示', {
      type: 'warning'
    })
    await api.deleteAdminCommunityPost(id)
    ElMessage.success('删除成功')
    fetchPosts()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const deleteComment = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这条评论吗？', '提示', {
      type: 'warning'
    })
    await api.deleteAdminCommunityComment(id)
    ElMessage.success('删除成功')
    fetchComments()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  fetchPosts()
})
</script>

<style scoped>
.admin-community {
  display: flex;
  min-height: 100vh;
  padding-top: 60px;
  background: var(--admin-bg-primary);
}

.admin-content {
  flex: 1;
  padding: 32px;
  background: var(--admin-bg-primary);
  overflow-y: auto;
}

.page-header {
  margin-bottom: 32px;
}

.page-title {
  font-size: 32px;
  font-weight: 700;
  color: var(--admin-text-primary);
  margin-bottom: 8px;
  background: var(--admin-gradient-primary);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.page-subtitle {
  font-size: 14px;
  color: var(--admin-text-muted);
  font-weight: 400;
}

.tabs-container {
  background: var(--admin-bg-secondary);
  border: 1px solid var(--admin-border);
  border-radius: var(--admin-radius-xl);
  padding: 24px;
  transition: border-color 0.2s ease;
}

.tabs-container:hover {
  border-color: var(--admin-border-accent);
}

.modern-tabs :deep(.el-tabs__header) {
  margin-bottom: 24px;
  border-bottom: 1px solid var(--admin-border);
}

.modern-tabs :deep(.el-tabs__nav-wrap::after) {
  display: none;
}

.modern-tabs :deep(.el-tabs__item) {
  color: var(--admin-text-secondary);
  font-size: 15px;
  font-weight: 500;
  padding: 0 24px;
  height: 48px;
  line-height: 48px;
  transition: color 0.2s ease;
}

.modern-tabs :deep(.el-tabs__item:hover) {
  color: var(--admin-text-primary);
}

.modern-tabs :deep(.el-tabs__item.is-active) {
  color: var(--admin-primary);
  font-weight: 600;
}

.modern-tabs :deep(.el-tabs__active-bar) {
  background: var(--admin-gradient-primary);
  height: 3px;
}

.table-container {
  background: transparent;
  margin-bottom: 24px;
}

.modern-table {
  background: transparent;
}

.modern-table :deep(.el-table__header-wrapper) {
  background: var(--admin-bg-tertiary);
  border-radius: var(--admin-radius-md);
}

.modern-table :deep(.el-table__header th) {
  background: transparent;
  color: var(--admin-text-primary);
  font-weight: 600;
  border-bottom: 1px solid var(--admin-border);
}

.modern-table :deep(.el-table__body tr) {
  background: transparent;
}

.modern-table :deep(.el-table__body tr:hover > td) {
  background: var(--admin-bg-tertiary);
}

.modern-table :deep(.el-table__body td) {
  border-bottom: 1px solid var(--admin-border);
  color: var(--admin-text-primary);
}

.content-cell {
  max-height: 60px;
  overflow: hidden;
  text-overflow: ellipsis;
}

.status-tag {
  display: inline-flex;
  align-items: center;
  padding: 6px 12px;
  border-radius: var(--admin-radius-sm);
  font-size: 12px;
  font-weight: 500;
}

.status-tag.success {
  background: rgba(72, 187, 120, 0.1);
  color: var(--admin-success);
  border: 1px solid rgba(72, 187, 120, 0.3);
}

.status-tag.danger {
  background: rgba(252, 129, 129, 0.1);
  color: var(--admin-danger);
  border: 1px solid rgba(252, 129, 129, 0.3);
}

.action-buttons {
  display: flex;
  gap: 8px;
  align-items: center;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  background: var(--admin-bg-tertiary);
  border: 1px solid var(--admin-border);
  border-radius: var(--admin-radius-md);
  color: var(--admin-text-secondary);
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
}

.action-btn.small {
  padding: 6px 12px;
  font-size: 12px;
}

.action-btn:hover {
  border-color: var(--admin-border-accent);
  color: var(--admin-text-primary);
}

.action-btn.danger:hover {
  background: var(--admin-gradient-danger);
  border-color: transparent;
  color: white;
}

.pagination-container {
  display: flex;
  justify-content: center;
}

.modern-pagination :deep(.el-pagination button),
.modern-pagination :deep(.el-pager li) {
  background: var(--admin-bg-secondary);
  border: 1px solid var(--admin-border);
  color: var(--admin-text-secondary);
  border-radius: var(--admin-radius-sm);
  margin: 0 4px;
  transition: border-color 0.2s ease;
}

.modern-pagination :deep(.el-pagination button:hover),
.modern-pagination :deep(.el-pager li:hover) {
  border-color: var(--admin-border-accent);
  color: var(--admin-text-primary);
}

.modern-pagination :deep(.el-pager li.is-active) {
  background: var(--admin-gradient-primary);
  border-color: transparent;
  color: white;
}

.post-detail {
  padding: 10px;
}

.detail-item {
  margin-bottom: 15px;
}

.detail-item label {
  font-weight: 600;
  color: var(--admin-text-primary);
  margin-right: 10px;
}

.detail-item span {
  color: var(--admin-text-secondary);
}

.content-text {
  margin-top: 8px;
  padding: 12px;
  background: var(--admin-bg-tertiary);
  border: 1px solid var(--admin-border);
  border-radius: var(--admin-radius-md);
  white-space: pre-wrap;
  line-height: 1.6;
  color: var(--admin-text-primary);
}

.images-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 8px;
}

.post-image {
  width: 100px;
  height: 100px;
  border-radius: var(--admin-radius-md);
  border: 1px solid var(--admin-border);
}
</style>
