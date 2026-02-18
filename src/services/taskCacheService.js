import localforage from 'localforage'
import { taskAPI } from '@/api'
import logger from '@/utils/logger'

/**
 * Task Cache Service
 * 
 * Implements intelligent caching with delta updates:
 * 1. First load: fetches all tasks and caches them
 * 2. Subsequent loads: checks for changes and fetches only delta
 * 3. Applies delta operations (INSERT/UPDATE/DELETE) to cached data
 * 
 * Uses IndexedDB via localforage for persistent storage
 */
class TaskCacheService {
  constructor() {
    // Configure localforage for tasks storage
    this.store = localforage.createInstance({
      name: 'asupd',
      storeName: 'tasks_cache',
      description: 'Task data cache with delta sync - per user'
    })
    
    // In-memory cache for instant access (avoids IndexedDB reads)
    // Now supports multiple users: { 'user1_all': {...}, 'user2_in_work': {...} }
    this.memoryCache = {}
    this.memoryCacheTimestamp = {}
    
    // Event listeners for cache updates
    this.updateListeners = []
  }
  
  /**
   * Subscribe to cache updates
   */
  onUpdate(callback) {
    this.updateListeners.push(callback)
    return () => {
      this.updateListeners = this.updateListeners.filter(cb => cb !== callback)
    }
  }
  
  /**
   * Notify all listeners about cache update
   */
  _notifyUpdate(updatedData) {
    this.updateListeners.forEach(callback => {
      try {
        callback(updatedData)
      } catch (error) {
        logger.error('[TaskCache] Error in update listener:', error)
      }
    })
  }

  /**
   * Get cache key for specific user
   */
  _getCacheKey(userId) {
    return `tasks_${userId}`
  }

  /**
   * Get cached tasks for user from IndexedDB
   */
  async getCachedTasks(userId) {
    try {
      const cache = await this.store.getItem(this._getCacheKey(userId))
      return cache
    } catch (error) {
      logger.error('Error reading cache:', error)
      return null
    }
  }

  /**
   * Main sync method - intelligently decides between full sync or delta sync
   * OPTIMIZED: Returns cached data immediately, then checks for updates in background
   * @param {string} userId - User ID for cache separation (username or user ID)
   * @param {string|null} statusFilter - Status filter for tasks
   */
  async syncTasks(userId = null, statusFilter = null) {
    // Use provided userId or fallback to 'guest'
    const cacheUserId = userId || 'guest'
    
    logger.debug(`[TaskCache] Syncing tasks for user: ${cacheUserId}, status: ${statusFilter}`)
    
    // Check if we have memory cache for this user
    const memoryCacheKey = `${cacheUserId}_${statusFilter || 'all'}`
    const userMemoryCache = this.memoryCache?.[memoryCacheKey]
    
    // Try memory cache first (instant, synchronous)
    if (userMemoryCache && this.memoryCacheTimestamp?.[memoryCacheKey]) {
      logger.debug(`[TaskCache] Using in-memory cache for user ${cacheUserId} (instant, no await)`)
      const cachedData = this._filterByStatus(userMemoryCache.data, statusFilter)
      
      // Check for updates in background (truly non-blocking)
      setTimeout(() => {
        this._checkAndUpdateInBackground(cacheUserId, userMemoryCache, statusFilter, memoryCacheKey)
      }, 0)
      
      return cachedData
    }
    
    // Load from IndexedDB
    const cache = await this.getCachedTasks(cacheUserId)
    
    if (!cache || !cache.data || !cache.lastSyncTimestamp) {
      // No cache or invalid cache - perform full sync
      logger.debug(`[TaskCache] No valid cache found for user ${cacheUserId}, performing full sync`)
      return await this.fullSync(cacheUserId, memoryCacheKey, statusFilter)
    }

    // OPTIMIZATION: Return cached data immediately (instant display)
    const cachedData = this._filterByStatus(cache.data, statusFilter)
    logger.debug(`[TaskCache] Returning cached data from IndexedDB for user ${cacheUserId} (${cachedData.length} tasks)`)

    // Store in memory cache for this user
    if (!this.memoryCache) this.memoryCache = {}
    if (!this.memoryCacheTimestamp) this.memoryCacheTimestamp = {}
    this.memoryCache[memoryCacheKey] = cache
    this.memoryCacheTimestamp[memoryCacheKey] = Date.now()

    // Check for updates in background (truly non-blocking - next event loop tick)
    setTimeout(() => {
      this._checkAndUpdateInBackground(cacheUserId, cache, statusFilter, memoryCacheKey)
    }, 0)

    return cachedData
  }
  
