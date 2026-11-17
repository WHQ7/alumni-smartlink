import { defineStore } from 'pinia'
import api from '../api'

export const useUserStore = defineStore('user', {
  state: () => {
    let user = null
    try {
      const userData = localStorage.getItem('user')
      if (userData && userData !== 'undefined') {
        user = JSON.parse(userData)
      }
    } catch (e) {
      localStorage.removeItem('user')
    }
    return {
      user,
      token: localStorage.getItem('token') || null
    }
  },
  
  getters: {
    isLoggedIn: (state) => !!state.token,
    isAdmin: (state) => state.user?.isAdmin || false
  },
  
  actions: {
    async login(username, password) {
      const res = await api.login({ username, password })
      this.token = res.token
      this.user = res.user
      localStorage.setItem('token', res.token)
      localStorage.setItem('user', JSON.stringify(res.user))
      return res
    },
    
    async register(data) {
      const res = await api.register(data)
      this.token = res.token
      this.user = res.user
      localStorage.setItem('token', res.token)
      localStorage.setItem('user', JSON.stringify(res.user))
      return res
    },
    
    logout() {
      this.user = null
      this.token = null
      localStorage.removeItem('token')
      localStorage.removeItem('user')
    },
    
    async fetchProfile() {
      const res = await api.getProfile()
      this.user = res
      localStorage.setItem('user', JSON.stringify(res))
      return res
    }
  }
})
