<template>
  <div class="ai-assistant">
    <transition name="slide-fade">
      <div v-if="aiStore.isOpen" class="chat-window">
        <!-- 装饰元素 -->
        <div class="window-decoration">
          <div class="deco-corner top-left"></div>
          <div class="deco-corner top-right"></div>
          <div class="deco-corner bottom-left"></div>
          <div class="deco-corner bottom-right"></div>
        </div>

        <!-- 头部 -->
        <div class="chat-header">
          <div class="header-left">
            <div class="ai-icon-wrapper">
              <el-icon :size="20"><Cpu /></el-icon>
              <div class="icon-pulse"></div>
            </div>
            <div class="header-title">
              <span class="title">AI匹配助手</span>
              <span class="subtitle">智能解答 · 快速响应</span>
            </div>
          </div>
          <div class="header-actions">
            <el-button text @click="clearChat" class="action-btn" title="清空对话">
              <el-icon><Delete /></el-icon>
            </el-button>
            <el-button text @click="aiStore.close" class="action-btn close-btn">
              <el-icon><Close /></el-icon>
            </el-button>
          </div>
        </div>

        <!-- 消息区域 -->
        <div class="chat-messages" ref="messagesContainer">
          <!-- 欢迎消息 -->
          <div v-if="!aiStore.hasMessages" class="welcome-message">
            <div class="welcome-icon">
              <div class="icon-circle">
                <el-icon :size="32"><Cpu /></el-icon>
                <div class="circle-ring"></div>
              </div>
            </div>
            <h4>你好！我是AI匹配助手</h4>
            <p>我可以帮你解答关于智能匹配的问题</p>
            <div class="quick-questions">
              <button 
                v-for="q in quickQuestions" 
                :key="q" 
                class="quick-btn"
                @click="sendQuickQuestion(q)"
              >
                <el-icon class="quick-icon"><QuestionFilled /></el-icon>
                {{ q }}
                <div class="btn-shine"></div>
              </button>
            </div>
          </div>

          <!-- 消息列表 -->
          <div 
            v-for="(msg, idx) in aiStore.messages" 
            :key="idx" 
            :class="['message', msg.role]"
          >
            <div class="message-content">
              <div v-if="msg.role === 'assistant'" class="avatar ai">
                <el-icon :size="16"><Cpu /></el-icon>
              </div>
              <div class="text" v-html="formatMessage(msg.content)"></div>
              <div v-if="msg.role === 'user'" class="avatar user">
                <el-icon :size="14"><User /></el-icon>
              </div>
            </div>
          </div>

          <!-- 加载动画 -->
          <div v-if="loading" class="message assistant">
            <div class="message-content">
              <div class="avatar ai">
                <el-icon :size="16"><Cpu /></el-icon>
              </div>
              <div class="text typing">
                <span class="dot"></span>
                <span class="dot"></span>
                <span class="dot"></span>
              </div>
            </div>
          </div>
        </div>

        <!-- 输入区域 -->
        <div class="chat-input">
          <el-input
            v-model="inputMessage"
            placeholder="输入你的问题..."
            @keyup.enter="sendMessage"
            :disabled="loading"
            class="input-field"
          >
            <template #suffix>
              <el-button 
                @click="sendMessage" 
                :loading="loading"
                :disabled="!inputMessage.trim()"
                class="send-btn"
                type="primary"
              >
                <el-icon><Promotion /></el-icon>
              </el-button>
            </template>
          </el-input>
        </div>
      </div>
    </transition>

    <!-- 浮动按钮 -->
    <transition name="bounce">
      <el-button 
        v-if="!aiStore.isOpen"
        class="float-btn"
        @click="aiStore.open"
      >
        <div class="float-btn-content">
          <el-icon :size="24"><ChatDotRound /></el-icon>
          <span class="float-btn-text">AI助手</span>
        </div>
        <div class="float-btn-glow"></div>
        <div class="float-btn-ring"></div>
      </el-button>
    </transition>
  </div>
</template>

