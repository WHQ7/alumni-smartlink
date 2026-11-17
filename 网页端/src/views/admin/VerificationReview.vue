<template>
  <div class="admin-verifications">
    <AdminSidebar />
    <div class="admin-content">
      <div class="page-header">
        <div class="header-content">
          <h1 class="page-title">认证审核</h1>
          <p class="page-subtitle">审核校友认证申请，确保用户身份真实性</p>
        </div>
      </div>

      <div class="tabs-container">
        <div class="tabs">
          <button 
            class="tab-btn" 
            :class="{ active: activeTab === 'pending' }" 
            @click="switchTab('pending')"
          >
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="12" cy="12" r="10"/>
              <polyline points="12 6 12 12 16 14"/>
            </svg>
            <span>待审核</span>
            <span class="badge" v-if="pendingCount > 0">{{ pendingCount }}</span>
          </button>
          <button 
            class="tab-btn" 
            :class="{ active: activeTab === 'approved' }" 
            @click="switchTab('approved')"
          >
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polyline points="20 6 9 17 4 12"/>
            </svg>
            <span>已通过</span>
          </button>
          <button 
            class="tab-btn" 
            :class="{ active: activeTab === 'rejected' }" 
            @click="switchTab('rejected')"
          >
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <line x1="18" y1="6" x2="6" y2="18"/>
              <line x1="6" y1="6" x2="18" y2="18"/>
            </svg>
            <span>已驳回</span>
          </button>
        </div>
      </div>

      <div class="table-container">
        <el-table :data="verifications" v-loading="loading" class="modern-table" :empty-text="emptyText">
          <el-table-column prop="id" label="申请单 ID" width="100">
            <template #default="{ row }">
              <span class="id-badge">#{{ row.id }}</span>
            </template>
          </el-table-column>
          
          <el-table-column label="申请人" width="180">
            <template #default="{ row }">
              <div class="user-cell" v-if="row.user">
                <div class="user-avatar">
                  <el-avatar :size="32" :src="getImageUrl(row.user.avatar) || ''">
                    {{ row.user.username.charAt(0) }}
                  </el-avatar>
                </div>
                <div class="user-info">
                  <div class="user-name">{{ row.user.nickname || row.user.username }}</div>
                </div>
              </div>
              <div v-else class="unknown-user">未知用户</div>
            </template>
          </el-table-column>

          <el-table-column label="申请人状态" width="120">
            <template #default="{ row }">
              <span class="status-tag" :class="row.user?.status === 'verified' ? 'success' : 'info'">
                {{ row.user?.status === 'verified' ? '已认证' : '未认证' }}
              </span>
            </template>
          </el-table-column>

          <el-table-column label="证明材料" width="200">
            <template #default="{ row }">
              <div class="image-preview" v-if="row.idCardImage">
                <el-image 
                  style="width: 100px; height: 60px; border-radius: 8px;"
                  :src="getImageUrl(row.idCardImage)" 
                  :preview-src-list="[getImageUrl(row.idCardImage)]"
                  preview-teleported
                  fit="cover"
                />
              </div>
              <span v-else class="no-image">无图片</span>
            </template>
          </el-table-column>

          <el-table-column prop="createdAt" label="提交时间" width="180">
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

          <el-table-column label="审核状态" width="120" v-if="activeTab !== 'pending'">
            <template #default="{ row }">
              <span class="status-tag" :class="getStatusClass(row.status)">
                {{ getStatusText(row.status) }}
              </span>
            </template>
          </el-table-column>

          <el-table-column label="审核时间" width="180" v-if="activeTab !== 'pending'">
            <template #default="{ row }">
              <div class="time-cell" v-if="row.reviewedAt">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <circle cx="12" cy="12" r="10"/>
                  <polyline points="12 6 12 12 16 14"/>
                </svg>
                <span>{{ formatDate(row.reviewedAt) }}</span>
              </div>
              <span v-else class="no-data">-</span>
            </template>
          </el-table-column>

          <el-table-column label="审核备注" min-width="150" v-if="activeTab !== 'pending'">
            <template #default="{ row }">
              <span class="review-note" v-if="row.reviewNote">{{ row.reviewNote }}</span>
              <span v-else class="no-data">-</span>
            </template>
          </el-table-column>
          
          <el-table-column label="操作" min-width="180" fixed="right" v-if="activeTab === 'pending' || activeTab === 'approved'">
            <template #default="{ row }">
              <div class="action-buttons">
                <button class="action-btn small success" @click="handleApprove(row)" v-if="activeTab === 'pending'">
                  <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <polyline points="20 6 9 17 4 12"/>
                  </svg>
                  <span>通过</span>
                </button>
                <button class="action-btn small danger" @click="handleReject(row)">
                  <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <line x1="18" y1="6" x2="6" y2="18"/>
                    <line x1="6" y1="6" x2="18" y2="18"/>
                  </svg>
                  <span>驳回</span>
                </button>
              </div>
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination-container" v-if="total > pageSize">
          <el-pagination
            v-model:current-page="currentPage"
            :page-size="pageSize"
            :total="total"
            layout="prev, pager, next"
            @current-change="handlePageChange"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import api from '@/api';
