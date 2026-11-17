import { post, get, put } from '@/utils/request.js'
import { removeToken, removeUserInfo } from '@/utils/storage.js'

export const login = (data) => {
  return post('auth/login', data)
}

export const register = (data) => {
  return post('auth/register', data)
}

export const getCurrentUser = () => {
  return get('auth/me')
}

export const updateProfile = (data) => {
  return put('auth/profile', data)
}

export const getUserById = (id) => {
  return get(`auth/user/${id}`)
}

export const logout = () => {
  removeToken()
  removeUserInfo()
  return Promise.resolve({ code: 200, message: '退出成功' })
}

export default {
  login,
  register,
  getCurrentUser,
  updateProfile,
  getUserById,
  logout
}
