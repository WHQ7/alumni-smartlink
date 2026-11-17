<template>
  <div class="messages page-container" ref="messagesContainer" @scroll="handleScroll">
    <div class="container">
      <!-- 下拉刷新提示 -->
      <div class="refresh-tip" :class="{ visible: isRefreshing }">
        <el-icon class="refresh-icon" :class="{ rotating: isRefreshing }"><Refresh /></el-icon>
        <span>{{ isRefreshing ? '刷新中...' : '下拉刷新' }}</span>
      </div>
      
      <div class="page-header">
        <h1>消息中心</h1>
        <p>与校友保持联系，交流合作机会</p>
      </div>

      <div class="tab-bar">
        <div 
          class="tab-item" 
          :class="{ active: activeTab === 'conversations' }"
          @click="activeTab = 'conversations'"
        >
          <el-icon><ChatDotRound /></el-icon>
          <span>会话</span>
          <span class="tab-badge" v-if="totalUnread > 0">{{ totalUnread > 99 ? '99+' : totalUnread }}</span>
        </div>
        <div 
          class="tab-item" 
          :class="{ active: activeTab === 'friends' }"
          @click="activeTab = 'friends'; loadFriends()"
        >
          <el-icon><Connection /></el-icon>
          <span>好友</span>
          <span class="tab-badge friends-badge" v-if="friends.length > 0">{{ friends.length }}</span>
        </div>
      </div>

      <div v-if="activeTab === 'conversations'" class="message-list" v-loading="loading">
        <div 
          class="message-item" 
          v-for="conv in conversations" 
          :key="conv.id"
          @click="$router.push(`/chat/${conv.id}`)"
        >
          <div class="avatar-wrapper">
            <el-avatar :size="52" :src="getImageUrl(conv.otherUser?.avatar)">
              {{ conv.otherUser?.nickname?.charAt(0) }}
            </el-avatar>
            <span class="online-dot" v-if="conv.otherUser?.online"></span>
          </div>
          <div class="message-content">
            <div class="message-header">
              <span class="name">{{ conv.otherUser?.nickname }}</span>
              <span class="time">{{ formatTime(conv.lastMessageAt) }}</span>
            </div>
            <p class="last-message">{{ conv.lastMessage || '暂无消息' }}</p>
            <div class="user-meta" v-if="conv.otherUser?.graduationYear">
              {{ conv.otherUser?.graduationYear }}届 · {{ conv.otherUser?.college }}
            </div>
          </div>
          <div class="unread-badge" v-if="conv.unreadCount > 0">
            {{ conv.unreadCount > 99 ? '99+' : conv.unreadCount }}
          </div>
          <el-icon class="arrow-icon"><ArrowRight /></el-icon>
        </div>
        
        <div v-if="conversations.length === 0 && !loading" class="empty-state">
          <el-empty description="暂无消息">
            <template #description>
              <p>去匹配大厅寻找合作机会吧</p>
            </template>
            <el-button type="primary" @click="$router.push('/hall')">去匹配大厅</el-button>
          </el-empty>
        </div>
      </div>

      <div v-if="activeTab === 'friends'" class="friends-list" v-loading="friendsLoading">
        <div class="search-bar" v-if="friends.length > 0">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索好友..."
            prefix-icon="Search"
            clearable
            size="default"
          />
        </div>

        <div v-if="filteredFriends.length > 0" class="friends-content">
          <div 
            class="friend-item" 
            v-for="contact in filteredFriends" 
            :key="contact.contactId"
          >
            <div class="avatar-wrapper">
              <el-avatar :size="48" :src="getImageUrl(contact.contactAvatar)">
                {{ contact.contactName?.charAt(0) }}
              </el-avatar>
            </div>
            <div class="friend-info">
              <div class="friend-name">{{ contact.contactName }}</div>
              <div class="friend-detail" v-if="contact.company || contact.position">
                {{ [contact.company, contact.position].filter(Boolean).join(' · ') }}
              </div>
              <div class="friend-detail" v-else-if="contact.college || contact.major">
                {{ [contact.college, contact.major].filter(Boolean).join(' · ') }}
              </div>
            </div>
            <div class="friend-actions">
              <el-button type="primary" size="small" @click="startChat(contact.contactId, contact.contactName)">
                <el-icon><ChatDotRound /></el-icon>
                聊天
              </el-button>
            </div>
          </div>
        </div>

        <div v-if="friends.length === 0 && !friendsLoading" class="empty-state">
          <el-empty description="暂无好友">
            <template #description>
              <p>通过联系申请建立的好友关系将显示在这里</p>
            </template>
            <el-button type="primary" @click="$router.push('/hall')">去匹配大厅</el-button>
          </el-empty>
        </div>

        <div v-if="filteredFriends.length === 0 && friends.length > 0 && searchKeyword" class="empty-state">
          <el-empty description="未找到匹配的好友" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'
