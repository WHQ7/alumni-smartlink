import { isElectron, getServerUrl } from '../config'

/**
 * 获取完整的图片 URL
 * @param {string} path - 图片路径（相对路径或完整 URL）
 * @returns {string} 完整的图片 URL
 */
export function getImageUrl(path) {
  // 空路径返回默认头像
  if (!path) return getDefaultAvatar()

  // 已经是完整 URL，直接返回
  if (path.startsWith('http://') || path.startsWith('https://')) {
    return path
  }

  // 已经是 data URL，直接返回
  if (path.startsWith('data:')) {
    return path
  }

  // 确保路径以 / 开头
  const normalizedPath = path.startsWith('/') ? path : `/${path}`

  // Electron 环境：必须使用完整地址，包括 /api 前缀
  // 因为后端配置了 context-path: /api
  if (isElectron()) {
    return `${getServerUrl()}/api${normalizedPath}`
  }

  // 开发环境和服务器部署：
  // 后端配置了 context-path: /api，所以图片路径是 /api/uploads/xxx.jpg
  // 开发环境代理会把 /uploads 转发到 /api/uploads
  // 但为了统一，我们直接使用 /api/uploads 路径
  if (normalizedPath.startsWith('/uploads')) {
    return '/api' + normalizedPath
  }

  return normalizedPath
}

/**
 * 获取默认头像
 * @returns {string} 默认头像路径
 */
export function getDefaultAvatar() {
  // Electron 环境需要使用完整地址
  if (isElectron()) {
    return `${getServerUrl()}/api/default-avatar.png`
  }
  return '/api/default-avatar.png'
}

/**
 * 处理图片加载错误
 * @param {Event} event - 错误事件
 * @param {string} fallbackSrc - 备用图片地址
 */
export function handleImageError(event, fallbackSrc) {
  const img = event.target
  const fallback = fallbackSrc || getDefaultAvatar()

  // 避免无限循环
  if (img.src !== fallback && !img.src.endsWith(fallback)) {
    img.src = fallback
  }
}

export default getImageUrl
