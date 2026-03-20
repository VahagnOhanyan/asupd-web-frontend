<template>
  <div class="data-table-container">
    <!-- Table Controls -->
    <div v-if="showExport || showColumnControls || showFilters" class="table-controls">
      <!-- Filter Controls -->
      <div v-if="showFilters && filtersVisible && filterableColumns.length > 0" class="filter-controls">
        <div 
          v-for="column in filterableColumns" 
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
            filterable
            :popper-class="'table-filter-dropdown'"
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
          <el-date-picker
            v-else-if="getFilterType(column.prop) === 'date'"
            v-model="columnFilters[column.prop]"
            type="date"
            size="small"
            placeholder="Дата"
            clearable
            @change="handleFilterChange"
            @clear="handleFilterClear(column.prop)"
          />
          <el-input-number
            v-else-if="getFilterType(column.prop) === 'number'"
            v-model="columnFilters[column.prop]"
            size="small"
            placeholder="Число"
            controls-position="right"
            @change="handleFilterChange"
          />
        </div>
        
      </div>

      <!-- Action Buttons -->
      <div class="controls-row">
        <div class="action-buttons">
          <el-dropdown 
            v-if="showColumnControls" 
            @command="handleColumnVisibilityCommand"
            :teleported="true"
            :popper-options="{ strategy: 'fixed' }"
            :popper-class="'columns-dropdown-menu'"
            class="columns-dropdown"
          >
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
                      :model-value="isColumnVisible(column.prop)"
                      @update:model-value="(checked) => handleColumnToggle(column.prop, checked)"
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

          <el-dropdown 
            v-if="showExport" 
            @command="handleExportCommand"
            :teleported="true"
            :popper-options="{ strategy: 'fixed' }"
          >
            <el-button size="small">
              <el-icon><Download /></el-icon>
              Экспорт
              <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="json">JSON файл</el-dropdown-item>
                <el-dropdown-item command="excel">Excel файл</el-dropdown-item>
                <el-dropdown-item divided />
                <el-dropdown-item command="print">Печать</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>

          <el-button 
            v-if="showFilters && filterableColumns.length > 0"
            @click="toggleFilters"
            size="small"
            :type="filtersVisible ? 'primary' : 'default'"
            plain
          >
            <el-icon><Filter /></el-icon>
            {{ filtersVisible ? 'Скрыть фильтры' : 'Показать фильтры' }}
          </el-button>

          <el-button 
            v-if="hasActiveFilters" 
            size="small" 
            @click="clearAllFilters"
            class="clear-filters-btn"
          >
            <el-icon><Close /></el-icon>
            Очистить фильтры
          </el-button>
        </div>
        <div></div>
      </div>
    </div>

    
    <!-- Table with Virtual Scrolling for all datasets -->
    <!-- Renders only ~20-30 visible rows for instant performance with any number of rows -->
    <div
      ref="virtualTableContainerRef"
      class="virtual-table-container"
      :class="{ 'has-horizontal-overflow': hasHorizontalOverflow }"
      :style="{ '--horizontal-scroll-safe-padding': `${horizontalScrollSafePadding}px` }"
    >
      <!-- Resize Indicator -->
      <div 
        v-if="isResizing" 
        class="resize-indicator"
        :style="{ left: resizeIndicatorPosition + 'px' }"
      />

      <el-table-v2
        v-if="tableWidth > 0 && tableHeight > 0"
        ref="tableRef"
        :key="virtualTableKey"
        :columns="virtualColumns"
        :data="displayData"
        :width="virtualTableWidth"
        :height="tableHeight"
        :row-height="28"
        :header-height="38"
        :estimated-row-height="28"
        :fixed="true"
        row-key="id"
        :row-props="getRowProps"
        @column-resize="handleVirtualColumnResize"
      />
    </div>
    
  </div>
</template>

<style scoped>
.data-table-container {
  height: 100%;
  display: flex;
  flex-direction: column;
  overflow-x: hidden;
}

.table-controls {
  padding: 8px;
  background: #f8f9fa;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  flex-direction: column;
  gap: 8px;
  position: relative;
  overflow: visible;
}

.filter-controls {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  align-items: flex-start;
  padding: 8px 0;
  margin-bottom: 8px;
  --table-filter-width: 220px;
}

.filter-item {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 4px;
  width: var(--table-filter-width);
  min-width: var(--table-filter-width);
  flex: 0 0 var(--table-filter-width);
  max-width: var(--table-filter-width);
  overflow: hidden;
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
  min-width: 0;
  max-width: 100%;
}

:deep(.filter-item .el-select__wrapper),
:deep(.filter-item .el-input__wrapper) {
  width: 100%;
  min-width: 0;
}

:deep(.filter-item .el-select__selected-item),
:deep(.filter-item .el-select__input) {
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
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
  min-height: 32px;
  position: relative;
}

.controls-row .action-buttons {
  display: flex;
  gap: 8px;
  align-items: center;
  flex-wrap: nowrap;
}

.controls-row .clear-filters-btn {
  margin-left: 0;
}

.display-mode-selector {
  display: flex;
  align-items: center;
  gap: 8px;
}

.mode-label {
  font-size: 13px;
  font-weight: 500;
  color: #606266;
  white-space: nowrap;
}

.mode-hint {
  font-size: 12px;
  color: #909399;
  margin-left: 4px;
  white-space: nowrap;
}


