<template>
  <div class="admin-contact-requests">
    <AdminSidebar />
    <div class="admin-content">
      <div class="page-header">
        <div class="header-content">
          <h1 class="page-title">联系申请管理</h1>
          <p class="page-subtitle">查看和管理用户之间的联系申请</p>
        </div>
      </div>

      <div class="stats-grid">
        <div class="stat-card">
          <div class="stat-icon">
            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/>
              <circle cx="9" cy="7" r="4"/>
              <path d="M23 21v-2a4 4 0 0 0-3-3.87"/>
              <path d="M16 3.13a4 4 0 0 1 0 7.75"/>
            </svg>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.total }}</div>
            <div class="stat-label">总申请数</div>
          </div>
        </div>
        <div class="stat-card pending">
          <div class="stat-icon">
            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="12" cy="12" r="10"/>
              <polyline points="12 6 12 12 16 14"/>
            </svg>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.pending }}</div>
            <div class="stat-label">待处理</div>
          </div>
        </div>
        <div class="stat-card approved">
          <div class="stat-icon">
            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/>
              <polyline points="22 4 12 14.01 9 11.01"/>
            </svg>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.approved }}</div>
            <div class="stat-label">已通过</div>
          </div>
        </div>
        <div class="stat-card rejected">
          <div class="stat-icon">
            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="12" cy="12" r="10"/>
              <line x1="15" y1="9" x2="9" y2="15"/>
              <line x1="9" y1="9" x2="15" y2="15"/>
            </svg>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.rejected }}</div>
            <div class="stat-label">已拒绝</div>
          </div>
        </div>
      </div>

      <div class="filter-section">
        <div class="filter-group">
          <div class="filter-item">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polygon points="22 3 2 3 10 12.46 10 19 14 21 14 12.46 22 3"/>
            </svg>
            <el-select v-model="filterStatus" placeholder="筛选状态" clearable @change="fetchRequests" class="filter-select" popper-class="admin-select-dropdown">
              <el-option label="待处理" value="pending" />
              <el-option label="已通过" value="approved" />
              <el-option label="已拒绝" value="rejected" />
            </el-select>
          </div>
          <div class="filter-item search-item">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="11" cy="11" r="8"/>
              <path d="m21 21-4.35-4.35"/>
            </svg>
            <el-input
              v-model="searchKeyword"
              placeholder="搜索用户账号、昵称或帖子内容..."
              clearable
              class="search-input"
            />
          </div>
        </div>

        <div class="action-buttons">
          <button class="action-btn" @click="fetchRequests">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M21 2v6h-6"/>
              <path d="M3 12a9 9 0 0 1 15-6.7L21 8"/>
              <path d="M3 22v-6h6"/>
              <path d="M21 12a9 9 0 0 1-15 6.7L3 16"/>
            </svg>
            <span>刷新</span>
          </button>
        </div>
      </div>

      <div class="table-container">
        <el-table :data="filteredRequests" v-loading="loading" class="modern-table">
          <el-table-column prop="id" label="ID" width="80">
            <template #default="{ row }">
              <span class="id-badge">#{{ row.id }}</span>
            </template>
          </el-table-column>
          <el-table-column label="申请人" width="150">
            <template #default="{ row }">
              <div class="user-cell">
                <div class="user-avatar">
                  <el-avatar :size="32" :src="getImageUrl(row.requesterAvatar)">
                    {{ row.requesterName?.charAt(0) }}
                  </el-avatar>
                </div>
                <div class="user-info">
                  <div class="user-name">{{ row.requesterName }}</div>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="接收人" width="120">
            <template #default="{ row }">
              <span class="user-name">{{ row.targetUserName }}</span>
            </template>
          </el-table-column>
          <el-table-column label="帖子" min-width="200">
            <template #default="{ row }">
              <div class="post-cell">
                <div class="post-title">{{ row.postTitle || '帖子已删除' }}</div>
                <div class="post-id">ID: {{ row.postId }}</div>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="申请消息" min-width="250">
            <template #default="{ row }">
              <el-popover
                placement="top"
                :width="400"
                trigger="hover"
                :content="row.message"
              >
                <template #reference>
                  <div class="message-text">{{ row.message || '-' }}</div>
                </template>
              </el-popover>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <span class="status-tag" :class="getStatusClass(row.status)">
                {{ getStatusText(row.status) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="申请时间" width="180">
            <template #default="{ row }">
              <div class="time-cell">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <circle cx="12" cy="12" r="10"/>
                  <polyline points="12 6 12 12 16 14"/>
                </svg>
                <span>{{ formatDate(row.createdAt) }}</span>
              </div>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <div class="pagination-container">
        <el-pagination 
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="fetchRequests"
          class="modern-pagination"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import api from '../../api'
import { ElMessage } from 'element-plus'
import AdminSidebar from '../../components/AdminSidebar.vue'
import { getImageUrl } from '../../utils/image'

const requests = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)
const filterStatus = ref('')
const searchKeyword = ref('')
const stats = ref({
  total: 0,
  pending: 0,
  approved: 0,
  rejected: 0
})

const filteredRequests = computed(() => {
  if (!searchKeyword.value) return requests.value
  const keyword = searchKeyword.value.toLowerCase()
  return requests.value.filter(r =>
    r.requesterName?.toLowerCase().includes(keyword) ||
    r.requesterUsername?.toLowerCase().includes(keyword) ||
    r.targetUserName?.toLowerCase().includes(keyword) ||
    r.targetUserUsername?.toLowerCase().includes(keyword) ||
    r.postTitle?.toLowerCase().includes(keyword) ||
    r.message?.toLowerCase().includes(keyword)
  )
})

const fetchStats = async () => {
  try {
    const res = await api.getAdminContactRequestStats()
    stats.value = res
  } catch (error) {
  }
}

const fetchRequests = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value - 1,
      size: pageSize.value
    }
    if (filterStatus.value) {
      params.status = filterStatus.value
    }

    const res = await api.getAdminContactRequests(params)
    requests.value = res.content
    total.value = res.totalElements
  } catch (error) {
    ElMessage.error('获取数据失败')
  } finally {
    loading.value = false
  }
}

