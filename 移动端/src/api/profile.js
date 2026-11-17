import { get, post, put } from '@/utils/request.js'

export const getContactHistory = (params = {}) => {
  return get('profile/contact-history', params)
}

export const getReceivedRequests = () => {
  return get('contact-requests/received')
}

export const approveContactRequest = (id) => {
  return put(`contact-requests/${id}/approve`)
}

export const rejectContactRequest = (id) => {
  return put(`contact-requests/${id}/reject`)
}

export const getUserProfile = (userId) => {
  return get(`profile/user/${userId}`)
}

export const updateUserProfile = (data) => {
  return put('profile/user', data)
}

export const submitVerification = (data) => {
  return post('profile/verify', data)
}

export const getVerificationStatus = () => {
  return get('profile/verify/status')
}

export const getFullPreference = () => {
  return get('preferences/full')
}

export const updateLongTermPreference = (data) => {
  return put('preferences/long-term', data)
}

export const recalculatePreference = () => {
  return post('preferences/recalculate')
}

export const performAIDiagnosis = () => {
  return post('preferences/ai-diagnosis')
}

export const recordExplorationFeedback = (categoryId, interested) => {
  return post('preferences/exploration/feedback', { categoryId, interested })
}

export default {
  getContactHistory,
  getReceivedRequests,
  approveContactRequest,
  rejectContactRequest,
  getUserProfile,
  updateUserProfile,
  submitVerification,
  getVerificationStatus,
  getFullPreference,
  updateLongTermPreference,
  recalculatePreference,
  performAIDiagnosis,
  recordExplorationFeedback
}
