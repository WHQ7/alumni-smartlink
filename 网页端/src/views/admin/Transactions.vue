<template>
  <div class="admin-transactions">
    <AdminSidebar />
    <div class="admin-content">
      <div class="page-header">
        <div class="header-content">
          <h1 class="page-title">热门项目</h1>
          <p class="page-subtitle">查看平台热门项目排行</p>
        </div>
      </div>

      <div class="filter-section">
        <div class="filter-group">
          <div class="filter-item">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="11" cy="11" r="8"/>
              <line x1="21" y1="21" x2="16.65" y2="16.65"/>
            </svg>
            <el-input
              v-model="keyword"
              placeholder="搜索标题或内容"
              clearable
              @clear="fetchProjects"
              @keyup.enter="fetchProjects"
              class="search-input"
            >
              <template #append>
                <el-button @click="fetchProjects">搜索</el-button>
              </template>
            </el-input>
          </div>

          <div class="filter-item">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polygon points="22 3 2 3 10 12.46 10 19 14 21 14 12.46 22 3"/>
            </svg>
            <el-select v-model="type" placeholder="帖子类型" clearable @change="fetchProjects" class="filter-select" popper-class="admin-select-dropdown">
              <el-option label="全部" value="" />
              <el-option label="需求" value="need" />
              <el-option label="供给" value="supply" />
            </el-select>
          </div>
        </div>

        <div class="action-buttons">
          <button class="action-btn" @click="resetFilter">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M3 12a9 9 0 1 0 9-9 9.75 9.75 0 0 0-6.74 2.74L3 8"/>
              <path d="M3 3v5h5"/>
            </svg>
            <span>重置</span>
          </button>
        </div>
      </div>

      <div class="table-container">
        <el-table :data="projects" v-loading="loading" class="modern-table">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column label="类型" width="100">
            <template #default="{ row }">
              <span class="type-tag" :class="row.type">
                {{ row.type === 'need' ? '需求' : '供给' }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="标题" min-width="200">
            <template #default="{ row }">
              <div class="title-cell">
                <span class="title-text">{{ row.title }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="发布者" width="150">
            <template #default="{ row }">
              <div class="user-cell">
                <div class="user-name">{{ row.userNickname }}</div>
                <div class="user-meta">{{ row.userCollege }}</div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="category" label="分类" width="120" />
          <el-table-column label="浏览量" width="100" sortable>
            <template #default="{ row }">
              <div class="view-count">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/>
                  <circle cx="12" cy="12" r="3"/>
                </svg>
                <span>{{ row.viewCount || 0 }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <span class="status-tag" :class="getStatusClass(row.status)">
                {{ getStatusText(row.status) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="发布时间" width="180">
            <template #default="{ row }">
              {{ formatDate(row.createdAt) }}
            </template>
          </el-table-column>
        </el-table>
      </div>

      <div class="pagination-container">
        <el-pagination 
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="total"
          layout="prev, pager, next"
          @current-change="fetchProjects"
          class="modern-pagination"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../../api'
import AdminSidebar from '../../components/AdminSidebar.vue'

const projects = ref([])
const loading = ref(false)
const keyword = ref('')
const type = ref('')
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)

const getStatusClass = (s) => {
  const map = { pending: 'warning', published: 'success', closed: 'info' }
  return map[s] || 'info'
}

const getStatusText = (s) => {
  const map = { pending: '待审核', published: '已发布', closed: '已关闭' }
  return map[s] || s
}

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleString()
}

const fetchProjects = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value - 1,
      size: pageSize.value,
      type: type.value,
      keyword: keyword.value
    }

    const res = await api.getHotProjects(params)
    projects.value = res.content
    total.value = res.totalElements
  } catch (error) {
  } finally {
    loading.value = false
  }
}

const resetFilter = () => {
  keyword.value = ''
  type.value = ''
  currentPage.value = 1
  fetchProjects()
}

onMounted(() => {
  fetchProjects()
})
</script>

<style scoped>
.admin-transactions {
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

.search-input {
  flex: 1;
}

.search-input :deep(.el-input__wrapper),
.filter-select :deep(.el-input__wrapper) {
  background: var(--admin-bg-tertiary);
  border: 1px solid var(--admin-border);
  border-radius: var(--admin-radius-md);
  box-shadow: none;
  transition: border-color 0.2s ease;
}

.search-input :deep(.el-input__wrapper:hover),
.filter-select :deep(.el-input__wrapper:hover) {
  border-color: var(--admin-border-accent);
}

.search-input :deep(.el-input__wrapper.is-focus),
.filter-select :deep(.el-input__wrapper.is-focus) {
  border-color: var(--admin-primary);
}

.search-input :deep(.el-input__inner),
.filter-select :deep(.el-input__inner) {
  color: var(--admin-text-primary);
}

.search-input :deep(.el-input-group__append) {
  background: var(--admin-gradient-primary);
  border: none;
  color: white;
}

.search-input :deep(.el-input-group__append .el-button) {
  color: white;
}

.filter-select {
  max-width: 200px;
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

.type-tag {
  display: inline-flex;
  align-items: center;
  padding: 4px 12px;
  border-radius: var(--admin-radius-sm);
  font-size: 12px;
  font-weight: 500;
}

.type-tag.need {
  background: rgba(252, 129, 129, 0.1);
  color: var(--admin-danger);
  border: 1px solid rgba(252, 129, 129, 0.3);
}

.type-tag.supply {
  background: rgba(72, 187, 120, 0.1);
  color: var(--admin-success);
  border: 1px solid rgba(72, 187, 120, 0.3);
}

.title-cell {
  display: flex;
  flex-direction: column;
}

.title-text {
  font-weight: 500;
  color: var(--admin-text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.user-cell {
  display: flex;
  flex-direction: column;
}

.user-name {
  font-weight: 500;
  color: var(--admin-text-primary);
}

.user-meta {
  font-size: 12px;
  color: var(--admin-text-muted);
  margin-top: 2px;
}

.view-count {
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 600;
  color: var(--admin-primary);
}

.view-count svg {
  color: var(--admin-primary);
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

.status-tag.info {
  background: rgba(99, 179, 237, 0.1);
  color: var(--admin-info);
  border: 1px solid rgba(99, 179, 237, 0.3);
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
</style>
