<template>
  <div class="data-table-container">
    <!-- Table Controls -->
    <div v-if="showExport || showColumnControls" class="table-controls">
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
      @selection-change="handleSelectionChange"
      @row-click="handleRowClick"
      @sort-change="handleSortChange"
    >
      <!-- Selection Column -->
      <el-table-column
        v-if="selectable"
        type="selection" 
        width="55" 
        fixed="left"
      />
      
      <el-table-column
        v-for="column in visibleColumns"
        :key="column.prop"
        :prop="column.prop"
        :label="column.label"
        :width="column.width"
        :min-width="column.minWidth"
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
    <div v-if="pagination" class="pagination-container">
      <el-pagination
        :current-page="currentPage"
        :page-sizes="pageSizes"
        :page-size="pageSize"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
  </div>
</template>

<style scoped>
.data-table-container {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.table-controls {
  padding: 8px;
  background: #f8f9fa;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}

.pagination-container {
  padding: 16px;
  display: flex;
  justify-content: center;
  border-top: 1px solid #e4e7ed;
  background: white;
}

:deep(.el-table) {
  flex: 1;
}

:deep(.el-table__header) {
  background-color: #fafafa;
}

:deep(.el-table__header th) {
  background-color: #fafafa;
  color: #606266;
  font-weight: 600;
}

.action-buttons {
  display: flex;
  gap: 4px;
  flex-wrap: wrap;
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
</style>

<script setup>
import { ref, computed } from 'vue'
import { Download, ArrowDown, View, Check, Close } from '@element-plus/icons-vue'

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
  pagination: {
    type: Boolean,
    default: true
  },
  currentPage: {
    type: Number,
    default: 1
  },
  pageSize: {
    type: Number,
    default: 20
  },
  total: {
    type: Number,
    default: 0
  },
  pageSizes: {
    type: Array,
    default: () => [10, 20, 50, 100]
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
  }
})

const emit = defineEmits([
  'selection-change',
  'row-click',
  'sort-change',
  'action',
  'page-change',
  'size-change',
  'export',
  'column-visibility-change'
])

const tableRef = ref()
const currentSort = ref(null)

// Column visibility state
const columnVisibility = ref({})

const visibleColumns = computed(() => {
  return props.columns.filter(column => columnVisibility.value[column.prop] !== false)
})

const filteredData = computed(() => {
  let result = [...props.data]
  
  // Apply sorting
  if (currentSort.value && currentSort.value.prop && currentSort.value.order) {
    result = result.sort((a, b) => {
      const aVal = a[currentSort.value.prop] || ''
      const bVal = b[currentSort.value.prop] || ''
      
      let comparison = 0
      if (aVal > bVal) comparison = 1
      if (aVal < bVal) comparison = -1
      
      return currentSort.value.order === 'ascending' ? comparison : -comparison
    })
  }
  
  return result
})

const headerCellStyle = computed(() => ({
  backgroundColor: '#f5f7fa',
  color: '#606266',
  fontWeight: 'bold'
}))

const handleSelectionChange = (selection) => {
  emit('selection-change', selection)
}

const handleRowClick = (row, column, event) => {
  emit('row-click', row, column, event)
}

const handleSortChange = ({ column, prop, order }) => {
  currentSort.value = { prop, order, column }
  emit('sort-change', { column, prop, order })
}

const handleAction = (actionKey, row, index) => {
  emit('action', actionKey, row, index)
}

const handleSizeChange = (size) => {
  emit('size-change', size)
}

const handleCurrentChange = (page) => {
  emit('page-change', page)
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