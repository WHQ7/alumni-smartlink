<template>
  <div class="contact-requests-page">
    <el-tabs v-model="activeTab" class="tabs-container">
      <el-tab-pane label="收到的申请" name="received">
        <template #label>
          <span>
            收到的申请
            <el-badge v-if="pendingCount > 0" :value="pendingCount" class="tab-badge" />
          </span>
        </template>
        <div class="request-list">
          <el-empty v-if="receivedRequests.length === 0" description="暂无收到的申请" />
          <div v-for="request in receivedRequests" :key="request.id" class="request-card">
            <div class="request-header">
              <div class="user-info">
                <el-avatar :src="getImageUrl(request.requesterAvatar)" :size="48">
                  {{ request.requesterName?.charAt(0) }}
                </el-avatar>
                <div class="user-detail">
                  <div class="user-name">{{ request.requesterName }}</div>
                  <div class="post-title">对「{{ request.postTitle }}」感兴趣</div>
                </div>
              </div>
              <el-tag :type="getStatusType(request.status)" size="small">
                {{ getStatusText(request.status) }}
              </el-tag>
            </div>
            <div class="request-content">
              <div class="content-item">
                <span class="label">申请理由：</span>
                <span>{{ parseMessage(request.message).reason || '无' }}</span>
              </div>
              <div class="content-item">
                <span class="label">自我介绍：</span>
                <span>{{ parseMessage(request.message).selfIntro || '无' }}</span>
              </div>
              <div class="content-item time">
                <span>申请时间：{{ formatTime(request.createdAt) }}</span>
              </div>
            </div>
            <div class="request-actions">
              <template v-if="request.status === 'pending'">
                <el-button type="primary" size="small" @click="handleRequest(request.id, 'approve')">
                  同意
                </el-button>
                <el-button size="small" @click="handleRequest(request.id, 'reject')">
                  拒绝
                </el-button>
              </template>
              <template v-if="request.status === 'approved'">
                <el-button type="success" size="small" @click="startChat(request.requesterId, request.requesterName)">
                  <el-icon><ChatDotRound /></el-icon>
                  发起聊天
                </el-button>
              </template>
            </div>
          </div>
        </div>
      </el-tab-pane>
      
      <el-tab-pane label="发出的申请" name="sent">
        <div class="request-list">
          <el-empty v-if="sentRequests.length === 0" description="暂无发出的申请" />
          <div v-for="request in sentRequests" :key="request.id" class="request-card">
            <div class="request-header">
              <div class="user-info">
                <el-avatar :src="getImageUrl(request.receiverAvatar)" :size="48">
                  {{ request.receiverName?.charAt(0) }}
                </el-avatar>
                <div class="user-detail">
                  <div class="user-name">{{ request.receiverName }}</div>
                  <div class="post-title">关于「{{ request.postTitle }}」</div>
                </div>
              </div>
              <el-tag :type="getStatusType(request.status)" size="small">
                {{ getStatusText(request.status) }}
              </el-tag>
            </div>
            <div class="request-content">
              <div class="content-item">
                <span class="label">申请理由：</span>
                <span>{{ parseMessage(request.message).reason || '无' }}</span>
              </div>
              <div class="content-item">
                <span class="label">自我介绍：</span>
                <span>{{ parseMessage(request.message).selfIntro || '无' }}</span>
              </div>
              <div class="content-item time">
                <span>申请时间：{{ formatTime(request.createdAt) }}</span>
                <span v-if="request.reviewedAt" style="margin-left: 20px">
                  审核时间：{{ formatTime(request.reviewedAt) }}
                </span>
              </div>
            </div>
            <div v-if="request.status === 'approved'" class="request-actions">
              <el-button type="success" size="small" @click="startChat(request.targetUserId, request.targetUserName)">
                <el-icon><ChatDotRound /></el-icon>
                发起聊天
              </el-button>
            </div>
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ChatDotRound } from '@element-plus/icons-vue'
import api from '@/api'
import { getImageUrl } from '@/utils/image'

