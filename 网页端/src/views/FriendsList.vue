<template>
  <div class="friends-page">
    <div class="page-header">
      <div class="header-decoration">
        <div class="deco-line-left"></div>
        <div class="deco-line-right"></div>
      </div>
      <div class="header-content">
        <h1 class="header-title">我的好友</h1>
        <span class="header-sub">My Contacts</span>
      </div>
    </div>

    <div class="friends-stats" v-if="contacts.length > 0">
      <div class="stat-card">
        <span class="stat-value">{{ contacts.length }}</span>
        <span class="stat-label">好友总数</span>
      </div>
    </div>

    <div class="search-bar" v-if="contacts.length > 0">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索好友..."
        prefix-icon="Search"
        clearable
      />
    </div>

    <div class="friends-list" v-if="filteredContacts.length > 0">
      <div v-for="contact in filteredContacts" :key="contact.contactId" class="friend-card">
        <div class="friend-avatar-section">
          <el-avatar :src="getAvatarUrl(contact.contactAvatar)" :size="56">
            {{ contact.contactName?.charAt(0) }}
          </el-avatar>
          <div class="online-dot"></div>
        </div>
        <div class="friend-info">
          <div class="friend-name">{{ contact.contactName }}</div>
          <div class="friend-detail" v-if="contact.company || contact.position">
            <span v-if="contact.company">{{ contact.company }}</span>
            <span v-if="contact.company && contact.position"> · </span>
            <span v-if="contact.position">{{ contact.position }}</span>
          </div>
          <div class="friend-detail" v-else-if="contact.college || contact.major">
            <span v-if="contact.college">{{ contact.college }}</span>
            <span v-if="contact.college && contact.major"> · </span>
            <span v-if="contact.major">{{ contact.major }}</span>
          </div>
          <div class="friend-time">成为好友：{{ formatTime(contact.connectedAt) }}</div>
        </div>
        <div class="friend-actions">
          <el-button type="primary" size="small" @click="startChat(contact.contactId, contact.contactName)">
            <el-icon><ChatDotRound /></el-icon>
            聊天
          </el-button>
          <el-button size="small" @click="viewProfile(contact.contactId)">
            <el-icon><User /></el-icon>
            主页
          </el-button>
        </div>
      </div>
    </div>

    <div class="empty-state" v-if="contacts.length === 0 && !loading">
      <div class="empty-icon">
        <el-icon :size="64" color="#dcdfe6"><UserFilled /></el-icon>
      </div>
      <div class="empty-title">暂无好友</div>
      <div class="empty-desc">通过联系申请建立的好友关系将显示在这里</div>
      <el-button type="primary" @click="$router.push('/hall')">
        去匹配大厅
      </el-button>
    </div>

    <div class="loading-state" v-if="loading">
      <el-skeleton :rows="5" animated />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ChatDotRound, User, UserFilled } from '@element-plus/icons-vue'
import api from '@/api'

const router = useRouter()
const contacts = ref([])
const searchKeyword = ref('')
const loading = ref(true)

const filteredContacts = computed(() => {
  if (!searchKeyword.value) return contacts.value
  const keyword = searchKeyword.value.toLowerCase()
  return contacts.value.filter(c =>
    c.contactName?.toLowerCase().includes(keyword) ||
    c.company?.toLowerCase().includes(keyword) ||
    c.college?.toLowerCase().includes(keyword) ||
    c.major?.toLowerCase().includes(keyword)
  )
})

const getAvatarUrl = (avatar) => {
  if (!avatar) return ''
  if (avatar.startsWith('http')) return avatar
  return avatar
}

const loadContacts = async () => {
  loading.value = true
  try {
    const res = await api.getContacts()
    contacts.value = res || []
  } catch (error) {
    ElMessage.error('加载好友列表失败')
  } finally {
    loading.value = false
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

const viewProfile = (userId) => {
  router.push(`/user/${userId}`)
}

const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleDateString('zh-CN')
}

onMounted(() => {
  loadContacts()
})
</script>

<style scoped>
.friends-page {
  padding: 20px;
  padding-top: 80px;
  max-width: 900px;
  margin: 0 auto;
  min-height: calc(100vh - 120px);
}

.page-header {
  background-color: var(--bg-secondary);
  padding: 24px 0;
  margin: -80px -20px 24px;
  position: relative;
  border-bottom: 1px solid var(--border-color);
}

.header-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  display: flex;
  justify-content: space-between;
  padding: 0 24px;
}

.deco-line-left,
.deco-line-right {
  width: 80px;
  height: 4px;
  background: var(--gradient-gold);
}

.header-content {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.header-title {
  font-family: 'Noto Serif SC', serif;
  font-size: 28px;
  font-weight: 600;
  color: var(--text-primary);
  letter-spacing: 2px;
  margin: 0;
}

.header-sub {
  font-size: 12px;
  color: var(--text-muted);
  letter-spacing: 1px;
  margin-top: 4px;
}

.friends-stats {
  display: flex;
  justify-content: center;
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 16px 32px;
  background: var(--bg-secondary);
  border-radius: var(--radius-lg);
  border: 1px solid var(--border-color);
  box-shadow: var(--shadow-sm);
}

.stat-value {
  font-family: 'Noto Serif SC', serif;
  font-size: 32px;
  font-weight: 600;
  color: var(--primary-color);
}

.stat-label {
  font-size: 13px;
  color: var(--text-tertiary);
  margin-top: 4px;
}

.search-bar {
  margin-bottom: 20px;
}

.search-bar :deep(.el-input__wrapper) {
  border-radius: var(--radius-lg);
}

.friends-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.friend-card {
  display: flex;
  align-items: center;
  padding: 20px;
  background: var(--bg-secondary);
  border-radius: var(--radius-lg);
  border: 1px solid var(--border-color);
  transition: all 0.2s ease;
}

.friend-card:hover {
  box-shadow: var(--shadow-md);
  border-color: var(--primary-light);
}

.friend-avatar-section {
  position: relative;
  margin-right: 16px;
  flex-shrink: 0;
}

.friend-avatar-section :deep(.el-avatar) {
  background: var(--primary-color) !important;
  color: #fff !important;
  font-weight: 600;
}

.online-dot {
  position: absolute;
  bottom: 2px;
  right: 2px;
  width: 12px;
  height: 12px;
  background: #67c23a;
  border-radius: 50%;
  border: 2px solid var(--bg-secondary);
}

.friend-info {
  flex: 1;
  min-width: 0;
}

.friend-name {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 4px;
}

.friend-detail {
  font-size: 13px;
  color: var(--text-tertiary);
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.friend-time {
  font-size: 12px;
  color: var(--text-muted);
}

.friend-actions {
  display: flex;
  gap: 8px;
  flex-shrink: 0;
  margin-left: 16px;
}

.friend-actions :deep(.el-button--primary) {
  background-color: var(--primary-color);
  border-color: var(--primary-color);
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 80px 20px;
}

.empty-icon {
  margin-bottom: 20px;
}

.empty-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.empty-desc {
  font-size: 14px;
  color: var(--text-tertiary);
  margin-bottom: 24px;
  text-align: center;
}

.loading-state {
  padding: 20px;
}
</style>
