<template>
  <div class="post-detail page-container">
    <div class="container">
      <button class="back-btn" @click="$router.back()">
        <el-icon><ArrowLeft /></el-icon>
        返回列表
      </button>
      
      <div class="detail-card" v-loading="loading">
        <div class="detail-header">
          <div class="header-top">
            <span class="type-tag" :class="post.type">
              {{ post.type === 'demand' ? '需求' : '供给' }}
            </span>
            <span class="view-count">
              <el-icon><View /></el-icon>
              {{ post.viewCount }} 次浏览
            </span>
          </div>
          <h1>{{ post.title }}</h1>
          <div class="post-meta">
            <span class="meta-item">
              <el-icon><Calendar /></el-icon>
              {{ new Date(post.createdAt).toLocaleDateString() }}
            </span>
            <span class="meta-item" v-if="post.category">
              <el-icon><Folder /></el-icon>
              {{ post.category?.name }}
            </span>
            <span class="meta-item" v-if="post.requireApproval !== false">
              <el-icon><Lock /></el-icon>
              需审核联系
            </span>
          </div>
        </div>
        
        <div class="publisher-card">
          <div class="publisher-info">
            <div class="publisher-avatar-container">
              <el-avatar :size="48" :src="getImageUrl(post.publisher?.avatar)">
                {{ post.publisher?.nickname?.charAt(0) }}
              </el-avatar>
              <VerifiedBadge 
                v-if="post.publisher?.isVerified || post.publisher?.status === 'verified'" 
                size="small"
                class="postdetail-verified"
              />
            </div>
            <div class="publisher-detail">
              <span class="name">
                {{ post.publisher?.nickname }}
                <el-tag 
                  v-if="post.publisher?.isVerified || post.publisher?.status === 'verified'" 
                  type="success" 
                  size="small"
                  class="inline-verified-tag"
                >
                  已认证
                </el-tag>
              </span>
              <span class="meta">{{ post.publisher?.graduationYear }}届 · {{ post.publisher?.college }}</span>
              <span class="meta company" v-if="post.publisher?.company">
                {{ post.publisher?.company }} · {{ post.publisher?.position }}
              </span>
            </div>
          </div>
          
          <div class="action-buttons" v-if="userStore.isLoggedIn && post.publisher && post.publisher.id !== userStore.user?.id">
            <el-button 
              type="primary" 
              @click="handleContact"
              :loading="contactLoading"
              size="small"
            >
              {{ contactButtonText }}
            </el-button>
            <el-button 
              v-if="hasContactPermission"
              @click="startChat"
              size="small"
            >
              发送消息
            </el-button>
          </div>
          
          <el-button 
            v-else-if="!userStore.isLoggedIn"
            type="primary" 
            @click="$router.push('/login')"
            size="small"
          >
            登录后联系
          </el-button>
        </div>

        <div v-if="existingRequest" class="request-status-card">
          <el-alert
            :title="getRequestStatusTitle()"
            :type="existingRequest.status === 'approved' ? 'success' : existingRequest.status === 'rejected' ? 'error' : 'warning'"
            :description="getRequestStatusDesc()"
            show-icon
            :closable="false"
          />
        </div>
        
        <div class="detail-content">
          <h3>详细描述</h3>
          <p>{{ post.description }}</p>
        </div>
        
        <div class="detail-tags" v-if="parsedTags.length">
          <h3>相关标签</h3>
          <div class="tags-list">
            <span v-for="tag in parsedTags" :key="tag" class="tag">
              {{ tag }}
            </span>
          </div>
        </div>
        
        <div class="detail-contact" v-if="post.contactInfo && hasContactPermission">
          <h3>联系方式</h3>
          <div class="contact-info">
            <el-icon><Phone /></el-icon>
            <span>{{ post.contactInfo }}</span>
          </div>
        </div>
      </div>
    </div>

    <ContactRequestDialog 
      v-model="showContactDialog" 
      :postId="post.id"
      :postType="post.type"
      @success="handleRequestSuccess"
    />
  </div>
</template>

