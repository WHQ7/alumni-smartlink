import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import * as messageApi from '@/api/message.js'

export const useMessageStore = defineStore('message', () => {
  const conversations = ref([])
  const currentMessages = ref([])
  const unreadCount = ref(0)
  const loading = ref(false)
  const currentConversation = ref(null)

  const totalUnread = computed(() => unreadCount.value)

  const fetchConversations = async () => {
    loading.value = true
    try {
      const res = await messageApi.getConversations()
      if (res.code === 200 && res.data) {
        conversations.value = res.data
      }
      return res
    } catch (error) {
      throw error
    } finally {
      loading.value = false
    }
  }

  const fetchMessages = async (conversationId, params = {}) => {
    loading.value = true
    try {
      const res = await messageApi.getConversationMessages(conversationId, params)
      if (res.code === 200 && res.data) {
        const messageList = res.data.content || res.data || []
        // 按时间正序排列（最早的消息在前）
        currentMessages.value = messageList.sort((a, b) => {
          const timeA = new Date(a.createdAt).getTime()
          const timeB = new Date(b.createdAt).getTime()
          return timeA - timeB
        })
      }
      return res
    } catch (error) {
      throw error
    } finally {
      loading.value = false
    }
  }

  const fetchUnreadCount = async () => {
    try {
      const res = await messageApi.getUnreadCount()
      if (res.code === 200 && res.data) {
        unreadCount.value = res.data.count || 0
      }
      return res
    } catch (error) {
      throw error
    }
  }

  const sendMessage = async (data) => {
    try {
      const res = await messageApi.sendMessage(data)
      if (res.code === 200 && res.data) {
        currentMessages.value.push(res.data)
        // 添加新消息后重新排序
        currentMessages.value.sort((a, b) => {
          const timeA = new Date(a.createdAt).getTime()
          const timeB = new Date(b.createdAt).getTime()
          return timeA - timeB
        })
      }
      return res
    } catch (error) {
      throw error
    }
  }

  const createConversation = async (userId) => {
    try {
      const res = await messageApi.createConversation(userId)
      if (res.code === 200 && res.data) {
        currentConversation.value = res.data
      }
      return res
    } catch (error) {
      throw error
    }
  }

  const markAsRead = async (conversationId) => {
    try {
      const res = await messageApi.markAsRead(conversationId)
      await fetchUnreadCount()
      return res
    } catch (error) {
      throw error
    }
  }

  return {
    conversations,
    currentMessages,
    unreadCount,
    loading,
    currentConversation,
    totalUnread,
    fetchConversations,
    fetchMessages,
    fetchUnreadCount,
    sendMessage,
    createConversation,
    markAsRead
  }
})
