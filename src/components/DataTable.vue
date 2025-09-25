<template>
  <div class="data-table-container">
    <!-- Table Controls -->
    <div v-if="showExport || showColumnControls || showFilters" class="table-controls">
      <!-- Filter Controls -->
      <div v-if="showFilters" class="filter-controls">
        <div 
          v-for="column in visibleColumns" 
          :key="column.prop" 
          class="filter-item"
        >
          <label class="filter-label">{{ column.label }}:</label>
          <el-input
            v-if="getFilterType(column.prop) === 'text'"
            v-model="columnFilters[column.prop]"
            size="small"
            placeholder="Фильтр..."
            clearable
            @input="handleFilterChange"
            @clear="handleFilterClear(column.prop)"
          />
          <el-select
            v-else-if="getFilterType(column.prop) === 'select'"
            v-model="columnFilters[column.prop]"
            size="small"
            placeholder="Все"
            clearable
            @change="handleFilterChange"
            @clear="handleFilterClear(column.prop)"
          >
            <el-option
              v-for="option in getFilterOptions(column.prop)"
              :key="option.value"
              :label="option.label"
              :value="option.value"
            />
          </el-select>
          <el-input-number
            v-else-if="getFilterType(column.prop) === 'number'"
            v-model="columnFilters[column.prop]"
            size="small"
            placeholder="Число"
            controls-position="right"
            @change="handleFilterChange"
          />
        </div>
        
        <el-button 
          v-if="hasActiveFilters" 
          size="small" 
          @click="clearAllFilters"
        >
          <el-icon><Close /></el-icon>
          Очистить фильтры
        </el-button>
      </div>

      <!-- Action Buttons -->
      <div class="controls-row">
        <div class="action-buttons">
          <el-dropdown v-if="showColumnControls" @command="handleColumnVisibilityCommand">
            <el-button size="small">
              <el-icon><View /></el-icon>
              Колонки
              <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item 
                  v-for="column in props.columns" 
                  :key="column.prop"
                  @click.native.stop
                >
                  <div style="display: flex; align-items: center; gap: 8px; width: 100%;" @click.stop>
                    <el-checkbox
                      :checked="isColumnVisible(column.prop)"
                      @change="(checked) => handleColumnToggle(column.prop, checked)"
                      @click.stop
                    />
                    <span>{{ column.label }}</span>
                  </div>
                </el-dropdown-item>
                <el-dropdown-item divided command="show-all">
                  <el-icon><Check /></el-icon>
                  Показать все
                </el-dropdown-item>
                <el-dropdown-item command="hide-all">
                  <el-icon><Close /></el-icon>
                  Скрыть все
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>

          <el-button 
            v-if="showClearSort"
            @click="clearSorting"
            :disabled="!(props.externalSort?.prop || currentSort.value.prop)"
            size="small"
            type="info"
            plain
          >
            <el-icon><Refresh /></el-icon>
            Сбросить сортировку
          </el-button>

          <el-dropdown v-if="showExport" @command="handleExportCommand">
            <el-button size="small">
              <el-icon><Download /></el-icon>
              Экспорт
              <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="csv">CSV файл</el-dropdown-item>
                <el-dropdown-item command="json">JSON файл</el-dropdown-item>
                <el-dropdown-item command="excel">Excel файл</el-dropdown-item>
                <el-dropdown-item divided />
                <el-dropdown-item command="print">Печать</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
        <div></div>
      </div>
    </div>

    <!-- Table -->
    <el-table
      ref="tableRef"
      :data="filteredData"
      :loading="loading"
      :height="height"
      :stripe="stripe"
      :border="border"
      :default-sort="defaultSort"
      :header-cell-style="headerCellStyle"
      :show-header="true"
      @row-click="handleRowClick"
      @sort-change="handleSortChange"
    >
      <!-- Custom Selection Column -->
      <el-table-column 
        v-if="selectable" 
        width="55" 
        fixed="left"
        align="center"
      >
        <template #header>
          <!-- Empty header -->
        </template>
        <template #default="{ row, $index }">
          <el-checkbox 
            :model-value="isRowSelected(row)"
            @change="(checked) => toggleRowSelection(row, checked)"
            @click.stop
          />
        </template>
      </el-table-column>
      
      <el-table-column
        v-for="column in visibleColumns"
        :key="column.prop"
        :prop="column.prop"
        :label="column.label"
        :width="column.width"
        :min-width="Math.min(column.width, column.minWidth || 80)"
        :fixed="column.fixed"
        :sortable="column.sortable !== false ? 'custom' : false"
        :resizable="column.resizable !== false"
        :show-overflow-tooltip="column.showOverflowTooltip !== false"
        :formatter="column.formatter || ((row, column, cellValue) => cellValue)"
        :column-key="column.prop"
      >
        <template #default="{ row, column: col, $index }" v-if="column.slot">
          <slot 
            :name="column.slot" 
            :row="row" 
            :column="col" 
            :index="$index"
          />
        </template>
      </el-table-column>
      
      <!-- Actions Column -->
      <el-table-column
        v-if="actions && actions.length > 0"
        label="Действия"
        :width="actionsWidth"
        fixed="right"
      >
        <template #default="{ row, $index }">
          <div class="action-buttons">
          <el-button
            v-for="action in actions"
            :key="action.key"
              :type="action.type || 'default'"
            :size="action.size || 'small'"
              :disabled="action.disabled && action.disabled(row)"
            @click="handleAction(action.key, row, $index)"
          >
            {{ action.label }}
          </el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>
    
    <!-- Pagination -->
    <div v-if="showPagination && pagination" class="pagination-container">
      <div class="pagination-info">
        <span>Показано {{ pagination.start }}-{{ pagination.end }} из {{ pagination.total }} записей</span>
      </div>
      <el-pagination
        v-model:current-page="pagination.currentPage"
        v-model:page-size="pagination.pageSize"
        :page-sizes="pagination.pageSizes"
        :total="pagination.total"
        :layout="pagination.layout"
        :small="pagination.small"
        :background="pagination.background"
        @size-change="handlePageSizeChange"
        @current-change="handlePageChange"
      />
    </div>
    
  </div>
