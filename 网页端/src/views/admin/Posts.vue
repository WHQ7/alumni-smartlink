<template>
  <div class="admin-posts">
    <AdminSidebar />
    <div class="admin-content">
      <div class="page-header">
        <div class="header-content">
          <h1 class="page-title">内容审核</h1>
          <p class="page-subtitle">审核和管理校友发布的供需信息</p>
        </div>
      </div>

      <div class="tabs-container">
        <el-tabs v-model="activeTab" @tab-click="handleTabClick" class="modern-tabs">
          <el-tab-pane label="校友需求" name="needs">
            <div class="filter-section">
              <div class="filter-item">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polygon points="22 3 2 3 10 12.46 10 19 14 21 14 12.46 22 3"/>
                </svg>
                <el-select v-model="status" placeholder="全部状态" @change="fetchNeeds" clearable class="filter-select" popper-class="admin-select-dropdown">
                  <el-option label="全部" value="" />
                  <el-option label="待审核" :value="0" />
                  <el-option label="已通过" :value="1" />
                  <el-option label="已驳回" :value="2" />
                </el-select>
              </div>
            </div>

            <div class="table-container">
              <el-table :data="needs" v-loading="loading" class="modern-table">
                <el-table-column prop="id" label="ID" width="80" />
                <el-table-column prop="title" label="标题" width="200" />
                <el-table-column prop="category" label="分类" width="120" />
                <el-table-column label="内容" min-width="250">
                  <template #default="{ row }">
                    <div class="content-cell">
                      <span v-if="!row.content || row.content.length <= 100">{{ row.content || '无内容' }}</span>
                      <div v-else class="content-truncated">
                        <span>{{ row.content.substring(0, 100) }}...</span>
                        <button class="view-btn" @click="viewPost(row)">查看</button>
                      </div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="createdAt" label="发布时间" width="180">
                  <template #default="{ row }">
                    {{ formatTime(row.createdAt) }}
                  </template>
                </el-table-column>
                <el-table-column prop="status" label="审核状态" width="100">
                  <template #default="{ row }">
                    <span class="status-tag" :class="getStatusClass(row.status)">
                      {{ getStatusText(row.status) }}
                    </span>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="250">
                  <template #default="{ row }">
                    <div class="action-buttons">
                      <button class="action-btn small" @click="viewPost(row)">
                        <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                          <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/>
                          <circle cx="12" cy="12" r="3"/>
                        </svg>
                        <span>查看</span>
                      </button>
                      <el-select 
                        v-model="row.status" 
                        size="small" 
                        class="status-select"
                        popper-class="admin-select-dropdown"
                        @change="(val) => updateNeedStatus(row.id, val)"
                      >
                        <el-option label="待审核" :value="0" />
                        <el-option label="已通过" :value="1" />
                        <el-option label="已驳回" :value="2" />
                      </el-select>
                      <button 
                        v-if="!row.deleted"
                        class="action-btn small danger"
                        @click="deleteNeed(row.id)"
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
                v-model:current-page="needPage"
                :page-size="pageSize"
                :total="needTotal"
                layout="prev, pager, next"
                @current-change="fetchNeeds"
                class="modern-pagination"
              />
            </div>
          </el-tab-pane>

          <el-tab-pane label="校友供应" name="supplies">
            <div class="filter-section">
              <div class="filter-item">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polygon points="22 3 2 3 10 12.46 10 19 14 21 14 12.46 22 3"/>
                </svg>
                <el-select v-model="status" placeholder="全部状态" @change="fetchSupplies" clearable class="filter-select" popper-class="admin-select-dropdown">
                  <el-option label="全部" value="" />
                  <el-option label="待审核" :value="0" />
                  <el-option label="已通过" :value="1" />
                  <el-option label="已驳回" :value="2" />
                </el-select>
              </div>
            </div>

            <div class="table-container">
              <el-table :data="supplies" v-loading="loading" class="modern-table">
                <el-table-column prop="id" label="ID" width="80" />
                <el-table-column prop="title" label="标题" width="200" />
                <el-table-column prop="category" label="分类" width="120" />
                <el-table-column label="内容" min-width="250">
                  <template #default="{ row }">
                    <div class="content-cell">
                      <span v-if="!row.content || row.content.length <= 100">{{ row.content || '无内容' }}</span>
                      <div v-else class="content-truncated">
                        <span>{{ row.content.substring(0, 100) }}...</span>
                        <button class="view-btn" @click="viewPost(row)">查看</button>
                      </div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="createdAt" label="发布时间" width="180">
                  <template #default="{ row }">
                    {{ formatTime(row.createdAt) }}
                  </template>
                </el-table-column>
                <el-table-column prop="status" label="审核状态" width="100">
                  <template #default="{ row }">
                    <span class="status-tag" :class="getStatusClass(row.status)">
                      {{ getStatusText(row.status) }}
                    </span>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="250">
                  <template #default="{ row }">
                    <div class="action-buttons">
                      <button class="action-btn small" @click="viewPost(row)">
                        <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                          <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/>
                          <circle cx="12" cy="12" r="3"/>
                        </svg>
                        <span>查看</span>
                      </button>
                      <el-select 
                        v-model="row.status" 
                        size="small" 
                        class="status-select"
                        popper-class="admin-select-dropdown"
                        @change="(val) => updateSupplyStatus(row.id, val)"
                      >
                        <el-option label="待审核" :value="0" />
                        <el-option label="已通过" :value="1" />
                        <el-option label="已驳回" :value="2" />
                      </el-select>
                      <button 
                        v-if="!row.deleted"
                        class="action-btn small danger"
                        @click="deleteSupply(row.id)"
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
                v-model:current-page="supplyPage"
                :page-size="pageSize"
                :total="supplyTotal"
                layout="prev, pager, next"
                @current-change="fetchSupplies"
                class="modern-pagination"
              />
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>

    <!-- 内容查看模态框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="currentPost.title"
      width="600px"
      class="content-dialog"
      :close-on-click-modal="true"
      :close-on-press-escape="true"
    >
      <div class="dialog-content">
        <div class="content-meta">
          <div class="meta-item">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M20.59 13.41l-7.17 7.17a2 2 0 0 1-2.83 0L2 12V2h10l8.59 8.59a2 2 0 0 1 0 2.82z"/>
              <line x1="7" y1="7" x2="7.01" y2="7"/>
            </svg>
            <span>分类：{{ currentPost.category || '未分类' }}</span>
          </div>
          <div class="meta-item">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="12" cy="12" r="10"/>
              <polyline points="12 6 12 12 16 14"/>
            </svg>
            <span>发布时间：{{ formatTime(currentPost.createdAt) }}</span>
          </div>
          <div class="meta-item">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/>
              <polyline points="22 4 12 14.01 9 11.01"/>
            </svg>
            <span>状态：{{ getStatusText(currentPost.status) }}</span>
          </div>
        </div>
        <div class="content-divider"></div>
        <div class="content-body">
          {{ currentPost.content || '无内容' }}
        </div>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <button class="close-btn" @click="dialogVisible = false">关闭</button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../../api'
