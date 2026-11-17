import { get, post, put } from '@/utils/request.js'

export const sendMessage = (data) => {
  return post('messages', data)
}

export const getConversations = () => {
  return get('messages/conversations')
}

export const createConversation = (userId) => {
  return post('messages/conversations', { userId })
}

export const getConversationMessages = (id, params = {}) => {
  return get(`messages/conversations/${id}`, params)
}

export const getUnreadCount = () => {
  return get('messages/unread')
}

export const markAsRead = (id) => {
  return put(`messages/conversations/${id}/read`)
}

export const getContacts = () => {
  return get('messages/contacts')
}

export default {
  sendMessage,
  getConversations,
  createConversation,
  getConversationMessages,
  getUnreadCount,
  markAsRead,
  getContacts
}
