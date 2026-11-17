export const navigateTo = (url, params = {}) => {
  const queryString = Object.keys(params)
    .map(key => `${key}=${encodeURIComponent(params[key])}`)
    .join('&')
  
  const fullUrl = queryString ? `${url}?${queryString}` : url
  
  uni.navigateTo({
    url: fullUrl,
    fail: (err) => {
    }
  })
}

export const redirectTo = (url, params = {}) => {
  const queryString = Object.keys(params)
    .map(key => `${key}=${encodeURIComponent(params[key])}`)
    .join('&')
  
  const fullUrl = queryString ? `${url}?${queryString}` : url
  
  uni.redirectTo({
    url: fullUrl,
    fail: (err) => {
    }
  })
}

export const switchTab = (url) => {
  uni.switchTab({
    url,
    fail: (err) => {
    }
  })
}

export const navigateBack = (delta = 1) => {
  uni.navigateBack({
    delta,
    fail: (err) => {
    }
  })
}

export const reLaunch = (url) => {
  uni.reLaunch({
    url,
    fail: (err) => {
    }
  })
}

export const getCurrentPageRoute = () => {
  const pages = getCurrentPages()
  if (pages.length > 0) {
    const currentPage = pages[pages.length - 1]
    return currentPage.route
  }
  return ''
}

export const getCurrentPageOptions = () => {
  const pages = getCurrentPages()
  if (pages.length > 0) {
    const currentPage = pages[pages.length - 1]
    return currentPage.options || {}
  }
  return {}
}
