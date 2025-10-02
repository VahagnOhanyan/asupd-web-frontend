import localforage from 'localforage'
import { taskAPI } from '@/api'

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
      description: 'Task data cache with delta sync'
    })
    
    // In-memory cache for instant access (avoids IndexedDB reads)
    this.memoryCache = null
    this.memoryCacheTimestamp = null
  }

  /**
   * Get cache key for specific user
   */
  _getCacheKey(userId) {
    return `tasks_${userId}`
  }

  /**
   * Get cached tasks for user
   */
  async getCachedTasks(userId) {
    // First, try in-memory cache (instant)
    if (this.memoryCache && this.memoryCacheTimestamp) {
      console.log('[TaskCache] Using in-memory cache (instant)')
      return this.memoryCache
    }
    
    // Fall back to IndexedDB
    try {
      const cache = await this.store.getItem(this._getCacheKey(userId))
      if (cache) {
        // Store in memory for next time
        this.memoryCache = cache
        this.memoryCacheTimestamp = Date.now()
      }
      return cache
    } catch (error) {
      console.error('Error reading cache:', error)
      return null
    }
  }

  /**
   * Main sync method - intelligently decides between full sync or delta sync
   * OPTIMIZED: Returns cached data immediately, then checks for updates in background
   * Note: userId and role are obtained from ContextController on backend automatically
   */
  async syncTasks(statusFilter = null) {
    console.log(`[TaskCache] Syncing tasks, status: ${statusFilter}`)
    
    // Use 'current_user' as cache key since backend handles user context
    const userId = 'current_user'
    const cache = await this.getCachedTasks(userId)
    
    if (!cache || !cache.data || !cache.lastSyncTimestamp) {
      // No cache or invalid cache - perform full sync
      console.log('[TaskCache] No valid cache found, performing full sync')
      return await this.fullSync(userId)
    }

    // OPTIMIZATION: Return cached data immediately (instant display)
    const cachedData = this._filterByStatus(cache.data, statusFilter)
    console.log(`[TaskCache] Returning cached data immediately (${cachedData.length} tasks)`)

    // Check for updates in background (non-blocking)
    this._checkAndUpdateInBackground(userId, cache, statusFilter)

    return cachedData
  }
  
  /**
   * Check for changes and update cache in background (non-blocking)
   */
  async _checkAndUpdateInBackground(userId, cache, statusFilter) {
    try {
      const changesResponse = await taskAPI.checkChanges({
        since: cache.lastSyncTimestamp
      })

      console.log(`[TaskCache] Background check:`, changesResponse.data)

      if (!changesResponse.data.hasChanges) {
        // No changes
        console.log('[TaskCache] No changes in background check')
        return
      }

      // There are changes - perform delta sync in background
      console.log(`[TaskCache] ${changesResponse.data.changeCount} changes detected, updating in background`)
      await this.deltaSync(userId, cache, statusFilter)
      
      // Notify that fresh data is available (optional)
      console.log('[TaskCache] Background update completed - refresh page to see changes')

    } catch (error) {
      console.error('[TaskCache] Error in background check:', error)
      // Silently fail - user already has cached data
    }
  }

  /**
   * Full synchronization - fetches all tasks
   */
  async fullSync(userId) {
    console.log('[TaskCache] Performing full sync')
    
    try {
      const response = await taskAPI.getTasks({})
      const tasks = response.data.data || response.data || []
      
      console.log(`[TaskCache] Fetched ${tasks.length} tasks`)

      // Get server timestamp for next sync
      const serverTimeResponse = await taskAPI.getServerTime()
      const serverTime = serverTimeResponse.data.serverTime

      // Save to cache
      const cacheData = {
        data: tasks,
        lastSyncTimestamp: serverTime,
        version: 1,
        syncedAt: new Date().toISOString()
      }
      
      await this.store.setItem(this._getCacheKey(userId), cacheData)
      
      // Update in-memory cache
      this.memoryCache = cacheData
      this.memoryCacheTimestamp = Date.now()

      console.log('[TaskCache] Full sync completed, cache updated')
      
      return tasks

    } catch (error) {
      console.error('[TaskCache] Error during full sync:', error)
      throw error
    }
  }

  /**
   * Delta synchronization - fetches only changes and applies them
   */
  async deltaSync(userId, cache, statusFilter = null) {
    console.log('[TaskCache] Performing delta sync')
    
    try {
      const deltaResponse = await taskAPI.getDelta({
        since: cache.lastSyncTimestamp
      })

      const delta = deltaResponse.data
      console.log(`[TaskCache] Received ${delta.operationCount} delta operations`)

      // Apply delta to cached data
      const updatedData = this.applyDelta(cache.data, delta.operations)
      
      console.log(`[TaskCache] After delta: ${updatedData.length} tasks`)

      // Update cache
      const cacheData = {
        data: updatedData,
        lastSyncTimestamp: delta.lastSyncTimestamp,
        version: cache.version + 1,
        syncedAt: new Date().toISOString()
      }
      
      await this.store.setItem(this._getCacheKey(userId), cacheData)
      
      // Update in-memory cache
      this.memoryCache = cacheData
      this.memoryCacheTimestamp = Date.now()

      console.log('[TaskCache] Delta sync completed, cache updated')
      
      return this._filterByStatus(updatedData, statusFilter)

    } catch (error) {
      console.error('[TaskCache] Error during delta sync, using cached data:', error)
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

    console.log(`[TaskCache] Applying ${operations.length} delta operations`)
    
    operations.forEach((op, index) => {
      switch(op.type) {
        case 'INSERT':
          // Check if task already exists (shouldn't happen, but just in case)
          const existsIndex = data.findIndex(t => t.taskId === op.task.taskId)
          if (existsIndex === -1) {
            data.push(op.task)
            console.log(`  [${index + 1}] INSERT task ${op.task.taskId}`)
          } else {
            // Update instead
            data[existsIndex] = op.task
            console.log(`  [${index + 1}] INSERT (updated existing) task ${op.task.taskId}`)
          }
          break
          
        case 'UPDATE':
          const updateIndex = data.findIndex(t => t.taskId === op.task.taskId)
          if (updateIndex >= 0) {
            data[updateIndex] = op.task
            console.log(`  [${index + 1}] UPDATE task ${op.task.taskId}`)
          } else {
            // Task not in cache, add it (user gained access)
            data.push(op.task)
            console.log(`  [${index + 1}] UPDATE (inserted new) task ${op.task.taskId}`)
          }
          break
          
        case 'DELETE':
          const beforeLength = data.length
          data = data.filter(t => t.taskId !== op.taskId)
          if (data.length < beforeLength) {
            console.log(`  [${index + 1}] DELETE task ${op.taskId}`)
          } else {
            console.log(`  [${index + 1}] DELETE task ${op.taskId} (not found)`)
          }
          break
          
        default:
          console.warn(`  [${index + 1}] Unknown operation type: ${op.type}`)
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
    
    return tasks.filter(task => task.statusName === russianStatus)
  }

  /**
   * Clear cache for specific user
   */
  async clearCache(userId) {
    console.log(`[TaskCache] Clearing cache for user ${userId}`)
    try {
      await this.store.removeItem(this._getCacheKey(userId))
      // Clear in-memory cache too
      this.memoryCache = null
      this.memoryCacheTimestamp = null
      console.log('[TaskCache] Cache cleared')
    } catch (error) {
      console.error('[TaskCache] Error clearing cache:', error)
    }
  }

  /**
   * Clear all cache
   */
  async clearAllCache() {
    console.log('[TaskCache] Clearing all cache')
    try {
      await this.store.clear()
      // Clear in-memory cache too
      this.memoryCache = null
      this.memoryCacheTimestamp = null
      console.log('[TaskCache] All cache cleared')
    } catch (error) {
      console.error('[TaskCache] Error clearing all cache:', error)
    }
  }

  /**
   * Force full refresh (ignores cache)
   */
  async forceRefresh() {
    console.log('[TaskCache] Force refresh requested')
    const userId = 'current_user'
    await this.clearCache(userId)
    return await this.fullSync(userId)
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

