const getEnvMode = () => {
  if (typeof import.meta !== 'undefined' && import.meta.env) {
    return import.meta.env.MODE || import.meta.env.NODE_ENV || 'development'
  }
  if (typeof process !== 'undefined' && process.env) {
    return process.env.NODE_ENV || 'development'
  }
  return 'development'
}

const NODE_ENV = getEnvMode()

const envConfigs = {
  development: {
    baseURL: 'http://localhost:5000/api/',
    staticBaseURL: 'http://localhost:5000/api',
    wsURL: 'ws://localhost:5000/ws',
    debug: true,
    timeout: 10000
  },

  production: {
    baseURL: '/api/',
    staticBaseURL: typeof window !== 'undefined' ? window.location.origin : '',
    wsURL: typeof window !== 'undefined'
      ? (window.location.protocol === 'https:' ? 'wss://' : 'ws://') + window.location.host + '/ws'
      : 'ws://localhost:5000/ws',
    debug: false,
    timeout: 10000
  },
  
  cpolar: {
    baseURL: 'http://localhost:5000/api/',
    staticBaseURL: 'http://localhost:5000/api',
    wsURL: 'ws://localhost:5000/ws',
    debug: true,
    timeout: 10000
  },
  
  test: {
    baseURL: 'https://test-api.example.com/api/',
    staticBaseURL: 'https://test-api.example.com/api',
    wsURL: 'wss://test-api.example.com/ws',
    debug: true,
    timeout: 10000
  }
}

const currentEnv = envConfigs[NODE_ENV] || envConfigs.development

export const baseURL = currentEnv.baseURL
export const staticBaseURL = currentEnv.staticBaseURL
export const wsURL = currentEnv.wsURL
export const debug = currentEnv.debug
export const timeout = currentEnv.timeout
export const environment = NODE_ENV

export default {
  baseURL,
  staticBaseURL,
  wsURL,
  debug,
  timeout,
  environment
}