import AdminSidebar from '@/components/AdminSidebar.vue';
import { getImageUrl } from '@/utils/image';

const verifications = ref([]);
const loading = ref(false);
const activeTab = ref('pending');
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);
const pendingCount = ref(0);

const emptyText = computed(() => {
  const texts = {
    pending: '当前没有需要审核的认证记录',
    approved: '当前没有已通过的认证记录',
    rejected: '当前没有已驳回的认证记录'
  };
  return texts[activeTab.value];
});

const switchTab = (tab) => {
  activeTab.value = tab;
  currentPage.value = 1;
  fetchVerifications();
};

const fetchVerifications = async () => {
  loading.value = true;
  try {
    if (activeTab.value === 'pending') {
      const res = await api.getPendingVerifications();
      verifications.value = res || [];
      total.value = verifications.value.length;
    } else {
      const res = await api.getVerifications({ 
        page: currentPage.value - 1, 
        size: pageSize.value,
        status: activeTab.value
      });
      verifications.value = res.content || [];
      total.value = res.totalElements || 0;
    }
  } catch (err) {
    ElMessage.error('获取认证记录失败');
  } finally {
    loading.value = false;
  }
};

const fetchPendingCount = async () => {
  try {
    const res = await api.getPendingVerifications();
    pendingCount.value = res ? res.length : 0;
  } catch (err) {
  }
};

const handlePageChange = (page) => {
  currentPage.value = page;
  fetchVerifications();
};

const handleApprove = (row) => {
  const displayName = row.user?.nickname || row.user?.username;
  ElMessageBox.confirm(`确认批准用户 [${displayName}] 的校友认证吗？`, '提示', {
    confirmButtonText: '确定通过',
    cancelButtonText: '取消',
    type: 'success'
  }).then(async () => {
    try {
      await api.approveVerification(row.id);
      ElMessage.success('已认证该校友');
      fetchVerifications();
      fetchPendingCount();
    } catch (err) {
      ElMessage.error(err.message || '操作失败');
    }
  }).catch(() => {});
};

const handleReject = (row) => {
  const displayName = row.user?.nickname || row.user?.username;
  const isApproved = row.status === 'approved';
  const title = isApproved ? '撤销认证并驳回' : '驳回认证申请';
  const message = isApproved 
    ? `确认撤销用户 [${displayName}] 的认证并驳回吗？用户将失去认证身份。` 
    : `确认驳回用户 [${displayName}] 的认证请求吗？`;
  
  ElMessageBox.prompt(message, title, {
    confirmButtonText: '确认驳回',
    cancelButtonText: '取消',
    type: 'warning',
    inputType: 'textarea',
    inputPlaceholder: '请输入驳回原因（选填）',
    inputValidator: (value) => {
      // 驳回原因可选，不做强制验证
      return true;
    }
  }).then(async ({ value }) => {
    try {
      await api.rejectVerification(row.id, value);
      ElMessage.success('已驳回该请求');
      fetchVerifications();
      fetchPendingCount();
    } catch (err) {
      ElMessage.error(err.message || '操作失败');
    }
  }).catch(() => {});
};