  /**
   * Check for changes and update cache in background (non-blocking)
   */
  async _checkAndUpdateInBackground(userId, cache, statusFilter, memoryCacheKey) {
    try {
      const changesResponse = await taskAPI.checkChanges({
        since: cache.lastSyncTimestamp
      })

      logger.debug(`[TaskCache] Background check:`, changesResponse.data)

      if (!changesResponse.data.hasChanges) {
        // No changes
        logger.debug('[TaskCache] No changes in background check')
        return
      }

      // There are changes - perform delta sync in background
      logger.debug(`[TaskCache] ${changesResponse.data.changeCount} changes detected, updating in background`)
      const updatedData = await this.deltaSync(userId, cache, statusFilter, memoryCacheKey)
      
      // Notify UI about fresh data
      logger.debug('[TaskCache] Background update completed - notifying UI')
      this._notifyUpdate({
        data: updatedData,
        changeCount: changesResponse.data.changeCount,
        statusFilter: statusFilter,
        userId: userId
      })

    } catch (error) {
      logger.error('[TaskCache] Error in background check:', error)
      // Silently fail - user already has cached data
    }
  }

  /**
   * Full synchronization - fetches all tasks
   */
  async fullSync(userId, memoryCacheKey, statusFilter = null) {
    logger.info(`[TaskCache] Performing full sync for user ${userId}`)
    
    try {
      const response = await taskAPI.getTasks({})
      const tasks = response.data.data || response.data || []
      
      logger.info(`[TaskCache] Fetched ${tasks.length} tasks for user ${userId}`)

      // Get server timestamp for next sync
      const serverTimeResponse = await taskAPI.getServerTime()
      const serverTime = serverTimeResponse.data.serverTime

      // Save to cache
      const cacheData = {
        data: tasks,
        lastSyncTimestamp: serverTime,
        version: 1,
        syncedAt: new Date().toISOString(),
        userId: userId
      }
      
      await this.store.setItem(this._getCacheKey(userId), cacheData)
      
      // Update in-memory cache for this user
      if (memoryCacheKey) {
        this.memoryCache[memoryCacheKey] = cacheData
        this.memoryCacheTimestamp[memoryCacheKey] = Date.now()
      }

      logger.info(`[TaskCache] Full sync completed for user ${userId}, cache updated`)
      
      return tasks

    } catch (error) {
      logger.error(`[TaskCache] Error during full sync for user ${userId}:`, error)
      throw error
    }
  }

  /**
   * Delta synchronization - fetches only changes and applies them
   */
  async deltaSync(userId, cache, statusFilter = null, memoryCacheKey = null) {
    logger.debug(`[TaskCache] Performing delta sync for user ${userId}`)
    
    try {
      const deltaResponse = await taskAPI.getDelta({
        since: cache.lastSyncTimestamp
      })

      const delta = deltaResponse.data
      logger.debug(`[TaskCache] Received ${delta.operationCount} delta operations for user ${userId}`)

      // Apply delta to cached data
      const updatedData = this.applyDelta(cache.data, delta.operations)
      
      logger.debug(`[TaskCache] After delta: ${updatedData.length} tasks for user ${userId}`)

      // Update cache
      const cacheData = {
        data: updatedData,
        lastSyncTimestamp: delta.lastSyncTimestamp,
        version: cache.version + 1,
        syncedAt: new Date().toISOString(),
        userId: userId
      }
      
      await this.store.setItem(this._getCacheKey(userId), cacheData)
      
      // Update in-memory cache for this user
      if (memoryCacheKey) {
        this.memoryCache[memoryCacheKey] = cacheData
        this.memoryCacheTimestamp[memoryCacheKey] = Date.now()
      }

      logger.debug(`[TaskCache] Delta sync completed for user ${userId}, cache updated`)
      
      return this._filterByStatus(updatedData, statusFilter)

    } catch (error) {
      logger.error(`[TaskCache] Error during delta sync for user ${userId}, using cached data:`, error)
      // Fall back to cached data
      return this._filterByStatus(cache.data, statusFilter)
    }
  }

