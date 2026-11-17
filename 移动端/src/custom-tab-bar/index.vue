<template>
  <view class="custom-tab-bar">
    <view 
      v-for="(item, index) in tabBarStore.tabList" 
      :key="index"
      class="tab-bar-item"
      :class="{ active: currentIndex === index }"
      @click="handleSwitchTab(index, item)"
    >
      <view class="tab-icon">
        <view class="icon-svg" v-html="getIcon(item, currentIndex === index)"></view>
      </view>
      <text class="tab-text">{{ item.text }}</text>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useTabBarStore } from '@/stores/tabBar.js'

const tabBarStore = useTabBarStore()

const currentIndex = computed(() => tabBarStore.currentIndex)

const getIcon = (item, isActive) => {
  const color = isActive ? '#FFFFFF' : '#4A5568'
  const icons = {
    home: `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg" width="22" height="22"><path d="M3 12L5 10M5 10L12 3L19 10M5 10V20C5 20.5523 5.44772 21 6 21H9M19 10L21 12M19 10V20C19 20.5523 18.5523 21 18 21H15M9 21C9.55228 21 10 20.5523 10 20V16C10 15.4477 10.4477 15 11 15H13C13.5523 15 14 15.4477 14 16V20C14 20.5523 14.4477 21 15 21M9 21H15" stroke="${color}" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/></svg>`,
    'home-filled': `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg" width="22" height="22"><path d="M12.9873 2.30928C12.4086 1.89024 11.5914 1.89024 11.0127 2.30928L3.01273 8.10928C2.52415 8.46453 2.25 9.03468 2.25 9.62894V19.5C2.25 20.7426 3.25736 21.75 4.5 21.75H8.5C9.4665 21.75 10.25 20.9665 10.25 20V16C10.25 15.3096 10.8096 14.75 11.5 14.75H12.5C13.1904 14.75 13.75 15.3096 13.75 16V20C13.75 20.9665 14.5335 21.75 15.5 21.75H19.5C20.7426 21.75 21.75 20.7426 21.75 19.5V9.62894C21.75 9.03468 21.4759 8.46453 20.9873 8.10928L12.9873 2.30928Z" fill="${color}"/></svg>`,
    match: `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg" width="22" height="22"><path d="M4 6C4 4.89543 4.89543 4 6 4H8C9.10457 4 10 4.89543 10 6V8C10 9.10457 9.10457 10 8 10H6C4.89543 10 4 9.10457 4 8V6Z" stroke="${color}" stroke-width="1.5"/><path d="M14 6C14 4.89543 14.8954 4 16 4H18C19.1046 4 20 4.89543 20 6V8C20 9.10457 19.1046 10 18 10H16C14.8954 10 14 9.10457 14 8V6Z" stroke="${color}" stroke-width="1.5"/><path d="M4 16C4 14.8954 4.89543 14 6 14H8C9.10457 14 10 14.8954 10 16V18C10 19.1046 9.10457 20 8 20H6C4.89543 20 4 19.1046 4 18V16Z" stroke="${color}" stroke-width="1.5"/><path d="M14 16C14 14.8954 14.8954 14 16 14H18C19.1046 14 20 14.8954 20 16V18C20 19.1046 19.1046 20 18 20H16C14.8954 20 14 19.1046 14 18V16Z" stroke="${color}" stroke-width="1.5"/><path d="M10 7H14M7 10V14M17 10V14M10 17H14" stroke="${color}" stroke-width="1.5" stroke-linecap="round"/></svg>`,
    'match-filled': `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg" width="22" height="22"><path d="M6 3.25C4.48122 3.25 3.25 4.48122 3.25 6V8C3.25 9.51878 4.48122 10.75 6 10.75H8C9.51878 10.75 10.75 9.51878 10.75 8V6C10.75 4.48122 9.51878 3.25 8 3.25H6Z" fill="${color}"/><path d="M16 3.25C14.4812 3.25 13.25 4.48122 13.25 6V8C13.25 9.51878 14.4812 10.75 16 10.75H18C19.5188 10.75 20.75 9.51878 20.75 8V6C20.75 4.48122 19.5188 3.25 18 3.25H16Z" fill="${color}"/><path d="M6 13.25C4.48122 13.25 3.25 14.4812 3.25 16V18C3.25 19.5188 4.48122 20.75 6 20.75H8C9.51878 20.75 10.75 19.5188 10.75 18V16C10.75 14.4812 9.51878 13.25 8 13.25H6Z" fill="${color}"/><path d="M16 13.25C14.4812 13.25 13.25 14.4812 13.25 16V18C13.25 19.5188 14.4812 20.75 16 20.75H18C19.5188 20.75 20.75 19.5188 20.75 18V16C20.75 14.4812 19.5188 13.25 18 13.25H16Z" fill="${color}"/></svg>`,
    circle: `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg" width="22" height="22"><path d="M17 20C17 18.3431 14.7614 17 12 17C9.23858 17 7 18.3431 7 20M21 17.0004C21 15.1362 19.7252 13.5319 18 13M3 17.0004C3 15.1362 4.27477 13.5319 6 13M18 10.2361C18.6137 9.68679 19 8.8885 19 8C19 6.34315 17.6569 5 16 5C15.2316 5 14.5308 5.28885 14 5.76389M6 10.2361C5.38625 9.68679 5 8.8885 5 8C5 6.34315 6.34315 5 8 5C8.76835 5 9.46924 5.28885 10 5.76389M15 8C15 9.65685 13.6569 11 12 11C10.3431 11 9 9.65685 9 8C9 6.34315 10.3431 5 12 5C13.6569 5 15 6.34315 15 8Z" stroke="${color}" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/></svg>`,
    'circle-filled': `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg" width="22" height="22"><path d="M17 20C17 18.3431 14.7614 17 12 17C9.23858 17 7 18.3431 7 20" stroke="${color}" stroke-width="1.5" stroke-linecap="round"/><circle cx="12" cy="8" r="4" fill="${color}"/><circle cx="8" cy="8" r="3" fill="${color}" fill-opacity="0.5"/><circle cx="16" cy="8" r="3" fill="${color}" fill-opacity="0.5"/></svg>`,
    profile: `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg" width="22" height="22"><path d="M16 7C16 9.20914 14.2091 11 12 11C9.79086 11 8 9.20914 8 7C8 4.79086 9.79086 3 12 3C14.2091 3 16 4.79086 16 7Z" stroke="${color}" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/><path d="M12 14C8.13401 14 5 17.134 5 21H19C19 17.134 15.866 14 12 14Z" stroke="${color}" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/></svg>`,
    'profile-filled': `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg" width="22" height="22"><path d="M12 11C14.2091 11 16 9.20914 16 7C16 4.79086 14.2091 3 12 3C9.79086 3 8 4.79086 8 7C8 9.20914 9.79086 11 12 11Z" fill="${color}"/><path d="M12 14C8.13401 14 5 17.134 5 21H19C19 17.134 15.866 14 12 14Z" fill="${color}"/></svg>`,
    ai: `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg" width="22" height="22"><circle cx="12" cy="12" r="3" stroke="${color}" stroke-width="1.5"/><path d="M12 2V4M12 20V22M2 12H4M20 12H22M4.93 4.93L6.34 6.34M17.66 17.66L19.07 19.07M4.93 19.07L6.34 17.66M17.66 6.34L19.07 4.93" stroke="${color}" stroke-width="1.5" stroke-linecap="round"/></svg>`,
    'ai-filled': `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg" width="22" height="22"><circle cx="12" cy="12" r="5" fill="${color}"/><path d="M12 2V4M12 20V22M2 12H4M20 12H22M4.93 4.93L6.34 6.34M17.66 17.66L19.07 19.07M4.93 19.07L6.34 17.66M17.66 6.34L19.07 4.93" stroke="${color}" stroke-width="2" stroke-linecap="round"/></svg>`
  }
  const iconName = isActive ? item.activeIcon : item.icon
  return icons[iconName] || icons['home']
}