<script setup>
import { ref, watch, nextTick } from 'vue'
import { ChatDotRound, Close, Cpu, User, Delete, Promotion, QuestionFilled } from '@element-plus/icons-vue'
import { useAIAssistantStore } from '../stores/aiAssistant'

const aiStore = useAIAssistantStore()

const inputMessage = ref('')
const loading = ref(false)
const messagesContainer = ref(null)

const quickQuestions = [
  '如何提高匹配度？',
  '匹配分数是怎么计算的？',
  '如何发布需求或供给？'
]

const scrollToBottom = async () => {
  await nextTick()
  if (messagesContainer.value) {
    messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
  }
}

const formatMessage = (content) => {
  if (!content) return ''
  let formatted = content
    .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
    .replace(/\n\n/g, '</p><p>')
    .replace(/\n/g, '<br>')
    .replace(/^/, '<p>')
    .replace(/$/, '</p>')
    .replace(/•\s*(.*?)(?=<br>|<\/p>)/g, '<li>$1</li>')
    .replace(/(<li>.*<\/li>)+/g, '<ul>$&</ul>')
  return formatted
}

const sendMessage = async () => {
  const message = inputMessage.value.trim()
  if (!message || loading.value) return

  aiStore.addMessage('user', message)
  inputMessage.value = ''
  loading.value = true
  await scrollToBottom()

  const controller = new AbortController()
  const timeoutId = setTimeout(() => controller.abort(), 60000)

  try {
    const response = await fetch('/api/ai/chat', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${localStorage.getItem('token')}`
      },
      body: JSON.stringify({
        message,
        context: aiStore.matchContext.slice(0, 5).map(m => ({
          title: m.title,
          matchScore: m.matchScore,
          type: m.type,
          description: m.description
        }))
      }),
      signal: controller.signal
    })

    clearTimeout(timeoutId)

    if (!response.ok) {
      throw new Error(`HTTP error! status: ${response.status}`)
    }

    const data = await response.json()
    aiStore.addMessage('assistant', data.data?.response || data.response || '抱歉，处理您的请求时出现错误。')
  } catch (error) {
    clearTimeout(timeoutId)
    
    if (error.name === 'AbortError') {
      aiStore.addMessage('assistant', '抱歉，处理您的请求已超时，请稍后再试。')
    } else if (error.message.includes('HTTP error')) {
      aiStore.addMessage('assistant', '抱歉，服务器响应异常，请稍后再试。')
    } else {
      aiStore.addMessage('assistant', '抱歉，处理您的请求时出现错误，请稍后再试。')
    }
  } finally {
    loading.value = false
    await scrollToBottom()
  }
}

const sendQuickQuestion = (question) => {
  inputMessage.value = question
  sendMessage()
}

const clearChat = () => {
  aiStore.clearMessages()
}

watch(() => aiStore.isOpen, async (val) => {
  if (val) {
    await scrollToBottom()
  }
})
</script>

<style scoped>
.ai-assistant {
  position: fixed;
  bottom: 24px;
  right: 24px;
  z-index: 1000;
}

/* 浮动按钮 */
.float-btn {
  width: auto;
  height: auto;
  padding: 12px 20px;
  border-radius: var(--radius-xl);
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-light) 100%);
  border: none;
  box-shadow: 0 4px 20px rgba(30, 58, 95, 0.3);
  position: relative;
  overflow: visible;
  transition: all 0.3s ease;
}

.float-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 28px rgba(30, 58, 95, 0.4);
}

.float-btn-content {
  display: flex;
  align-items: center;
  gap: 8px;
  color: white;
  position: relative;
  z-index: 2;
}

.float-btn-text {
  font-size: 14px;
  font-weight: 500;
}

.float-btn-glow {
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle, rgba(184, 134, 11, 0.3) 0%, transparent 70%);
  animation: glow 3s ease-in-out infinite;
  pointer-events: none;
}

@keyframes glow {
  0%, 100% { opacity: 0; transform: scale(0.8); }
  50% { opacity: 1; transform: scale(1); }
}

.float-btn-ring {
  position: absolute;
  top: -4px;
  left: -4px;
  right: -4px;
  bottom: -4px;
  border: 2px solid transparent;
  border-radius: calc(var(--radius-xl) + 4px);
  transition: border-color 0.3s ease;
}

.float-btn:hover .float-btn-ring {
  border-color: var(--gold);
}

/* 聊天窗口 */
.chat-window {
  width: 400px;
  height: 560px;
  background: var(--bg-secondary);
  border-radius: var(--radius-xl);
  box-shadow: 0 12px 48px rgba(0, 0, 0, 0.15);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  border: 1px solid var(--border-color);
  position: relative;
}

/* 装饰元素 */
.window-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
  overflow: hidden;
}

.deco-corner {
  position: absolute;
  width: 12px;
  height: 12px;
  border-color: var(--border-color);
  border-style: solid;
}

.deco-corner.top-left {
  top: 8px;
  left: 8px;
  border-width: 2px 0 0 2px;
}

.deco-corner.top-right {
  top: 8px;
  right: 8px;
  border-width: 2px 2px 0 0;
}

.deco-corner.bottom-left {
  bottom: 8px;
  left: 8px;
  border-width: 0 0 2px 2px;
}

.deco-corner.bottom-right {
  bottom: 8px;
  right: 8px;
  border-width: 0 2px 2px 0;
}

/* 头部 */
.chat-header {
  padding: 16px 20px;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-light) 100%);
  color: white;
  display: flex;
  justify-content: space-between;
  align-items: center;
  position: relative;
}

.chat-header::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: var(--gradient-gold);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.ai-icon-wrapper {
  width: 40px;
  height: 40px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.15);
  display: flex;
  align-items: center;
  justify-content: center;
  backdrop-filter: blur(4px);
  position: relative;
}

.icon-pulse {
  position: absolute;
  top: -4px;
  left: -4px;
  right: -4px;
  bottom: -4px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-radius: 16px;
  animation: iconPulse 2s ease-in-out infinite;
}

@keyframes iconPulse {
  0%, 100% { transform: scale(1); opacity: 0.5; }
  50% { transform: scale(1.1); opacity: 0; }
}

.header-title {
  display: flex;
  flex-direction: column;
}

.title {
  font-weight: 600;
  font-size: 16px;
}

.subtitle {
  font-size: 11px;
  opacity: 0.8;
  font-weight: 400;
}

.header-actions {
  display: flex;
  gap: 4px;
}

.action-btn {
  color: white !important;
  opacity: 0.8;
  padding: 8px;
  border-radius: 8px;
}

.action-btn:hover {
  opacity: 1;
  background: rgba(255, 255, 255, 0.1);
}

.close-btn:hover {
  background: rgba(255, 255, 255, 0.2);
}

/* 消息区域 */
.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background: var(--bg-tertiary);
}

.welcome-message {
  text-align: center;
  padding: 32px 16px;
}

.welcome-icon {
  margin-bottom: 16px;
}

.icon-circle {
  width: 72px;
  height: 72px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-light) 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto;
  color: white;
  box-shadow: 0 4px 16px rgba(30, 58, 95, 0.2);
  position: relative;
}

.circle-ring {
  position: absolute;
  top: -4px;
  left: -4px;
  right: -4px;
  bottom: -4px;
  border: 2px solid var(--gold);
  border-radius: 50%;
  opacity: 0.3;
}

.welcome-message h4 {
  font-size: 18px;
  color: var(--text-primary);
  margin-bottom: 8px;
  font-weight: 600;
}

.welcome-message p {
  font-size: 14px;
  color: var(--text-secondary);
  margin-bottom: 20px;
}

.quick-questions {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.quick-btn {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 16px;
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  font-size: 13px;
  color: var(--text-secondary);
  cursor: pointer;
  transition: all 0.2s ease;
  text-align: left;
  position: relative;
  overflow: hidden;
}

.quick-btn:hover {
  border-color: var(--gold);
  color: var(--gold-dark);
  background: var(--gold-surface);
  transform: translateX(4px);
}

.btn-shine {
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3), transparent);
  transition: left 0.5s ease;
}

.quick-btn:hover .btn-shine {
  left: 100%;
}

.quick-icon {
  color: var(--gold);
  font-size: 16px;
}

/* 消息样式 */
.message {
  margin-bottom: 16px;
}

.message-content {
  display: flex;
  align-items: flex-start;
  gap: 10px;
}

.message.user .message-content {
  flex-direction: row-reverse;
}

.avatar {
  width: 32px;
  height: 32px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.avatar.ai {
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-light) 100%);
  color: white;
}

.avatar.user {
  background: var(--gradient-gold);
  color: white;
}

.text {
  padding: 12px 16px;
  border-radius: var(--radius-lg);
  font-size: 14px;
  line-height: 1.6;
  max-width: 85%;
}

.text :deep(p) {
  margin: 0;
}

.text :deep(p + p) {
  margin-top: 8px;
}

.text :deep(ul) {
  margin: 8px 0;
  padding-left: 20px;
}

.text :deep(li) {
  margin: 4px 0;
}

.text :deep(strong) {
  color: var(--primary-color);
}

.message.assistant .text {
  background: var(--bg-secondary);
  color: var(--text-primary);
  border: 1px solid var(--border-light);
  border-bottom-left-radius: 4px;
}

.message.user .text {
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-light) 100%);
  color: white;
  border-bottom-right-radius: 4px;
}

/* 打字动画 */
.typing {
  display: flex;
  gap: 4px;
  padding: 16px;
  align-items: center;
}

.dot {
  width: 8px;
  height: 8px;
  background: var(--text-muted);
  border-radius: 50%;
  animation: typing 1.4s infinite ease-in-out;
}

.dot:nth-child(1) { animation-delay: 0s; }
.dot:nth-child(2) { animation-delay: 0.2s; }
.dot:nth-child(3) { animation-delay: 0.4s; }

@keyframes typing {
  0%, 80%, 100% {
    transform: scale(0.6);
    opacity: 0.5;
  }
  40% {
    transform: scale(1);
    opacity: 1;
  }
}

/* 输入区域 */
.chat-input {
  padding: 16px;
  background: var(--bg-secondary);
  border-top: 1px solid var(--border-light);
}

.input-field :deep(.el-input__wrapper) {
  border-radius: var(--radius-lg);
  padding-right: 8px;
}

.input-field :deep(.el-input__inner) {
  padding-right: 8px;
}

.send-btn {
  border-radius: var(--radius-md);
  padding: 8px 12px;
  background: var(--gradient-gold);
  border: none;
}

.send-btn:hover:not(:disabled) {
  background: var(--gold-light);
}

.send-btn:disabled {
  opacity: 0.5;
}

/* 动画 */
.slide-fade-enter-active {
  transition: all 0.3s cubic-bezier(0.34, 1.56, 0.64, 1);
}

.slide-fade-leave-active {
  transition: all 0.25s ease-out;
}

.slide-fade-enter-from {
  opacity: 0;
  transform: translateY(20px) scale(0.95);
}

.slide-fade-leave-to {
  opacity: 0;
  transform: translateY(10px) scale(0.98);
}

.bounce-enter-active {
  animation: bounce-in 0.4s cubic-bezier(0.34, 1.56, 0.64, 1);
}

.bounce-leave-active {
  animation: bounce-in 0.2s ease-out reverse;
}

@keyframes bounce-in {
  0% {
    opacity: 0;
    transform: scale(0.8);
  }
  100% {
    opacity: 1;
    transform: scale(1);
  }
}

/* 响应式 */
@media (max-width: 480px) {
  .ai-assistant {
    bottom: 16px;
    right: 16px;
  }
  
  .chat-window {
    width: calc(100vw - 32px);
    height: calc(100vh - 120px);
    max-height: 560px;
  }
  
  .float-btn {
    padding: 10px 16px;
  }
  
  .float-btn-text {
    display: none;
  }
}
</style>