const getStatusClass = (status) => {
  const types = {
    pending: 'warning',
    approved: 'success',
    rejected: 'danger'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    pending: '待处理',
    approved: '已通过',
    rejected: '已拒绝'
  }
  return texts[status] || status
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

onMounted(() => {
  fetchStats()
  fetchRequests()
})
</script>

<style scoped>
.admin-contact-requests {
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

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 32px;
}

.stat-card {
  background: var(--admin-bg-secondary);
  border: 1px solid var(--admin-border);
  border-radius: var(--admin-radius-lg);
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  transition: border-color 0.2s ease;
  position: relative;
  overflow: hidden;
}

.stat-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 4px;
  height: 100%;
  background: var(--admin-primary);
}

.stat-card.pending::before {
  background: var(--admin-warning);
}

.stat-card.approved::before {
  background: var(--admin-success);
}

.stat-card.rejected::before {
  background: var(--admin-danger);
}

.stat-card:hover {
  border-color: var(--admin-border-accent);
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: var(--admin-radius-md);
  background: var(--admin-bg-tertiary);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--admin-primary);
  flex-shrink: 0;
}

.stat-card.pending .stat-icon {
  color: var(--admin-warning);
}

.stat-card.approved .stat-icon {
  color: var(--admin-success);
}

.stat-card.rejected .stat-icon {
  color: var(--admin-danger);
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--admin-text-primary);
  line-height: 1;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 13px;
  color: var(--admin-text-muted);
  font-weight: 500;
}

.filter-section {
  background: var(--admin-bg-secondary);
  border: 1px solid var(--admin-border);
  border-radius: var(--admin-radius-xl);
  padding: 24px;
  margin-bottom: 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
  transition: border-color 0.2s ease;
}

.filter-section:hover {
  border-color: var(--admin-border-accent);
}

