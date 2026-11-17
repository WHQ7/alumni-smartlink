import { defineStore } from 'pinia'
import { ref } from 'vue'
import * as supplyApi from '@/api/supply.js'

export const useSupplyStore = defineStore('supply', () => {
  const supplies = ref([])
  const currentSupply = ref(null)
  const userSupplies = ref([])
  const loading = ref(false)
  const total = ref(0)

  const fetchSupplies = async (params = {}, append = false) => {
    loading.value = true
    try {
      const res = await supplyApi.getSupplyList(params)
      if (res.code === 200 && res.data) {
        if (append) {
          supplies.value = [...supplies.value, ...(res.data.list || res.data.content || [])]
        } else {
          supplies.value = res.data.list || res.data.content || []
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

  const fetchAvailableSupplies = async (params = {}) => {
    loading.value = true
    try {
      const res = await supplyApi.getAvailableSupplies(params)
      if (res.code === 200 && res.data) {
        supplies.value = res.data.list || res.data.content || []
        total.value = res.data.total || 0
      }
      return res
    } catch (error) {
      throw error
    } finally {
      loading.value = false
    }
  }

  const fetchUserSupplies = async (params = {}) => {
    loading.value = true
    try {
      const res = await supplyApi.getUserSupplies(params)
      if (res.code === 200 && res.data) {
        userSupplies.value = res.data.list || res.data.content || []
      }
      return res
    } catch (error) {
      throw error
    } finally {
      loading.value = false
    }
  }

  const fetchSupplyById = async (id) => {
    loading.value = true
    try {
      const res = await supplyApi.getSupplyById(id)
      if (res.code === 200 && res.data) {
        currentSupply.value = res.data
      }
      return res
    } catch (error) {
      throw error
    } finally {
      loading.value = false
    }
  }

  const createSupply = async (data) => {
    try {
      const res = await supplyApi.createSupply(data)
      return res
    } catch (error) {
      throw error
    }
  }

  const updateSupply = async (data) => {
    try {
      const res = await supplyApi.updateSupply(data)
      return res
    } catch (error) {
      throw error
    }
  }

  const deleteSupply = async (id) => {
    try {
      const res = await supplyApi.deleteSupply(id)
      return res
    } catch (error) {
      throw error
    }
  }

  const matchSupply = async (id) => {
    try {
      const res = await supplyApi.matchSupply(id)
      return res
    } catch (error) {
      throw error
    }
  }

  return {
    supplies,
    currentSupply,
    userSupplies,
    loading,
    total,
    fetchSupplies,
    fetchAvailableSupplies,
    fetchUserSupplies,
    fetchSupplyById,
    createSupply,
    updateSupply,
    deleteSupply,
    matchSupply
  }
})
