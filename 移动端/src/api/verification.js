import { post, get } from '@/utils/request.js'

/**
 * 申请校友认证
 * @param {Object} data - 认证数据
 * @param {string} data.proofImageUrl - 证明图片URL
 * @param {string} data.description - 认证说明
 */
export const applyForVerification = (data) => {
  return post('verifications', data)
}

/**
 * 获取当前用户认证状态
 */
export const getMyVerificationStatus = () => {
  return get('verifications/my')
}

/**
 * 获取认证历史记录
 */
export const getVerificationHistory = () => {
  return get('verifications/history')
}

export default {
  applyForVerification,
  getMyVerificationStatus,
  getVerificationHistory
}