const handleSwitchTab = (index, item) => {
  if (tabBarStore.isSwitching) {
    return
  }
  
  if (tabBarStore.currentIndex === index) {
    return
  }
  
  tabBarStore.setSwitching(true)
  tabBarStore.setCurrentIndex(index)
  
  uni.switchTab({
    url: item.pagePath,
    success: () => {
      setTimeout(() => {
        tabBarStore.setSwitching(false)
      }, 100)
    },
    fail: () => {
      tabBarStore.updateFromRoute()
      tabBarStore.setSwitching(false)
    }
  })
}

onMounted(() => {
  tabBarStore.updateFromRoute()
})

onShow(() => {
  tabBarStore.updateFromRoute()
})
</script>

<style lang="scss" scoped>
.custom-tab-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 50px;
  background-color: #FFFFFF;
  display: flex;
  align-items: center;
  justify-content: space-around;
  box-shadow: 0 -1px 10px rgba(0, 0, 0, 0.05);
  padding-bottom: constant(safe-area-inset-bottom);
  padding-bottom: env(safe-area-inset-bottom);
  z-index: 999;
}

.tab-bar-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 4px 0;
  transition: all 0.25s ease;
  border-radius: 8px;
  margin: 4px 4px;
  
  .tab-icon {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 28px;
    height: 28px;
    transition: transform 0.25s ease;
  }
  
  .tab-text {
    font-size: 10px;
    color: #4A5568;
    margin-top: 2px;
    transition: all 0.25s ease;
    font-weight: 400;
  }
  
  &.active {
    background: linear-gradient(135deg, #1A365D 0%, #2C5282 100%);
    
    .tab-icon {
      transform: scale(1.1);
    }
    
    .tab-text {
      color: #FFFFFF;
      font-weight: 600;
    }
  }
  
  &:active:not(.active) {
    opacity: 0.7;
    transform: scale(0.95);
  }
}

.icon-svg {
  display: flex;
  align-items: center;
  justify-content: center;
  
  :deep(svg) {
    width: 22px;
    height: 22px;
  }
}
</style>
