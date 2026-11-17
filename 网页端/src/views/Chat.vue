<template>
  <div class="chat page-container">
    <div class="chat-container">
      <div class="chat-header">
        <button class="back-btn" @click="$router.back()">
          <el-icon><ArrowLeft /></el-icon>
          返回
        </button>
        <div class="header-center">
          <el-avatar :size="40" :src="getImageUrl(otherUser?.avatar)">
            {{ otherUser?.nickname?.charAt(0) }}
          </el-avatar>
          <div class="user-info">
            <span class="chat-title">{{ otherUser?.nickname || '私信' }}</span>
            <span class="user-meta" v-if="otherUser?.graduationYear">
              {{ otherUser?.graduationYear }}届 · {{ otherUser?.college }}
            </span>
          </div>
        </div>
        <el-button text @click="$router.push(`/user/${otherUser?.id}`)" v-if="otherUser" class="profile-btn">
          <el-icon><User /></el-icon>
          查看资料
        </el-button>
      </div>
      
      <div class="chat-messages" ref="messagesRef">
        <template v-for="(msg, index) in messages" :key="msg.id">
          <!-- 时间分隔线 -->
          <div v-if="shouldShowTime(index)" class="time-divider">
            <span class="time-text">{{ formatTime(msg.createdAt) }}</span>
          </div>
          
          <div 
            class="message" 
            :class="{ 'my-message': msg.senderId === userStore.user?.id }"
          >
            <el-avatar 
              v-if="msg.senderId !== userStore.user?.id"
              :size="36"
              :src="getImageUrl(msg.senderAvatar)"
            >
              {{ msg.senderName?.charAt(0) }}
            </el-avatar>
            <div class="message-content">
              <p>{{ msg.content }}</p>
            </div>
          </div>
        </template>
        
        <div v-if="messages.length === 0" class="no-messages">
          <div class="empty-icon"><el-icon :size="48"><ChatDotRound /></el-icon></div>
          <p>暂无消息</p>
          <span>发送第一条消息开始聊天吧！</span>
        </div>
      </div>
      
      <div class="chat-input">
        <el-input 
          v-model="inputMessage"
          placeholder="输入消息..."
          @keyup.enter="sendMessage"
          class="message-input"
        >
          <template #suffix>
            <el-button 
              type="primary" 
              @click="sendMessage" 
              :disabled="!inputMessage.trim() || !otherUser"
              class="send-btn"
            >
              <el-icon><Promotion /></el-icon>
              发送
            </el-button>
          </template>
        </el-input>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '../stores/user'
import api from '../api'
import websocketService from '../utils/websocket'
import { ArrowLeft, ChatDotRound, Promotion, User } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getImageUrl } from '../utils/image'

const route = useRoute()
const userStore = useUserStore()
const messagesRef = ref()
const messages = ref([])
const otherUser = ref(null)
const inputMessage = ref('')
const conversationId = ref(null)
let unsubscribeWebSocket = null

const fetchMessages = async () => {
  try {
    const res = await api.getMessages(route.params.id)
    const messageList = res?.content || res || []
    // 按时间正序排列（最早的消息在前）
    messages.value = messageList.sort((a, b) => {
      const timeA = new Date(a.createdAt).getTime()
      const timeB = new Date(b.createdAt).getTime()
      return timeA - timeB
    })
    
    if (messages.value.length > 0) {
      conversationId.value = messages.value[0].conversationId
      const firstMsg = messages.value[0]
      
      if (firstMsg.senderId === userStore.user?.id) {
        const convRes = await api.getConversations()
        const conv = convRes?.find(c => c.id === firstMsg.conversationId)
        if (conv) {
          otherUser.value = {
            id: conv.otherUserId,
            nickname: conv.otherUserName,
            avatar: conv.otherUserAvatar
          }
        }
      } else {
        otherUser.value = {
          id: firstMsg.senderId,
          nickname: firstMsg.senderName,
          avatar: firstMsg.senderAvatar
        }
      }
    } else {
      const convRes = await api.getConversations()
      const conv = convRes?.find(c => c.id === parseInt(route.params.id))
      if (conv) {
        conversationId.value = conv.id
        otherUser.value = {
          id: conv.otherUserId,
          nickname: conv.otherUserName,
          avatar: conv.otherUserAvatar
        }
      }
    }
    
    await nextTick()
    scrollToBottom()
  } catch (error) {
    ElMessage.error('获取消息失败')
  }
}

const handleIncomingMessage = (message) => {
  if (message.conversationId === conversationId.value || 
      (otherUser.value && message.senderId === otherUser.value.id)) {
    const exists = messages.value.some(m => m.id === message.id)
    if (!exists) {
      messages.value.push(message)
      // 添加新消息后重新排序
      messages.value.sort((a, b) => {
        const timeA = new Date(a.createdAt).getTime()
        const timeB = new Date(b.createdAt).getTime()
        return timeA - timeB
      })
      nextTick(() => scrollToBottom())
    }
  }
}

const sendMessage = async () => {
  if (!inputMessage.value.trim()) {
    ElMessage.warning('请输入消息内容')
    return
  }
  
  if (!otherUser.value) {
    ElMessage.error('无法确定接收者')
    return
  }
  
  try {
    const res = await api.sendMessage(otherUser.value.id, inputMessage.value)
    const exists = messages.value.some(m => m.id === res.id)
    if (!exists) {
      messages.value.push(res)
      // 添加新消息后重新排序
      messages.value.sort((a, b) => {
        const timeA = new Date(a.createdAt).getTime()
        const timeB = new Date(b.createdAt).getTime()
        return timeA - timeB
      })
    }
    inputMessage.value = ''
    
    await nextTick()
    scrollToBottom()
  } catch (error) {
    ElMessage.error('发送失败，请重试')
  }
}

