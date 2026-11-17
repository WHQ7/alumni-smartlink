/**
 * 环境配置模块
 * 统一管理不同环境下的 API、WebSocket、图片等资源配置
 */

// 默认服务器地址
const DEFAULT_SERVER_URL = 'http://localhost:5000'

/**
 * 检测是否为 Electron 环境
 */
export function isElectron() {
  if (typeof window === 'undefined') return false
  return window.location.protocol === 'file:' ||
         window.__IS_ELECTRON__ === true
}

/**
 * 检测是否为开发环境
 */
export function isDevelopment() {
  return import.meta.env.DEV
}

/**
 * 获取服务器地址
 */
export function getServerUrl() {
  // 优先使用用户自定义配置
  if (typeof window !== 'undefined') {
    const savedServerUrl = localStorage.getItem('serverUrl')
    if (savedServerUrl) return savedServerUrl
  }

  // 使用环境变量
  if (import.meta.env.VITE_SERVER_URL) {
    return import.meta.env.VITE_SERVER_URL
  }

  // Electron 环境使用默认地址
  if (isElectron()) {
    return DEFAULT_SERVER_URL
  }

  // 服务器部署环境，使用当前域名
  if (typeof window !== 'undefined') {
    return `${window.location.protocol}//${window.location.host}`
  }

  return DEFAULT_SERVER_URL
}

/**
 * 获取 API 基础地址
 */
export function getApiBaseUrl() {
  // Electron 环境必须使用完整地址
  if (isElectron()) {
    const serverUrl = getServerUrl()
    return `${serverUrl}/api`
  }

  // 环境变量配置
  if (import.meta.env.VITE_API_BASE_URL) {
    return import.meta.env.VITE_API_BASE_URL
  }

  // 默认使用相对路径
  return '/api'
}

/**
 * 获取 WebSocket 地址
 */
export function getWsUrl() {
  // Electron 环境
  if (isElectron()) {
    const serverUrl = getServerUrl()
    const wsProtocol = serverUrl.startsWith('https') ? 'wss' : 'ws'
    const host = serverUrl.replace(/^https?:\/\//, '')
    return `${wsProtocol}://${host}/ws`
  }

  // 环境变量配置
  if (import.meta.env.VITE_WS_URL) {
    return import.meta.env.VITE_WS_URL
  }

  // 自动推导
  if (typeof window !== 'undefined') {
    const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
    return `${protocol}//${window.location.host}/ws`
  }

  return 'ws://localhost:5000/ws'
}

/**
 * 获取图片基础地址
 * 注意：后端配置了 context-path: /api，所以图片路径是 /api/uploads
 */
export function getImageBaseUrl() {
  // Electron 环境必须使用完整地址
  if (isElectron()) {
    return getServerUrl() + '/api'  // 加上 /api 前缀
  }

  // 开发环境使用代理，返回空（相对路径）
  // 开发环境代理会把 /uploads 转发到 /api/uploads
  return ''
}

/**
 * 获取完整的图片 URL
 */
export function getFullImageUrl(path) {
  if (!path) return ''

  // 已经是完整 URL
  if (path.startsWith('http://') || path.startsWith('https://')) {
    return path
  }

  // 已经是 data URL
  if (path.startsWith('data:')) {
    return path
  }

  // 确保路径以 / 开头
  const normalizedPath = path.startsWith('/') ? path : `/${path}`

  // Electron 环境：拼接服务器地址 + /api
  if (isElectron()) {
    return `${getServerUrl()}/api${normalizedPath}`
  }

  // 开发环境：代理会把 /uploads 转发到 /api/uploads
  // 服务器部署：需要访问 /api/uploads
  // 所以图片路径应该是 /api/uploads/xxx.jpg
  if (normalizedPath.startsWith('/uploads')) {
    return '/api' + normalizedPath
  }

  return normalizedPath
}

/**
 * 获取上传地址
 */
export function getUploadUrl() {
  // Electron 环境必须使用完整地址
  if (isElectron()) {
    return `${getServerUrl()}/api/upload`
  }

  // 开发环境或服务器部署（使用代理）
  return '/api/upload'
}

// 导出配置对象
export const config = {
  get isElectron() { return isElectron() },
  get isDevelopment() { return isDevelopment() },
  get serverUrl() { return getServerUrl() },
  get apiBaseUrl() { return getApiBaseUrl() },
  get wsUrl() { return getWsUrl() },
  get imageBaseUrl() { return getImageBaseUrl() },
  get uploadUrl() { return getUploadUrl() }
}

export default config
