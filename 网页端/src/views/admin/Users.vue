<template>
  <div class="admin-users">
    <AdminSidebar />
    <div class="admin-content">
      <div class="page-header">
        <div class="header-content">
          <h1 class="page-title">用户管理</h1>
          <p class="page-subtitle">管理和审核平台用户</p>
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
              v-model="search"
              placeholder="搜索用户名/昵称"
              class="search-input"
              @keyup.enter="fetchUsers"
              clearable
            />
          </div>
          
          <div class="filter-item">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/>
              <polyline points="9 22 9 12 15 12 15 22"/>
            </svg>
            <el-select v-model="filterCollege" placeholder="选择学院" clearable class="filter-select" popper-class="admin-select-dropdown" @change="fetchUsers">
              <el-option v-for="college in collegeOptions" :key="college" :label="college" :value="college" />
            </el-select>
          </div>
          
          <div class="filter-item">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <rect x="3" y="4" width="18" height="18" rx="2" ry="2"/>
              <line x1="16" y1="2" x2="16" y2="6"/>
              <line x1="8" y1="2" x2="8" y2="6"/>
              <line x1="3" y1="10" x2="21" y2="10"/>
            </svg>
            <el-select v-model="filterYear" placeholder="选择届别" clearable class="filter-select" popper-class="admin-select-dropdown" @change="fetchUsers">
              <el-option v-for="year in yearOptions" :key="year" :label="year + '届'" :value="year" />
            </el-select>
          </div>
        </div>
        
        <div class="action-buttons">
          <button class="action-btn primary" @click="fetchUsers">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polyline points="23 4 23 10 17 10"/>
              <path d="M20.49 15a9 9 0 1 1-2.12-9.36L23 10"/>
            </svg>
            <span>查询</span>
          </button>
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
        <el-table :data="users" v-loading="loading" class="modern-table">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column label="头像" width="80">
            <template #default="{ row }">
              <div class="user-avatar">
                <el-avatar :size="40" :src="getImageUrl(row.avatar)">
                  {{ row.nickname?.charAt(0) }}
                </el-avatar>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="username" label="账号" />
          <el-table-column prop="nickname" label="昵称" />
          <el-table-column prop="college" label="学院" />
          <el-table-column prop="graduationYear" label="届别" width="80" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <span :class="['status-tag', row.status]">
                {{ getStatusText(row.status) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="{ row }">
              <el-dropdown @command="(status) => updateStatus(row.id, status)" trigger="click">
                <button class="action-dropdown-btn">
                  <span>操作</span>
                  <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <polyline points="6 9 12 15 18 9"/>
                  </svg>
                </button>
                <template #dropdown>
                  <el-dropdown-menu class="modern-dropdown">
                    <el-dropdown-item v-if="row.status !== 'active'" command="active">
                      <span class="dropdown-item success">设为正常</span>
                    </el-dropdown-item>
                    <el-dropdown-item v-if="row.status !== 'verified'" command="verified">
                      <span class="dropdown-item info">认证校友</span>
                    </el-dropdown-item>
                    <el-dropdown-item v-if="row.status !== 'disabled'" command="disabled">
                      <span class="dropdown-item danger">禁用账号</span>
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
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
          @current-change="fetchUsers"
          class="modern-pagination"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../../api'
import { ElMessage } from 'element-plus'
import AdminSidebar from '../../components/AdminSidebar.vue'
import { getImageUrl } from '../../utils/image'

const users = ref([])
const loading = ref(false)
const search = ref('')
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)
const filterCollege = ref('')
const filterYear = ref('')
const collegeOptions = ref([])
const yearOptions = ref([])

const getStatusText = (status) => {
  const statusMap = {
    active: '正常',
    verified: '已认证',
    disabled: '禁用'
  }
  return statusMap[status] || status
}

const fetchUsers = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value - 1,
      size: pageSize.value,
      search: search.value,
      college: filterCollege.value,
      graduationYear: filterYear.value
    }
    const data = await api.getAdminUsers(params)
    users.value = data.content || data.list || []
    total.value = data.totalElements || data.total || 0
    
    if (users.value.length > 0) {
      const colleges = new Set()
      const years = new Set()
      users.value.forEach(user => {
        if (user.college) colleges.add(user.college)
        if (user.graduationYear) years.add(user.graduationYear)
      })
      collegeOptions.value = Array.from(colleges)
      yearOptions.value = Array.from(years).sort((a, b) => b - a)
    }
  } catch (error) {
    ElMessage.error('获取用户列表失败')
  } finally {
    loading.value = false
  }
}

const updateStatus = async (userId, status) => {
  try {
    await api.updateUserStatus(userId, status)
    ElMessage.success('状态更新成功')
    fetchUsers()
  } catch (error) {
    ElMessage.error('状态更新失败')
  }
}

const resetFilter = () => {
  search.value = ''
  filterCollege.value = ''
  filterYear.value = ''
  currentPage.value = 1
  fetchUsers()
}

onMounted(() => {
  fetchUsers()
})
</script>

<style scoped>
.admin-users {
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

.search-input,
.filter-select {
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

.action-btn.primary {
  background: var(--admin-gradient-primary);
  border-color: transparent;
  color: white;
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

.modern-table :deep(.el-table--striped .el-table__body tr.el-table__row--striped td) {
  background: rgba(255, 255, 255, 0.02);
}

.user-avatar {
  display: flex;
  align-items: center;
  justify-content: center;
}

.user-avatar :deep(.el-avatar) {
  background: var(--admin-gradient-primary);
  color: white;
  font-weight: 600;
  border: 2px solid var(--admin-border);
}

.status-tag {
  display: inline-flex;
  align-items: center;
  padding: 6px 12px;
  border-radius: var(--admin-radius-sm);
  font-size: 12px;
  font-weight: 500;
}

.status-tag.active {
  background: rgba(72, 187, 120, 0.1);
  color: var(--admin-success);
  border: 1px solid rgba(72, 187, 120, 0.3);
}

.status-tag.verified {
  background: rgba(99, 179, 237, 0.1);
  color: var(--admin-info);
  border: 1px solid rgba(99, 179, 237, 0.3);
}

.status-tag.disabled {
  background: rgba(252, 129, 129, 0.1);
  color: var(--admin-danger);
  border: 1px solid rgba(252, 129, 129, 0.3);
}

.action-dropdown-btn {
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

.action-dropdown-btn:hover {
  background: var(--admin-gradient-primary);
  border-color: transparent;
  color: white;
}

.modern-dropdown {
  background: var(--admin-bg-secondary);
  border: 1px solid var(--admin-border);
  border-radius: var(--admin-radius-md);
  padding: 8px;
}

.dropdown-item {
  display: block;
  padding: 8px 16px;
  border-radius: var(--admin-radius-sm);
  font-size: 13px;
}

.dropdown-item.success {
  color: var(--admin-success);
}

.dropdown-item.info {
  color: var(--admin-info);
}

.dropdown-item.danger {
  color: var(--admin-danger);
}

.modern-dropdown :deep(.el-dropdown-menu__item):hover {
  background: var(--admin-bg-tertiary);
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

@media (max-width: 992px) {
  .filter-section {
    flex-direction: column;
    align-items: stretch;
  }

  .filter-group {
    flex-direction: column;
  }

  .filter-item {
    min-width: 100%;
  }

  .action-buttons {
    justify-content: flex-end;
  }
}
</style>
