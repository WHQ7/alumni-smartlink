import { get, post, put, del } from '@/utils/request.js'

export const getPosts = (params = {}) => {
  return get('community/posts', params)
}

export const getPostById = (id) => {
  return get(`community/posts/${id}`)
}

export const createPost = (data) => {
  return post('community/posts', data)
}

export const updatePost = (id, data) => {
  return put(`community/posts/${id}`, data)
}

export const deletePost = (id) => {
  return del(`community/posts/${id}`)
}

export const getMyPosts = (params = {}) => {
  return get('community/posts/my', params)
}

export const getUserPosts = (userId, params = {}) => {
  return get(`community/posts/user/${userId}`, params)
}

export const toggleLike = (id) => {
  return post(`community/posts/${id}/like`)
}

export const getComments = (id, params = {}) => {
  return get(`community/posts/${id}/comments`, params)
}

export const addComment = (id, content) => {
  return post(`community/posts/${id}/comments`, { content })
}

export const deleteComment = (id) => {
  return del(`community/comments/${id}`)
}

export default {
  getPosts,
  getPostById,
  createPost,
  updatePost,
  deletePost,
  getMyPosts,
  getUserPosts,
  toggleLike,
  getComments,
  addComment,
  deleteComment
}
