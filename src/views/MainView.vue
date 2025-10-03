<template>
  <div class="main-container">
    <!-- Header with Menu and Toolbar -->
    <div class="header">
      <!-- Menu Bar -->
      <el-menu mode="horizontal" class="menu-bar">
        <el-sub-menu index="file">
          <template #title>Файл</template>
          <el-menu-item index="file-exit" @click="handleMenuAction('exit')">
            Выйти
          </el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="service" disabled>
          <template #title>Сервис</template>
          <el-menu-item
              v-if="userRole === 'admin'"
              index="service-calendar"
              disabled
              @click="handleMenuAction('calendar')"
          >
            Календарь
          </el-menu-item>
          <el-menu-item
              v-if="userRole === 'admin'"
              index="service-access"
              disabled
              @click="handleMenuAction('access')"
          >
            Права доступа
          </el-menu-item>
          <el-menu-item disabled>Импорт обменного файла (.xls)</el-menu-item>
          <el-menu-item disabled>Импорт листов ежемесячной отчетности (.xls)</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="settings" disabled>
          <template #title>Настройки</template>
          <el-menu-item index="settings-password" disabled @click="handleMenuAction('changePassword')">
            Изменить пароль
          </el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="help" disabled>
          <template #title>Справка</template>
          <el-menu-item index="help-about" disabled @click="handleMenuAction('about')">
            О программе
          </el-menu-item>
          <el-menu-item index="help-help" disabled @click="handleMenuAction('help')">
            Вызов справки
          </el-menu-item>
          <el-menu-item index="help-whatsnew" disabled @click="handleMenuAction('whatsnew')">
            Что нового
          </el-menu-item>
        </el-sub-menu>
      </el-menu>

      <!-- Toolbar -->
      <div class="toolbar">
        <el-button
            v-if="canCreate('task')"
            type="primary"
            @click="handleCreateAction('createTask')"
        >
          Создать задачу
        </el-button>

        <el-button
            disabled
            @click="handleButtonAction('delete')"
        >
          <el-icon>
            <Delete/>
          </el-icon>
        </el-button>

        <el-button
            disabled
            @click="handleButtonAction('view')"
        >
          Вид
        </el-button>

        <el-button
            :disabled="!selectedItem"
            @click="handleButtonAction('edit')"
        >
          <el-icon>
            <Edit/>
          </el-icon>
        </el-button>

        <el-button
            disabled
            @click="handleButtonAction('clone')"
        >
          <el-icon>
            <CopyDocument/>
          </el-icon>
        </el-button>

        <el-button 
          disabled
          @click="handleButtonAction('assign')"
        >
          Связи объекта
        </el-button>

        <el-button disabled>
          Отчеты
          <el-icon>
            <ArrowDown/>
          </el-icon>
        </el-button>

        <el-divider direction="vertical"/>

        <div v-if="showSearchField" class="search-container">
          <span class="search-label">Поиск в таблице:</span>
          <el-input
              v-model="appStore.searchQuery"
              placeholder="Введите значение"
              style="width: 230px"
              clearable
              @input="handleSearch"
              @clear="handleSearchClear"
          />
        </div>
        

      </div>
    </div>

    <!-- Main Content -->
    <div class="content">
      <!-- Sidebar with Tree -->
      <div class="sidebar">
        <el-tree
            ref="treeRef"
            :data="treeData"
            :props="treeProps"
            node-key="id"
            :default-expanded-keys="expandedKeys"
            :expand-on-click-node="false"
            @node-click="handleTreeNodeClick"
            class="navigation-tree"
        />
      </div>

      <!-- Main Content Area -->
      <div v-if="!showEditDialog" class="main-content">
        <!-- Filters Toolbar -->
        <!--        <div class="filters-toolbar" v-if="showFilters">
                  <div class="filter-container">
                    <el-button @click="clearFilters">
                      Очистить
                    </el-button>

                    <el-divider direction="vertical" />

                    <span class="filter-label">Смена статуса</span>
                    <el-select
                      v-model="statusChange"
                      placeholder="Выбор"
                      style="width: 100px"
                    />

                    <el-button @click="changeStatus">
                      изменить
                    </el-button>

                    <el-button
                      :disabled="!hasChanges"
                      @click="saveChanges"
                    >
                      Сохранить
                    </el-button>

                    <el-button
                      :disabled="!hasChanges"
                      @click="cancelChanges"
                    >
                      Сбросить
                    </el-button>

                    <el-button
                      :disabled="!selectedItem"
                      @click="handleButtonAction('plan')"
                    >
                      План
                    </el-button>

                    <div class="toggle-container">
                      <span class="filter-label">Назначенные мне</span>
                      <el-switch v-model="appStore.assignedToCurrentUser" />
                    </div>

                    <div class="toggle-container">
                      <span class="filter-label">Детали</span>
                      <el-switch v-model="appStore.showDetails" />
                    </div>
                  </div>
                </div>-->

        <!-- Data Table -->
        <div class="data-table">
          <!-- Loading State -->
          <div v-if="isLoading" class="loading-state">
            <el-skeleton :rows="8" animated/>
            <div class="loading-text">Загрузка данных...</div>
          </div>

          <!-- Error State -->
          <div v-else-if="error" class="error-state">
            <el-alert
                title="Ошибка загрузки данных"
                :description="error.response?.data?.message || error.message || 'Неизвестная ошибка'"
                type="error"
                show-icon
                :closable="false"
            />
            <el-button @click="loadDataForView(appStore.currentView)" style="margin-top: 16px">
              Попробовать снова
            </el-button>
          </div>

          <!-- Empty State -->
          <div v-else-if="tableData.length === 0" class="empty-state">
            <el-empty
                :description="isParentNode(appStore.currentView) && appStore.currentView !== 'myTasks'
                ? 'Выберите конкретный раздел для просмотра данных' 
                : 'Данные не найдены'"
            />
          </div>

          <!-- Data Table -->
          <DataTable
              v-else
              ref="tableRef"
              :data="tableData"
              :columns="tableColumns"
              :loading="false"
              :selectable="true"
              :show-column-controls="true"
              :show-filters="true"
              :search-query="appStore.searchQuery"
              :show-clear-sort="false"
              height="100%"
              stripe
              @selection-change="handleSelectionChange"
              @row-click="handleRowClick"
              @row-dblclick="handleRowDoubleClick"
              @sort-change="handleSortChange"
              @column-resize="handleColumnResize"
              @column-visibility-change="handleColumnVisibilityChange"
              @export="handleTableExport"
          />
        </div>
      </div>
    </div>

    <!-- Footer -->
    <div class="footer">
      <span>Количество записей: {{ tableData.length }}</span>
    </div>

    <!-- Edit Views - Full Page (Task Only) -->
    <div v-if="showEditDialog" class="edit-view-container">
      <TaskView 
        v-if="editDialogComponent === 'TaskEditView'"
        :is-edit-mode="true"
        :selected-record="selectedEditRecord"
        @close="handleEditDialogClose"
      />
    </div>
    
  </div>
