import { get, post, put, del } from '@/utils/request.js'

export const getSupplyList = (params = {}) => {
  return get('posts', { ...params, type: 'supply' })
}

export const getAvailableSupplies = (params = {}) => {
  return get('posts', { ...params, type: 'supply', status: 'published' })
}

export const getUserSupplies = (params = {}) => {
  return get('posts/my', { ...params, type: 'supply' })
}

export const getSupplyById = (id) => {
  return get(`posts/${id}`)
}

export const createSupply = (data) => {
  return post('posts', { ...data, type: 'supply' })
}

export const updateSupply = (data) => {
  return put(`posts/${data.id}`, { ...data, type: 'supply' })
}

export const deleteSupply = (id) => {
  return del(`posts/${id}`)
}

export const updateSupplyStatus = (id, status) => {
  return put(`posts/${id}/status?status=${status}`)
}

export const matchSupply = (id) => {
  return post(`supply/match/${id}`)
}

export const completeSupply = (id) => {
  return post(`supply/complete/${id}`)
}

export const cancelSupply = (id) => {
  return post(`supply/cancel/${id}`)
}

export default {
  getSupplyList,
  getAvailableSupplies,
  getUserSupplies,
  getSupplyById,
  createSupply,
  updateSupply,
  deleteSupply,
  updateSupplyStatus,
  matchSupply,
  completeSupply,
  cancelSupply
}
