<template>
  <view class="chat-page">
    <view class="page-header">
      <view class="header-left" @click="navigateBack">
        <text class="back-icon"><</text>
        <text class="back-text">返回</text>
      </view>
      <view class="header-center">
        <text class="header-title">{{ chatTitle }}</text>
        <text class="header-sub">聊天详情</text>
      </view>
      <view class="header-right">
        <view class="user-avatar">
          <image 
            v-if="otherUserAvatar" 
            :src="getAvatarUrl(otherUserAvatar)" 
            class="avatar-image" 
            mode="aspectFill"
          />
          <text v-else class="avatar-letter">{{ (chatTitle || 'U').charAt(0) }}</text>
        </view>
      </view>
    </view>

    <scroll-view 
      class="message-list" 
      scroll-y 
      :scroll-top="scrollTop"
      @scrolltoupper="loadMoreMessages"
    >
      <view class="chat-container">
        <view 
          class="message-item" 
          :class="{ 'is-self': msg.isSelf }"
          v-for="(msg, index) in messages" 
          :key="msg.id"
          :style="{ animationDelay: index * 0.03 + 's' }"
        >
          <view class="message-avatar" v-if="!msg.isSelf">
            <view class="avatar-circle">
              <image 
                v-if="otherUserAvatar" 
                :src="getAvatarUrl(otherUserAvatar)" 
                class="avatar-image" 
                mode="aspectFill"
              />
              <text v-else class="avatar-letter">{{ (chatTitle || 'U').charAt(0) }}</text>
            </view>
          </view>

          <view class="message-body">
            <view class="message-time" v-if="shouldShowTime(index)">
              <view class="time-line-left"></view>
              <text class="time-text">{{ formatMessageTime(msg.createdAt) }}</text>
              <view class="time-line-right"></view>
            </view>

            <view class="message-content">
              <view class="content-decoration">
                <view class="deco-dot" v-for="i in 3" :key="i"></view>
              </view>
              <text class="content-text">{{ msg.content }}</text>
            </view>
          </view>

          <view class="message-avatar" v-if="msg.isSelf">
            <view class="avatar-circle self">
              <text class="avatar-letter">我</text>
            </view>
          </view>
        </view>
      </view>

      <view class="bottom-space"></view>
    </scroll-view>

    <view class="input-bar">
      <view class="bar-decoration">
        <view class="deco-line"></view>
      </view>
      
      <view class="bar-content">
        <view class="input-wrapper">
          <input 
            class="message-input"
            v-model="inputText"
            placeholder="输入消息..."
            placeholder-class="input-placeholder"
            @confirm="sendMessage"
          />
        </view>
        
        <view class="action-buttons">
          <view class="send-btn" :class="{ active: inputText.trim() }" @click="sendMessage">
            <text class="btn-text">发送</text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue'
import { useMessageStore } from '@/stores/message.js'
import { useAuthStore } from '@/stores/auth.js'
import { getCurrentPageOptions, navigateBack } from '@/utils/router.js'
import { formatRelativeTime } from '@/utils/format.js'
import { getAvatarUrl } from '@/utils/image.js'

const messageStore = useMessageStore()
const authStore = useAuthStore()

const options = getCurrentPageOptions()
const conversationId = ref(options.conversationId)
const otherUserId = ref(options.userId)
const otherUserName = ref(options.userName || '用户')
const otherUserAvatar = ref(options.userAvatar || '')

const inputText = ref('')
const scrollTop = ref(0)

const messages = computed(() => messageStore.currentMessages)
const chatTitle = computed(() => otherUserName.value)

const sendMessage = async () => {
  if (!inputText.value.trim()) return
  
  try {
    await messageStore.sendMessage({
      conversationId: conversationId.value,
      receiverId: otherUserId.value,
      content: inputText.value
    })
    inputText.value = ''
    scrollToBottom()
  } catch (error) {
    uni.showToast({ title: error.message || '发送失败', icon: 'none' })
  }
}

const loadMoreMessages = async () => {
}

const scrollToBottom = () => {
  nextTick(() => {
    // 使用选择器查询获取实际滚动高度
    const query = uni.createSelectorQuery()
    query.select('.message-list').boundingClientRect()
    query.select('.chat-container').boundingClientRect()
    query.exec((res) => {
      if (res && res[0] && res[1]) {
        const scrollViewHeight = res[0].height
        const contentHeight = res[1].height
        // 计算需要滚动的距离：内容高度 - 可视区域高度
        const scrollDistance = Math.max(0, contentHeight - scrollViewHeight + 100)
        scrollTop.value = scrollDistance
      } else {
        // 降级方案：使用一个足够大的值
        scrollTop.value = 99999
      }
    })
  })
}

const shouldShowTime = (index) => {
  if (index === 0) return true
  const currentMsg = messages.value[index]
  const prevMsg = messages.value[index - 1]
  if (!currentMsg.createdAt || !prevMsg.createdAt) return false
  const diff = new Date(currentMsg.createdAt) - new Date(prevMsg.createdAt)
  return diff > 5 * 60 * 1000
}

const formatMessageTime = (time) => {
  if (!time) return ''
  return formatRelativeTime(time)
}

