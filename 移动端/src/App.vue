<script>
import { getToken } from '@/utils/storage.js'

export default {
  onLaunch: function() {
    // #ifdef H5
    // H5 模式下延迟检查登录状态，确保 uni-app 完全初始化
    setTimeout(() => {
      this.checkLoginStatus()
    }, 100)
    // #endif
    // #ifndef H5
    this.checkLoginStatus()
    // #endif
    // this.initTabbarRipple() // 暂时禁用以排查问题
  },
  onShow: function() {
  },
  onHide: function() {
  },
  methods: {
    checkLoginStatus() {
      const token = getToken()
      
      if (!token) {
        // 获取当前页面路径
        const pages = getCurrentPages()
        const currentPage = pages.length > 0 ? pages[pages.length - 1] : null
        const currentRoute = currentPage ? currentPage.route : ''
        
        // 如果已经在登录页或注册页，或者路由为空（应用刚启动），不需要跳转
        if (currentRoute === 'pages/login/login' || 
            currentRoute === 'pages/login/register' ||
            currentRoute === '') {
          return
        }
        
        // 添加延迟，确保页面完全加载后再跳转，避免无限循环
        setTimeout(() => {
          uni.reLaunch({
            url: '/pages/login/login'
          })
        }, 300)
      }
    },
    initTabbarRipple() {
      // #ifdef H5
      setTimeout(() => {
        try {
          const addRippleEffect = () => {
            const tabbarItems = document.querySelectorAll('.uni-tabbar__item')
            if (!tabbarItems || tabbarItems.length === 0) {
              return
            }
            tabbarItems.forEach(item => {
              if (item.dataset.rippleInit) return
              item.dataset.rippleInit = 'true'

              item.addEventListener('touchstart', (e) => {
                const rect = item.getBoundingClientRect()
                const x = e.touches[0].clientX - rect.left
                const y = e.touches[0].clientY - rect.top

                const ripple = document.createElement('span')
                ripple.className = 'tabbar-ripple'
                ripple.style.left = x + 'px'
                ripple.style.top = y + 'px'

                item.appendChild(ripple)

                setTimeout(() => {
                  ripple.remove()
                }, 600)
              }, { passive: true })

              // 使用 mouseenter/mouseleave 替代 mousedown，避免阻止 click 事件
              item.addEventListener('mouseenter', (e) => {
                const rect = item.getBoundingClientRect()
                const x = e.clientX - rect.left
                const y = e.clientY - rect.top

                const ripple = document.createElement('span')
                ripple.className = 'tabbar-ripple'
                ripple.style.left = x + 'px'
                ripple.style.top = y + 'px'

                item.appendChild(ripple)

                setTimeout(() => {
                  ripple.remove()
                }, 600)
              }, { passive: true })
            })
          }

          const updateActiveState = () => {
            const tabbarItems = document.querySelectorAll('.uni-tabbar__item')
            if (!tabbarItems || tabbarItems.length === 0) return

            tabbarItems.forEach(item => {
              const label = item.querySelector('.uni-tabbar__label')
              if (!label) return

              const color = window.getComputedStyle(label).color
              const isActive = color === 'rgb(26, 54, 93)' || color === 'rgba(26, 54, 93, 1)'
              const hasActiveClass = item.classList.contains('tabbar-item-active')

              if (isActive && !hasActiveClass) {
                item.classList.add('tabbar-item-active')
              } else if (!isActive && hasActiveClass) {
                item.classList.remove('tabbar-item-active')
              }
            })
          }

          addRippleEffect()
          updateActiveState()

          const tabbar = document.querySelector('.uni-tabbar')
          if (tabbar) {
            const observer = new MutationObserver(() => {
              updateActiveState()
            })
            observer.observe(tabbar, {
              childList: true,
              subtree: true,
              attributes: true,
              attributeFilter: ['style', 'class']
            })
          }
        } catch (e) {
        }
      }, 300)
      // #endif
    }
  }
}
</script>

<style lang="scss">
/* ==================== 隐藏原生 tabBar ==================== */
/* #ifdef H5 */
.uni-tabbar {
  display: none !important;
}
/* #endif */