import { ElMessage, ElMessageBox } from 'element-plus'
import AdminSidebar from '../../components/AdminSidebar.vue'

const activeTab = ref('needs')
const loading = ref(false)
const status = ref('')
const pageSize = ref(10)

const needs = ref([])
const needPage = ref(1)
const needTotal = ref(0)

const supplies = ref([])
const supplyPage = ref(1)
const supplyTotal = ref(0)

const dialogVisible = ref(false)
const currentPost = ref({})

const getStatusType = (s) => {
  const map = { 0: 'warning', 1: 'success', 2: 'info' }
  return map[s] || 'info'
}

const getStatusClass = (s) => {
  const map = { 0: 'warning', 1: 'success', 2: 'info' }
  return map[s] || 'info'
}

const getStatusText = (s) => {
  const map = { 0: '待审核', 1: '已通过', 2: '已驳回' }
  return map[s] !== undefined ? map[s] : s
}

const formatTime = (time) => {
  return time ? new Date(time).toLocaleString() : '-'
}

const handleTabClick = () => {
  status.value = ''
  if (activeTab.value === 'needs') {
    fetchSupplies()
  } else {
    fetchNeeds()
  }
}

const fetchNeeds = async () => {
  loading.value = true
  try {
    const params = {
      page: needPage.value - 1,
      size: pageSize.value
    }
    if (status.value !== '') {
      params.status = status.value
    }
    const res = await api.getAdminNeeds(params)
    needs.value = res.content
    needTotal.value = res.totalElements
  } catch (error) {
    ElMessage.error('获取需求数据失败')
  } finally {
    loading.value = false
  }
}

const fetchSupplies = async () => {
  loading.value = true
  try {
    const params = {
      page: supplyPage.value - 1,
      size: pageSize.value
    }
    if (status.value !== '') {
      params.status = status.value
    }
    const res = await api.getAdminSupplies(params)
    supplies.value = res.content
    supplyTotal.value = res.totalElements
  } catch (error) {
    ElMessage.error('获取供应数据失败')
  } finally {
    loading.value = false
  }
}