import api from '../api'
import websocketService from '../utils/websocket'
import { ArrowRight, ChatDotRound, Connection, Refresh } from '@element-plus/icons-vue'
import { getImageUrl } from '../utils/image'

const router = useRouter()
const userStore = useUserStore()
const messagesContainer = ref(null)
const conversations = ref([])
const loading = ref(false)
const isRefreshing = ref(false)
const activeTab = ref('conversations')
const friends = ref([])
const friendsLoading = ref(false)
const searchKeyword = ref('')
const scrollTop = ref(0)
let unsubscribeWebSocket = null
let friendsLoaded = false

const totalUnread = computed(() => {
  return conversations.value.reduce((sum, conv) => sum + (conv.unreadCount || 0), 0)
})

const filteredFriends = computed(() => {
  if (!searchKeyword.value) return friends.value
  const keyword = searchKeyword.value.toLowerCase()
  return friends.value.filter(c =>
    c.contactName?.toLowerCase().includes(keyword) ||
    c.company?.toLowerCase().includes(keyword) ||
    c.college?.toLowerCase().includes(keyword) ||
    c.major?.toLowerCase().includes(keyword)
  )
})

const fetchConversations = async () => {
  loading.value = true
  try {
    const res = await api.getConversations()
    conversations.value = (res || []).map(conv => ({
      ...conv,
      otherUser: conv.user1Id === userStore.user?.id ? conv.user2 : conv.user1
    }))
  } catch (error) {
  } finally {
    loading.value = false
    isRefreshing.value = false
  }
}

const handleRefresh = async () => {
  isRefreshing.value = true
  await fetchConversations()
}

const handleScroll = (e) => {
  const target = e.target
  scrollTop.value = target.scrollTop
  
  if (target.scrollTop === 0 && !isRefreshing.value && !loading.value) {
    isRefreshing.value = true
    setTimeout(() => {
      handleRefresh()
    }, 300)
  }
}

