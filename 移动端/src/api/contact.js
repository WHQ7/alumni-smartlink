import { get, post, put } from '@/utils/request.js'

export const createContactRequest = (data) => {
  return post('contact-requests', data)
}

export const getReceivedRequests = () => {
  return get('contact-requests/received')
}

export const getSentRequests = () => {
  return get('contact-requests/sent')
}

export const getPendingRequests = () => {
  return get('contact-requests/pending')
}

export const getPendingCount = () => {
  return get('contact-requests/pending-count')
}

export const approveRequest = (id) => {
  return put(`contact-requests/${id}/approve`)
}

export const rejectRequest = (id) => {
  return put(`contact-requests/${id}/reject`)
}

export const checkContactPermission = (postId, postType) => {
  return get('contact-requests/check', { postId, postType })
}

export const checkUserPermission = (targetUserId) => {
  return get('contact-requests/check-user', { targetUserId })
}

export const getContacts = () => {
  return get('contact-requests/contacts')
}

export default {
  createContactRequest,
  getReceivedRequests,
  getSentRequests,
  getPendingRequests,
  getPendingCount,
  approveRequest,
  rejectRequest,
  checkContactPermission,
  checkUserPermission,
  getContacts
}
