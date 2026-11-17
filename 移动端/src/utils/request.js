import { baseURL } from '@/config/env.js'
import { getToken, removeToken } from './storage.js'

const request = (options) => {
  return new Promise((resolve, reject) => {
    const token = getToken()
    
    const header = {
      'Content-Type': 'application/json',
      ...options.header
    }
    
    if (token) {
      header['Authorization'] = 'Bearer ' + token
    }
    
    const url = options.url.startsWith('http') 
      ? options.url 
      : baseURL + options.url
    
    uni.request({
      url,
      method: options.method || 'GET',
      data: options.data,
      header,
      timeout: options.timeout || 60000,
      success: (response) => {
        
        if (response.statusCode === 200) {
          const data = response.data
          if (data.code === 200) {
            resolve(data)
          } else if (data.code === 401) {
            removeToken()
            uni.reLaunch({ url: '/pages/login/login' })
            reject(new Error('登录已过期，请重新登录'))
          } else {
            reject(new Error(data.message || '请求失败'))
          }
        } else if (response.statusCode === 401) {
          removeToken()
          uni.reLaunch({ url: '/pages/login/login' })
          reject(new Error('登录已过期，请重新登录'))
        } else {
          reject(new Error(response.data?.message || `请求失败: ${response.statusCode}`))
        }
      },
      fail: (error) => {
        reject(new Error('网络请求失败，请检查网络连接'))
      }
    })
  })
}

export const get = (url, data, options = {}) => {
  return request({
    url,
    method: 'GET',
    data,
    ...options
  })
}

export const post = (url, data, options = {}) => {
  return request({
    url,
    method: 'POST',
    data,
    ...options
  })
}

export const put = (url, data, options = {}) => {
  return request({
    url,
    method: 'PUT',
    data,
    ...options
  })
}

export const del = (url, data, options = {}) => {
  return request({
    url,
    method: 'DELETE',
    data,
    ...options
  })
}

export default request