.action-buttons {
  display: flex;
  gap: 8px;
  flex-wrap: nowrap;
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

/* Add scrolling to columns dropdown menu */
.columns-dropdown :deep(.el-dropdown-menu) {
  max-height: 400px !important;
  overflow-y: auto !important;
}

/* Target the popper container for teleported dropdowns */
.columns-dropdown :deep(.el-popper) {
  max-height: 400px !important;
  overflow-y: auto !important;
}

/* Global styles for columns dropdown using popper-class */
:global(.columns-dropdown-menu) {
  max-height: 400px !important;
  overflow-y: auto !important;
}

:global(.columns-dropdown-menu .el-dropdown-menu) {
  max-height: 400px !important;
  overflow-y: auto !important;
}

/* Ensure smooth scrolling for dropdown */
.columns-dropdown :deep(.el-dropdown-menu::-webkit-scrollbar),
.columns-dropdown :deep(.el-popper::-webkit-scrollbar),
:global(.columns-dropdown-menu::-webkit-scrollbar),
:global(.columns-dropdown-menu .el-dropdown-menu::-webkit-scrollbar) {
  width: 6px;
}

.columns-dropdown :deep(.el-dropdown-menu::-webkit-scrollbar-track),
.columns-dropdown :deep(.el-popper::-webkit-scrollbar-track),
:global(.columns-dropdown-menu::-webkit-scrollbar-track),
:global(.columns-dropdown-menu .el-dropdown-menu::-webkit-scrollbar-track) {
  background: #f1f1f1;
  border-radius: 3px;
}

.columns-dropdown :deep(.el-dropdown-menu::-webkit-scrollbar-thumb),
.columns-dropdown :deep(.el-popper::-webkit-scrollbar-thumb),
:global(.columns-dropdown-menu::-webkit-scrollbar-thumb),
:global(.columns-dropdown-menu .el-dropdown-menu::-webkit-scrollbar-thumb) {
  background: #c1c1c1;
  border-radius: 3px;
}

.columns-dropdown :deep(.el-dropdown-menu::-webkit-scrollbar-thumb:hover),
.columns-dropdown :deep(.el-popper::-webkit-scrollbar-thumb:hover),
:global(.columns-dropdown-menu::-webkit-scrollbar-thumb:hover),
:global(.columns-dropdown-menu .el-dropdown-menu::-webkit-scrollbar-thumb:hover) {
  background: #a8a8a8;
}

/* Table filter dropdown: fixed width with horizontal scroll for long values */
:global(.table-filter-dropdown) {
  width: var(--table-filter-dropdown-width, 220px) !important;
  min-width: var(--table-filter-dropdown-width, 220px) !important;
  max-width: var(--table-filter-dropdown-width, 220px) !important;
  box-sizing: border-box;
}

:global(.table-filter-dropdown .el-select-dropdown__wrap),
:global(.table-filter-dropdown .el-scrollbar__wrap) {
  overflow-x: auto;
}

:global(.table-filter-dropdown .el-select-dropdown__list) {
  display: inline-block;
  min-width: 100%;
  width: max-content;
}

:global(.table-filter-dropdown .el-select-dropdown__item) {
  white-space: nowrap;
}

/* Virtual table container - must have explicit height for el-table-v2 */
.virtual-table-container {
  flex: 1;
  height: 100%;
  width: 100%;
  position: relative;
  overflow-x: hidden;
  overflow-y: hidden;
  touch-action: pan-x pan-y;
  overscroll-behavior-x: contain;
}

/* Resize Indicator */
.resize-indicator {
  position: absolute;
  top: 0;
  bottom: 0;
  width: 1px;
  background-color: #ebeef5;
  z-index: 1000;
  pointer-events: none;
}

.resize-tooltip {
  position: absolute;
  top: 8px;
  right: 8px;
  background-color: #409eff;
  color: white;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: bold;
  white-space: nowrap;
  transform: translateX(100%);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
}

/* Virtual scrolling table styles */
:deep(.el-table-v2) {
  border: 1px solid #e4e7ed;
  height: 100% !important;
}

/* Keep horizontal swipe responsive on touch devices */
:deep(.el-table-v2 .el-vl__window) {
  touch-action: pan-x pan-y;
  -webkit-overflow-scrolling: touch;
}

/* Keep only horizontal scrollbar permanently visible when horizontal overflow exists */
.virtual-table-container.has-horizontal-overflow :deep(.el-table-v2__main .el-virtual-scrollbar.el-vl__horizontal) {
  opacity: 1 !important;
}

/* Reserve space so horizontal scrollbar never covers last visible row */
:deep(.el-table-v2__main .el-vl__window > div) {
  box-sizing: border-box;
  padding-bottom: var(--horizontal-scroll-safe-padding, 0px);
}

/* Virtual table resize handles */
.virtual-table-header {
  position: relative !important;
  padding-right: 8px !important;
  width: 100% !important;
  height: 100% !important;
  display: flex !important;
  align-items: center !important;
  justify-content: space-between !important;
}

.resize-handle {
  position: absolute !important;
  right: -4px !important;
  top: 0 !important;
  bottom: 0 !important;
  width: 8px !important;
  cursor: col-resize !important;
  background: transparent !important;
  z-index: 10 !important;
  transition: background-color 0.2s ease !important;
}

.resize-handle:hover {
  background-color: rgba(192, 196, 204, 0.5) !important;
}

.resize-handle:active {
  background-color: rgba(64, 158, 255, 0.7) !important;
}

/* Make sure header cells have proper positioning */
:deep(.el-table-v2__header-cell) {
  position: relative !important;
  overflow: visible !important;
}

/* Alternative resize handle using CSS pseudo-element */
:deep(.el-table-v2__header-cell::after) {
  content: '';
  position: absolute;
  right: 0;
  top: 0;
  bottom: 0;
  width: 1px;
  background-color: #ebeef5;
  cursor: col-resize;
  z-index: 5;
}

:deep(.el-table-v2__header-cell:hover::after) {
  background-color: #c0c4cc;
}

:deep(.el-table-v2__header-cell:active::after) {
  background-color: #a8a8a8;
}

:deep(.el-table-v2__header-row) {
  background-color: #f5f7fa;
  font-weight: bold;
}

:deep(.el-table-v2__row) {
  border-bottom: 1px solid #ebeef5;
  cursor: pointer;
}

/* Add vertical dividers for body cells */
:deep(.el-table-v2__row-cell::after) {
  content: '';
  position: absolute;
  right: 0;
  top: 0;
  bottom: 0;
  width: 1px;
  background-color: #ebeef5;
  z-index: 1;
}

/* Remove gaps between cells */
:deep(.el-table-v2__row-cell) {
  padding: 0 !important;
  border: none !important;
  background-color: transparent !important;
  position: relative !important;
}

/* Ensure virtual table cells don't wrap text */
:deep(.el-table-v2__row-cell > div) {
  white-space: nowrap !important;
  overflow: hidden !important;
  text-overflow: ellipsis !important;
}

/* Hover effect - apply to cell content divs */
:deep(.el-table-v2__row:hover .cell-selected) {
  background-color: #d9ecff !important;
}

:deep(.el-table-v2__row:hover div:not(.cell-selected)) {
  background-color: #f5f7fa !important;
}

/* Virtual table header styles */
.virtual-table-header {
  cursor: pointer;
  user-select: none;
  display: flex;
  align-items: center;
  gap: 4px;
}

.virtual-table-header:hover {
  color: #409eff;
}

.sort-indicator {
  font-weight: bold;
  color: #409eff;
}

/* Hide Element Plus built-in sort icon (we use custom sort indicator) */
:deep(.el-table-v2__sort-icon) {
  display: none !important;
}


/* Smooth transitions for virtual scroll */
:deep(.el-table-v2__row) {
  will-change: transform;
}

:deep(.el-table-v2) {
  /* Enable hardware acceleration */
  transform: translateZ(0);
  -webkit-transform: translateZ(0);
}
</style>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick, watch, h } from 'vue'
import { Download, ArrowDown, View, Check, Close, Refresh, Filter } from '@element-plus/icons-vue'
import { ElTableV2 } from 'element-plus'
import { 
  getColumnWidthWithFallback, 
  saveColumnWidth, 
  calculateDefaultWidth 
} from '../utils/columnWidthMemory'
import { 
  exportToCSV, 
  exportToExcel, 
  exportToJSON, 
  printTable 
} from '../utils/export'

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
  showClearSort: {
    type: Boolean,
    default: false
  },
  externalSort: {
    type: Object,
    default: null
  },
  viewId: {
    type: String,
    default: 'default'
  }
})

