import { ref, reactive, computed } from 'vue'
import { generateColumns, getColumnSet, getColumnLabel } from '../constants/columnMapping'

export function useTable(options = {}) {
  const {
    defaultPageSize = 10,
    defaultSort = null,
    defaultFilters = {}
  } = options

  // State
  const loading = ref(false)
  const data = ref([])
  const total = ref(0)
  const currentPage = ref(1)
  const pageSize = ref(defaultPageSize)
  const sort = reactive(defaultSort || { prop: null, order: null })
  const filters = reactive({ ...defaultFilters })
  const selectedRows = ref([])

  // Computed
  const totalPages = computed(() => Math.ceil(total.value / pageSize.value))
  const hasData = computed(() => data.value.length > 0)
  const isEmpty = computed(() => !loading.value && data.value.length === 0)

  // Methods
  const setLoading = (value) => {
    loading.value = value
  }

  const setData = (newData, newTotal = null) => {
    data.value = newData
    if (newTotal !== null) {
      total.value = newTotal
    }
  }

  const addData = (newData) => {
    data.value.push(...newData)
  }

  const updateRow = (index, updatedRow) => {
    if (index >= 0 && index < data.value.length) {
      data.value[index] = { ...data.value[index], ...updatedRow }
    }
  }

  const removeRow = (index) => {
    if (index >= 0 && index < data.value.length) {
      data.value.splice(index, 1)
      total.value = Math.max(0, total.value - 1)
    }
  }

  const clearData = () => {
    data.value = []
    total.value = 0
    currentPage.value = 1
  }

  const setPage = (page) => {
    currentPage.value = page
  }

  const setPageSize = (size) => {
    pageSize.value = size
    currentPage.value = 1
  }

  const setSort = (newSort) => {
    Object.assign(sort, newSort)
  }

  const setFilters = (newFilters) => {
    Object.assign(filters, newFilters)
    currentPage.value = 1
  }

  const clearFilters = () => {
    Object.keys(filters).forEach(key => {
      if (Array.isArray(filters[key])) {
        filters[key] = []
      } else {
        filters[key] = ''
      }
    })
    currentPage.value = 1
  }

  const setSelectedRows = (rows) => {
    selectedRows.value = rows
  }

  const clearSelection = () => {
    selectedRows.value = []
  }

  const getSelectedIds = () => {
    return selectedRows.value.map(row => row.id).filter(Boolean)
  }

  const hasSelection = computed(() => selectedRows.value.length > 0)
  const isAllSelected = computed(() => 
    data.value.length > 0 && selectedRows.value.length === data.value.length
  )

  const toggleAllSelection = () => {
    if (isAllSelected.value) {
      clearSelection()
    } else {
      setSelectedRows([...data.value])
    }
  }

  const toggleRowSelection = (row) => {
    const index = selectedRows.value.findIndex(selected => selected.id === row.id)
    if (index > -1) {
      selectedRows.value.splice(index, 1)
    } else {
      selectedRows.value.push(row)
    }
  }

  // Pagination helpers
  const goToFirstPage = () => setPage(1)
  const goToLastPage = () => setPage(totalPages.value)
  const goToPrevPage = () => {
    if (currentPage.value > 1) {
      setPage(currentPage.value - 1)
    }
  }
  const goToNextPage = () => {
    if (currentPage.value < totalPages.value) {
      setPage(currentPage.value + 1)
    }
  }

  // Search helpers
  const searchInData = (query, fields = []) => {
    if (!query) return data.value
    
    const searchQuery = query.toLowerCase()
    return data.value.filter(row => {
      if (fields.length === 0) {
        // Search in all string fields
        return Object.values(row).some(value => 
          typeof value === 'string' && value.toLowerCase().includes(searchQuery)
        )
      } else {
        // Search in specific fields
        return fields.some(field => {
          const value = row[field]
          return typeof value === 'string' && value.toLowerCase().includes(searchQuery)
        })
      }
    })
  }

  // Export helpers
  const getVisibleData = () => {
    const start = (currentPage.value - 1) * pageSize.value
    const end = start + pageSize.value
    return data.value.slice(start, end)
  }

  const getExportData = () => {
    return data.value
  }

  // Column generation helpers
  const generateColumnsForView = (viewName, customOptions = {}) => {
    const fieldNames = getColumnSet(viewName)
    const baseOptions = {
      showOverflowTooltip: true,
      sortable: true,
      resizable: true,
      ...customOptions
    }
    return generateColumns(fieldNames, baseOptions)
  }

  const getColumnLabelForField = (fieldName) => {
    return getColumnLabel(fieldName)
  }

  // Enhanced sorting
  const sortData = (data, sortProp, sortOrder) => {
    if (!sortProp) return data
    
    return [...data].sort((a, b) => {
      let aVal = a[sortProp]
      let bVal = b[sortProp]
      
      // Handle null/undefined values
      if (aVal == null) aVal = ''
      if (bVal == null) bVal = ''
      
      // Convert to string for comparison if needed
      if (typeof aVal === 'string') aVal = aVal.toLowerCase()
      if (typeof bVal === 'string') bVal = bVal.toLowerCase()
      
      if (sortOrder === 'ascending') {
        return aVal > bVal ? 1 : aVal < bVal ? -1 : 0
      } else {
        return aVal < bVal ? 1 : aVal > bVal ? -1 : 0
      }
    })
  }

  // Enhanced filtering
  const filterData = (data, filters) => {
    return data.filter(row => {
      return Object.entries(filters).every(([key, value]) => {
        if (!value || value.length === 0) return true
        
        const rowValue = row[key]
        if (Array.isArray(value)) {
          return value.includes(rowValue)
        }
        return rowValue === value
      })
    })
  }

  return {
    // State
    loading,
    data,
    total,
    currentPage,
    pageSize,
    sort,
    filters,
    selectedRows,
    
    // Computed
    totalPages,
    hasData,
    isEmpty,
    hasSelection,
    isAllSelected,
    
    // Methods
    setLoading,
    setData,
    addData,
    updateRow,
    removeRow,
    clearData,
    setPage,
    setPageSize,
    setSort,
    setFilters,
    clearFilters,
    setSelectedRows,
    clearSelection,
    getSelectedIds,
    toggleAllSelection,
    toggleRowSelection,
    
    // Pagination
    goToFirstPage,
    goToLastPage,
    goToPrevPage,
    goToNextPage,
    
    // Search
    searchInData,
    
    // Export
    getVisibleData,
    getExportData,
    
    // Column helpers
    generateColumnsForView,
    getColumnLabelForField,
    
    // Enhanced functionality
    sortData,
    filterData
  }
}