.filter-group {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
  flex: 1;
}

.filter-item {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
  min-width: 200px;
}

.filter-item svg {
  color: var(--admin-text-muted);
  flex-shrink: 0;
}

.filter-select {
  flex: 1;
}

.filter-select :deep(.el-input__wrapper) {
  background: var(--admin-bg-tertiary);
  border: 1px solid var(--admin-border);
  border-radius: var(--admin-radius-md);
  box-shadow: none;
  transition: border-color 0.2s ease;
}

.filter-select :deep(.el-input__wrapper:hover) {
  border-color: var(--admin-border-accent);
}

.filter-select :deep(.el-input__wrapper.is-focus) {
  border-color: var(--admin-primary);
}

.filter-select :deep(.el-input__inner) {
  color: var(--admin-text-primary);
}

.search-item {
  min-width: 280px;
}

.search-input {
  flex: 1;
}

.search-input :deep(.el-input__wrapper) {
  background: var(--admin-bg-tertiary);
  border: 1px solid var(--admin-border);
  border-radius: var(--admin-radius-md);
  box-shadow: none;
  transition: border-color 0.2s ease;
}

.search-input :deep(.el-input__wrapper:hover) {
  border-color: var(--admin-border-accent);
}

.search-input :deep(.el-input__wrapper.is-focus) {
  border-color: var(--admin-primary);
}

.search-input :deep(.el-input__inner) {
  color: var(--admin-text-primary);
}

.search-input :deep(.el-input__inner::placeholder) {
  color: var(--admin-text-muted);
}

.action-buttons {
  display: flex;
  gap: 12px;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: var(--admin-bg-tertiary);
  border: 1px solid var(--admin-border);
  border-radius: var(--admin-radius-md);
  color: var(--admin-text-secondary);
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
}

.action-btn:hover {
  border-color: var(--admin-border-accent);
  color: var(--admin-text-primary);
}

.table-container {
  background: var(--admin-bg-secondary);
  border: 1px solid var(--admin-border);
  border-radius: var(--admin-radius-xl);
  padding: 24px;
  margin-bottom: 24px;
  transition: border-color 0.2s ease;
}

.table-container:hover {
  border-color: var(--admin-border-accent);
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

.id-badge {
  display: inline-flex;
  align-items: center;
  padding: 4px 10px;
  background: var(--admin-bg-tertiary);
  border: 1px solid var(--admin-border);
  border-radius: var(--admin-radius-sm);
  font-size: 12px;
  font-weight: 600;
  color: var(--admin-text-secondary);
  font-family: 'Courier New', monospace;
}

.user-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-avatar {
  flex-shrink: 0;
}

.user-avatar :deep(.el-avatar) {
  background: var(--admin-bg-tertiary);
  border: 1px solid var(--admin-border);
  color: var(--admin-text-primary);
}

.user-info {
  display: flex;
  flex-direction: column;
}

.user-name {
  font-weight: 500;
  color: var(--admin-text-primary);
  font-size: 14px;
}

.post-cell {
  display: flex;
  flex-direction: column;
}

.post-title {
  color: var(--admin-text-primary);
  font-weight: 500;
  font-size: 13px;
}

.post-id {
  color: var(--admin-text-muted);
  font-size: 12px;
  margin-top: 2px;
}

.message-text {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 180px;
  font-size: 13px;
  color: var(--admin-text-secondary);
}

.status-tag {
  display: inline-flex;
  align-items: center;
  padding: 6px 12px;
  border-radius: var(--admin-radius-sm);
  font-size: 12px;
  font-weight: 500;
}

.status-tag.warning {
  background: rgba(237, 137, 54, 0.1);
  color: var(--admin-warning);
  border: 1px solid rgba(237, 137, 54, 0.3);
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

.time-cell {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--admin-text-secondary);
  font-size: 13px;
}

.time-cell svg {
  color: var(--admin-text-muted);
  flex-shrink: 0;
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

.modern-pagination :deep(.el-pagination__total) {
  color: var(--admin-text-muted);
}
</style>