const updateNeedStatus = async (id, newStatus) => {
  try {
    await api.updateNeedStatus(id, newStatus)
    ElMessage.success('操作成功')
    fetchNeeds()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const updateSupplyStatus = async (id, newStatus) => {
  try {
    await api.updateSupplyStatus(id, newStatus)
    ElMessage.success('操作成功')
    fetchSupplies()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const deleteNeed = async (id) => {
  try {
    await ElMessageBox.confirm('确定要逻辑删除该需求吗？用户的帖子将不可见。', '警告', {
      type: 'warning'
    })
    await api.deleteAdminNeed(id)
    ElMessage.success('删除成功')
    fetchNeeds()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('删除失败')
  }
}

const deleteSupply = async (id) => {
  try {
    await ElMessageBox.confirm('确定要逻辑删除该供应吗？用户的帖子将不可见。', '警告', {
      type: 'warning'
    })
    await api.deleteAdminSupply(id)
    ElMessage.success('删除成功')
    fetchSupplies()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('删除失败')
  }
}

const viewPost = (post) => {
  currentPost.value = post
  dialogVisible.value = true
}

onMounted(() => {
  fetchNeeds()
})
</script>

<style scoped>
.admin-posts {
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

.filter-section {
  display: flex;
  gap: 16px;
  margin-bottom: 24px;
  padding: 20px;
  background: var(--admin-bg-tertiary);
  border: 1px solid var(--admin-border);
  border-radius: var(--admin-radius-lg);
}

.filter-item {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
}

.filter-item svg {
  color: var(--admin-text-muted);
  flex-shrink: 0;
}

.filter-select {
  flex: 1;
}

.filter-select :deep(.el-input__wrapper) {
  background: var(--admin-bg-secondary);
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

.status-select {
  width: 100px;
}

.status-select :deep(.el-input__wrapper) {
  background: var(--admin-bg-tertiary);
  border: 1px solid var(--admin-border);
  border-radius: var(--admin-radius-md);
  box-shadow: none;
  transition: border-color 0.2s ease;
}

.status-select :deep(.el-input__wrapper:hover) {
  border-color: var(--admin-border-accent);
}

.status-select :deep(.el-input__wrapper.is-focus) {
  border-color: var(--admin-primary);
}

.status-select :deep(.el-input__inner) {
  color: var(--admin-text-primary);
  font-size: 12px;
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

.content-cell {
  font-size: 14px;
  line-height: 1.6;
  color: var(--admin-text-primary);
}

.content-truncated {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.content-truncated span {
  color: var(--admin-text-secondary);
}

.view-btn {
  display: inline-flex;
  align-items: center;
  width: fit-content;
  padding: 4px 12px;
  background: var(--admin-bg-tertiary);
  border: 1px solid var(--admin-border);
  border-radius: var(--admin-radius-sm);
  color: var(--admin-primary);
  font-size: 12px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
}

.view-btn:hover {
  background: var(--admin-gradient-primary);
  border-color: transparent;
  color: white;
}

/* 模态框样式 */
.content-dialog :deep(.el-dialog) {
  background: var(--admin-bg-secondary);
  border: 1px solid var(--admin-border);
  border-radius: var(--admin-radius-xl);
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.content-dialog :deep(.el-dialog__header) {
  padding: 24px 24px 16px;
  border-bottom: 1px solid var(--admin-border);
}

.content-dialog :deep(.el-dialog__title) {
  font-size: 20px;
  font-weight: 700;
  color: var(--admin-text-primary);
  background: var(--admin-gradient-primary);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.content-dialog :deep(.el-dialog__headerbtn) {
  top: 24px;
  right: 24px;
  width: 32px;
  height: 32px;
  background: var(--admin-bg-tertiary);
  border: 1px solid var(--admin-border);
  border-radius: var(--admin-radius-sm);
  transition: all 0.2s ease;
}

.content-dialog :deep(.el-dialog__headerbtn:hover) {
  background: var(--admin-gradient-danger);
  border-color: transparent;
}

.content-dialog :deep(.el-dialog__headerbtn .el-dialog__close) {
  color: var(--admin-text-secondary);
  font-size: 16px;
}

.content-dialog :deep(.el-dialog__headerbtn:hover .el-dialog__close) {
  color: white;
}

.content-dialog :deep(.el-dialog__body) {
  padding: 24px;
}

.dialog-content {
  min-height: 200px;
}

.content-meta {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 20px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  color: var(--admin-text-secondary);
}

.meta-item svg {
  color: var(--admin-primary);
  flex-shrink: 0;
}

.content-divider {
  height: 1px;
  background: var(--admin-border);
  margin: 20px 0;
}

.content-body {
  font-size: 16px;
  line-height: 1.8;
  color: var(--admin-text-primary);
  white-space: pre-wrap;
  word-wrap: break-word;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  padding: 16px 24px 24px;
}

.close-btn {
  padding: 10px 24px;
  background: var(--admin-gradient-primary);
  border: none;
  border-radius: var(--admin-radius-md);
  color: white;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
}

.close-btn:hover {
  opacity: 0.9;
  transform: translateY(-1px);
}
</style>