</template>

<style scoped>
.data-table-container {
  height: 100%;
  display: flex;
  flex-direction: column;
  overflow-x: auto;
  scroll-behavior: smooth;
  -webkit-overflow-scrolling: touch;
}

.table-controls {
  padding: 8px;
  background: #f8f9fa;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.filter-controls {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(140px, 1fr));
  gap: 16px;
  align-items: end;
  margin-bottom: 8px;
}

.filter-item {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 4px;
  min-width: 140px;
}

.filter-label {
  font-size: 12px;
  color: #606266;
  font-weight: 500;
  white-space: nowrap;
  margin-bottom: 2px;
}

.filter-item .el-input,
.filter-item .el-select,
.filter-item .el-input-number {
  width: 100%;
  min-width: 120px;
  max-width: 200px;
}

/* Ensure consistent height for all filter inputs */
.filter-item .el-input .el-input__wrapper,
.filter-item .el-select .el-select__wrapper,
.filter-item .el-input-number .el-input__wrapper {
  height: 32px;
}

/* Align filter inputs vertically */
.filter-item .el-input-number .el-input-number__decrease,
.filter-item .el-input-number .el-input-number__increase {
  height: 32px;
}

.controls-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.controls-row .action-buttons {
  display: flex;
  gap: 8px;
}


:deep(.el-table) {
  flex: 1;
  overflow-x: auto;
  scroll-behavior: smooth;
  -webkit-overflow-scrolling: touch;
}

:deep(.el-table__body-wrapper) {
  scroll-behavior: smooth;
  -webkit-overflow-scrolling: touch;
  scrollbar-width: thin;
  scrollbar-color: #c1c1c1 #f1f1f1;
}

:deep(.el-table__header-wrapper) {
  scroll-behavior: smooth;
  -webkit-overflow-scrolling: touch;
}

:deep(.el-table__body-wrapper::-webkit-scrollbar) {
  height: 8px;
}

:deep(.el-table__body-wrapper::-webkit-scrollbar-track) {
  background: #f1f1f1;
  border-radius: 4px;
}

:deep(.el-table__body-wrapper::-webkit-scrollbar-thumb) {
  background: #c1c1c1;
  border-radius: 4px;
}