const loadFriends = async () => {
  if (friendsLoaded) return
  friendsLoading.value = true
  try {
    const res = await api.getContacts()
    friends.value = res || []
    friendsLoaded = true
  } catch (error) {
  } finally {
    friendsLoading.value = false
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

const handleIncomingMessage = (message) => {
  const convIndex = conversations.value.findIndex(
    c => c.id === message.conversationId
  )
  
  if (convIndex !== -1) {
    const conv = conversations.value[convIndex]
    conv.lastMessage = message.content
    conv.lastMessageAt = message.createdAt
    
    if (convIndex > 0) {
      conversations.value.splice(convIndex, 1)
      conversations.value.unshift(conv)
    }
  } else {
    fetchConversations()
  }
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date
  
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
  if (diff < 604800000) return `${Math.floor(diff / 86400000)}天前`
  
  return date.toLocaleDateString()
}

onMounted(() => {
  fetchConversations()
  
  if (!websocketService.isConnected()) {
    websocketService.connect()
  }
  unsubscribeWebSocket = websocketService.onMessage(handleIncomingMessage)
})

onUnmounted(() => {
  if (unsubscribeWebSocket) {
    unsubscribeWebSocket()
  }
})
</script>

<style scoped>
.messages {
  padding-bottom: 60px;
  overflow-y: auto;
  height: calc(100vh - 60px);
}

.refresh-tip {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 12px 0;
  color: var(--text-secondary);
  font-size: 14px;
  opacity: 0;
  transform: translateY(-20px);
  transition: all 0.3s ease;
}

.refresh-tip.visible {
  opacity: 1;
  transform: translateY(0);
}

.refresh-icon {
  font-size: 16px;
}

.refresh-icon.rotating {
  animation: rotate 1s linear infinite;
}

@keyframes rotate {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

.page-header {
  text-align: center;
  padding: 40px 0 30px;
}

.page-header h1 {
  font-size: 28px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.page-header p {
  color: var(--text-secondary);
  font-size: 15px;
}

.tab-bar {
  display: flex;
  gap: 8px;
  margin-bottom: 20px;
  background: var(--bg-secondary);
  border-radius: var(--radius-lg);
  padding: 6px;
  border: 1px solid var(--border-light);
}

.tab-item {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 10px 16px;
  border-radius: var(--radius-base);
  cursor: pointer;
  transition: all 0.2s ease;
  font-size: 14px;
  font-weight: 500;
  color: var(--text-secondary);
  position: relative;
}

.tab-item:hover {
  color: var(--text-primary);
  background: var(--bg-tertiary);
}

.tab-item.active {
  background: var(--primary-color);
  color: #fff;
  box-shadow: var(--shadow-sm);
}

.tab-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 18px;
  height: 18px;
  padding: 0 5px;
  font-size: 11px;
  font-weight: 600;
  background: var(--error-color, #f56c6c);
  color: #fff;
  border-radius: 9px;
}

.tab-item.active .tab-badge {
  background: rgba(255, 255, 255, 0.3);
}

.friends-badge {
  background: var(--success-color, #67c23a);
}

.tab-item.active .friends-badge {
  background: rgba(255, 255, 255, 0.3);
}

.message-list {
  background: var(--bg-secondary);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-light);
  overflow: hidden;
}

.message-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px 24px;
  border-bottom: 1px solid var(--border-light);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.message-item:last-child {
  border-bottom: none;
}

.message-item:hover {
  background: var(--bg-tertiary);
}

.avatar-wrapper {
  position: relative;
  flex-shrink: 0;
}

.avatar-wrapper :deep(.el-avatar) {
  border: 2px solid var(--border-light);
}

.online-dot {
  position: absolute;
  bottom: 2px;
  right: 2px;
  width: 12px;
  height: 12px;
  background: var(--success-color);
  border-radius: 50%;
  border: 2px solid var(--bg-secondary);
}

.message-content {
  flex: 1;
  min-width: 0;
}

.message-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}

.message-header .name {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
}

.message-header .time {
  font-size: 12px;
  color: var(--text-muted);
}

.last-message {
  font-size: 14px;
  color: var(--text-secondary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin: 0;
}

.user-meta {
  font-size: 12px;
  color: var(--text-muted);
  margin-top: 4px;
}

.unread-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 20px;
  height: 20px;
  padding: 0 6px;
  font-size: 12px;
  font-weight: 600;
  background: var(--error-color, #f56c6c);
  color: #fff;
  border-radius: 10px;
  flex-shrink: 0;
}

.arrow-icon {
  color: var(--text-muted);
  font-size: 16px;
  transition: transform var(--transition-fast);
}

.message-item:hover .arrow-icon {
  transform: translateX(4px);
  color: var(--primary-color);
}

.friends-list {
  background: var(--bg-secondary);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-light);
  overflow: hidden;
}

.search-bar {
  padding: 16px 24px;
  border-bottom: 1px solid var(--border-light);
}

.search-bar :deep(.el-input__wrapper) {
  border-radius: var(--radius-base);
}

.friends-content {
  padding: 0;
}

.friend-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 16px 24px;
  border-bottom: 1px solid var(--border-light);
  transition: all 0.2s ease;
}

.friend-item:last-child {
  border-bottom: none;
}

.friend-item:hover {
  background: var(--bg-tertiary);
}

.friend-info {
  flex: 1;
  min-width: 0;
}

.friend-name {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 4px;
}

.friend-detail {
  font-size: 13px;
  color: var(--text-muted);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.friend-actions {
  flex-shrink: 0;
}

.friend-actions :deep(.el-button--primary) {
  background-color: var(--primary-color);
  border-color: var(--primary-color);
}

.empty-state {
  padding: 60px 20px;
}

@media (max-width: 768px) {
  .message-item,
  .friend-item {
    padding: 16px;
  }
}
</style>