const emit = defineEmits([
  'selection-change',
  'row-click',
  'row-dblclick',
  'sort-change',
  'action',
  'export',
  'column-visibility-change',
  'column-resize',
  'filter-change',
  'clear-sort',
  'data-count'
])

const tableRef = ref()
const virtualTableContainerRef = ref()
const tableWidth = ref(0)
const tableHeight = ref(0)
const currentSort = ref({ prop: null, order: null, column: null })

// Column visibility state
const columnVisibility = ref({})

// Column filters state
const columnFilters = ref({})

// Filter visibility toggle
const filtersVisible = ref(false)

// Synchronized scrolling
const isScrolling = ref(false)

// Always use virtual scrolling for consistency and performance
const useVirtualScroll = computed(() => true)

// Key for virtual table - use dynamic key during resize for real-time updates
const virtualTableKey = ref('virtual-table-static')

const visibleColumns = computed(() => {
  // Include columnUpdateTrigger to force reactivity after resize
  const trigger = columnUpdateTrigger.value
  
  const result = props.columns
    .filter(column => columnVisibility.value[column.prop] !== false)
    .map(column => ({
      ...column,
      width: getColumnWidthWithFallback(props.viewId, column.prop, column.label, column.width || 150)
    }))
  
  return result
})

// Display data - show all filtered data

// Static cell styles for reuse (performance optimization)
const CELL_STYLE_BASE = {
  padding: '6px 8px',
  fontSize: '13px',
  cursor: 'pointer',
  height: '100%',
  display: 'flex',
  alignItems: 'center',
  width: '100%',
  boxSizing: 'border-box',
  margin: '0',
  marginLeft: '-1px',
  marginRight: '-1px',
  whiteSpace: 'nowrap',
  overflow: 'hidden',
  textOverflow: 'ellipsis'
}

const CELL_STYLE_NORMAL = Object.freeze({
  ...CELL_STYLE_BASE,
  backgroundColor: 'white'
})

const CELL_STYLE_SELECTED = Object.freeze({
  ...CELL_STYLE_BASE,
  backgroundColor: '#ecf5ff'
})

// Stable cell renderer factory - create once, reuse
const createCellRenderer = (column) => {
  return ({ rowData, rowIndex }) => {
    const value = rowData[column.prop]
    // O(1) lookup instead of O(n) with selectedRows.some()
    const selected = selectedRowsSet.value.has(rowData?.id)
    
    // Reuse static style objects instead of creating new ones
    const cellStyle = selected ? CELL_STYLE_SELECTED : CELL_STYLE_NORMAL
    
    let displayValue = value || ''
    if (column.formatter) {
      displayValue = column.formatter(rowData, column, value)
    }
    
    return h('div', { 
      style: cellStyle,
      onClick: (event) => handleVirtualCellClick(rowData, event),
      class: selected ? 'cell-selected' : '',
      onMousedown: (event) => event.stopPropagation()
    }, String(displayValue))
  }
}

// Stable header renderer factory
const createHeaderRenderer = (columnProp, columnTitle) => {
  return ({ column }) => {
    const isSorted = currentSort.value.prop === columnProp
    const sortOrder = isSorted ? currentSort.value.order : null
    
    return h('div', { 
      class: 'virtual-table-header',
      onClick: () => handleVirtualSort(columnProp),
      style: {
        position: 'relative',
        paddingRight: '8px',
        width: '100%',
        height: '100%',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'space-between'
      }
    }, [
      h('span', {
        style: {
          flex: 1,
          overflow: 'hidden',
          textOverflow: 'ellipsis',
          whiteSpace: 'nowrap'
        }
      }, columnTitle),
      isSorted && h('span', { 
        class: `sort-indicator ${sortOrder}`,
        style: {
          marginLeft: '4px'
        }
      }, 
        sortOrder === 'ascending' ? ' ↑' : ' ↓'
      ),
      // Add resize handle
      h('div', {
        class: 'resize-handle',
        onMousedown: (event) => {
          event.preventDefault()
          event.stopPropagation()
          handleMouseDown(event, columnProp)
        },
        style: {
          position: 'absolute',
          right: '-4px',
          top: '0',
          bottom: '0',
          width: '8px',
          cursor: 'col-resize',
          background: 'transparent',
          zIndex: 10
        }
      }, [
        h('span', {
          style: {
            position: 'absolute',
            left: '50%',
            top: '50%',
            width: '4px',
            height: '4px',
            borderRadius: '50%',
            background: '#a8abb2',
            transform: 'translate(-50%, -50%)',
            boxShadow: '0 0 0 1px rgba(255, 255, 255, 0.6)',
            pointerEvents: 'none'
          }
        })
      ])
    ])
  }
}