</template>

<script setup>
import {ref, reactive, computed, onMounted, onUnmounted, watch, nextTick, markRaw} from 'vue'
import {useRouter} from 'vue-router'
import {ElMessage} from 'element-plus'
import {
  ArrowDown,
  Delete,
  Edit,
  CopyDocument,
  Refresh
} from '@element-plus/icons-vue'
import {useAuthStore} from '../stores/auth'
import {useAppStore} from '../stores/app'
import {mapStatusToBackend, VALID_BACKEND_STATUSES, SORT_DIRECTIONS} from '../constants'
import {
  contractAPI,
  requestAPI,
  techActAPI,
  projectAPI,
  taskAPI,
  customerAPI,
  employeeAPI,
  siteAPI,
  timeSheetAPI
} from '../api'
import taskCacheService from '../services/taskCacheService'
import {generateColumns, getColumnSet} from '../constants/columnMapping'
import DataTable from '../components/DataTable.vue'

// Only Task editing is supported
import TaskView from './TaskView.vue'


const router = useRouter()
const authStore = useAuthStore()
const appStore = useAppStore()

// Refs
const treeRef = ref()
const tableRef = ref()

// State
const isLoading = ref(false)
const isRefreshing = ref(false)
const selectedItem = ref(null)
const statusChange = ref('')
const hasChanges = ref(false)
const error = ref(null)


