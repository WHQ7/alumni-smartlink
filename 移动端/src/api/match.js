import { get, post } from '@/utils/request.js'

export const getSmartMatch = (params = {}) => {
  return get('smart-match', params)
}

export const refreshSmartMatch = (params = {}) => {
  return get('smart-match', { ...params, forceRefresh: true })
}

export const getRecommendations = (params = {}) => {
  return get('match/recommend', params)
}

export const analyzeMatch = (postId, postType) => {
  return get(`match/analyze/${postId}`, { postType })
}

export const recordMatch = (data) => {
  return post('match/record', data)
}

export const getMatchTotal = () => {
  return get('match/total')
}

export const autoMatch = (keyword) => {
  return post('match/auto', { keyword })
}

export const createConversation = (userId) => {
  return post('conversations', { userId })
}

export default {
  getSmartMatch,
  refreshSmartMatch,
  getRecommendations,
  analyzeMatch,
  recordMatch,
  getMatchTotal,
  autoMatch,
  createConversation
}
