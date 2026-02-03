import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/LoginView.vue'),
    meta: { requiresGuest: true }
  },
  {
    path: '/main',
    name: 'Main',
    component: () => import('../views/MainView.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/user',
    name: 'User',
    component: () => import('../views/UserView.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/project',
    name: 'Project',
    component: () => import('../views/ProjectView.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/task',
    name: 'Task',
    component: () => import('../views/TaskView.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/contract',
    name: 'Contract',
    component: () => import('../views/ContractView.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/customer',
    name: 'Customer',
    component: () => import('../views/CustomerView.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/site',
    name: 'Site',
    component: () => import('../views/SiteView.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/techact',
    name: 'TechAct',
    component: () => import('../views/TechActView.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/request',
    name: 'Request',
    component: () => import('../views/RequestView.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/calendar',
    name: 'Calendar',
    component: () => import('../views/CalendarView.vue'),
    meta: { requiresAuth: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// Track redirect attempts to prevent infinite loops
let redirectAttempts = 0
const MAX_REDIRECT_ATTEMPTS = 3
let lastRedirectTime = 0

router.beforeEach(async (to, from, next) => {
  const authStore = useAuthStore()
  
  // Reset redirect counter if enough time has passed
  const now = Date.now()
  if (now - lastRedirectTime > 5000) {
    redirectAttempts = 0
  }
  
  // Prevent infinite redirect loops
  if (redirectAttempts >= MAX_REDIRECT_ATTEMPTS) {
    console.error('[Router] Too many redirect attempts, breaking loop')
    redirectAttempts = 0
    // Allow navigation without checks
    next()
    return
  }
  
  // If route requires authentication
  if (to.meta.requiresAuth) {
    if (!authStore.isAuthenticated) {
      // No token at all, redirect to login
      console.warn('[Router] No authentication token, redirecting to login')
      redirectAttempts++
      lastRedirectTime = now
      next('/login')
      return
    }
    
    // Have token, but check if it's still valid (only once per session)
    try {
      const isValid = await authStore.checkAuthStatus()
      if (!isValid) {
        // Token expired or invalid, redirect to login
        console.warn('[Router] Token validation failed, redirecting to login')
        redirectAttempts++
        lastRedirectTime = now
        next('/login')
        return
      }
    } catch (error) {
      // Error checking auth status, redirect to login for safety
      console.error('[Router] Auth check failed:', error)
      console.warn('[Router] Redirecting to login due to auth check error')
      redirectAttempts++
      lastRedirectTime = now
      next('/login')
      return
    }
  }
  
  // If route is for guests only and user is authenticated, redirect to main
  if (to.meta.requiresGuest && authStore.isAuthenticated) {
    next('/main')
    return
  }
  
  // All checks passed, reset redirect counter
  redirectAttempts = 0
  next()
})

export default router
