import { get, post, put, del } from '@/utils/request.js'

export const getNeedList = (params = {}) => {
  return get('posts', { ...params, type: 'demand' })
}

export const getUserNeeds = (params = {}) => {
  return get('posts/my', { ...params, type: 'demand' })
}

export const getUserPostsByUserId = (userId, params = {}) => {
  return get(`posts/user/${userId}`, params)
}

export const getNeedById = (id) => {
  return get(`posts/${id}`)
}

export const createNeed = (data) => {
  return post('posts', { ...data, type: 'demand' })
}

export const updateNeed = (data) => {
  return put(`posts/${data.id}`, { ...data, type: 'demand' })
}

export const deleteNeed = (id) => {
  return del(`posts/${id}`)
}

export const updateNeedStatus = (id, status) => {
  return put(`posts/${id}/status?status=${status}`)
}

export default {
  getNeedList,
  getUserNeeds,
  getUserPostsByUserId,
  getNeedById,
  createNeed,
  updateNeed,
  deleteNeed,
  updateNeedStatus
}
