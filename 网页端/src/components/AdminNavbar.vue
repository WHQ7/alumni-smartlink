<template>
  <nav class="admin-navbar">
    <!-- 装饰元素 -->
    <div class="navbar-decoration">
      <div class="deco-line-top"></div>
      <div class="deco-glow"></div>
    </div>

    <div class="admin-navbar-container">
      <!-- 品牌区域 -->
      <div class="admin-navbar-brand">
        <div class="logo-container">
          <svg class="logo-svg" width="28" height="28" viewBox="0 0 40 40" fill="none" xmlns="http://www.w3.org/2000/svg">
            <defs>
              <linearGradient id="logoGradient" x1="0%" y1="0%" x2="100%" y2="100%">
                <stop offset="0%" style="stop-color:#2C4F7C"/>
                <stop offset="100%" style="stop-color:#1E3A5F"/>
              </linearGradient>
            </defs>
            <circle cx="20" cy="20" r="18" fill="url(#logoGradient)"/>
            <path d="M12 20C12 15.58 15.58 12 20 12C24.42 12 28 15.58 28 20" stroke="white" stroke-width="2.5" stroke-linecap="round"/>
            <path d="M20 12V8" stroke="white" stroke-width="2.5" stroke-linecap="round"/>
            <path d="M14 24L20 28L26 24" stroke="white" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"/>
            <circle cx="20" cy="20" r="3" fill="white"/>
          </svg>
          <div class="logo-ring"></div>
        </div>
        <div class="brand-text">
          <span class="title">校友智联</span>
          <span class="subtitle">管理后台</span>
        </div>
      </div>
      
      <!-- 右侧区域 -->
      <div class="admin-navbar-right">
        <!-- 管理员信息 -->
        <div class="admin-info">
          <div class="admin-avatar">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
              <circle cx="12" cy="7" r="4"/>
            </svg>
          </div>
          <span class="admin-name">{{ userStore.user?.nickname || '管理员' }}</span>
        </div>
        
        <!-- 退出按钮 -->
        <button class="logout-btn" @click="logout">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/>
            <polyline points="16 17 21 12 16 7"/>
            <line x1="21" y1="12" x2="9" y2="12"/>
          </svg>
          <span>退出登录</span>
          <div class="btn-shine"></div>
        </button>
      </div>
    </div>
  </nav>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()

const logout = () => {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.admin-navbar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  height: 60px;
  background: var(--admin-bg-secondary);
  border-bottom: 1px solid var(--admin-border);
  z-index: 1000;
}

/* 装饰元素 */
.navbar-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
  overflow: hidden;
}

.deco-line-top {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: var(--admin-gradient-primary);
}

.deco-glow {
  position: absolute;
  top: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 300px;
  height: 100%;
  background: radial-gradient(ellipse at center top, rgba(30, 58, 95, 0.05) 0%, transparent 70%);
}

.admin-navbar-container {
  max-width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
}

/* 品牌区域 */
.admin-navbar-brand {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo-container {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}

.logo-svg {
  width: 28px;
  height: 28px;
  transition: transform 0.3s ease;
}

.logo-container:hover .logo-svg {
  transform: rotate(10deg) scale(1.05);
}

.logo-ring {
  position: absolute;
  top: -2px;
  left: -2px;
  right: -2px;
  bottom: -2px;
  border: 2px solid transparent;
  border-radius: 50%;
  transition: border-color 0.3s ease;
}

.logo-container:hover .logo-ring {
  border-color: var(--admin-accent);
}

.brand-text {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.title {
  font-size: 16px;
  font-weight: 700;
  color: var(--admin-text-primary);
  letter-spacing: 0.5px;
  background: var(--admin-gradient-primary);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.subtitle {
  font-size: 11px;
  font-weight: 500;
  color: var(--admin-text-muted);
  letter-spacing: 1px;
  text-transform: uppercase;
}

/* 右侧区域 */
.admin-navbar-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.admin-info {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 16px;
  background: var(--admin-bg-tertiary);
  border: 1px solid var(--admin-border);
  border-radius: var(--admin-radius-md);
  transition: all 0.2s ease;
}

.admin-info:hover {
  border-color: var(--admin-border-accent);
}

.admin-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: var(--admin-gradient-primary);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.admin-name {
  color: var(--admin-text-primary);
  font-size: 14px;
  font-weight: 500;
}

.logout-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: var(--admin-bg-tertiary);
  border: 1px solid var(--admin-border);
  border-radius: var(--admin-radius-md);
  color: var(--admin-text-secondary);
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
  position: relative;
  overflow: hidden;
}

.logout-btn:hover {
  background: var(--admin-gradient-danger);
  border-color: transparent;
  color: white;
}

.btn-shine {
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: left 0.5s ease;
}

.logout-btn:hover .btn-shine {
  left: 100%;
}

/* 响应式 */
@media (max-width: 768px) {
  .admin-navbar-container {
    padding: 0 16px;
  }

  .brand-text {
    display: none;
  }

  .admin-name {
    display: none;
  }

  .logout-btn span {
    display: none;
  }
}
</style>