<script setup>
import { ArrowLeft, Calendar, Lock, Folder, Phone, View } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { onMounted, ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import api from '../api'
import { useUserStore } from '../stores/user'
import ContactRequestDialog from '../components/ContactRequestDialog.vue'
import VerifiedBadge from '../components/VerifiedBadge.vue'
import { getImageUrl } from '../utils/image'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const post = ref({})
const loading = ref(false)
const contactLoading = ref(false)
const showContactDialog = ref(false)
const hasContactPermission = ref(false)
const existingRequest = ref(null)

const parsedTags = computed(() => {
  if (!post.value.tags) return []
  if (Array.isArray(post.value.tags)) return post.value.tags
  return post.value.tags.split(',').map(tag => tag.trim()).filter(tag => tag)
})

const contactButtonText = computed(() => {
  if (hasContactPermission.value) return '已获得联系权限'
  if (existingRequest.value) {
    if (existingRequest.value.status === 'pending') return '申请审核中'
    if (existingRequest.value.status === 'rejected') return '重新申请'
  }
  return '申请联系'
})

const fetchPost = async () => {
  loading.value = true
  try {
    const res = await api.getPost(route.params.id)
    post.value = res
    
    if (userStore.isLoggedIn && res.publisher?.id !== userStore.user?.id) {
      await checkContactPermission()
    }
  } catch (error) {
    ElMessage.error('获取详情失败')
  } finally {
    loading.value = false
  }
}

const checkContactPermission = async () => {
  try {
    const res = await api.checkContactPermission(post.value.id, post.value.type)
    hasContactPermission.value = res.hasPermission
    existingRequest.value = res.existingRequest
  } catch (error) {
  }
}

const handleContact = async () => {
  if (hasContactPermission.value) {
    ElMessage.success('您已获得联系权限，可以直接发送消息')
    return
  }
  
  if (post.value.requireApproval === false) {
    contactLoading.value = true
    try {
      await api.createContactRequest({
        postId: post.value.id,
        postType: post.value.type,
        reason: '无需审核，直接申请',
        selfIntro: '通过快速申请通道'
      })
      ElMessage.success('申请已自动通过')
      await checkContactPermission()
    } catch (error) {
      ElMessage.error(error.response?.data?.message || error.response?.data?.error || '申请失败')
    } finally {
      contactLoading.value = false
    }
  } else {
    showContactDialog.value = true
  }
}

const handleRequestSuccess = async () => {
  await checkContactPermission()
}

const startChat = async () => {
  if (!post.value.publisher?.id) {
    ElMessage.error('发布者信息不完整')
    return
  }
  
  try {
    const res = await api.createConversation(post.value.publisher.id)
    if (res && res.id) {
      router.push(`/chat/${res.id}`)
    } else {
      ElMessage.error('创建会话失败：返回数据异常')
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || error.response?.data?.error || '创建会话失败')
  }
}

const getRequestStatusTitle = () => {
  if (!existingRequest.value) return ''
  const statusMap = {
    pending: '申请审核中',
    approved: '申请已通过',
    rejected: '申请已被拒绝'
  }
  return statusMap[existingRequest.value.status] || ''
}

const getRequestStatusDesc = () => {
  if (!existingRequest.value) return ''
  if (existingRequest.value.status === 'pending') {
    return '您的联系申请正在等待对方审核，请耐心等待'
  }
  if (existingRequest.value.status === 'approved') {
    return '对方已同意您的联系申请，您现在可以发送消息了'
  }
  if (existingRequest.value.status === 'rejected') {
    return '对方拒绝了您的申请，您可以重新提交申请'
  }
  return ''
}

onMounted(() => {
  fetchPost()
})
</script>

<style scoped>
.post-detail {
  padding-bottom: 60px;
}

.back-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 16px;
  border: 1px solid #dcdfe6;
  background: #fff;
  font-size: 14px;
  color: #606266;
  cursor: pointer;
  transition: all 0.2s;
  margin-bottom: 20px;
}

.back-btn:hover {
  border-color: #909399;
  color: #303133;
}

.detail-card {
  background: #fff;
  border: 1px solid #dcdfe6;
  padding: 24px;
}

.detail-header {
  margin-bottom: 24px;
  padding-bottom: 20px;
  border-bottom: 1px solid #ebeef5;
}

.header-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.type-tag {
  display: inline-flex;
  align-items: center;
  padding: 4px 12px;
  font-size: 12px;
  font-weight: 500;
}

.type-tag.demand {
  background: #fef0f0;
  border: 1px solid #fbc4c4;
  color: #f56c6c;
}

.type-tag.supply {
  background: #f0f9eb;
  border: 1px solid #c2e7b0;
  color: #67c23a;
}

.view-count {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #909399;
}

.detail-header h1 {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
  line-height: 1.4;
}

.post-meta {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #909399;
}

.publisher-card {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  background: #fafafa;
  border: 1px solid #ebeef5;
  margin-bottom: 24px;
}

.publisher-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.publisher-avatar-container {
  position: relative;
  display: inline-block;
}

.postdetail-verified {
}

.publisher-detail {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.publisher-detail .name {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.inline-verified-tag {
  font-size: 10px;
  padding: 0 6px;
  height: 18px;
  line-height: 16px;
}

.publisher-detail .meta {
  font-size: 13px;
  color: #909399;
}

.publisher-detail .company {
  color: #c0c4cc;
}

.action-buttons {
  display: flex;
  gap: 8px;
}

.request-status-card {
  margin-bottom: 20px;
}

.detail-content {
  margin-bottom: 24px;
}

.detail-content h3 {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
}

.detail-content p {
  line-height: 1.8;
  color: #606266;
  font-size: 14px;
}

.detail-tags {
  margin-bottom: 24px;
}

.detail-tags h3 {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
}

.tags-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.tag {
  padding: 4px 12px;
  background: #f4f4f5;
  font-size: 12px;
  color: #909399;
  border: 1px solid #e9e9eb;
}

.detail-contact {
  padding: 16px;
  background: #fafafa;
  border: 1px solid #ebeef5;
}

.detail-contact h3 {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
}

.contact-info {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #606266;
}

:deep(.el-button--primary) {
  background-color: #303133;
  border-color: #303133;
}

:deep(.el-button--primary:hover) {
  background-color: #606266;
  border-color: #606266;
}

:deep(.el-alert--warning) {
  background-color: #fdf6ec;
  border-color: #faecd8;
}

:deep(.el-alert--success) {
  background-color: #f0f9eb;
  border-color: #c2e7b0;
}

:deep(.el-alert--error) {
  background-color: #fef0f0;
  border-color: #fbc4c4;
}

@media (max-width: 768px) {
  .publisher-card {
    flex-direction: column;
    gap: 16px;
    text-align: center;
  }
  
  .publisher-info {
    flex-direction: column;
  }
  
  .action-buttons {
    flex-direction: column;
    width: 100%;
  }
  
  .action-buttons .el-button {
    width: 100%;
  }
  
  .post-meta {
    flex-direction: column;
    gap: 8px;
  }
}
</style>
