import { defineStore } from 'pinia'
import { ref } from 'vue'
import * as profileApi from '@/api/profile.js'

export const useProfileStore = defineStore('profile', () => {
  const contactHistory = ref([])
  const userProfile = ref(null)
  const loading = ref(false)

  const fetchContactHistory = async (params = {}) => {
    loading.value = true
    try {
      const res = await profileApi.getContactHistory(params)
      if (res.code === 200 && res.data) {
        contactHistory.value = res.data.list || res.data.content || []
      }
      return res
    } catch (error) {
      throw error
    } finally {
      loading.value = false
    }
  }

  const fetchUserProfile = async (userId) => {
    loading.value = true
    try {
      const res = await profileApi.getUserProfile(userId)
      if (res.code === 200 && res.data) {
        userProfile.value = res.data
      }
      return res
    } catch (error) {
      throw error
    } finally {
      loading.value = false
    }
  }

  const updateUserProfile = async (data) => {
    try {
      const res = await profileApi.updateUserProfile(data)
      return res
    } catch (error) {
      throw error
    }
  }

  return {
    contactHistory,
    userProfile,
    loading,
    fetchContactHistory,
    fetchUserProfile,
    updateUserProfile
  }
})
