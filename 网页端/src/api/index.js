import axios from 'axios'
import { getApiBaseUrl } from '../config'

const api = axios.create({
  baseURL: getApiBaseUrl(),
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json'
  }
})

api.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

api.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code === 200) {
      return res.data
    }
    // 当后端返回错误码时，抛出错误
    const error = new Error(res.message || '操作失败')
    error.response = response
    return Promise.reject(error)
  },
  error => {
    if (error.response?.status === 401 || error.response?.status === 403) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      if (window.location.pathname !== '/login' && window.location.pathname !== '/register') {
        window.location.href = '/login'
      }
    }
    return Promise.reject(error)
  }
)

export default {
  login: data => api.post('/auth/login', data),
  register: data => api.post('/auth/register', data),
  getProfile: () => api.get('/auth/me'),
  updateProfile: data => api.put('/auth/profile', data),
  getUser: id => api.get(`/auth/user/${id}`),

  getUniversities: () => api.get('/universities-majors/universities'),
  getMajors: () => api.get('/universities-majors/majors'),
  getMajorsByCategory: category => api.get(`/universities-majors/majors/category/${category}`),

  getPosts: params => api.get('/posts', { params }),
  getMyPosts: () => api.get('/posts/my'),
  getUserPosts: (userId, params) => api.get(`/posts/user/${userId}`, { params }),
  getPost: id => api.get(`/posts/${id}`),
  createPost: data => api.post('/posts', data),
  updatePost: (id, data) => api.put(`/posts/${id}`, data),
  deletePost: id => api.delete(`/posts/${id}`),
  getColleges: () => api.get('/posts/colleges'),
  getLocations: () => api.get('/posts/locations'),
  suggestTags: data => api.post('/posts/suggest-tags', data),

  autoMatch: keyword => api.post('/match/auto', { keyword }),
  getSmartMatchRecommend: type => api.get(`/match/recommend?type=${type}`),
  analyzeMatch: postId => api.get(`/match/analyze/${postId}`),
  getMyMatches: () => api.get('/match/my'),
  createMatch: data => api.post('/match', data),
  updateMatchStatus: (id, status) => api.put(`/match/${id}/status?status=${status}`),

  getConversations: () => api.get('/messages/conversations'),
  createConversation: userId => api.post('/messages/conversations', { userId }),
  getMessages: conversationId => api.get(`/messages/conversations/${conversationId}`),
  sendMessage: (receiverId, content) => api.post('/messages', { receiverId, content }),
  getUnreadCount: () => api.get('/messages/unread'),
  markAsRead: conversationId => api.put(`/messages/conversations/${conversationId}/read`),

  getCategories: () => api.get('/categories'),

  getAdminStats: () => api.get('/admin/stats'),
  getUserGrowthStats: (start, end) => api.get(`/admin/stats/user-growth?start=${start}&end=${end}`),
  getPostCategoryStats: () => api.get('/admin/stats/post-category'),
  getMatchTrendStats: (start, end) => api.get(`/admin/stats/match-trend?start=${start}&end=${end}`),
  getAdminUsers: params => api.get('/admin/users', { params }),
  updateUserStatus: (id, status) => api.put(`/admin/users/${id}`, { status }),
  getAdminNeeds: params => api.get('/admin/needs', { params }),
  updateNeedStatus: (id, status) => api.put(`/admin/needs/${id}`, { status }),
  deleteAdminNeed: id => api.delete(`/admin/needs/${id}`),
  getAdminSupplies: params => api.get('/admin/supplies', { params }),
  updateSupplyStatus: (id, status) => api.put(`/admin/supplies/${id}`, { status }),
  deleteAdminSupply: id => api.delete(`/admin/supplies/${id}`),
  getAdminTransactions: params => api.get('/admin/transactions', { params }),
  updateTransaction: (id, data) => api.put(`/admin/transactions/${id}`, data),

  // 管理员 - 校友圈管理
  getAdminCommunityPosts: params => api.get('/admin/community/posts', { params }),
  deleteAdminCommunityPost: id => api.delete(`/admin/community/posts/${id}`),
  getAdminCommunityComments: params => api.get('/admin/community/comments', { params }),
  deleteAdminCommunityComment: id => api.delete(`/admin/community/comments/${id}`),

  // 校友圈 API
  getCommunityPosts: params => api.get('/community/posts', { params }),
  getCommunityPost: id => api.get(`/community/posts/${id}`),
  createCommunityPost: data => api.post('/community/posts', data),
  updateCommunityPost: (id, data) => api.put(`/community/posts/${id}`, data),
  deleteCommunityPost: id => api.delete(`/community/posts/${id}`),
  getMyCommunityPosts: () => api.get('/community/posts/my'),
  getUserCommunityPosts: userId => api.get(`/community/posts/user/${userId}`),
  toggleCommunityLike: postId => api.post(`/community/posts/${postId}/like`),
  checkCommunityLike: postId => api.get(`/community/posts/${postId}/like`),
  getCommunityComments: postId => api.get(`/community/posts/${postId}/comments`),
  addCommunityComment: (postId, content) => api.post(`/community/posts/${postId}/comments`, { content }),
  deleteCommunityComment: commentId => api.delete(`/community/comments/${commentId}`),

  // 联系申请 API
  createContactRequest: data => api.post('/contact-requests', data),
  getReceivedContactRequests: () => api.get('/contact-requests/received'),
  getSentContactRequests: () => api.get('/contact-requests/sent'),
  getPendingContactRequests: () => api.get('/contact-requests/pending'),
  getPendingContactRequestCount: () => api.get('/contact-requests/pending-count'),
  approveContactRequest: id => api.put(`/contact-requests/${id}/approve`),
  rejectContactRequest: id => api.put(`/contact-requests/${id}/reject`),
  checkContactPermission: (postId, postType) => {
    const params = new URLSearchParams({ postId })
    if (postType) params.append('postType', postType)
    return api.get(`/contact-requests/check?${params.toString()}`)
  },
  checkUserContactPermission: targetUserId => api.get(`/contact-requests/check-user?targetUserId=${targetUserId}`),
  getContacts: () => api.get('/contact-requests/contacts'),

  // 用户偏好 API
  getPreference: () => api.get('/preferences'),
  getFullPreference: () => api.get('/preferences'),
  updatePreference: data => api.put('/preferences', data),
  updateLongTermPreference: data => api.put('/preferences/long-term', data),
  recalculatePreference: () => api.post('/preferences/recalculate'),
  getExplorationSuggestions: () => api.get('/preferences/explore'),
  recordExplorationFeedback: (categoryId, interested) => api.post('/preferences/explore', { categoryId, interested }),
  performAIDiagnosis: () => api.post('/preferences/ai-diagnosis'),

  // 智能推荐 API
  getRecommendations: (type = 'demand', limit = 10) => api.get(`/recommendations?type=${type}&limit=${limit}`),
  getRecommendationsDetail: (type = 'demand', limit = 10) => api.get(`/recommendations/detail?type=${type}&limit=${limit}`),
  getRecommendationReason: postId => api.get(`/recommendations/reasons/${postId}`),

  // 认证审核 API (管理员)
  getPendingVerifications: () => api.get('/admin/verifications/pending'),
  getVerifications: params => api.get('/admin/verifications', { params }),
  approveVerification: (id, reviewNote) => api.post(`/admin/verifications/${id}/approve`, { reviewNote }),
  rejectVerification: (id, reviewNote) => api.post(`/admin/verifications/${id}/reject`, { reviewNote }),

  // 用户认证申请 API
  applyForVerification: data => api.post('/verifications', data),
  getMyVerificationStatus: () => api.get('/verifications/my'),
  getVerificationHistory: () => api.get('/verifications/history'),

  // 管理员 - 联系申请管理
  getAdminContactRequests: params => api.get('/admin/contact-requests', { params }),
  getAdminContactRequestStats: () => api.get('/admin/contact-requests/stats'),

  // 管理员 - 热门项目
  getHotProjects: params => api.get('/admin/hot-projects', { params })
}