// Edit dialogs
const showEditDialog = ref(false)
const editDialogComponent = ref('')
const selectedEditRecord = ref({})

// Flag to prevent selection change during restoration
const isRestoringSelection = ref(false)


// Computed
const userRole = computed(() => authStore.user?.role || 'user')
const showFilters = computed(() => {
  const currentView = appStore.currentView
  const taskNodes = ['myTasks', 'inWork', 'done', 'reviewed', 'approved', 'pending']
  return taskNodes.includes(currentView)
})
const showSearchField = computed(() => {
  return tableData.value.length > 0 || isLoading.value
})
const isParentNode = computed(() => (nodeId) => !isLeafNode(nodeId))

// Tree data
const treeData = ref([
  {
    id: 'management',
    label: 'Менеджмент',
    children: [
      {id: 'contracts', label: 'Контракты'},
      {id: 'requests', label: 'Заявки'},
      {id: 'techActs', label: 'ТехАкты'},
      {id: 'myProjects', label: 'Мои проекты'}
    ]
  },
  {
    id: 'myTasks',
    label: 'Мои задачи',
    children: [
      {id: 'inWork', label: 'В работе'},
      {id: 'done', label: 'Выполнено'},
      {id: 'reviewed', label: 'Проверено'},
      {id: 'approved', label: 'Утверждено'},
      {id: 'pending', label: 'В ожидании'}
    ]
  },
  {
    id: 'references',
    label: 'Справочники',
    children: [
      {id: 'employees', label: 'Сотрудники'},
      {id: 'customers', label: 'Заказчики'},
      {id: 'sites', label: 'Площадки'}
    ]
  },
  {id: 'timeSheet', label: 'Табель'}
])

const treeProps = {
  children: 'children',
  label: 'label'
}

const expandedKeys = ref(['management', 'myTasks', 'references', 'contracts', 'requests', 'techActs', 'myProjects', 'inWork', 'done', 'reviewed', 'approved', 'pending', 'employees', 'customers', 'sites'])

// Table data
const tableData = ref([])
const tableColumns = ref([])

// Cache generated columns to avoid regeneration
const columnCache = ref(new Map())


// Request deduplication
const activeRequests = ref(new Map())
const requestTimeouts = ref(new Map())

// Request deduplication helpers
const generateRequestKey = (viewId, params) => {
  return `${viewId}_${JSON.stringify(params)}`
}

const isRequestActive = (requestKey) => {
  return activeRequests.value.has(requestKey)
}

const setActiveRequest = (requestKey, promise) => {
  activeRequests.value.set(requestKey, promise)
}

const clearActiveRequest = (requestKey) => {
  activeRequests.value.delete(requestKey)
}

const getActiveRequest = (requestKey) => {
  return activeRequests.value.get(requestKey)
}

const debounceRequest = (requestKey, delay = 300) => {
  // Clear existing timeout
  if (requestTimeouts.value.has(requestKey)) {
    clearTimeout(requestTimeouts.value.get(requestKey))
  }
  
  // Set new timeout
  const timeoutId = setTimeout(() => {
    requestTimeouts.value.delete(requestKey)
  }, delay)
  
  requestTimeouts.value.set(requestKey, timeoutId)
  return timeoutId
}

// Helper function to check if view is a task view
const isTaskView = (viewId) => {
  return ['myTasks', 'inWork', 'done', 'reviewed', 'approved', 'pending'].includes(viewId)
}


// Edit dialog functions - Only tasks can be edited
const openEditDialog = (viewId) => {
  // Only allow editing for task views
  if (isTaskView(viewId)) {
    editDialogComponent.value = 'TaskEditView'
    selectedEditRecord.value = selectedItem.value
    showEditDialog.value = true
  }
}

const getEditDialogTitle = () => {
  return 'задачи'
}

const handleEditDialogClose = () => {
  showEditDialog.value = false
  editDialogComponent.value = ''
  selectedEditRecord.value = {}
  
  // The table will be re-rendered when showEditDialog becomes false
  // We'll restore selection after the table is visible again
  if (selectedItem.value) {
    // Use a longer timeout to ensure the table is fully rendered
    setTimeout(() => {
      restoreTableSelection()
    }, 200)
  }
}

