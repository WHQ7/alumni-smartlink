// 配置入口文件
import env from './env.js'

export default {
  baseUrl: env.baseURL.replace(/\/$/, ''), // 移除末尾斜杠
  wsUrl: env.wsURL,
  debug: env.debug,
  timeout: env.timeout,
  environment: env.environment
}
