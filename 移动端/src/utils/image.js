import { staticBaseURL } from '@/config/env.js'

export const getImageUrl = (path) => {
  if (!path) return ''
  
  if (path.startsWith('http://') || path.startsWith('https://')) {
    return path
  }
  
  if (path.startsWith('/uploads')) {
    return staticBaseURL + path
  }
  
  if (path.startsWith('/api/uploads')) {
    return staticBaseURL + path.replace('/api', '')
  }
  
  return path
}

export const getAvatarUrl = (avatar) => {
  return getImageUrl(avatar)
}