// Actions cell renderer factory
const createActionsCellRenderer = () => {
  return ({ rowData, rowIndex }) => {
    return h('div', {
      style: {
        padding: '4px 8px',
        display: 'flex',
        gap: '4px',
        alignItems: 'center',
        height: '100%',
        flexWrap: 'wrap'
      }
    }, props.actions.map(action => {
      return h('el-button', {
        key: action.key,
        type: action.type || 'default',
        size: action.size || 'small',
        disabled: action.disabled && action.disabled(rowData),
        onClick: (event) => {
          event.stopPropagation()
          handleAction(action.key, rowData, rowIndex)
        }
      }, action.label)
    }))
  }
}

// Convert columns to el-table-v2 format for virtual scrolling
// OPTIMIZED: Minimal recreation, stable function references
// DO NOT depend on selection - cellRenderer handles selection highlighting
const virtualColumns = computed(() => {
  // Include resizeCounter to force reactivity during resize
  const resizeTrigger = resizeCounter.value
  
  const columns = visibleColumns.value.map((column) => ({
    key: column.prop,  // Static key - don't change on selection
    dataKey: column.prop,
    title: column.label,
    width: column.width || 150,
    sortable: column.sortable !== false,
    cellRenderer: createCellRenderer(column),
    headerCellRenderer: createHeaderRenderer(column.prop, column.label),
    resizable: true // Enable resize for virtual table
  }))
  
  // Add actions column if actions are provided
  if (props.actions && props.actions.length > 0) {
    columns.push({
      key: 'actions',
      dataKey: 'actions',
      title: 'Действия',
      width: props.actionsWidth || 150,
      sortable: false,
      resizable: false,
      cellRenderer: createActionsCellRenderer(),
      headerCellRenderer: () => h('div', { 
        style: {
          padding: '0 8px',
          fontWeight: 'bold',
          display: 'flex',
          alignItems: 'center',
          height: '100%'
        }
      }, 'Действия')
    })
  }
  
  return columns
})

// Table viewport width matches container width;
// overflow is handled by ElTableV2 internal scrollbar.
const virtualTableWidth = computed(() => {
  return Math.max(tableWidth.value || 0, 0)
})

const HORIZONTAL_SCROLL_SAFE_PADDING = 10

const virtualTableTotalWidth = computed(() => {
  const cols = virtualColumns.value
  if (!Array.isArray(cols) || cols.length === 0) return 0
  return cols.reduce((acc, col) => acc + (Number(col?.width) || 0), 0)
})

const hasHorizontalOverflow = computed(() => {
  const viewportWidth = tableWidth.value || 0
  if (viewportWidth <= 0) return false
  return virtualTableTotalWidth.value > viewportWidth + 1
})

const horizontalScrollSafePadding = computed(() => {
  return hasHorizontalOverflow.value ? HORIZONTAL_SCROLL_SAFE_PADDING : 0
})

// Row props for virtual table
const getRowProps = ({ rowData, rowIndex }) => {
  // O(1) lookup instead of O(n)
  const selected = selectedRowsSet.value.has(rowData?.id)
  
  return {
    style: {
      cursor: 'pointer'
    },
    class: selected ? 'is-selected' : '',
    onClick: (event) => {
      // Only handle row click if no cell was clicked (cell handles its own clicks)
      // Cell clicks will stopPropagation, so this won't fire for cell clicks
      handleVirtualRowClick({ rowData, event })
    }
  }
}

// Calculate column width based on title length (kept for compatibility)
const calculateColumnWidth = (title) => {
  return calculateDefaultWidth(title, 150)
}