const restoreTableSelection = () => {
  if (selectedItem.value && tableRef.value && tableData.value.length > 0) {
    // Find the row in current table data by ID
    const rowToSelect = tableData.value.find(row => row.id === selectedItem.value.id)
    
    if (!rowToSelect) {
      return
    }
    
    // Set flag to prevent selection change events during restoration
    isRestoringSelection.value = true
    
    // Set current row for highlighting (no manual selection needed)
    setTimeout(() => {
      if (tableRef.value?.setCurrentRow) {
        tableRef.value.setCurrentRow(rowToSelect)
      }
      
      // Emit selection change to sync internal state
      if (tableRef.value?.toggleRowSelection) {
        tableRef.value.toggleRowSelection(rowToSelect, true)
      }
      
      // Update selectedItem to the new row object
      selectedItem.value = rowToSelect
      
      // Clear the restoration flag after a short delay
      setTimeout(() => {
        isRestoringSelection.value = false
      }, 100)
    }, 50)
  } else {
    // If tableRef is still not available, try again after a short delay
    if (selectedItem.value && !tableRef.value) {
      setTimeout(() => {
        restoreTableSelection()
      }, 100)
    }
  }
}

// Methods
const canCreate = (type) => {
  const permissions = {
    contract: ['admin', 'manager'],
    request: ['admin', 'manager'],
    techAct: ['admin', 'manager'],
    project: ['admin', 'manager'],
    task: ['admin', 'manager', 'user'],
    customer: ['admin'],
    employee: ['admin'],
    site: ['admin'],
    user: ['admin']
  }
  return permissions[type]?.includes(userRole.value) || false
}


const handleMenuAction = async (action) => {
  switch (action) {
    case 'exit':
      await authStore.logout()
      router.push('/login')
      break
    case 'calendar':
      // ElMessage.info('Функция календаря в разработке')
      break
    case 'access':
      // ElMessage.info('Функция прав доступа в разработке')
      break
    case 'changePassword':
      // ElMessage.info('Функция смены пароля в разработке')
      break
    case 'about':
      // ElMessage.info('АСУ ПД v2.3.1 - Система управления проектами')
      break
    case 'help':
      // ElMessage.info('Справка в разработке')
      break
    case 'whatsnew':
      // ElMessage.info('Что нового в разработке')
      break
  }
}

const handleCreateAction = (command) => {
  if (command === 'createTask') {
    router.push('/task')
  }
}

const handleButtonAction = (action) => {
  if (!selectedItem.value) return

  switch (action) {
    case 'delete':
      break
    case 'view':
      break
    case 'edit':
      // Only allow editing for tasks
      openEditDialog(appStore.currentView)
      break
    case 'clone':
      break
    case 'assign':
      break
    case 'plan':
      break
  }
}

const handleRefresh = async () => {
  try {
    isRefreshing.value = true
    
    // Get current user ID
    const currentUserId = authStore.user?.userLogin || authStore.user?.username || authStore.user?.id || 'guest'
    
    // Force refresh cache (clears cache and reloads all data)
    await taskCacheService.forceRefresh(currentUserId)
    
    // Reload current view
    await loadDataForView(appStore.currentView)
    
    // ElMessage.success('Данные успешно обновлены')
  } catch (error) {
    console.error('Error refreshing data:', error)
    // ElMessage.error('Ошибка при обновлении данных')
  } finally {
    isRefreshing.value = false
  }
}


// Debounce search to prevent API spam on every keystroke
let searchDebounceTimer = null
const handleSearch = () => {
  // Clear previous timer
  if (searchDebounceTimer) {
    clearTimeout(searchDebounceTimer)
  }
  
  // Set new timer - only fire after 300ms of no typing
  searchDebounceTimer = setTimeout(() => {
    loadDataForView(appStore.currentView)
  }, 300)
}

const handleSearchClear = () => {
  // Очищаем поисковый запрос и перезагружаем данные
  appStore.searchQuery = ''
  loadDataForView(appStore.currentView)
}

