<template>
  <div class="admin-sidebar">
    <!-- 装饰元素 -->
    <div class="sidebar-decoration">
      <div class="deco-line-right"></div>
      <div class="deco-pattern"></div>
    </div>

    <!-- 头部 -->
    <div class="sidebar-header">
      <router-link to="/" class="back-link">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M19 12H5M12 19l-7-7 7-7"/>
        </svg>
        <span>返回首页</span>
        <div class="link-shine"></div>
      </router-link>
    </div>
    
    <!-- 菜单 -->
    <div class="sidebar-menu">
      <router-link to="/admin" class="menu-item" :class="{ active: $route.path === '/admin' }">
        <div class="menu-icon">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/>
            <polyline points="9 22 9 12 15 12 15 22"/>
          </svg>
        </div>
        <span class="menu-text">首页</span>
        <div class="menu-indicator"></div>
      </router-link>
      
      <router-link to="/admin/users" class="menu-item" :class="{ active: $route.path === '/admin/users' }">
        <div class="menu-icon">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/>
            <circle cx="9" cy="7" r="4"/>
            <path d="M23 21v-2a4 4 0 0 0-3-3.87"/>
            <path d="M16 3.13a4 4 0 0 1 0 7.75"/>
          </svg>
        </div>
        <span class="menu-text">用户管理</span>
        <div class="menu-indicator"></div>
      </router-link>
      
      <router-link to="/admin/posts" class="menu-item" :class="{ active: $route.path === '/admin/posts' }">
        <div class="menu-icon">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
            <polyline points="14 2 14 8 20 8"/>
            <line x1="16" y1="13" x2="8" y2="13"/>
            <line x1="16" y1="17" x2="8" y2="17"/>
            <polyline points="10 9 9 9 8 9"/>
          </svg>
        </div>
        <span class="menu-text">内容审核</span>
        <div class="menu-indicator"></div>
      </router-link>
      
      <router-link to="/admin/community" class="menu-item" :class="{ active: $route.path === '/admin/community' }">
        <div class="menu-icon">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>
          </svg>
        </div>
        <span class="menu-text">校友圈管理</span>
        <div class="menu-indicator"></div>
      </router-link>
      
      <router-link to="/admin/transactions" class="menu-item" :class="{ active: $route.path === '/admin/transactions' }">
        <div class="menu-icon">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M12 2L2 7l10 5 10-5-10-5z"/>
            <path d="M2 17l10 5 10-5"/>
            <path d="M2 12l10 5 10-5"/>
          </svg>
        </div>
        <span class="menu-text">热门项目</span>
        <div class="menu-indicator"></div>
      </router-link>
      
      <router-link to="/admin/verifications" class="menu-item" :class="{ active: $route.path === '/admin/verifications' }">
        <div class="menu-icon">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/>
            <polyline points="22 4 12 14.01 9 11.01"/>
          </svg>
        </div>
        <span class="menu-text">认证审核</span>
        <div class="menu-indicator"></div>
      </router-link>
      
      <router-link to="/admin/contact-requests" class="menu-item" :class="{ active: $route.path === '/admin/contact-requests' }">
        <div class="menu-icon">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z"/>
            <polyline points="22,6 12,13 2,6"/>
          </svg>
        </div>
        <span class="menu-text">联系申请管理</span>
        <div class="menu-indicator"></div>
      </router-link>
    </div>
    
    <!-- 底部 -->
    <div class="sidebar-footer">
      <div class="version-info">
        <div class="version-dot"></div>
        <span>v2.0.0</span>
      </div>
    </div>
  </div>
</template>

<style scoped>
.admin-sidebar {
  width: 260px;
  background: var(--admin-bg-secondary);
  min-height: calc(100vh - 60px);
  border-right: 1px solid var(--admin-border);
  display: flex;
  flex-direction: column;
  position: relative;
}

/* 装饰元素 */
.sidebar-decoration {
  position: absolute;
  top: 0;
  right: 0;
  bottom: 0;
  width: 100%;
  pointer-events: none;
  overflow: hidden;
}

.deco-line-right {
  position: absolute;
  top: 0;
  right: 0;
  width: 2px;
  height: 100%;
  background: linear-gradient(180deg, transparent, var(--admin-primary), transparent);
  opacity: 0.3;
}

.deco-pattern {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 200px;
  background: radial-gradient(ellipse at bottom center, var(--admin-bg-glass) 0%, transparent 70%);
}

/* 头部 */
.sidebar-header {
  padding: 24px 20px;
  border-bottom: 1px solid var(--admin-border);
}

.back-link {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--admin-text-secondary);
  text-decoration: none;
  font-size: 14px;
  font-weight: 500;
  padding: 10px 16px;
  border-radius: var(--admin-radius-md);
  transition: all 0.2s ease;
  background: var(--admin-bg-tertiary);
  border: 1px solid var(--admin-border);
  position: relative;
  overflow: hidden;
}

.back-link:hover {
  color: white;
  background: var(--admin-gradient-primary);
  border-color: transparent;
}

.link-shine {
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: left 0.5s ease;
}

.back-link:hover .link-shine {
  left: 100%;
}

/* 菜单 */
.sidebar-menu {
  flex: 1;
  padding: 16px 12px;
  display: flex;
  flex-direction: column;
  gap: 4px;
  overflow-y: auto;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  color: var(--admin-text-secondary);
  text-decoration: none;
  font-size: 14px;
  font-weight: 500;
  border-radius: var(--admin-radius-md);
  transition: all 0.2s ease;
  position: relative;
  border: 1px solid transparent;
  overflow: hidden;
}

.menu-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  border-radius: var(--admin-radius-sm);
  background: transparent;
  transition: all 0.2s ease;
}

.menu-item:hover {
  color: var(--admin-text-primary);
  background: var(--admin-bg-tertiary);
  border-color: var(--admin-border);
}

.menu-item:hover .menu-icon {
  background: var(--admin-primary-surface);
}

.menu-item.active {
  color: white;
  background: var(--admin-gradient-primary);
  border-color: transparent;
}

.menu-item.active .menu-icon {
  background: rgba(255, 255, 255, 0.15);
}

.menu-icon svg {
  flex-shrink: 0;
  opacity: 0.7;
  transition: all 0.2s ease;
}

.menu-item:hover svg {
  opacity: 1;
}

.menu-item.active svg {
  opacity: 1;
}

.menu-text {
  flex: 1;
}

.menu-indicator {
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 3px;
  background: var(--admin-accent);
  transform: scaleY(0);
  transition: transform 0.2s ease;
  border-radius: 0 2px 2px 0;
}

.menu-item.active .menu-indicator {
  transform: scaleY(0);
}

.menu-item:hover:not(.active) .menu-indicator {
  transform: scaleY(1);
}

/* 底部 */
.sidebar-footer {
  padding: 20px;
  border-top: 1px solid var(--admin-border);
}

.version-info {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 8px 16px;
  background: var(--admin-bg-tertiary);
  border: 1px solid var(--admin-border);
  border-radius: var(--admin-radius-md);
  font-size: 12px;
  color: var(--admin-text-muted);
  font-weight: 500;
}

.version-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--admin-success);
  animation: pulse 2s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; transform: scale(1); }
  50% { opacity: 0.5; transform: scale(0.8); }
}

/* 滚动条 */
::-webkit-scrollbar {
  width: 6px;
}

::-webkit-scrollbar-track {
  background: transparent;
}

::-webkit-scrollbar-thumb {
  background: var(--admin-border);
  border-radius: 3px;
}

::-webkit-scrollbar-thumb:hover {
  background: var(--admin-text-muted);
}
</style>
