import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useTabBarStore = defineStore('tabBar', () => {
  const currentIndex = ref(0)
  const isSwitching = ref(false)
  
  const tabList = [
    {
      pagePath: '/pages/index/index',
      text: '首页',
      icon: 'home',
      activeIcon: 'home-filled'
    },
    {
      pagePath: '/pages/match-hall/match-hall',
      text: '匹配大厅',
      icon: 'match',
      activeIcon: 'match-filled'
    },
    {
      pagePath: '/pages/profile/smart-match',
      text: '智能匹配',
      icon: 'ai',
      activeIcon: 'ai-filled'
    },
    {
      pagePath: '/pages/circle/circle',
      text: '校友圈',
      icon: 'circle',
      activeIcon: 'circle-filled'
    },
    {
      pagePath: '/pages/profile/profile',
      text: '我',
      icon: 'profile',
      activeIcon: 'profile-filled'
    }
  ]
  
  const setCurrentIndex = (index) => {
    currentIndex.value = index
  }
  
  const updateFromRoute = () => {
    const pages = getCurrentPages()
    if (pages && pages.length > 0) {
      const currentPage = pages[pages.length - 1]
      if (currentPage) {
        const currentRoute = '/' + currentPage.route
        const index = tabList.findIndex(item => item.pagePath === currentRoute)
        if (index !== -1) {
          currentIndex.value = index
        }
      }
    }
  }
  
  const setSwitching = (value) => {
    isSwitching.value = value
  }
  
  return {
    currentIndex,
    isSwitching,
    tabList,
    setCurrentIndex,
    updateFromRoute,
    setSwitching
  }
})
