import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/Home.vue')
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue')
  },
  {
    path: '/hall',
    name: 'Hall',
    component: () => import('../views/Hall.vue')
  },
  {
    path: '/auto-match',
    name: 'AutoMatch',
    component: () => import('../views/AutoMatch.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/smart-match',
    name: 'SmartMatch',
    component: () => import('../views/SmartMatch.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/publish',
    name: 'Publish',
    component: () => import('../views/Publish.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/post/:id',
    name: 'PostDetail',
    component: () => import('../views/PostDetail.vue')
  },
  {
    path: '/messages',
    name: 'Messages',
    component: () => import('../views/Messages.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/chat/:id',
    name: 'Chat',
    component: () => import('../views/Chat.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('../views/Profile.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/user/:id',
    name: 'UserPage',
    component: () => import('../views/UserPage.vue')
  },
  {
    path: '/user/:id/posts',
    name: 'UserPosts',
    component: () => import('../views/UserPosts.vue')
  },
  {
    path: '/admin',
    name: 'AdminDashboard',
    component: () => import('../views/admin/Dashboard.vue'),
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/admin/users',
    name: 'AdminUsers',
    component: () => import('../views/admin/Users.vue'),
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/admin/posts',
    name: 'AdminPosts',
    component: () => import('../views/admin/Posts.vue'),
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/community',
    name: 'Community',
    component: () => import('../views/Community.vue')
  },
  {
    path: '/community/my',
    name: 'MyCommunity',
    component: () => import('../views/MyCommunity.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/contact-requests',
    name: 'ContactRequests',
    component: () => import('../views/ContactRequests.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/preferences',
    name: 'Preferences',
    component: () => import('../views/Preferences.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/admin/transactions',
    name: 'AdminHotProjects',
    component: () => import('../views/admin/Transactions.vue'),
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/admin/community',
    name: 'AdminCommunity',
    component: () => import('../views/admin/Community.vue'),
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/admin/verifications',
    name: 'AdminVerifications',
    component: () => import('../views/admin/VerificationReview.vue'),
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/admin/contact-requests',
    name: 'AdminContactRequests',
    component: () => import('../views/admin/ContactRequests.vue'),
    meta: { requiresAuth: true, requiresAdmin: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  
  if (to.meta.requiresAuth && !userStore.isLoggedIn) {
    next('/login')
  } else if (to.meta.requiresAdmin && !userStore.user?.isAdmin) {
    next('/')
  } else {
    next()
  }
})

export default router