const handleTreeNodeClick = (data) => {
  // Обновляем текущий вид в store
  appStore.setCurrentView(data.id)

  // Очищаем выбранный элемент при смене вида
  selectedItem.value = null
  
  // Очищаем выбор в таблице
  if (tableRef.value?.clearSelection) {
    tableRef.value.clearSelection()
  }

  // Очищаем таблицу и показываем loading
  tableData.value = []
  tableColumns.value = []
  error.value = null

  // Загружаем данные для выбранного узла
  loadDataForView(data.id)
}

const handleSelectionChange = (selection) => {
  // Ignore selection changes during restoration
  if (isRestoringSelection.value) {
    return
  }
  
  // Single selection - DataTable already handles this
  selectedItem.value = selection.length > 0 ? selection[0] : null
}

const handleRowClick = (row) => {
  // Update the selected item - DataTable handles visual highlighting
  selectedItem.value = row
}

const handleRowDoubleClick = (row) => {
  // Update the selected item - DataTable handles visual highlighting
  selectedItem.value = row
  
  // Double click no longer opens edit dialog
  // Use the Edit button in toolbar instead
}

const handleSortChange = ({column, prop, order}) => {
  // Sorting is now handled locally by DataTable component
  // No need to reload data from server
}


const handleColumnResize = ({prop, newWidth, oldWidth}) => {
  // Save column width preferences to localStorage
  const savedWidths = JSON.parse(localStorage.getItem('columnWidths') || '{}')
  savedWidths[prop] = newWidth
  localStorage.setItem('columnWidths', JSON.stringify(savedWidths))
}

const handleColumnVisibilityChange = ({prop, visible}) => {
  // Save column visibility preferences to localStorage
  const savedVisibility = JSON.parse(localStorage.getItem('columnVisibility') || '{}')
  savedVisibility[prop] = visible
  localStorage.setItem('columnVisibility', JSON.stringify(savedVisibility))
}

const handleTableExport = ({data, columns}) => {
  // Export functionality is handled by the DataTable component
}

const applyFilters = () => {
  loadDataForView(appStore.currentView)
}

const clearFilters = () => {
  appStore.clearFilters()
  loadDataForView(appStore.currentView)
}

const changeStatus = () => {
  if (!selectedItem.value || !statusChange.value) return
  ElMessage.success('Статус изменен')
  hasChanges.value = true
}

const saveChanges = () => {
  ElMessage.success('Изменения сохранены')
  hasChanges.value = false
}

const cancelChanges = () => {
  ElMessage.info('Изменения отменены')
  hasChanges.value = false
}

const handleExport = () => {
  ElMessage.info('Функция экспорта в разработке')
}