const scrollToBottom = () => {
  if (messagesRef.value) {
    messagesRef.value.scrollTop = messagesRef.value.scrollHeight
  }
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date // 毫秒差
  
  const oneMinute = 60 * 1000
  const oneHour = 60 * oneMinute
  const oneDay = 24 * oneHour
  
  // 1分钟内：刚刚
  if (diff < oneMinute) {
    return '刚刚'
  }
  
  // 1小时内：X分钟前
  if (diff < oneHour) {
    const minutes = Math.floor(diff / oneMinute)
    return `${minutes}分钟前`
  }
  
  // 1天内：X小时前
  if (diff < oneDay) {
    const hours = Math.floor(diff / oneHour)
    return `${hours}小时前`
  }
  
  // 超过1天：MM-DD HH:mm
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${month}-${day} ${hours}:${minutes}`
}

// 判断是否显示时间
const shouldShowTime = (index) => {
  // 第一条消息始终显示时间
  if (index === 0) return true
  
  const currentMsg = messages.value[index]
  const prevMsg = messages.value[index - 1]
  
  if (!currentMsg?.createdAt || !prevMsg?.createdAt) return false
  
  const currentTime = new Date(currentMsg.createdAt).getTime()
  const prevTime = new Date(prevMsg.createdAt).getTime()
  
  // 相邻消息时间间隔大于5分钟才显示时间
  const fiveMinutes = 5 * 60 * 1000
  return (currentTime - prevTime) > fiveMinutes
}

onMounted(() => {
  fetchMessages().then(() => {
    // 进入聊天页面后标记该会话消息为已读
    const convId = parseInt(route.params.id)
    if (convId && !isNaN(convId)) {
      api.markAsRead(convId).catch(() => {})
    }
  })
  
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
.chat {
  height: calc(100vh - 60px);
  display: flex;
  flex-direction: column;
}

.chat-container {
  max-width: 800px;
  margin: 0 auto;
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  background: var(--bg-primary);
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 24px;
  background: var(--bg-secondary);
  border-bottom: 1px solid var(--border-light);
  box-shadow: var(--shadow-sm);
}

.back-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  border: none;
  background: var(--bg-tertiary);
  border-radius: var(--radius-md);
  font-size: 14px;
  color: var(--text-secondary);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.back-btn:hover {
  background: var(--border-color);
  color: var(--primary-color);
}

.header-center {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-info {
  display: flex;
  flex-direction: column;
}

.chat-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
}

.user-meta {
  font-size: 12px;
  color: var(--text-muted);
}

.profile-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  color: var(--text-secondary);
  transition: color var(--transition-fast);
}

.profile-btn:hover {
  color: var(--primary-color);
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 24px;
  background: linear-gradient(180deg, var(--bg-primary) 0%, var(--bg-tertiary) 100%);
}

.message {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}

.message.my-message {
  flex-direction: row-reverse;
}

.message-content {
  max-width: 60%;
  background: var(--bg-secondary);
  padding: 12px 16px;
  border-radius: var(--radius-lg);
  border-top-left-radius: var(--radius-sm);
  box-shadow: var(--shadow-xs);
}

.message.my-message .message-content {
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-light) 100%);
  border-top-left-radius: var(--radius-lg);
  border-top-right-radius: var(--radius-sm);
}

.message-content p {
  margin: 0;
  word-break: break-word;
  color: var(--text-primary);
  line-height: 1.5;
}

.message.my-message .message-content p {
  color: #fff;
}

/* 时间分隔线样式 */
.time-divider {
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 16px 0;
  padding: 0 20px;
}

.time-divider::before,
.time-divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: linear-gradient(90deg, transparent, var(--border-color), transparent);
}

.time-text {
  font-size: 11px;
  color: var(--text-muted);
  padding: 0 12px;
  white-space: nowrap;
  background: transparent;
}

.no-messages {
  text-align: center;
  padding: 80px 20px;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.no-messages p {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.no-messages span {
  font-size: 14px;
  color: var(--text-muted);
}

.chat-input {
  padding: 16px 24px;
  background: var(--bg-secondary);
  border-top: 1px solid var(--border-light);
}

.message-input :deep(.el-input__wrapper) {
  border-radius: var(--radius-lg);
  padding: 8px 16px;
  box-shadow: none;
  border: 1px solid var(--border-color);
  transition: all var(--transition-fast);
}

.message-input :deep(.el-input__wrapper:hover) {
  border-color: var(--primary-light);
}

.message-input :deep(.el-input__wrapper.is-focus) {
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(30, 58, 95, 0.1);
}

.message-input :deep(.el-input__inner) {
  font-size: 15px;
}

.send-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  border-radius: var(--radius-md);
  font-weight: 500;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-light) 100%);
  border: none;
  transition: all var(--transition-fast);
}

.send-btn:hover:not(:disabled) {
  transform: scale(1.02);
}

.send-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

@media (max-width: 768px) {
  .chat-header {
    padding: 12px 16px;
  }
  
  .chat-messages {
    padding: 16px;
  }
  
  .chat-input {
    padding: 12px 16px;
  }
  
  .message-content {
    max-width: 75%;
  }
}
</style>
