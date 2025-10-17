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
      logger.debug('[Auth] Received token from server (type:', typeof response.data, '):', token.value ? `${token.value.substring(0, 20)}...` : 'null')
      logger.debug('[Auth] Token length:', token.value?.length, 'Has dots:', token.value?.includes('.'))
      updateTokenCache(token.value)  // Update cache instead of localStorage
      
      // Extract user info from JWT token
      logger.info('[Auth] Extracting user from JWT token')
      user.value = extractUserFromToken(token.value)
      if (user.value) {
        logger.info('[Auth] User info extracted from token:', user.value.username)
      } else {
        logger.warn('[Auth] Could not extract user from token during login, creating basic user')
        user.value = {
          username: 'user',
          userLogin: 'user',
          id: 'unknown',
          role: 'user',
          privileges: {}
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

  const logout = async (showMessage = false, clearCache = true) => {
    // Clear cache for current user before logout (only if clearCache is true)
    if (clearCache) {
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
    } else {
      logger.info('[Auth] Keeping cache intact')
    }
    
    user.value = null
    token.value = null
    updateTokenCache(null)  // Clear token from cache and localStorage
    
    // Show logout message if requested (for manual logout)
    if (showMessage) {
      const message = 'Вы успешно вышли из системы'
      if (window.__ELEMENT_PLUS_MESSAGE__) {
        window.__ELEMENT_PLUS_MESSAGE__.success(message)
      }
    }
  }

  const checkAuthStatus = async () => {
    if (token.value) {
      try {
        logger.info('[Auth] Checking authentication status...')
        
        // Validate token with server by making a lightweight API call
        logger.info('[Auth] Validating token with server...')
        try {
          const { taskAPI } = await import('../api')
          // Make a lightweight request to check token validity
          await taskAPI.getServerTime()
          logger.info('[Auth] Token is valid on server')
        } catch (err) {
          // If token is invalid or expired (401 or 403), clear it
          if (err.response?.status === 401 || err.response?.status === 403) {
            logger.warn(`[Auth] Token expired or invalid (${err.response?.status}), clearing authentication`)
            logger.debug(`[Auth] Auth check failed with ${err.response?.status}, URL:`, err.config?.url)
            await logout(false, true) // Don't show message, clear cache
            return false
          }
          // For other errors, log but continue with token extraction
          logger.warn('[Auth] Server time check failed, but continuing with token extraction:', err.message)
        }
        
        // Extract user info from JWT token
        logger.info('[Auth] Extracting user from JWT token for auth check')
        user.value = extractUserFromToken(token.value)
        if (user.value) {
          logger.info('[Auth] User info extracted from token:', user.value.username)
        } else {
          logger.warn('[Auth] Could not extract user from token, but continuing with authentication')
          // Don't throw error, just create a basic user object
          user.value = {
            username: 'user',
            userLogin: 'user',
            id: 'unknown',
            role: 'user',
            privileges: {}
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
        
        // If token is invalid or expired (401 or 403), clear it
        if (error.response?.status === 401 || error.response?.status === 403) {
          logger.warn(`[Auth] Token expired or invalid (${error.response?.status}), clearing authentication`)
          await logout(false, true) // Don't show message, clear cache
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
      if (!jwtToken || typeof jwtToken !== 'string') {
        logger.error('[Auth] Invalid token: not a string or empty')
        return null
      }

      logger.debug('[Auth] Attempting to extract user from token')
      logger.debug('[Auth] Token type:', typeof jwtToken)
      logger.debug('[Auth] Token first 30 chars:', jwtToken.substring(0, 30) + '...')
      logger.debug('[Auth] Token last 30 chars:', '...' + jwtToken.substring(jwtToken.length - 30))
      logger.debug('[Auth] Token total length:', jwtToken.length)

      // Clean token - remove Bearer prefix and trim whitespace
      let cleanToken = jwtToken.trim()
      if (cleanToken.startsWith('Bearer ')) {
        cleanToken = cleanToken.substring(7).trim()
        logger.debug('[Auth] Removed Bearer prefix from token')
      }
      
      logger.debug('[Auth] Clean token length:', cleanToken.length)

      // Check if token looks like a JWT (has dots)
      if (!cleanToken.includes('.')) {
        logger.warn('[Auth] Token does not appear to be a JWT token')
        // For non-JWT tokens, try to create a basic user object
        return {
          username: 'user',
          userLogin: 'user',
          id: 'unknown',
          role: 'user',
          privileges: {}
        }
      }

      // Split token and get payload (middle part)
      const parts = cleanToken.split('.')
      if (parts.length !== 3) {
        logger.error('[Auth] Invalid JWT token format - expected 3 parts, got', parts.length)
        return null
      }

      // Validate that the payload part exists and is not empty
      if (!parts[1] || parts[1].trim() === '') {
        logger.error('[Auth] JWT payload is empty')
        return null
      }

      // Add padding if needed for base64 decoding
      let payloadPart = parts[1]
      
      // Replace URL-safe characters if present (- to +, _ to /)
      payloadPart = payloadPart.replace(/-/g, '+').replace(/_/g, '/')
      
      while (payloadPart.length % 4) {
        payloadPart += '='
      }
      
      logger.debug('[Auth] Payload part length:', payloadPart.length, 'first 20 chars:', payloadPart.substring(0, 20))

      // Validate base64 characters
      const base64Regex = /^[A-Za-z0-9+/]*={0,2}$/
      if (!base64Regex.test(payloadPart)) {
        logger.error('[Auth] Payload contains invalid base64 characters')
        logger.error('[Auth] Invalid chars in payload:', payloadPart.replace(/[A-Za-z0-9+/=]/g, ''))
        return null
      }

      // Decode base64 payload
      let decodedPayload
      try {
        decodedPayload = atob(payloadPart)
        logger.debug('[Auth] Successfully decoded payload, length:', decodedPayload.length)
      } catch (atobError) {
        logger.error('[Auth] atob() failed:', atobError.message)
        logger.error('[Auth] Payload part that failed:', payloadPart.substring(0, 50))
        throw atobError
      }
      
      const payload = JSON.parse(decodedPayload)
      
      // Validate that payload has required structure
      if (!payload) {
        logger.error('[Auth] JWT payload is null or undefined')
        return null
      }

      // Log payload structure for debugging
      logger.debug('[Auth] JWT payload structure:', {
        sub: payload.sub,
        user: payload.user,
        username: payload.username,
        jti: payload.jti,
        id: payload.id,
        role: payload.role,
        hasPrivileges: !!payload.privileges,
        hasAuthorities: !!payload.authorities
      })

      // Extract user information from payload
      const userInfo = {
        username: payload.sub || payload.user || payload.username || 'user',
        userLogin: payload.sub || payload.user || payload.username || 'user',
        id: payload.jti || payload.id || payload.userId || 'unknown',
        role: payload.role || payload.authorities?.[0] || 'user',
        privileges: payload.privileges || payload.authorities || {}
      }

      logger.info('[Auth] Successfully extracted user info from token:', userInfo.username, 'role:', userInfo.role)
      return userInfo
    } catch (error) {
      logger.error('[Auth] Failed to extract user from token:', error.message)
      
      // If it's a decoding error, the token might not be a valid JWT
      if (error.name === 'InvalidCharacterError') {
        logger.warn('[Auth] Token appears to be invalid JWT format, treating as simple token')
        // Return basic user info for non-JWT tokens
        return {
          username: 'user',
          userLogin: 'user',
          id: 'unknown',
          role: 'user',
          privileges: {}
        }
      }
      
      return null
    }
  }

  // Force logout due to token expiry (no user message, clear cache)
  const forceLogout = async () => {
    await logout(false, true) // showMessage=false, clearCache=true
  }

  return {
    user,
    token,
    isLoading,
    isAuthenticated,
    login,
    logout,
    forceLogout,
    checkAuthStatus
  }
})