:deep(.el-table__body-wrapper::-webkit-scrollbar-thumb:hover) {
  background: #a8a8a8;
}

:deep(.el-table__header) {
  background-color: #fafafa;
}

:deep(.el-table__header th) {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  background-color: #fafafa;
  color: #606266;
  font-weight: 600;
}

:deep(.el-table__header .cell) {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.action-buttons {
  display: flex;
  gap: 4px;
  flex-wrap: wrap;
}

/* Column header styles */
.column-header {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.column-title {
  font-weight: bold;
  font-size: 14px;
  color: #606266;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.column-filter {
  width: 100%;
}

.column-filter .el-input,
.column-filter .el-select,
.column-filter .el-input-number {
  width: 100%;
}

.column-filter .el-input-number {
  max-width: 120px;
}

/* Column visibility dropdown styles */
:deep(.el-dropdown-menu__item) {
  padding: 8px 20px;
}

:deep(.el-dropdown-menu__item:hover) {
  background-color: #f5f7fa;
}

:deep(.el-dropdown-menu__item .el-checkbox) {
  margin-right: 8px;
}

:deep(.el-dropdown-menu__item .el-checkbox .el-checkbox__input) {
  margin-right: 0;
}

/* Hide header checkbox in selection column */
:deep(.el-table__header-wrapper .el-table__header .el-table__header-row .el-table-column--selection .el-checkbox) {
  display: none !important;
}

:deep(.el-table__header-wrapper .el-table__header .el-table__header-row .el-table-column--selection .el-checkbox__input) {
  display: none !important;
}

:deep(.el-table__header-wrapper .el-table__header .el-table__header-row .el-table-column--selection .el-checkbox__inner) {
  display: none !important;
}

:deep(.el-table__header-wrapper .el-table__header .el-table__header-row .el-table-column--selection) {
  text-align: center;
}

:deep(.el-table__header-wrapper .el-table__header .el-table__header-row .el-table-column--selection .cell) {
  display: none !important;
}

.hidden-checkbox-header {
  display: none !important;
}
</style>

<script setup>
import { ref, computed, onMounted, nextTick, watch } from 'vue'
import { Download, ArrowDown, View, Check, Close, Refresh } from '@element-plus/icons-vue'

const props = defineProps({
  data: {
    type: Array,
    default: () => []
  },
  columns: {
    type: Array,
    required: true
  },
  loading: {
    type: Boolean,
    default: false
  },
  height: {
    type: [String, Number],
    default: null
  },
  stripe: {
    type: Boolean,
    default: true
  },
  border: {
    type: Boolean,
    default: true
  },
  selectable: {
    type: Boolean,
    default: false
  },
  defaultSort: {
    type: Object,
    default: null
  },
  actions: {
    type: Array,
    default: () => []
  },
  actionsWidth: {
    type: [String, Number],
    default: 150
  },
  showExport: {
    type: Boolean,
    default: true
  },
  showColumnControls: {
    type: Boolean,
    default: true
  },
  showFilters: {
    type: Boolean,
    default: true
  },
  searchQuery: {
    type: String,
    default: ''
  },
  showPagination: {
    type: Boolean,
    default: false
  },
  pagination: {
    type: Object,
    default: null
  },
  showClearSort: {
    type: Boolean,
    default: false
  },
  externalSort: {
    type: Object,
    default: null
  }
})

const emit = defineEmits([
  'selection-change',
  'row-click',
  'sort-change',
  'action',
  'export',
  'column-visibility-change',
  'filter-change',
  'page-change',
  'page-size-change',
  'clear-sort'
])

const tableRef = ref()
const currentSort = ref({ prop: null, order: null, column: null })

// Column visibility state
const columnVisibility = ref({})

// Column filters state
const columnFilters = ref({})

// Synchronized scrolling
const isScrolling = ref(false)

const visibleColumns = computed(() => {
  return props.columns
    .filter(column => columnVisibility.value[column.prop] !== false)
    .map(column => ({
      ...column,
      width: calculateColumnWidth(column.label)
    }))
})

// Calculate column width based on title length
const calculateColumnWidth = (title) => {
  if (!title) return 120
  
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

const filteredData = computed(() => {
  let result = [...props.data]
  
  // Apply search query
  if (props.searchQuery && props.searchQuery.trim()) {
    const searchTerm = props.searchQuery.toLowerCase().trim()
    result = result.filter(row => {
      return props.columns.some(column => {
        const cellValue = row[column.prop]
        if (cellValue === null || cellValue === undefined) return false
        return String(cellValue).toLowerCase().includes(searchTerm)
      })
    })
  }
  
  // Apply filters
  Object.keys(columnFilters.value).forEach(prop => {
    const filterValue = columnFilters.value[prop]
    if (filterValue !== null && filterValue !== undefined && filterValue !== '') {
      result = result.filter(row => {
        const cellValue = row[prop]
        if (cellValue === null || cellValue === undefined) return false
        
        const filterType = getFilterType(prop)
        
        if (filterType === 'text') {
          return String(cellValue).toLowerCase().includes(String(filterValue).toLowerCase())
        } else if (filterType === 'select') {
          return String(cellValue) === String(filterValue)
        } else if (filterType === 'number') {
          return Number(cellValue) === Number(filterValue)
        }
        
        return true
      })
    }
  })
  
  // Apply sorting
  const sortInfo = props.externalSort || currentSort.value
  if (sortInfo && sortInfo.prop && sortInfo.order) {
    result = result.sort((a, b) => {
      const aVal = a[sortInfo.prop] || ''
      const bVal = b[sortInfo.prop] || ''
      
      let comparison = 0
      if (aVal > bVal) comparison = 1
      if (aVal < bVal) comparison = -1
      
      return sortInfo.order === 'ascending' ? comparison : -comparison
    })
  }
  
  return result
})

const headerCellStyle = computed(() => ({
  backgroundColor: '#f5f7fa',
  color: '#606266',
  fontWeight: 'bold'
}))

const hasActiveFilters = computed(() => {
  return Object.values(columnFilters.value).some(value => 
    value !== null && value !== undefined && value !== ''
  )
})


const handleRowClick = (row, column, event) => {
  // Don't handle clicks on the selection column (checkboxes handle their own clicks)
  if (column && column.type === 'selection') {
    return
  }
  
  // Don't handle clicks if the target is a checkbox
  if (event.target && (event.target.classList.contains('el-checkbox') || event.target.closest('.el-checkbox'))) {
    return
  }
  
  // Toggle selection for row clicks
  const isSelected = isRowSelected(row)
  toggleRowSelection(row, !isSelected)
  
  emit('row-click', row, column, event)
}

const handleSortChange = ({ column, prop, order }) => {
  currentSort.value = { prop, order, column }
  emit('sort-change', { column, prop, order })
}

const handleAction = (actionKey, row, index) => {
  emit('action', actionKey, row, index)
}


// Column visibility methods
const isColumnVisible = (prop) => {
  return columnVisibility.value[prop] !== false
}

const handleColumnToggle = (prop, checked) => {
  columnVisibility.value[prop] = checked
  emit('column-visibility-change', { prop, visible: checked })
}

const handleColumnVisibilityCommand = (command) => {
  if (typeof command === 'object' && command.action === 'toggle') {
    handleColumnToggle(command.prop, !isColumnVisible(command.prop))
  } else if (command === 'show-all') {
    props.columns.forEach(column => {
      columnVisibility.value[column.prop] = true
    })
  } else if (command === 'hide-all') {
    props.columns.forEach(column => {
      columnVisibility.value[column.prop] = false
    })
  }
}

// Filter methods
const getFilterType = (prop) => {
  // Auto-detect filter type based on data
  const sampleData = props.data.slice(0, 10)
  const values = sampleData.map(row => row[prop]).filter(v => v !== null && v !== undefined)
  
  if (values.length === 0) return 'text'
  
  const uniqueValues = [...new Set(values)]
  
  // For ID columns or columns with unique values ≤ 50, use select dropdown
  const isIdColumn = prop.toLowerCase() === 'id' || prop.toLowerCase().endsWith('id')
  if (isIdColumn || (uniqueValues.length <= 50)) {
    return 'select'
  }
  
  // If all values are numbers, use number input
  if (uniqueValues.every(v => typeof v === 'number' || !isNaN(Number(v)))) {
    return 'number'
  }
  
  // Default to text input
  return 'text'
}

const getFilterOptions = (prop) => {
  const uniqueValues = [...new Set(props.data.map(row => row[prop]).filter(v => v !== null && v !== undefined))]
  
  // Sort values for better UX
  const sortedValues = uniqueValues.sort((a, b) => {
    const isIdColumn = prop.toLowerCase() === 'id' || prop.toLowerCase().endsWith('id')
    
    if (isIdColumn) {
      // For ID columns, try numeric sort first, then string sort
      const aNum = Number(a)
      const bNum = Number(b)
      if (!isNaN(aNum) && !isNaN(bNum)) {
        return aNum - bNum
      }
    }
    
    return String(a).localeCompare(String(b))
  })
  
  return sortedValues.map(value => ({
    label: String(value),
    value: value
  }))
}

const handleFilterChange = () => {
  emit('filter-change', { ...columnFilters.value })
}

const handleFilterClear = (prop) => {
  columnFilters.value[prop] = ''
  emit('filter-change', { ...columnFilters.value })
}

const clearAllFilters = () => {
  columnFilters.value = {}
  emit('filter-change', {})
}

// Custom selection methods
const selectedRows = ref([])

const isRowSelected = (row) => {
  return selectedRows.value.some(selectedRow => selectedRow === row)
}

const toggleRowSelection = (row, checked) => {
  console.log('Toggle row selection:', row, checked)
  
  if (checked) {
    // Single selection: clear all others and select only this row
    selectedRows.value = [row]
  } else {
    // Deselect the row
    selectedRows.value = selectedRows.value.filter(selectedRow => selectedRow !== row)
  }
  
  console.log('Selected rows after toggle:', selectedRows.value)
  
  // Emit selection change
  emit('selection-change', selectedRows.value)
}

// Synchronized scrolling methods
const handleBodyScroll = (event) => {
  if (isScrolling.value) return
  
  isScrolling.value = true
  const headerWrapper = tableRef.value?.$el?.querySelector('.el-table__header-wrapper')
  if (headerWrapper) {
    headerWrapper.scrollLeft = event.target.scrollLeft
  }
  
  setTimeout(() => {
    isScrolling.value = false
  }, 10)
}

const handleHeaderScroll = (event) => {
  if (isScrolling.value) return
  
  isScrolling.value = true
  const bodyWrapper = tableRef.value?.$el?.querySelector('.el-table__body-wrapper')
  if (bodyWrapper) {
    bodyWrapper.scrollLeft = event.target.scrollLeft
  }
  
  setTimeout(() => {
    isScrolling.value = false
  }, 10)
}

// Export functionality
const handleExportCommand = (command) => {
  const data = filteredData.value
  const columns = props.columns
  
  switch (command) {
    case 'csv':
      exportToCSV(data, columns)
      break
    case 'json':
      exportToJSON(data)
      break
    case 'excel':
      exportToExcel(data, columns)
      break
    case 'print':
      printTable(data, columns)
      break
  }
  
  emit('export', {
    format: command,
    data: data,
    columns: columns
  })
}

const exportToCSV = (data, columns) => {
  const headers = columns.map(col => col.label).join(',')
  const rows = data.map(row => 
    columns.map(col => {
      const value = row[col.prop]
      // Escape commas and quotes in CSV
      if (typeof value === 'string' && (value.includes(',') || value.includes('"'))) {
        return `"${value.replace(/"/g, '""')}"`
      }
      return value || ''
    }).join(',')
  )
  
  const csvContent = [headers, ...rows].join('\n')
  const blob = new Blob(['\uFEFF' + csvContent], { type: 'text/csv;charset=utf-8;' })
  downloadFile(blob, 'export.csv')
}

const exportToJSON = (data) => {
  const jsonContent = JSON.stringify(data, null, 2)
  const blob = new Blob([jsonContent], { type: 'application/json' })
  downloadFile(blob, 'export.json')
}

const exportToExcel = (data, columns) => {
  // Simple Excel export using CSV format (can be enhanced with proper Excel library)
  exportToCSV(data, columns)
}

const printTable = (data, columns) => {
  const printWindow = window.open('', '_blank')
  
  let html = `
    <html>
      <head>
        <title>Таблица</title>
        <style>
          body { font-family: Arial, sans-serif; margin: 20px; }
          table { border-collapse: collapse; width: 100%; }
          th, td { border: 1px solid #ddd; padding: 8px; text-align: left; }
          th { background-color: #f5f5f5; font-weight: bold; }
        </style>
      </head>
      <body>
        <h2>Экспорт таблицы</h2>
        <table>
          <thead>
            <tr>
              ${columns.map(col => `<th>${col.label}</th>`).join('')}
            </tr>
          </thead>
          <tbody>
            ${data.map(row => `
              <tr>
                ${columns.map(col => `<td>${row[col.prop] || ''}</td>`).join('')}
              </tr>
            `).join('')}
          </tbody>
        </table>
      </body>
    </html>
  `
  
  printWindow.document.write(html)
  printWindow.document.close()
  printWindow.print()
}

const downloadFile = (blob, filename) => {
  const link = document.createElement('a')
  const url = URL.createObjectURL(blob)
  link.href = url
  link.download = filename
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  URL.revokeObjectURL(url)
}

// Setup synchronized scrolling after component mounts
onMounted(async () => {
  await nextTick()
  
  const setupScrollSync = () => {
    const tableElement = tableRef.value?.$el
    if (!tableElement) return
    
    const headerWrapper = tableElement.querySelector('.el-table__header-wrapper')
    const bodyWrapper = tableElement.querySelector('.el-table__body-wrapper')
    
    if (headerWrapper && bodyWrapper) {
      // Remove existing listeners to avoid duplicates
      headerWrapper.removeEventListener('scroll', handleHeaderScroll)
      bodyWrapper.removeEventListener('scroll', handleBodyScroll)
      
      // Add synchronized scroll listeners
      headerWrapper.addEventListener('scroll', handleHeaderScroll)
      bodyWrapper.addEventListener('scroll', handleBodyScroll)
    }
  }
  
  // Setup immediately and also when data changes
  setupScrollSync()
  
  // Also setup when table is re-rendered (e.g., when data changes)
  const observer = new MutationObserver(() => {
    setupScrollSync()
  })
  
  const tableElement = tableRef.value?.$el
  if (tableElement) {
    observer.observe(tableElement, {
      childList: true,
      subtree: true
    })
  }
})

// Watch for data changes and re-setup scroll sync
watch(() => props.data, () => {
  nextTick(() => {
    const tableElement = tableRef.value?.$el
    if (!tableElement) return
    
    const headerWrapper = tableElement.querySelector('.el-table__header-wrapper')
    const bodyWrapper = tableElement.querySelector('.el-table__body-wrapper')
    
    if (headerWrapper && bodyWrapper) {
      // Remove existing listeners to avoid duplicates
      headerWrapper.removeEventListener('scroll', handleHeaderScroll)
      bodyWrapper.removeEventListener('scroll', handleBodyScroll)
      
      // Add synchronized scroll listeners
      headerWrapper.addEventListener('scroll', handleHeaderScroll)
      bodyWrapper.addEventListener('scroll', handleBodyScroll)
    }
  })
}, { flush: 'post' })

// Pagination methods
const handlePageChange = (page) => {
  emit('page-change', page)
}

const handlePageSizeChange = (size) => {
  emit('page-size-change', size)
}

const clearSorting = () => {
  currentSort.value = { prop: null, order: null, column: null }
  emit('clear-sort')
}

// Expose methods for parent component
defineExpose({
  clearSelection: () => tableRef.value?.clearSelection(),
  toggleRowSelection: (row, selected) => tableRef.value?.toggleRowSelection(row, selected),
  toggleAllSelection: () => tableRef.value?.toggleAllSelection(),
  setCurrentRow: (row) => tableRef.value?.setCurrentRow(row),
  clearSort: () => tableRef.value?.clearSort(),
  clearFilter: (columnKey) => tableRef.value?.clearFilter(columnKey),
  doLayout: () => tableRef.value?.doLayout()
})
</script>

<style scoped>
.pagination-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  background: #fafafa;
  border-top: 1px solid #e4e7ed;
  margin-top: auto;
}

.pagination-info {
  color: #606266;
  font-size: 14px;
}

.pagination-container .el-pagination {
  margin: 0;
}
</style>