onMounted(async () => {
  if (conversationId.value) {
    await messageStore.fetchMessages(conversationId.value)
    // 进入聊天页面后标记该会话消息为已读
    await messageStore.markAsRead(conversationId.value)
  }
  scrollToBottom()
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.chat-page {
  min-height: 100vh;
  background-color: $bg-level-3;
  display: flex;
  flex-direction: column;
}

.page-header {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: $spacing-base $page-padding;
  background: $surface;
  box-shadow: $shadow-xs;
  z-index: 10;
  
  .header-left {
    display: flex;
    align-items: center;
    padding: $spacing-sm;
    margin-left: -$spacing-sm;
    
    .back-icon {
      font-size: $font-size-lg;
      color: $primary;
      margin-right: $spacing-xs;
    }
    
    .back-text {
      font-size: $font-size-sm;
      color: $primary;
    }
  }
  
  .header-center {
    text-align: center;
    
    .header-title {
      display: block;
      font-family: $font-family-serif;
      font-size: $font-size-lg;
      font-weight: $font-weight-semibold;
      color: $text-primary;
    }
    
    .header-sub {
      display: block;
      font-size: $font-size-xs;
      color: $text-muted;
      margin-top: $spacing-2xs;
    }
  }
  
  .header-right {
    .user-avatar {
      width: 56rpx;
      height: 56rpx;
      background: linear-gradient(135deg, $primary-light 0%, $primary 100%);
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      overflow: hidden;
      
      .avatar-image {
        width: 100%;
        height: 100%;
        border-radius: 50%;
      }
      
      .avatar-letter {
        font-size: $font-size-sm;
        font-weight: $font-weight-medium;
        color: $text-inverse;
      }
    }
  }
}

.message-list {
  flex: 1;
  padding: $spacing-base;
}

.chat-container {
  .message-item {
    display: flex;
    align-items: flex-start;
    margin-bottom: $spacing-base;
    animation: fadeIn 0.3s ease forwards;
    opacity: 0;
    
    @keyframes fadeIn {
      to {
        opacity: 1;
      }
    }
    
    &.is-self {
      flex-direction: row-reverse;
      
      .message-body {
        align-items: flex-end;
      }
      
      .message-content {
        background: $primary;
        
        .content-text {
          color: $text-inverse;
        }
        
        .content-decoration {
          .deco-dot {
            background: rgba(255, 255, 255, 0.3);
          }
        }
      }
    }
  }
}

.message-avatar {
  flex-shrink: 0;
  
  .avatar-circle {
    width: 72rpx;
    height: 72rpx;
    background: linear-gradient(135deg, $primary-light 0%, $primary 100%);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    overflow: hidden;
    
    &.self {
      background: linear-gradient(135deg, $gold-light 0%, $gold 100%);
    }
    
    .avatar-image {
      width: 100%;
      height: 100%;
      border-radius: 50%;
    }
    
    .avatar-letter {
      font-size: $font-size-base;
      font-weight: $font-weight-medium;
      color: $text-inverse;
    }
  }
}

.message-body {
  flex: 1;
  display: flex;
  flex-direction: column;
  padding: 0 $spacing-sm;
  min-width: 0;
}

.message-time {
  display: flex;
  align-items: center;
  justify-content: center;
  margin: $spacing-base 0;
  padding: 0 $spacing-lg;
  
  .time-line-left,
  .time-line-right {
    flex: 1;
    height: 1rpx;
    background: linear-gradient(90deg, transparent, $border, transparent);
  }
  
  .time-text {
    font-size: $font-size-xs;
    color: $text-muted;
    padding: 0 $spacing-sm;
  }
}

.message-content {
  position: relative;
  max-width: 520rpx;
  padding: $spacing-base $spacing-md;
  background: $surface;
  border-radius: $radius-md;
  box-shadow: $shadow-xs;
  
  .content-decoration {
    position: absolute;
    top: $spacing-sm;
    right: $spacing-sm;
    display: flex;
    gap: 4rpx;
    
    .deco-dot {
      width: 4rpx;
      height: 4rpx;
      background: $border;
      border-radius: 50%;
    }
  }
  
  .content-text {
    font-size: $font-size-base;
    color: $text-primary;
    line-height: $line-height-normal;
    word-break: break-word;
  }
}

.input-bar {
  background: $surface;
  padding-bottom: constant(safe-area-inset-bottom);
  padding-bottom: env(safe-area-inset-bottom);
  
  .bar-decoration {
    padding: 0 $page-padding;
    
    .deco-line {
      height: 1rpx;
      background: linear-gradient(90deg, transparent 0%, $border 20%, $border 80%, transparent 100%);
    }
  }
  
  .bar-content {
    display: flex;
    align-items: center;
    padding: $spacing-base $page-padding;
  }
}

.input-wrapper {
  flex: 1;
  margin-right: $spacing-base;
}

.message-input {
  width: 100%;
  height: 80rpx;
  padding: 0 $spacing-base;
  font-size: $font-size-base;
  color: $text-primary;
  background: $bg-level-2;
  border: 1rpx solid $border-light;
  border-radius: $radius-lg;
}

.input-placeholder {
  color: $text-placeholder;
}

.action-buttons {
  flex-shrink: 0;
}

.send-btn {
  padding: $spacing-sm $spacing-lg;
  background: $bg-level-3;
  border-radius: $radius-lg;
  transition: all $transition-base;
  
  &.active {
    background: $primary;
    
    .btn-text {
      color: $text-inverse;
    }
  }
  
  .btn-text {
    font-size: $font-size-base;
    font-weight: $font-weight-medium;
    color: $text-muted;
  }
}

.bottom-space {
  height: $spacing-lg;
}
</style>
