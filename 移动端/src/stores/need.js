import { defineStore } from 'pinia'
import { ref } from 'vue'
import * as needApi from '@/api/need.js'

export const useNeedStore = defineStore('need', () => {
  const needs = ref([])
  const currentNeed = ref(null)
  const userNeeds = ref([])
  const loading = ref(false)
  const total = ref(0)

  const fetchNeeds = async (params = {}, append = false) => {
    loading.value = true
    try {
      const res = await needApi.getNeedList(params)
      if (res.code === 200 && res.data) {
        if (append) {
          needs.value = [...needs.value, ...(res.data.list || res.data.content || [])]
        } else {
          needs.value = res.data.list || res.data.content || []
        }
        total.value = res.data.total || 0
      }
      return res
    } catch (error) {
      throw error
    } finally {
      loading.value = false
    }
  }

  const fetchUserNeeds = async (params = {}) => {
    loading.value = true
    try {
      const res = await needApi.getUserNeeds(params)
      if (res.code === 200 && res.data) {
        userNeeds.value = res.data.list || res.data.content || []
      }
      return res
    } catch (error) {
      throw error
    } finally {
      loading.value = false
    }
  }

  const fetchNeedById = async (id) => {
    loading.value = true
    try {
      const res = await needApi.getNeedById(id)
      if (res.code === 200 && res.data) {
        currentNeed.value = res.data
      }
      return res
    } catch (error) {
      throw error
    } finally {
      loading.value = false
    }
  }

  const createNeed = async (data) => {
    try {
      const res = await needApi.createNeed(data)
      return res
    } catch (error) {
      throw error
    }
  }

  const updateNeed = async (data) => {
    try {
      const res = await needApi.updateNeed(data)
      return res
    } catch (error) {
      throw error
    }
  }

  const deleteNeed = async (id) => {
    try {
      const res = await needApi.deleteNeed(id)
      return res
    } catch (error) {
      throw error
    }
  }

  const updateNeedStatus = async (id, status) => {
    try {
      const res = await needApi.updateNeedStatus(id, status)
      return res
    } catch (error) {
      throw error
    }
  }

  return {
    needs,
    currentNeed,
    userNeeds,
    loading,
    total,
    fetchNeeds,
    fetchUserNeeds,
    fetchNeedById,
    createNeed,
    updateNeed,
    deleteNeed,
    updateNeedStatus
  }
})
