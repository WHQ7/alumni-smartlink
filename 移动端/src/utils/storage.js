const TOKEN_KEY = 'alumni_token'
const USER_INFO_KEY = 'alumni_user_info'

export const getToken = () => {
  try {
    return uni.getStorageSync(TOKEN_KEY) || ''
  } catch (e) {
    return ''
  }
}

export const setToken = (token) => {
  try {
    uni.setStorageSync(TOKEN_KEY, token)
    return true
  } catch (e) {
    return false
  }
}

export const removeToken = () => {
  try {
    uni.removeStorageSync(TOKEN_KEY)
    return true
  } catch (e) {
    return false
  }
}

export const getUserInfo = () => {
  try {
    const info = uni.getStorageSync(USER_INFO_KEY)
    return info ? JSON.parse(info) : null
  } catch (e) {
    return null
  }
}

export const setUserInfo = (userInfo) => {
  try {
    uni.setStorageSync(USER_INFO_KEY, JSON.stringify(userInfo))
    return true
  } catch (e) {
    return false
  }
}

export const removeUserInfo = () => {
  try {
    uni.removeStorageSync(USER_INFO_KEY)
    return true
  } catch (e) {
    return false
  }
}

export const clearAllStorage = () => {
  try {
    uni.clearStorageSync()
    return true
  } catch (e) {
    return false
  }
}