const loadDataForView = async (viewId) => {
  // Generate request key for deduplication
  const params = {
    ...appStore.filters,
    search: appStore.searchQuery
  }
  const requestKey = generateRequestKey(viewId, params)
  
  // Check if request is already active
  if (isRequestActive(requestKey)) {
    try {
      const existingResponse = await getActiveRequest(requestKey)
      // Use the existing response
      tableData.value = existingResponse.data.data || existingResponse.data || []
      tableColumns.value = generateColumnsForView(viewId)
      return
    } catch (err) {
      // Continue with new request if existing one failed
    }
  }

  // Debounce rapid requests
  debounceRequest(requestKey, 300)

  isLoading.value = true
  error.value = null

  try {
    // Проверяем, является ли узел родительским (не имеет дочерних элементов в treeData)
    const isParentNode = !isLeafNode(viewId)

    if (isParentNode && viewId !== 'myTasks') {
      // Для родительских узлов (кроме "Мои задачи") ничего не загружаем
      tableData.value = []
      tableColumns.value = []
      isLoading.value = false
      return
    }

    // Task-related views - use smart caching with delta sync
    const taskViews = ['myTasks', 'inWork', 'done', 'reviewed', 'approved', 'pending']
    
    if (taskViews.includes(viewId)) {
      // Map view to status filter
      const statusMap = {
        'myTasks': null,      // All tasks
        'inWork': 'in_work',
        'done': 'done',
        'reviewed': 'reviewed',
        'approved': 'approved',
        'pending': 'pending'
      }
      
      const statusFilter = statusMap[viewId]
      
      // Get current user ID for cache separation
      const currentUserId = authStore.user?.userLogin || authStore.user?.username || authStore.user?.id || 'guest'
      
      // Use cache service for tasks (returns immediately with cached data)
      // Each user has separate cache in IndexedDB
      const tasks = await taskCacheService.syncTasks(currentUserId, statusFilter)
      
      // CRITICAL: Use markRaw to prevent deep reactivity for 7770 objects
      // This prevents Vue from creating Proxy for each task (huge performance gain!)
      const nonReactiveTasks = tasks?.map(task => markRaw(task)) || []
      tableData.value = nonReactiveTasks
      
    } else {
      // Non-task views - use regular API calls
      let response
      let apiCallPromise
      
      switch (viewId) {
        case 'contracts':
          apiCallPromise = contractAPI.getContracts(params)
          break
        case 'requests':
          apiCallPromise = requestAPI.getRequests(params)
          break
        case 'techActs':
          apiCallPromise = techActAPI.getTechActs(params)
          break
        case 'myProjects':
          apiCallPromise = projectAPI.getProjects({...params, assignedToMe: true})
          break
        case 'employees':
          apiCallPromise = employeeAPI.getEmployees(params)
          break
        case 'customers':
          apiCallPromise = customerAPI.getCustomers(params)
          break
        case 'sites':
          apiCallPromise = siteAPI.getSites(params)
          break
        case 'timeSheet':
          apiCallPromise = timeSheetAPI.getTimeSheets(params)
          break
        default:
          // Для неизвестных узлов показываем пустую таблицу
          tableData.value = []
          tableColumns.value = []
          isLoading.value = false
          return
      }

      // Track the active request
      setActiveRequest(requestKey, apiCallPromise)
      
      // Execute the API call
      response = await apiCallPromise

      // Handle response data
      const responseData = response.data.data || response.data || []
      
      // Use markRaw to prevent deep reactivity for large datasets (performance boost!)
      const nonReactiveData = responseData?.map(item => markRaw(item)) || []
      tableData.value = nonReactiveData
    }
    
    tableColumns.value = generateColumnsForView(viewId)

    // Показываем сообщение только если данных нет
    // if (tableData.value.length === 0) {
    //   ElMessage.info('Данные не найдены')
    // }

  } catch (err) {
    console.error('Ошибка загрузки данных:', err)
    error.value = err

    // Показываем пользователю понятное сообщение об ошибке
    // const errorMessage = err.response?.data?.message || err.message || 'Неизвестная ошибка'
    // ElMessage.error(`Ошибка загрузки данных: ${errorMessage}`)

    // Очищаем таблицу при ошибке
    tableData.value = []
    tableColumns.value = []
  } finally {
    // Clear the active request
    clearActiveRequest(requestKey)
    isLoading.value = false
  }
}

// Функция для определения, является ли узел листовым (не имеет дочерних элементов)
const isLeafNode = (nodeId) => {
  const findNode = (nodes, id) => {
    for (const node of nodes) {
      if (node.id === id) {
        return node
      }
      if (node.children) {
        const found = findNode(node.children, id)
        if (found) return found
      }
    }
    return null
  }

  const node = findNode(treeData.value, nodeId)
  return node ? !node.children || node.children.length === 0 : true
}


