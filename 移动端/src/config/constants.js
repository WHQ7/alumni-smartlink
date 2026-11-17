/* 需求/供给状态 */
export const POST_STATUS = {
  PENDING: 'pending',
  PROCESSING: 'processing',
  COMPLETED: 'completed',
  CANCELLED: 'cancelled',
  MATCHED: 'matched',
  AVAILABLE: 'available'
}

export const POST_STATUS_TEXT = {
  pending: '待处理',
  processing: '处理中',
  completed: '已完成',
  cancelled: '已取消',
  matched: '已匹配',
  available: '可用'
}

/* 帖子类型 */
export const POST_TYPE = {
  NEED: 'need',
  SUPPLY: 'supply'
}

export const POST_TYPE_TEXT = {
  need: '需求',
  supply: '供给'
}

/* 联系请求状态 */
export const CONTACT_STATUS = {
  PENDING: 'pending',
  ACCEPTED: 'accepted',
  REJECTED: 'rejected'
}

export const CONTACT_STATUS_TEXT = {
  pending: '待处理',
  accepted: '已接受',
  rejected: '已拒绝'
}

/* 分类 */
export const CATEGORIES = [
  { value: 'all', label: '全部' },
  { value: '技术服务', label: '技术服务' },
  { value: '求职招聘', label: '求职招聘' },
  { value: '项目合作', label: '项目合作' },
  { value: '资源共享', label: '资源共享' },
  { value: '咨询服务', label: '咨询服务' },
  { value: '培训教育', label: '培训教育' },
  { value: '投资融资', label: '投资融资' },
  { value: '其他', label: '其他' }
]

/* 用户状态 */
export const USER_STATUS = {
  ACTIVE: 'active',
  INACTIVE: 'inactive',
  BANNED: 'banned'
}

/* 认证状态 */
export const VERIFICATION_STATUS = {
  NONE: 'none',
  PENDING: 'pending',
  APPROVED: 'approved',
  REJECTED: 'rejected'
}

/* 消息类型 */
export const MESSAGE_TYPE = {
  TEXT: 'text',
  IMAGE: 'image',
  SYSTEM: 'system'
}

/* 分页配置 */
export const PAGE_SIZE = 10
export const PAGE_SIZE_LARGE = 20

/* Token过期时间（毫秒） */
export const TOKEN_EXPIRE_TIME = 7 * 24 * 60 * 60 * 1000

/* 文件上传配置 */
export const UPLOAD_CONFIG = {
  maxSize: 10 * 1024 * 1024,
  acceptTypes: ['image/jpeg', 'image/png', 'image/gif'],
  maxCount: 9
}

/* 缓存Key */
export const CACHE_KEYS = {
  TOKEN: 'alumni_token',
  USER_INFO: 'alumni_user_info',
  SEARCH_HISTORY: 'alumni_search_history'
}

export default {
  POST_STATUS,
  POST_STATUS_TEXT,
  POST_TYPE,
  POST_TYPE_TEXT,
  CONTACT_STATUS,
  CONTACT_STATUS_TEXT,
  CATEGORIES,
  USER_STATUS,
  VERIFICATION_STATUS,
  MESSAGE_TYPE,
  PAGE_SIZE,
  PAGE_SIZE_LARGE,
  TOKEN_EXPIRE_TIME,
  UPLOAD_CONFIG,
  CACHE_KEYS
}
