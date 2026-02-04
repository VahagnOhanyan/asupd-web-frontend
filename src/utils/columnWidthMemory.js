/**
 * Universal column width memory system
 * Works for any record count and persists across table switches
 */

const STORAGE_KEY = 'columnWidths_v2'

/**
 * Generate view-specific storage key
 * @param {string} viewId - Current view identifier
 * @param {string} columnProp - Column property name
 * @returns {string} Unique storage key
 */
export function generateStorageKey(viewId, columnProp) {
  return `${viewId}_${columnProp}`
}

/**
 * Get all saved column widths from localStorage
 * @returns {Object} Saved widths object
 */
export function getSavedWidths() {
  try {
    const saved = localStorage.getItem(STORAGE_KEY)
    return saved ? JSON.parse(saved) : {}
  } catch (error) {
    console.warn('Error loading column widths from localStorage:', error)
    return {}
  }
}

/**
 * Save column width to localStorage
 * @param {string} viewId - Current view identifier
 * @param {string} columnProp - Column property name
 * @param {number} width - Column width in pixels
 */
export function saveColumnWidth(viewId, columnProp, width) {
  try {
    const savedWidths = getSavedWidths()
    const key = generateStorageKey(viewId, columnProp)
    savedWidths[key] = width
    localStorage.setItem(STORAGE_KEY, JSON.stringify(savedWidths))
    console.log('💾 Saved column width:', { key, width })
  } catch (error) {
    console.warn('Error saving column width to localStorage:', error)
  }
}

/**
 * Get saved column width for specific view and column
 * @param {string} viewId - Current view identifier
 * @param {string} columnProp - Column property name
 * @returns {number|null} Saved width or null if not found
 */
export function getColumnWidth(viewId, columnProp) {
  const savedWidths = getSavedWidths()
  const key = generateStorageKey(viewId, columnProp)
  return savedWidths[key] || null
}

/**
 * Calculate default column width based on title and content
 * @param {string} title - Column title
 * @param {number} defaultWidth - Default width fallback
 * @returns {number} Calculated width
 */
export function calculateDefaultWidth(title, defaultWidth = 150) {
  if (!title) return defaultWidth
  
  // Base width for padding, icons, and filters
  const baseWidth = 80
  
  // More accurate character width calculation
  let totalCharWidth = 0
  for (const char of title) {
    // Different widths for different character types
    if (/[A-Za-z0-9]/.test(char)) {
      totalCharWidth += 7 // Narrow characters
    } else if (/[А-Яа-я]/.test(char)) {
      totalCharWidth += 9 // Cyrillic characters are wider
    } else if (/[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]/.test(char)) {
      totalCharWidth += 6 // Special characters
    } else {
      totalCharWidth += 8 // Default width
    }
  }
  
  const calculatedWidth = baseWidth + totalCharWidth
  
  // Set reasonable limits
  const minWidth = 80
  const maxWidth = 350
  
  return Math.max(minWidth, Math.min(maxWidth, calculatedWidth))
}

/**
 * Get column width with fallback to calculated default
 * @param {string} viewId - Current view identifier
 * @param {string} columnProp - Column property name
 * @param {string} columnTitle - Column title for calculation
 * @param {number} defaultWidth - Default width fallback
 * @returns {number} Column width
 */
export function getColumnWidthWithFallback(viewId, columnProp, columnTitle, defaultWidth = 150) {
  // Try to get saved width first
  const savedWidth = getColumnWidth(viewId, columnProp)
  
  if (savedWidth && savedWidth > 0) {
    return savedWidth
  }
  
  // Fall back to calculated width
  return calculateDefaultWidth(columnTitle, defaultWidth)
}

/**
 * Clear all saved column widths
 */
export function clearAllWidths() {
  try {
    localStorage.removeItem(STORAGE_KEY)
  } catch (error) {
    console.warn('Error clearing column widths:', error)
  }
}

/**
 * Clear saved widths for specific view
 * @param {string} viewId - View identifier to clear
 */
export function clearViewWidths(viewId) {
  try {
    const savedWidths = getSavedWidths()
    const keysToDelete = Object.keys(savedWidths).filter(key => key.startsWith(`${viewId}_`))
    
    keysToDelete.forEach(key => delete savedWidths[key])
    
    if (keysToDelete.length > 0) {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(savedWidths))
    }
  } catch (error) {
    console.warn('Error clearing view widths:', error)
  }
}

/**
 * Get all saved widths for specific view
 * @param {string} viewId - View identifier
 * @returns {Object} Widths for the view
 */
export function getViewWidths(viewId) {
  const savedWidths = getSavedWidths()
  const viewWidths = {}
  
  Object.keys(savedWidths).forEach(key => {
    if (key.startsWith(`${viewId}_`)) {
      const columnProp = key.substring(viewId.length + 1)
      viewWidths[columnProp] = savedWidths[key]
    }
  })
  
  return viewWidths
}

/**
 * Batch update column widths for a view
 * @param {string} viewId - View identifier
 * @param {Object} widths - Object with columnProp: width pairs
 */
export function batchUpdateWidths(viewId, widths) {
  try {
    const savedWidths = getSavedWidths()
    
    Object.entries(widths).forEach(([columnProp, width]) => {
      const key = generateStorageKey(viewId, columnProp)
      savedWidths[key] = width
    })
    
    localStorage.setItem(STORAGE_KEY, JSON.stringify(savedWidths))
  } catch (error) {
    console.warn('Error batch updating column widths:', error)
  }
}