const generateColumnsForView = (viewId) => {
  // Check cache first - avoid regenerating columns
  if (columnCache.value.has(viewId)) {
    return columnCache.value.get(viewId)
  }
  
  // Get the appropriate field names for the view
  const fieldNames = getColumnSet(viewId)

  // Generate columns with consistent width and styling
  const baseOptions = {
    showOverflowTooltip: true,
    sortable: true
  }

  // View-specific width configurations
  const widthConfigs = {
    myTasks: {
      taskName: {minWidth: 250},
      projectName: {width: 180},
      customerName: {width: 180},
      contractNumber: {width: 140},
      startDate: {width: 130},
      endDate: {width: 130},
      intensity: {width: 130},
      statusName: {width: 120}
    },
    contracts: {
      contractNumber: {width: 140},
      customerName: {width: 180},
      projectName: {width: 180},
      statusName: {width: 120},
      startDate: {width: 130},
      endDate: {width: 130},
      intensity: {width: 130}
    },
    requests: {
      requestNumber: {width: 140},
      taskName: {minWidth: 250},
      customerName: {width: 180},
      statusName: {width: 120},
      taskIncomeDate: {width: 130},
      intensity: {width: 130}
    },
    techActs: {
      techActNumber: {width: 140},
      taskName: {minWidth: 250},
      projectName: {width: 180},
      statusName: {width: 120},
      taskIncomeDate: {width: 130}
    },
    myProjects: {
      projectName: {minWidth: 250},
      customerName: {width: 180},
      statusName: {width: 120},
      startDate: {width: 130},
      endDate: {width: 130},
      intensity: {width: 130}
    },
    inWork: {
      taskName: {minWidth: 250},
      projectName: {width: 180},
      customerName: {width: 180},
      startDate: {width: 130},
      endDate: {width: 130},
      intensity: {width: 130}
    },
    done: {
      taskName: {minWidth: 250},
      projectName: {width: 180},
      customerName: {width: 180},
      endDate: {width: 130},
      intensity: {width: 130}
    },
    reviewed: {
      taskName: {minWidth: 250},
      projectName: {width: 180},
      customerName: {width: 180},
      endDate: {width: 130},
      intensity: {width: 130}
    },
    approved: {
      taskName: {minWidth: 250},
      projectName: {width: 180},
      customerName: {width: 180},
      endDate: {width: 130},
      intensity: {width: 130}
    },
    pending: {
      taskName: {minWidth: 250},
      projectName: {width: 180},
      customerName: {width: 180},
      taskIncomeDate: {width: 130},
      intensity: {width: 130}
    },
    employees: {
      userFullname: {minWidth: 250},
      userTel: {width: 140},
      userEmail: {width: 220},
      userRoleName: {width: 170},
      userActivityName: {width: 170}
    },
    customers: {
      customerName: {minWidth: 250},
      customerFullName: {width: 180},
      userEmail: {width: 220},
      userTel: {width: 140},
      userAdress: {minWidth: 250}
    },
    sites: {siteName: {minWidth: 250}, userAdress: {minWidth: 250}, userTel: {width: 140}, statusName: {width: 120}},
    timeSheet: {
      userFullname: {minWidth: 250},
      projectName: {width: 180},
      startDate: {width: 130},
      intensity: {width: 130},
      taskState: {width: 170}
    }
  }

  // Generate columns using the mapping system
  const columns = generateColumns(fieldNames, baseOptions)

  // Apply view-specific width configurations
  const widthConfig = widthConfigs[viewId] || {}
  columns.forEach(column => {
    if (widthConfig[column.prop]) {
      Object.assign(column, widthConfig[column.prop])
    }
  })

  // Cache the generated columns to avoid regeneration
  columnCache.value.set(viewId, columns)

  return columns
}

// Store unsubscribe function for cleanup
let unsubscribeFromCacheUpdates = null

onMounted(() => {
  // По умолчанию не загружаем данные, пока пользователь не выберет конкретный узел
  tableData.value = []
  tableColumns.value = []
  
  // Subscribe to task cache updates for automatic UI refresh
  unsubscribeFromCacheUpdates = taskCacheService.onUpdate((updateInfo) => {
    // Get current user ID
    const currentUserId = authStore.user?.userLogin || authStore.user?.username || authStore.user?.id || 'guest'
    
    // Only update if this notification is for current user
    if (updateInfo.userId && updateInfo.userId !== currentUserId) {
      return
    }
    
    // Only update if we're currently viewing tasks
    if (isTaskView(appStore.currentView)) {
      const currentStatusFilter = {
        'myTasks': null,
        'inWork': 'in_work',
        'done': 'done',
        'reviewed': 'reviewed',
        'approved': 'approved',
        'pending': 'pending'
      }[appStore.currentView]
      
      // Update table data if the filter matches or if viewing all tasks
      if (currentStatusFilter === updateInfo.statusFilter || 
          (appStore.currentView === 'myTasks' && updateInfo.statusFilter === null)) {
        
        // Store current selection
        const currentSelectedId = selectedItem.value?.id
        
        // Update table data
        tableData.value = updateInfo.data
        
        // Show notification
        // ElMessage.success(`Обновлено ${updateInfo.changeCount} задач(и)`)
        
        // Restore selection if possible
        if (currentSelectedId) {
          nextTick(() => {
            const selectedRow = tableData.value.find(row => row.id === currentSelectedId)
            if (selectedRow) {
              selectedItem.value = selectedRow
              restoreTableSelection()
            }
          })
        }
      }
    }
  })
})