  /**
   * Apply delta operations to current data
   */
  applyDelta(currentData, operations) {
    let data = [...currentData]
    
    if (!operations || operations.length === 0) {
      return data
    }

    logger.debug(`[TaskCache] Applying ${operations.length} delta operations`)
    
    operations.forEach((op, index) => {
      switch(op.type) {
        case 'INSERT':
          // Check if task already exists (shouldn't happen, but just in case)
          const existsIndex = data.findIndex(t => t.taskId === op.task.taskId)
          if (existsIndex === -1) {
            data.push(op.task)
            logger.debug(`  [${index + 1}] INSERT task ${op.task.taskId}`)
          } else {
            // Update instead
            data[existsIndex] = op.task
            logger.debug(`  [${index + 1}] INSERT (updated existing) task ${op.task.taskId}`)
          }
          break
          
        case 'UPDATE':
          const updateIndex = data.findIndex(t => t.taskId === op.task.taskId)
          if (updateIndex >= 0) {
            data[updateIndex] = op.task
            logger.debug(`  [${index + 1}] UPDATE task ${op.task.taskId}`)
          } else {
            // Task not in cache, add it (user gained access)
            data.push(op.task)
            logger.debug(`  [${index + 1}] UPDATE (inserted new) task ${op.task.taskId}`)
          }
          break
          
        case 'DELETE':
          const beforeLength = data.length
          data = data.filter(t => t.taskId !== op.taskId)
          if (data.length < beforeLength) {
            logger.debug(`  [${index + 1}] DELETE task ${op.taskId}`)
          } else {
            logger.debug(`  [${index + 1}] DELETE task ${op.taskId} (not found)`)
          }
          break
          
        default:
          logger.warn(`  [${index + 1}] Unknown operation type: ${op.type}`)
      }
    })
    
    return data
  }

  /**
   * Filter tasks by status (client-side filtering)
   */
  _filterByStatus(tasks, statusFilter) {
    if (!statusFilter || !tasks) {
      return tasks
    }

    // Map English status to Russian (same as backend)
    const statusMap = {
      'in_work': 'в работе',
      'done': 'выполнено',
      'reviewed': 'проверено',
      'approved': 'утверждено',
      'pending': 'в ожидании'
    }

    const russianStatus = statusMap[statusFilter] || statusFilter
    const normalizedFilter = String(russianStatus).trim().toLowerCase()
    
    return tasks.filter(task => {
      const taskStatus = String(task.statusName || '').trim().toLowerCase()
      return taskStatus === normalizedFilter
    })
  }

  /**
   * Clear cache for specific user
   */
  async clearCache(userId) {
    logger.info(`[TaskCache] Clearing cache for user ${userId}`)
    try {
      await this.store.removeItem(this._getCacheKey(userId))
      
      // Clear in-memory cache for this user (all filters)
      if (this.memoryCache) {
        Object.keys(this.memoryCache).forEach(key => {
          if (key.startsWith(`${userId}_`)) {
            delete this.memoryCache[key]
            delete this.memoryCacheTimestamp[key]
          }
        })
      }
      
      logger.info(`[TaskCache] Cache cleared for user ${userId}`)
    } catch (error) {
      logger.error('[TaskCache] Error clearing cache:', error)
    }
  }

  /**
   * Clear all cache
   */
  async clearAllCache() {
    logger.info('[TaskCache] Clearing all cache')
    try {
      await this.store.clear()
      // Clear all in-memory cache
      this.memoryCache = {}
      this.memoryCacheTimestamp = {}
      logger.info('[TaskCache] All cache cleared')
    } catch (error) {
      logger.error('[TaskCache] Error clearing all cache:', error)
    }
  }

  /**
   * Force full refresh (ignores cache)
   */
  async forceRefresh(userId = null) {
    const cacheUserId = userId || 'guest'
    logger.info(`[TaskCache] Force refresh requested for user ${cacheUserId}`)
    await this.clearCache(cacheUserId)
    const result = await this.fullSync(cacheUserId, null, null)
    console.log('[TaskCache] Force refresh completed, returned tasks:', result?.length)
    if (result && result.length > 0) {
      console.log('[TaskCache] Force refresh - Sample task:', {
        taskId: result[0].taskId,
        id: result[0].id,
        statusName: result[0].statusName
      })
    }
    return result
  }

  /**
   * Get cache info for debugging
   */
  async getCacheInfo(userId) {
    const cache = await this.getCachedTasks(userId)
    if (!cache) {
      return { cached: false }
    }

    return {
      cached: true,
      taskCount: cache.data?.length || 0,
      lastSyncTimestamp: cache.lastSyncTimestamp,
      version: cache.version,
      syncedAt: cache.syncedAt
    }
  }
}

// Export singleton instance
export default new TaskCacheService()
