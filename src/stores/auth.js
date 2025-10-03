import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authAPI, updateTokenCache } from '../api'
import logger from '../utils/logger'

export const useAuthStore = defineStore('auth', () => {
  const user = ref(null)
  const token = ref(localStorage.getItem('token'))
  const isLoading = ref(false)

  const isAuthenticated = computed(() => !!token.value)

  // Deduplicate task prefetching
  let prefetchPromise = null
  let lastPrefetchUserId = null

  const prefetchTasks = async (userId) => {
    // Skip if already prefetching for same user
    if (prefetchPromise && lastPrefetchUserId === userId) {
      logger.debug('[Auth] Task prefetch already in progress, skipping')
      return prefetchPromise
    }
    
    logger.info('[Auth] Pre-fetching tasks for user:', userId)
    lastPrefetchUserId = userId
    
    prefetchPromise = import('../services/taskCacheService')
      .then(({ default: taskCacheService }) => {
        return taskCacheService.syncTasks(userId, null)
      })
      .then(() => {
        logger.info('[Auth] Tasks pre-fetched successfully')
      })
      .catch(err => {
        logger.warn('[Auth] Task pre-fetch failed (will load on demand):', err)
      })
      .finally(() => {
        // Clear after 2 seconds to allow re-fetch if needed
        setTimeout(() => {
          prefetchPromise = null
          lastPrefetchUserId = null
        }, 2000)
      })
    
    return prefetchPromise
  }

  const login = async (credentials) => {
    isLoading.value = true
    try {
      const response = await authAPI.login(credentials)
      logger.info('[Auth] Login successful, received token')
      
      // Backend returns token as string in response.data
      token.value = response.data
      updateTokenCache(token.value)  // Update cache instead of localStorage
      
      // Try to get user info from /me endpoint
      try {
        const userResponse = await authAPI.me()
        user.value = userResponse.data
        logger.info('[Auth] User info loaded from API:', user.value?.userLogin || user.value?.username)
      } catch (err) {
        // /me endpoint doesn't exist - extract user info from JWT token instead
        if (err.response?.status === 404) {
          logger.info('[Auth] /me endpoint not available, extracting user from JWT token')
          user.value = extractUserFromToken(token.value)
          if (user.value) {
            logger.info('[Auth] User info extracted from token:', user.value.username)
          }
        } else {
          logger.warn('[Auth] Could not fetch user info:', err.message)
        }
      }
      
      // Pre-fetch tasks to populate cache (deduplicated)
      if (user.value) {
        const userId = user.value.userLogin || user.value.username || user.value.id || 'guest'
        prefetchTasks(userId)
      }
      
      return { success: true }
    } catch (error) {
      logger.error('Login error:', error)
      return { 
        success: false, 
        message: error.response?.data?.message || error.response?.data || 'Ошибка входа в систему' 
      }
    } finally {
      isLoading.value = false
    }
  }

  const logout = async () => {
    // Clear cache for current user before logout
    const currentUserId = user.value?.userLogin || user.value?.username || user.value?.id
    if (currentUserId) {
      try {
        const { default: taskCacheService } = await import('../services/taskCacheService')
        await taskCacheService.clearCache(currentUserId)
        logger.info(`[Auth] Cleared cache for user ${currentUserId}`)
      } catch (error) {
        logger.error('[Auth] Error clearing cache on logout:', error)
      }
    }
    
    user.value = null
    token.value = null
    updateTokenCache(null)  // Clear cache instead of localStorage
  }

  const checkAuthStatus = async () => {
    if (token.value) {
      try {
        logger.info('[Auth] Checking authentication status...')
        
        // Try to get user info from /me endpoint
        try {
          const response = await authAPI.me()
          user.value = response.data
          logger.info('[Auth] Authentication valid, user:', user.value?.userLogin || user.value?.username)
        } catch (err) {
          // /me endpoint doesn't exist - extract user info from JWT token instead
          if (err.response?.status === 404) {
            logger.info('[Auth] /me endpoint not available, extracting user from JWT token')
            user.value = extractUserFromToken(token.value)
            if (user.value) {
              logger.info('[Auth] User info extracted from token:', user.value.username)
            } else {
              throw new Error('Could not extract user from token')
            }
          } else if (err.response?.status === 401) {
            // Token is invalid or expired
            logger.warn('[Auth] Token expired or invalid, clearing authentication')
            await logout()
            return false
          } else {
            throw err
          }
        }
        
        // Pre-fetch tasks to populate cache (deduplicated)
        if (user.value) {
          const userId = user.value.userLogin || user.value.username || user.value.id || 'guest'
          prefetchTasks(userId)
        }
        
        return true
      } catch (error) {
        logger.error('[Auth] Auth check failed:', error.response?.status, error.message)
        
        // If token is invalid or expired (401), clear it
        if (error.response?.status === 401) {
          logger.warn('[Auth] Token expired or invalid, clearing authentication')
          await logout()
        }
        return false
      }
    }
    return false
  }
  
  /**
   * Extract user information from JWT token
   * JWT format: header.payload.signature
   */
  const extractUserFromToken = (jwtToken) => {
    try {
      // Split token and get payload (middle part)
      const parts = jwtToken.split('.')
      if (parts.length !== 3) {
        logger.error('[Auth] Invalid JWT token format')
        return null
      }
      
      // Decode base64 payload
      const payload = JSON.parse(atob(parts[1]))
      
      // Extract user information from payload
      return {
        username: payload.sub || payload.user,
        userLogin: payload.sub || payload.user,
        id: payload.jti,
        role: payload.role,
        privileges: payload.privileges || {}
      }
    } catch (error) {
      logger.error('[Auth] Failed to extract user from token:', error)
      return null
    }
  }

  return {
    user,
    token,
    isLoading,
    isAuthenticated,
    login,
    logout,
    checkAuthStatus
  }
})