// Watch for when the edit dialog closes and table becomes visible
watch(() => showEditDialog.value, (newValue, oldValue) => {
  // When edit dialog closes (goes from true to false)
  if (oldValue === true && newValue === false) {
    // Reload data to get latest from cache
    loadDataForView(appStore.currentView).then(() => {
      // Restore selection after data is loaded
      setTimeout(() => {
        restoreTableSelection()
      }, 100)
    })
  }
})

onUnmounted(() => {
  // Cleanup: clear all active requests and timeouts
  activeRequests.value.clear()
  requestTimeouts.value.forEach(timeoutId => clearTimeout(timeoutId))
  requestTimeouts.value.clear()
  
  // Unsubscribe from cache updates
  if (unsubscribeFromCacheUpdates) {
    unsubscribeFromCacheUpdates()
  }
})
</script>

<style scoped>
.main-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  background: white;
  border-bottom: 1px solid #e4e7ed;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.menu-bar {
  border-bottom: none;
}

.toolbar {
  padding: 8px 16px;
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.content {
  flex: 1;
  display: flex;
  overflow: hidden;
}

.sidebar {
  width: 280px;
  background: white;
  border-right: 1px solid #e4e7ed;
  overflow-y: auto;
}

.navigation-tree {
  padding: 16px;
}

/* Hide expand/collapse arrows but keep hierarchical structure */
:deep(.el-tree-node__expand-icon) {
  display: none !important;
}

/* Adjust padding to maintain hierarchy without arrows */
:deep(.el-tree-node__content) {
  padding-left: 8px !important;
}

/* Maintain proper indentation for child nodes */
:deep(.el-tree-node__children .el-tree-node__content) {
  padding-left: 32px !important;
  position: relative;
}

:deep(.el-tree-node__children .el-tree-node__children .el-tree-node__content) {
  padding-left: 56px !important;
  position: relative;
}

/* Add visual hierarchy indicators */
:deep(.el-tree-node__children .el-tree-node__content::before) {
  content: '├─';
  position: absolute;
  left: 16px;
  color: #c0c4cc;
  font-size: 12px;
}

:deep(.el-tree-node__children .el-tree-node__children .el-tree-node__content::before) {
  content: '├─';
  position: absolute;
  left: 40px;
  color: #c0c4cc;
  font-size: 12px;
}

/* Style parent nodes differently */
:deep(.el-tree-node:not(.el-tree-node__children) .el-tree-node__content) {
  font-weight: 600;
  color: #303133;
}

/* Ensure all nodes are always expanded */
:deep(.el-tree-node__children) {
  display: block !important;
}

:deep(.el-tree-node) {
  display: block !important;
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  height: 100%;
  min-height: 0;
}

.edit-view-container {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: white;
  z-index: 1000;
  overflow-y: auto;
}

.filters-toolbar {
  background: white;
  border-bottom: 1px solid #e4e7ed;
  padding: 12px 16px;
}

.filter-container {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.filter-label {
  font-weight: 600;
  color: #606266;
  white-space: nowrap;
}

.toggle-container {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-left: 16px;
}

.data-table {
  flex: 1;
  overflow: hidden;
  height: 100%;
  min-height: 400px;
  display: flex;
  flex-direction: column;
}

.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  padding: 40px;
}

.loading-text {
  margin-top: 16px;
  font-size: 16px;
  color: #909399;
  font-weight: 500;
}

.error-state,
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  padding: 40px;
}

.footer {
  background: white;
  border-top: 1px solid #e4e7ed;
  padding: 8px 16px;
  font-size: 14px;
  color: #606266;
}

.search-container {
  display: flex;
  align-items: center;
  gap: 8px;
}

.search-label {
  font-weight: 600;
  color: #606266;
  white-space: nowrap;
}

</style>