const router = useRouter()
const activeTab = ref('received')
const receivedRequests = ref([])
const sentRequests = ref([])

const pendingCount = computed(() => 
  receivedRequests.value.filter(r => r.status === 'pending').length
)

const parseMessage = (message) => {
  if (!message) return { reason: '', selfIntro: '' }
  
  const reasonMatch = message.match(/申请理由[：:]\s*([\s\S]*?)(?=\n自我介绍[：:]|$)/)
  const selfIntroMatch = message.match(/自我介绍[：:]\s*([\s\S]*?)$/)
  
  return {
    reason: reasonMatch ? reasonMatch[1].trim() : '',
    selfIntro: selfIntroMatch ? selfIntroMatch[1].trim() : ''
  }
}

const loadRequests = async () => {
  try {
    const [received, sent] = await Promise.all([
      api.getReceivedContactRequests(),
      api.getSentContactRequests()
    ])
    receivedRequests.value = received
    sentRequests.value = sent
  } catch (error) {
  }
}

const handleRequest = async (requestId, action) => {
  const actionText = action === 'approve' ? '同意' : '拒绝'
  
  try {
    await ElMessageBox.confirm(
      `确定要${actionText}这个申请吗？`,
      '确认操作',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    
    if (action === 'approve') {
      await api.approveContactRequest(requestId)
    } else {
      await api.rejectContactRequest(requestId)
    }
    
    ElMessage.success(`已${actionText}申请`)
    loadRequests()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.response?.data?.message || error.response?.data?.error || '操作失败')
    }
  }
}

const startChat = async (userId, userName) => {
  try {
    const conversation = await api.createConversation(userId)
    ElMessage.success(`正在跳转到与 ${userName} 的聊天`)
    router.push(`/chat/${conversation.id}`)
  } catch (error) {
    ElMessage.error('创建会话失败，请重试')
  }
}

const getStatusType = (status) => {
  const types = {
    pending: 'warning',
    approved: 'success',
    rejected: 'danger'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    pending: '待审核',
    approved: '已通过',
    rejected: '已拒绝'
  }
  return texts[status] || status
}

const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN')
}

onMounted(() => {
  loadRequests()
})
</script>

<style scoped>
.contact-requests-page {
  padding: 20px;
  padding-top: 80px;
  max-width: 900px;
  margin: 0 auto;
  min-height: calc(100vh - 120px);
}

.tabs-container {
  background: #fff;
  border: 1px solid #dcdfe6;
  padding: 20px;
}

.tab-badge {
  margin-left: 8px;
}

.request-list {
  margin-top: 16px;
  max-height: calc(100vh - 250px);
  overflow-y: auto;
}

.request-card {
  border: 1px solid #dcdfe6;
  padding: 16px;
  margin-bottom: 16px;
}

.request-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.user-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-detail {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.user-name {
  font-weight: 600;
  font-size: 15px;
  color: #303133;
}

.post-title {
  color: #909399;
  font-size: 13px;
}

.request-content {
  background: #f5f7fa;
  padding: 12px;
}

.content-item {
  margin-bottom: 8px;
  line-height: 1.6;
  font-size: 14px;
  color: #606266;
}

.content-item:last-child {
  margin-bottom: 0;
}

.content-item .label {
  color: #303133;
  font-weight: 500;
}

.content-item.time {
  color: #909399;
  font-size: 12px;
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px solid #e4e7ed;
}

.request-actions {
  margin-top: 12px;
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

:deep(.el-button--primary) {
  background-color: #303133;
  border-color: #303133;
}

:deep(.el-button--primary:hover) {
  background-color: #606266;
  border-color: #606266;
}

:deep(.el-tag--success) {
  background-color: #f0f9eb;
  border-color: #c2e7b0;
  color: #67c23a;
}

:deep(.el-tag--warning) {
  background-color: #fdf6ec;
  border-color: #faecd8;
  color: #e6a23c;
}

:deep(.el-tag--danger) {
  background-color: #fef0f0;
  border-color: #fbc4c4;
  color: #f56c6c;
}
</style>
