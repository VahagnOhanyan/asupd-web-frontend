/**
 * Test utility for column width memory functionality
 * This can be used in the browser console to test the implementation
 */

import { 
  generateStorageKey, 
  saveColumnWidth, 
  getColumnWidth, 
  getColumnWidthWithFallback,
  clearAllWidths,
  getViewWidths
} from './columnWidthMemory.js'

/**
 * Test column width memory functionality
 * Run this in browser console: testColumnWidthMemory()
 */
export function testColumnWidthMemory() {
  console.log('🧪 Testing Column Width Memory System')
  
  // Test 1: Generate storage keys
  const key1 = generateStorageKey('tasks', 'taskName')
  const key2 = generateStorageKey('contracts', 'contractNumber')
  console.log('✅ Storage keys:', key1, key2)
  
  // Test 2: Save and retrieve widths
  saveColumnWidth('tasks', 'taskName', 200)
  saveColumnWidth('contracts', 'contractNumber', 150)
  
  const width1 = getColumnWidth('tasks', 'taskName')
  const width2 = getColumnWidth('contracts', 'contractNumber')
  console.log('✅ Saved widths:', width1, width2)
  
  // Test 3: Fallback functionality
  const fallbackWidth = getColumnWidthWithFallback('projects', 'projectName', 'Название проекта', 180)
  console.log('✅ Fallback width:', fallbackWidth)
  
  // Test 4: View-specific retrieval
  const taskWidths = getViewWidths('tasks')
  console.log('✅ Task view widths:', taskWidths)
  
  // Test 5: Clear functionality
  clearAllWidths()
  const afterClear = getColumnWidth('tasks', 'taskName')
  console.log('✅ After clear:', afterClear)
  
  console.log('🎉 All tests completed!')
}

/**
 * Test with realistic data
 */
export function testWithRealisticData() {
  console.log('🧪 Testing with realistic data')
  
  // Simulate user resizing columns in different views
  const testViews = ['tasks', 'contracts', 'employees', 'customers']
  const testColumns = ['taskName', 'contractNumber', 'userFullname', 'customerName']
  
  testViews.forEach(view => {
    testColumns.forEach(column => {
      const randomWidth = Math.floor(Math.random() * 200) + 100 // 100-300px
      saveColumnWidth(view, column, randomWidth)
    })
  })
  
  // Verify all saved widths
  testViews.forEach(view => {
    const widths = getViewWidths(view)
    console.log(`✅ ${view} view widths:`, widths)
  })
  
  console.log('🎉 Realistic data test completed!')
}

// Auto-expose to global scope for console testing
if (typeof window !== 'undefined') {
  window.testColumnWidthMemory = testColumnWidthMemory
  window.testWithRealisticData = testWithRealisticData
  console.log('💡 Test functions available in console:')
  console.log('  - testColumnWidthMemory()')
  console.log('  - testWithRealisticData()')
}