// Optimize filteredData with minimal recalculation
const filteredData = computed(() => {
  // If no filters/search/sort, return data as-is (no copy needed)
  const hasSearch = props.searchQuery && props.searchQuery.trim()
  const hasFilters = Object.keys(columnFilters.value).some(key => {
    const val = columnFilters.value[key]
    return val !== null && val !== undefined && val !== ''
  })
  const sortInfo = props.externalSort || currentSort.value
  const hasSort = sortInfo && sortInfo.prop && sortInfo.order
  
  if (!hasSearch && !hasFilters && !hasSort) {
    return props.data
  }
  
  let result = props.data
  
  // Apply search query
  if (hasSearch) {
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
  if (hasFilters) {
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
          } else if (filterType === 'date') {
            const cellKey = toDateKey(cellValue)
            const filterKey = toDateKey(filterValue)
            if (!filterKey) return true
            return cellKey === filterKey
          } else if (filterType === 'number') {
            return Number(cellValue) === Number(filterValue)
          }
          
          return true
        })
      }
    })
  }
  
  // Apply sorting - IMPORTANT: create copy only when sorting
  if (hasSort) {
    result = [...result].sort((a, b) => {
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

const hasActiveFilters = computed(() => {
  return Object.values(columnFilters.value).some(value => 
    value !== null && value !== undefined && value !== ''
  )
})

// Display data - show all filtered data
const displayData = computed(() => {
  return filteredData.value
})

// Emit visible (filtered) row count for parent footer
watch(displayData, (val) => {
  emit('data-count', Array.isArray(val) ? val.length : 0)
}, { immediate: true })

// Virtual table resize state
const isResizing = ref(false)
const resizingColumn = ref(null)
const startX = ref(0)
const startWidth = ref(0)
const resizeHandleElement = ref(null)
const resizeCounter = ref(0) // Used to force reactivity updates
const lastResizeTime = ref(0) // For throttling
const currentResizeWidth = ref(0) // Current width during resize
const resizeIndicatorPosition = ref(0) // Position of resize indicator
const columnUpdateTrigger = ref(0) // Forces visibleColumns to update
const virtualTableResizeObserver = ref(null)
const lastKnownWidths = ref(new Map())
const RESIZE_OBSERVER_WIDTH_EPSILON = 2

// Setup virtual table resize observer
const setupVirtualTableResizeObserver = () => {
  if (virtualTableResizeObserver.value) {
    if (virtualTableResizeObserver.value._globalMouseDownHandler) {
      document.removeEventListener('mousedown', virtualTableResizeObserver.value._globalMouseDownHandler, true)
    }
    virtualTableResizeObserver.value.disconnect()
  }
  
  nextTick(() => {
    const tableElement = tableRef.value?.$el
    if (!tableElement) {
      console.warn('Virtual table element not found for resize observer setup')
      return
    }
    
    // For el-table-v2, the header structure is different
    const headerContainer = tableElement.querySelector('.el-table-v2__header') || 
                           tableElement.querySelector('.el-virtual-scrollbar') ||
                           tableElement
    
    if (!headerContainer) {
      console.warn('Virtual table header container not found')
      return
    }
    
    // Find all header cells in the virtual table
    const headerCells = tableElement.querySelectorAll('.el-table-v2__header-cell') ||
                       tableElement.querySelectorAll('[data-v2-header]') ||
                       tableElement.querySelectorAll('.header-cell')
    
    if (!headerCells || headerCells.length === 0) {
      console.warn('No virtual table header cells found')
      return
    }
    
    // Create column map for virtual table
    const columnMap = new Map()
    
    headerCells.forEach((cell, index) => {
      if (visibleColumns.value[index]) {
        const columnProp = visibleColumns.value[index].prop
        lastKnownWidths.value.set(columnProp, cell.offsetWidth)
        columnMap.set(cell, columnProp)
        console.log('🔍 Virtual table column mapped:', { columnProp, width: cell.offsetWidth, index })
      }
    })
    
    // Setup ResizeObserver for virtual table headers
    virtualTableResizeObserver.value = new ResizeObserver((entries) => {
      entries.forEach((entry) => {
        const target = entry.target
        if (columnMap.has(target)) {
          const columnProp = columnMap.get(target)
          const currentWidth = Math.round(entry.contentRect.width)
          const lastWidth = lastKnownWidths.value.get(columnProp)
          
          if (currentWidth <= 0) {
            return
          }

          if (!lastWidth) {
            lastKnownWidths.value.set(columnProp, currentWidth)
            return
          }

          // Prevent width feedback loops: observer updates should not persist widths
          // because that re-triggers table layout, especially visible on large screens.
          if (Math.abs(currentWidth - lastWidth) <= RESIZE_OBSERVER_WIDTH_EPSILON) {
            return
          }

          lastKnownWidths.value.set(columnProp, currentWidth)
        }
      })
    })
    
    // Observe all header cells
    headerCells.forEach(cell => {
      virtualTableResizeObserver.value.observe(cell)
    })
    
    // Add global mouse event listener for resize handles
    const handleGlobalMouseDown = (event) => {
      // Check if mouse is over a resize handle
      const target = event.target
      const headerCell = target.closest('.el-table-v2__header-cell')
      
      if (headerCell && columnMap.has(headerCell)) {
        // Check if mouse is near the right edge (within 8px)
        const rect = headerCell.getBoundingClientRect()
        const distanceFromRight = rect.right - event.clientX
        
        if (distanceFromRight <= 4) {
          const columnProp = columnMap.get(headerCell)
          console.log('🖱️ Resize handle clicked for column:', columnProp)
          handleMouseDown(event, columnProp)
        }
      }
    }
    
    // Add the global listener
    document.addEventListener('mousedown', handleGlobalMouseDown, true)
    
    // Store the listener for cleanup
    virtualTableResizeObserver.value._globalMouseDownHandler = handleGlobalMouseDown
    
    console.log('🔍 Virtual table resize observer setup complete with', columnMap.size, 'columns')
  })
}

// Compute fixed virtual table size based on container
const updateTableSize = () => {
  if (!virtualTableContainerRef.value) return
  const container = virtualTableContainerRef.value
  const rect = container.getBoundingClientRect()
  // client* excludes scrollbar thickness, so rows are not hidden under horizontal scrollbar
  const availableWidth = container.clientWidth || rect.width
  const availableHeight = container.clientHeight || rect.height
  tableWidth.value = Math.max(0, Math.floor(availableWidth))
  tableHeight.value = Math.max(200, Math.floor(availableHeight))
}

// Custom resize handlers for virtual table
const handleMouseDown = (event, columnProp) => {
  // Prevent default drag behavior
  event.preventDefault()
  event.stopPropagation()
  
  isResizing.value = true
  resizingColumn.value = columnProp
  startX.value = event.clientX
  
  // Get current column width
  const column = virtualColumns.value.find(col => col.dataKey === columnProp || col.key === columnProp)
  startWidth.value = column ? column.width : 150
  
  // Add global mouse event listeners
  document.addEventListener('mousemove', handleMouseMove)
  document.addEventListener('mouseup', handleMouseUp)
  
  // Add cursor style to body
  document.body.style.cursor = 'col-resize'
  document.body.style.userSelect = 'none'
  
  console.log('🖱️ Started resizing column:', columnProp, 'at width:', startWidth.value)
}

const handleMouseMove = (event) => {
  if (!isResizing.value || !resizingColumn.value) return
  
  const deltaX = event.clientX - startX.value
  const newWidth = Math.max(80, startWidth.value + deltaX) // Minimum width of 80px
  
  // Update the column width in real-time
  const columnToUpdate = virtualColumns.value.find(col => col.dataKey === resizingColumn.value || col.key === resizingColumn.value)
  if (columnToUpdate) {
    columnToUpdate.width = newWidth
  }
  
  // Increment resize counter to force virtualColumns to recompute
  resizeCounter.value++
  
  // Update visual indicator
  currentResizeWidth.value = newWidth
  
  // Position the indicator at the current mouse position (where cursor appears)
  const containerRect = virtualTableContainerRef.value.getBoundingClientRect()
  resizeIndicatorPosition.value = event.clientX - containerRect.left
  
  console.log('🖱️ Resizing column:', resizingColumn.value, 'to width:', newWidth, 'indicator position:', resizeIndicatorPosition.value)
}

const handleMouseUp = (event) => {
  if (!isResizing.value || !resizingColumn.value) return
  
  const deltaX = event.clientX - startX.value
  const finalWidth = Math.max(80, startWidth.value + deltaX)
  
  // Save the final width
  saveColumnWidth(props.viewId, resizingColumn.value, finalWidth)
  
  // Update last known width
  lastKnownWidths.value.set(resizingColumn.value, finalWidth)
  
  // Emit resize event
  emit('column-resize', { prop: resizingColumn.value, newWidth: finalWidth, oldWidth: startWidth.value, viewId: props.viewId })
  
  console.log('🖱️ Finished resizing column:', resizingColumn.value, 'final width:', finalWidth)
  
  // Clean up visual state
  isResizing.value = false
  resizingColumn.value = null
  startX.value = 0
  startWidth.value = 0
  lastResizeTime.value = 0
  currentResizeWidth.value = 0
  resizeIndicatorPosition.value = 0
  
  // Force visibleColumns to update by incrementing the trigger
  columnUpdateTrigger.value++
  
  // Force table re-render to apply the new width
  virtualTableKey.value = `virtual-table-updated-${Date.now()}-${finalWidth}`

  // Recalculate available height because horizontal scrollbar visibility may change
  nextTick(() => {
    updateTableSize()
  })
  
  // Remove global event listeners
  document.removeEventListener('mousemove', handleMouseMove)
  document.removeEventListener('mouseup', handleMouseUp)
  
  // Reset cursor style
  document.body.style.cursor = ''
  document.body.style.userSelect = ''
  
  // After a short delay, reset to static key to prevent unnecessary re-renders
  setTimeout(() => {
    if (!isResizing.value) {
      virtualTableKey.value = 'virtual-table-static'
    }
  }, 100)
}

// Handle header width change
const handleHeaderWidthChange = (headerCell, columnProp) => {
  if (!columnProp) return
  
  const currentWidth = headerCell.offsetWidth
  const lastWidth = lastKnownWidths.value.get(columnProp)
  
  if (lastWidth && currentWidth !== lastWidth && currentWidth > 0) {
    console.log('📏 Column width changed:', { columnProp, lastWidth, currentWidth })
    
    // Save the new width
    saveColumnWidth(props.viewId, columnProp, currentWidth)
    
    // Update last known width
    lastKnownWidths.value.set(columnProp, currentWidth)
    
    // Emit event for parent component
    emit('column-resize', { prop: columnProp, newWidth: currentWidth, oldWidth: lastWidth, viewId: props.viewId })
  }
}

// Handle column resize for regular table (fallback)
const handleColumnResize = (event) => {
  console.log('🔧 Resize event received:', event)
  // This is now handled by the MutationObserver
}

// Handle column resize for virtual table
const handleVirtualColumnResize = (event) => {
  console.log('🔧 Virtual table column resize event:', event)
  
  // Extract column information from the resize event
  const { column, width } = event
  
  if (!column || !width) {
    console.warn('Invalid resize event data:', event)
    return
  }
  
  // Get column property from the column data
  const columnProp = column.dataKey || column.key || column.prop
  
  if (!columnProp) {
    console.warn('Could not determine column property from resize event:', event)
    return
  }
  
  // Save the new width
  const newWidth = Math.floor(width)
  saveColumnWidth(props.viewId, columnProp, newWidth)
  
  // Update the virtual columns to reflect the new width
  const columnToUpdate = virtualColumns.value.find(col => col.dataKey === columnProp || col.key === columnProp)
  if (columnToUpdate) {
    columnToUpdate.width = newWidth
  }
  
  // Emit event for parent component
  emit('column-resize', { prop: columnProp, newWidth, oldWidth: null, viewId: props.viewId })
  
  console.log('📏 Virtual table column resized:', { columnProp, newWidth })
}

// Handle sorting for virtual table
const handleVirtualSort = (prop) => {
  const currentProp = currentSort.value.prop
  const currentOrder = currentSort.value.order
  
  let newOrder = 'ascending'
  
  if (currentProp === prop) {
    // Same column - toggle order
    if (currentOrder === 'ascending') {
      newOrder = 'descending'
    } else if (currentOrder === 'descending') {
      newOrder = null // Clear sort
      currentSort.value = { prop: null, order: null, column: null }
      return
    }
  }
  
  currentSort.value = { prop, order: newOrder, column: null }
  emit('sort-change', { column: null, prop, order: newOrder })
}

// Handle cell click for virtual table (prevent event bubbling to avoid double handling)
const handleVirtualCellClick = (rowData, event) => {
  // Stop propagation to prevent row click handler from firing
  event.stopPropagation()
  event.preventDefault()
  
  const now = Date.now()
  const lastClickTime = lastVirtualClickTime.value
  const lastClickRow = lastVirtualClickRow.value
  
  // Check for double click first (within 400ms window)
  const isDoubleClick = lastClickTime && 
                        lastClickRow && 
                        isSameRow(lastClickRow, rowData) && 
                        (now - lastClickTime) < 400
  
  if (isDoubleClick) {
    // Double click detected
    if (props.selectable) {
      // Clear all first, then select the clicked row
      selectedRows.value = []
      toggleRowSelection(rowData, true)
    }
    
    emit('row-dblclick', rowData, null, event)
    
    // Reset click tracking
    lastVirtualClickTime.value = 0
    lastVirtualClickRow.value = null
  } else {
    // Single click - clear all selections first for single selection mode
    if (props.selectable) {
      selectedRows.value = []
      toggleRowSelection(rowData, true)
    }
    
    emit('row-click', rowData, null, event)
    
    // Track this click for potential double click
    lastVirtualClickTime.value = now
    lastVirtualClickRow.value = rowData
  }
}

// Handle row click for virtual table (fallback if cell click is not triggered)
const handleVirtualRowClick = ({ rowData, event }) => {
  // This is now a fallback handler in case cell click doesn't fire
  const now = Date.now()
  const lastClickTime = lastVirtualClickTime.value
  const lastClickRow = lastVirtualClickRow.value
  
  // Check for double click first (within 400ms window)
  const isDoubleClick = lastClickTime && 
                        lastClickRow && 
                        isSameRow(lastClickRow, rowData) && 
                        (now - lastClickTime) < 400
  
  if (isDoubleClick) {
    // Double click detected
    if (props.selectable) {
      // Clear all first, then select the clicked row
      selectedRows.value = []
      toggleRowSelection(rowData, true)
    }
    
    emit('row-dblclick', rowData, null, event)
    
    // Reset click tracking
    lastVirtualClickTime.value = 0
    lastVirtualClickRow.value = null
  } else {
    // Single click - clear all selections first for single selection mode
    if (props.selectable) {
      selectedRows.value = []
      toggleRowSelection(rowData, true)
    }
    
    emit('row-click', rowData, null, event)
    
    // Track this click for potential double click
    lastVirtualClickTime.value = now
    lastVirtualClickRow.value = rowData
  }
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
    // Force reactivity by creating a new object
    const newVisibility = {}
    props.columns.forEach(column => {
      newVisibility[column.prop] = true
    })
    columnVisibility.value = { ...columnVisibility.value, ...newVisibility }
    // Emit change event for parent component
    emit('column-visibility-change', { action: 'show-all' })
  } else if (command === 'hide-all') {
    // Force reactivity by creating a new object
    const newVisibility = {}
    props.columns.forEach(column => {
      newVisibility[column.prop] = false
    })
    columnVisibility.value = { ...columnVisibility.value, ...newVisibility }
    // Emit change event for parent component
    emit('column-visibility-change', { action: 'hide-all' })
  }
}

// Filter methods - with caching to avoid recalculation
const filterTypeCache = new Map()
const UNIQUE_SELECT_THRESHOLD = 100

const hasNonEmptyFilterValue = (value) => {
  if (value === null || value === undefined) return false
  if (typeof value === 'string') return value.trim() !== ''
  return true
}

const getUniqueValueCount = (prop, cap = UNIQUE_SELECT_THRESHOLD + 1) => {
  const unique = new Set()
  for (const row of props.data) {
    const value = row?.[prop]
    if (!hasNonEmptyFilterValue(value)) continue
    unique.add(value)
    if (unique.size >= cap) break
  }
  return unique.size
}

const isDateLikeValue = (value) => {
  if (value instanceof Date) {
    return !isNaN(value.getTime())
  }
  if (typeof value !== 'string') {
    return false
  }
  const v = value.trim()
  if (!v) return false
  // Avoid treating numeric identifiers (e.g. tab numbers like "001") as dates.
  if (/^\d+$/.test(v)) return false
  // Common date formats: YYYY-MM-DD, YYYY-MM-DDTHH:mm, DD.MM.YYYY, DD/MM/YYYY
  const isoLike = /^\d{4}-\d{2}-\d{2}/.test(v)
  const dotLike = /^\d{2}\.\d{2}\.\d{4}$/.test(v)
  const slashLike = /^\d{2}\/\d{2}\/\d{4}$/.test(v)
  if (isoLike || dotLike || slashLike) return true
  const parsed = Date.parse(v)
  return !isNaN(parsed)
}

const formatLocalDateKey = (date) => {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

const toDateKey = (value) => {
  if (value instanceof Date) {
    if (isNaN(value.getTime())) return ''
    return formatLocalDateKey(value)
  }
  if (typeof value === 'string') {
    const v = value.trim()
    if (!v) return ''
    if (/^\d{4}-\d{2}-\d{2}/.test(v)) {
      return v.slice(0, 10)
    }
    const dotMatch = v.match(/^(\d{2})\.(\d{2})\.(\d{4})$/)
    if (dotMatch) {
      return `${dotMatch[3]}-${dotMatch[2]}-${dotMatch[1]}`
    }
    const slashMatch = v.match(/^(\d{2})\/(\d{2})\/(\d{4})$/)
    if (slashMatch) {
      return `${slashMatch[3]}-${slashMatch[2]}-${slashMatch[1]}`
    }
    const parsed = new Date(v)
    if (!isNaN(parsed.getTime())) {
      return formatLocalDateKey(parsed)
    }
  }
  return ''
}

const getFilterType = (prop) => {
  // Use cache to avoid recalculating on every render
  if (filterTypeCache.has(prop)) {
    return filterTypeCache.get(prop)
  }
  
  // Auto-detect filter type based on data
  const sampleData = props.data.slice(0, 10)
  const values = sampleData.map(row => row[prop]).filter(hasNonEmptyFilterValue)
  
  const lowerProp = prop.toLowerCase()
  const isDateColumnName = lowerProp.includes('date') || lowerProp.includes('time') || lowerProp.includes('period')
  
  // Detect date columns by name or values
  if (isDateColumnName) {
    filterTypeCache.set(prop, 'date')
    return 'date'
  }
  
  const dateLikeCount = values.filter(v => isDateLikeValue(v)).length
  if (dateLikeCount > 0 && dateLikeCount === values.length) {
    filterTypeCache.set(prop, 'date')
    return 'date'
  }

  if (values.length === 0) {
    filterTypeCache.set(prop, 'text')
    return 'text'
  }

  // Decide filter type based on actual cardinality (capped) to avoid huge selects
  const uniqueCount = getUniqueValueCount(prop)

  let type
  if (uniqueCount > UNIQUE_SELECT_THRESHOLD) {
    type = 'text'
  } else {
    type = 'select'
  }
  
  filterTypeCache.set(prop, type)
  return type
}

// Cache for filter options to avoid recalculating on every render
const filterOptionsCache = new Map()

const getFilterOptions = (prop) => {
  // Use cache - only recalculate if data changes
  const cacheKey = `${prop}_${props.data.length}`
  if (filterOptionsCache.has(cacheKey)) {
    return filterOptionsCache.get(cacheKey)
  }
  
  const uniqueValues = [...new Set(props.data.map(row => row[prop]).filter(hasNonEmptyFilterValue))]
  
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
  
  const result = sortedValues.map(value => ({
    label: String(value),
    value: value
  }))
  
  // Cache the result
  filterOptionsCache.set(cacheKey, result)
  
  return result
}

const isIdColumn = (prop) => {
  if (!prop) return false
  const lower = String(prop).toLowerCase()
  return lower === 'id' || lower.endsWith('id')
}

const filterableColumns = computed(() => {
  return visibleColumns.value.filter((column) => {
    const prop = column?.prop
    if (!prop || isIdColumn(prop)) {
      return false
    }
    return getUniqueValueCount(prop, 1) > 0
  })
})

// Clear filter cache when data changes
watch(() => props.data, () => {
  filterOptionsCache.clear()
  filterTypeCache.clear()
})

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

const toggleFilters = () => {
  filtersVisible.value = !filtersVisible.value
}

// Custom selection methods
const selectedRows = ref([])

// Optimized Set for O(1) lookup instead of O(n) with .some()
const selectedRowsSet = computed(() => {
  return new Set(selectedRows.value.map(r => r?.id).filter(Boolean))
})

// For virtual table double click detection
const lastVirtualClickTime = ref(0)
const lastVirtualClickRow = ref(null)

// Helper to compare rows by ID (handles case when objects are recreated)
const isSameRow = (row1, row2) => {
  if (row1 === row2) return true
  if (!row1 || !row2) return false
  // Compare by id if available
  if (row1.id !== undefined && row2.id !== undefined) {
    return row1.id === row2.id
  }
  // Fallback to reference equality
  return row1 === row2
}

const isRowSelected = (row) => {
  return selectedRows.value.some(selectedRow => isSameRow(selectedRow, row))
}

const toggleRowSelection = (row, checked) => {
  if (checked) {
    // Single selection: clear all others and select only this row
    selectedRows.value = [row]
  } else {
    // Deselect the row
    selectedRows.value = selectedRows.value.filter(selectedRow => !isSameRow(selectedRow, row))
  }
  
  // Emit selection change
  emit('selection-change', selectedRows.value)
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
      exportToJSON(data, columns)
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

// Setup synchronized scrolling after component mounts
onMounted(async () => {
  await nextTick()
  updateTableSize()
  // Run a second measurement after first paint to account for scrollbar appearance
  requestAnimationFrame(() => {
    updateTableSize()
  })
  window.addEventListener('resize', updateTableSize)
  // Setup resize observer for virtual table
  setupVirtualTableResizeObserver()
})

// Clean up observer on unmount
onUnmounted(() => {
  if (virtualTableResizeObserver.value) {
    // Remove global mouse event listener if it exists
    if (virtualTableResizeObserver.value._globalMouseDownHandler) {
      document.removeEventListener('mousedown', virtualTableResizeObserver.value._globalMouseDownHandler, true)
    }
    virtualTableResizeObserver.value.disconnect()
    virtualTableResizeObserver.value = null
  }
  window.removeEventListener('resize', updateTableSize)
  
  // Clean up resize event listeners
  document.removeEventListener('mousemove', handleMouseMove)
  document.removeEventListener('mouseup', handleMouseUp)
  
  // Reset cursor style
  document.body.style.cursor = ''
  document.body.style.userSelect = ''
})

// Watch for table type changes (virtual vs regular)
watch(() => useVirtualScroll.value, (isVirtual) => {
  nextTick(() => {
    if (!isVirtual) {
      // Setup observer for regular table
      setupColumnWidthObserver()
      // Clean up virtual table observer
      if (virtualTableResizeObserver.value) {
        if (virtualTableResizeObserver.value._globalMouseDownHandler) {
          document.removeEventListener('mousedown', virtualTableResizeObserver.value._globalMouseDownHandler, true)
        }
        virtualTableResizeObserver.value.disconnect()
        virtualTableResizeObserver.value = null
      }
    } else {
      // Setup observer for virtual table
      setupVirtualTableResizeObserver()
      // Clean up regular table observers
      if (columnWidthObserver.value) {
        columnWidthObserver.value.disconnect()
        columnWidthObserver.value = null
      }
      if (columnResizeObserver.value) {
        columnResizeObserver.value.disconnect()
        columnResizeObserver.value = null
      }
    }
  })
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



const clearSorting = () => {
  currentSort.value = { prop: null, order: null, column: null }
  emit('clear-sort')
}

// Expose methods for parent component
defineExpose({
  clearSelection: () => {
    selectedRows.value = []
    if (tableRef.value?.setCurrentRow) {
      tableRef.value.setCurrentRow(null)
    }
    emit('selection-change', [])
  },
  toggleRowSelection: (row, selected) => {
    if (selected) {
      // For single selection mode, always clear first
      selectedRows.value = []
      emit('selection-change', [])
    }
    toggleRowSelection(row, selected)
    if (selected && tableRef.value?.setCurrentRow) {
      nextTick(() => {
        tableRef.value.setCurrentRow(row)
      })
    }
  },
  toggleAllSelection: () => {
    // Not implemented for single selection mode
  },
  setCurrentRow: (row) => {
    if (tableRef.value?.setCurrentRow) {
      tableRef.value.setCurrentRow(row)
    }
  },
  clearSort: () => tableRef.value?.clearSort(),
  clearFilter: (columnKey) => tableRef.value?.clearFilter(columnKey),
  doLayout: () => tableRef.value?.doLayout()
})
</script>

<style scoped>
</style>
