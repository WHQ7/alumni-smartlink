import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import * as authApi from '@/api/auth.js'
import { setToken, getToken, removeToken, setUserInfo, getUserInfo, removeUserInfo } from '@/utils/storage.js'
import { reLaunch } from '@/utils/router.js'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(getToken() || '')
  const userInfo = ref(getUserInfo() || null)
  const isLoggedIn = computed(() => !!token.value)

  const login = async (loginData) => {
    try {
      const res = await authApi.login(loginData)
      if (res.code === 200 && res.data) {
        token.value = res.data.token
        userInfo.value = res.data.user
        setToken(res.data.token)
        setUserInfo(res.data.user)
      }
      return res
    } catch (error) {
      throw error
    }
  }

  const register = async (registerData) => {
    try {
      const res = await authApi.register(registerData)
      if (res.code === 200 && res.data) {
        token.value = res.data.token
        userInfo.value = res.data.user
        setToken(res.data.token)
        setUserInfo(res.data.user)
      }
      return res
    } catch (error) {
      throw error
    }
  }

  const logout = async () => {
    await authApi.logout()
    token.value = ''
    userInfo.value = null
    removeToken()
    removeUserInfo()
    reLaunch('/pages/login/login')
  }

  const fetchUserInfo = async () => {
    try {
      const res = await authApi.getCurrentUser()
      if (res.code === 200 && res.data) {
        userInfo.value = res.data
        setUserInfo(res.data)
      }
      return res
    } catch (error) {
      throw error
    }
  }

  const updateUserInfo = async (data) => {
    try {
      const res = await authApi.updateProfile(data)
      if (res.code === 200 && res.data) {
        userInfo.value = res.data
        setUserInfo(res.data)
      }
      return res
    } catch (error) {
      throw error
    }
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    login,
    register,
    logout,
    fetchUserInfo,
    updateUserInfo
  }
})