const formatDate = (dateStr) => {
  if (!dateStr) return '';
  const date = new Date(dateStr);
  return date.toLocaleString();
};

const getStatusClass = (status) => {
  const classes = {
    approved: 'success',
    rejected: 'danger',
    pending: 'warning'
  };
  return classes[status] || 'info';
};

const getStatusText = (status) => {
  const texts = {
    approved: '已通过',
    rejected: '已驳回',
    pending: '待审核'
  };
  return texts[status] || status;
};

onMounted(() => {
  fetchVerifications();
  fetchPendingCount();
});
</script>

<style scoped>
.admin-verifications {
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
  margin-bottom: 24px;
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
  margin-bottom: 24px;
}

.tabs {
  display: flex;
  gap: 8px;
  background: var(--admin-bg-secondary);
  padding: 8px;
  border-radius: var(--admin-radius-lg);
  border: 1px solid var(--admin-border);
}

.tab-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 20px;
  background: transparent;
  border: none;
  border-radius: var(--admin-radius-md);
  color: var(--admin-text-secondary);
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
}

.tab-btn:hover {
  background: var(--admin-bg-tertiary);
  color: var(--admin-text-primary);
}

.tab-btn.active {
  background: var(--admin-gradient-primary);
  color: white;
}

.tab-btn .badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 20px;
  height: 20px;
  padding: 0 6px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 10px;
  font-size: 12px;
  font-weight: 600;
}

.tab-btn:not(.active) .badge {
  background: var(--admin-danger);
  color: white;
}

.table-container {
  background: var(--admin-bg-secondary);
  border: 1px solid var(--admin-border);
  border-radius: var(--admin-radius-xl);
  padding: 24px;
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

.modern-table :deep(.el-table__empty-text) {
  color: var(--admin-text-muted);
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

.unknown-user {
  color: var(--admin-text-muted);
  font-style: italic;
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

.status-tag.info {
  background: rgba(99, 179, 237, 0.1);
  color: var(--admin-info);
  border: 1px solid rgba(99, 179, 237, 0.3);
}

.status-tag.danger {
  background: rgba(245, 101, 101, 0.1);
  color: var(--admin-danger);
  border: 1px solid rgba(245, 101, 101, 0.3);
}

.status-tag.warning {
  background: rgba(236, 201, 75, 0.1);
  color: #ECC94B;
  border: 1px solid rgba(236, 201, 75, 0.3);
}

.image-preview :deep(.el-image) {
  border: 1px solid var(--admin-border);
  transition: border-color 0.2s ease;
}

.image-preview :deep(.el-image:hover) {
  border-color: var(--admin-border-accent);
}

.no-image {
  color: var(--admin-text-muted);
  font-style: italic;
  font-size: 13px;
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

.no-data {
  color: var(--admin-text-muted);
  font-style: italic;
}

.review-note {
  color: var(--admin-text-secondary);
  font-size: 13px;
}

.action-buttons {
  display: flex;
  gap: 8px;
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

.action-btn.success:hover {
  background: var(--admin-gradient-success);
  border-color: transparent;
  color: white;
}

.action-btn.danger:hover {
  background: var(--admin-gradient-danger);
  border-color: transparent;
  color: white;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 24px;
  padding-top: 16px;
  border-top: 1px solid var(--admin-border);
}

.pagination-container :deep(.el-pagination) {
  --el-pagination-bg-color: var(--admin-bg-tertiary);
  --el-pagination-text-color: var(--admin-text-secondary);
  --el-pagination-button-bg-color: var(--admin-bg-tertiary);
  --el-pagination-hover-color: var(--admin-primary);
}
</style>