/* 全局样式 */
page {
  background-color: #F7FAFC;
  font-family: 'PingFang SC', '-apple-system', 'Helvetica Neue', 'sans-serif';
  font-size: 28rpx;
  line-height: 1.5;
  color: #1A202C;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

/* H5 模式下启用鼠标事件支持 */
/* #ifdef H5 */
view, text, button, input, textarea, image {
  cursor: pointer;
  -webkit-tap-highlight-color: transparent;
}

/* 修复 H5 模式下点击无响应问题 */
uni-view, uni-text, uni-button {
  cursor: pointer;
}
/* #endif */

view, text {
  box-sizing: border-box;
}

/* 全局主题色变量 */
:root {
  --primary-color: #1A365D;
  --primary-light: #2C5282;
  --primary-dark: #0F2942;
  --success-color: #276749;
  --warning-color: #B7791F;
  --error-color: #C53030;
  --text-primary: #1A202C;
  --text-secondary: #4A5568;
  --text-tertiary: #718096;
  --text-disabled: #A0AEC0;
  --border-color: #E2E8F0;
  --background-color: #F7FAFC;
  --surface-color: #FFFFFF;
}

/* 滚动条样式 */
::-webkit-scrollbar {
  width: 0;
  height: 0;
  background-color: transparent;
}

/* 安全区域适配 */
.safe-area-inset-bottom {
  padding-bottom: constant(safe-area-inset-bottom);
  padding-bottom: env(safe-area-inset-bottom);
}

/* 文字选中样式 */
::selection {
  background-color: rgba(26, 54, 93, 0.2);
  color: #1A365D;
}

/* 占位符样式 */
::-webkit-input-placeholder {
  color: #A0AEC0;
}

/* 按钮点击态 */
.button-hover {
  opacity: 0.8;
}

/* 禁用状态 */
[disabled] {
  opacity: 0.6;
  cursor: not-allowed;
}

/* 链接样式 */
.link {
  color: #1A365D;
  text-decoration: none;

  &:active {
    opacity: 0.7;
  }
}

/* 分割线 */
.divider {
  height: 1rpx;
  background-color: #E2E8F0;
  margin: 24rpx 0;
}

.divider-section {
  height: 16rpx;
  background-color: #EDF2F7;
}

/* 卡片基础样式 */
.card {
  background-color: #FFFFFF;
  border-radius: 16rpx;
  padding: 24rpx;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.05);
}

/* 文字省略 */
.ellipsis {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.ellipsis-2 {
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
}

.ellipsis-3 {
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 3;
  overflow: hidden;
}

/* 清除浮动 */
.clearfix::after {
  content: '';
  display: table;
  clear: both;
}

/* 隐藏元素 */
.hidden {
  display: none !important;
}

.invisible {
  visibility: hidden;
}

/* 文字对齐 */
.text-left { text-align: left; }
.text-center { text-align: center; }
.text-right { text-align: right; }

/* 字重 */
.font-normal { font-weight: 400; }
.font-medium { font-weight: 500; }
.font-semibold { font-weight: 600; }
.font-bold { font-weight: 700; }

/* 字号 */
.text-xs { font-size: 22rpx; }
.text-sm { font-size: 24rpx; }
.text-base { font-size: 28rpx; }
.text-md { font-size: 30rpx; }
.text-lg { font-size: 32rpx; }
.text-xl { font-size: 36rpx; }
.text-xxl { font-size: 40rpx; }

/* 颜色 */
.text-primary { color: #1A202C; }
.text-secondary { color: #4A5568; }
.text-tertiary { color: #718096; }
.text-disabled { color: #A0AEC0; }
.text-blue { color: #1A365D; }
.text-green { color: #276749; }
.text-orange { color: #B7791F; }
.text-red { color: #C53030; }

/* 背景色 */
.bg-white { background-color: #FFFFFF; }
.bg-gray { background-color: #F7FAFC; }
.bg-blue { background-color: #1A365D; }

/* 边框 */
.border { border: 1rpx solid #E2E8F0; }
.border-t { border-top: 1rpx solid #E2E8F0; }
.border-b { border-bottom: 1rpx solid #E2E8F0; }
.border-l { border-left: 1rpx solid #E2E8F0; }
.border-r { border-right: 1rpx solid #E2E8F0; }

/* 圆角 */
.rounded { border-radius: 12rpx; }
.rounded-lg { border-radius: 16rpx; }
.rounded-full { border-radius: 9999rpx; }

/* 阴影 */
.shadow-sm { box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.05); }
.shadow { box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.08); }
.shadow-lg { box-shadow: 0 8rpx 24rpx rgba(0, 0, 0, 0.12); }

/* 弹性布局 */
.flex { display: flex; }
.flex-col { flex-direction: column; }
.flex-wrap { flex-wrap: wrap; }
.flex-1 { flex: 1; }
.items-center { align-items: center; }
.items-start { align-items: flex-start; }
.items-end { align-items: flex-end; }
.justify-center { justify-content: center; }
.justify-between { justify-content: space-between; }
.justify-around { justify-content: space-around; }

/* 间距 */
.m-0 { margin: 0; }
.p-0 { padding: 0; }
.mt-sm { margin-top: 16rpx; }
.mt-base { margin-top: 24rpx; }
.mt-md { margin-top: 32rpx; }
.mb-sm { margin-bottom: 16rpx; }
.mb-base { margin-bottom: 24rpx; }
.mb-md { margin-bottom: 32rpx; }
.p-sm { padding: 16rpx; }
.p-base { padding: 24rpx; }
.p-md { padding: 32rpx; }
.px-sm { padding-left: 16rpx; padding-right: 16rpx; }
.px-base { padding-left: 24rpx; padding-right: 24rpx; }
.px-md { padding-left: 32rpx; padding-right: 32rpx; }
.py-sm { padding-top: 16rpx; padding-bottom: 16rpx; }
.py-base { padding-top: 24rpx; padding-bottom: 24rpx; }
.py-md { padding-top: 32rpx; padding-bottom: 32rpx; }
</style>
