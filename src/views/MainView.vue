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

        <el-sub-menu index="service">
          <template #title>Сервис</template>
          <el-menu-item
              v-if="userRole === 'admin'"
              index="service-calendar"
              @click="handleMenuAction('calendar')"
          >
            Календарь
          </el-menu-item>
          <el-menu-item
              v-if="userRole === 'admin'"
              index="service-access"
              @click="handleMenuAction('access')"
          >
            Права доступа
          </el-menu-item>
          <el-menu-item disabled>Импорт обменного файла (.xls)</el-menu-item>
          <el-menu-item disabled>Импорт листов ежемесячной отчетности (.xls)</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="settings">
          <template #title>Настройки</template>
          <el-menu-item index="settings-password" @click="handleMenuAction('changePassword')">
            Изменить пароль
          </el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="help">
          <template #title>Справка</template>
          <el-menu-item index="help-about" @click="handleMenuAction('about')">
            О программе
          </el-menu-item>
          <el-menu-item index="help-help" @click="handleMenuAction('help')">
            Вызов справки
          </el-menu-item>
          <el-menu-item index="help-whatsnew" @click="handleMenuAction('whatsnew')">
            Что нового
          </el-menu-item>
        </el-sub-menu>
      </el-menu>

      <!-- Toolbar -->
      <div class="toolbar">
        <el-dropdown @command="handleCreateAction">
          <el-button type="primary">
            Создать
            <el-icon>
              <ArrowDown/>
            </el-icon>
          </el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item
                  command="createContract"
              >
                Контракт
              </el-dropdown-item>
              <el-dropdown-item
                  command="createRequest"
              >
                Заявку
              </el-dropdown-item>
              <el-dropdown-item
                  command="createTechAct"
              >
                ТехАкт
              </el-dropdown-item>
              <el-dropdown-item
                  command="createProject"
              >
                Проект
              </el-dropdown-item>
              <el-dropdown-item
                  v-if="canCreate('task')"
                  command="createTask"
              >
                Задачу
              </el-dropdown-item>
              <el-dropdown-item divided/>
              <el-dropdown-item
                  command="createCustomer"
              >
                Заказчика
              </el-dropdown-item>
              <el-dropdown-item
                  v-if="canCreate('employee')"
                  command="createEmployee"
              >
                Сотрудника
              </el-dropdown-item>
              <el-dropdown-item
                  v-if="canCreate('site')"
                  command="createSite"
              >
                Площадку
              </el-dropdown-item>
              <el-dropdown-item
                  command="createUser"
              >
                Сотрудника
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>

        <el-button
            :disabled="!selectedItem"
            @click="handleButtonAction('delete')"
        >
          <el-icon>
            <Delete/>
          </el-icon>
        </el-button>

        <el-button
            :disabled="!selectedItem"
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
            :disabled="!selectedItem"
            @click="handleButtonAction('clone')"
        >
          <el-icon>
            <CopyDocument/>
          </el-icon>
        </el-button>

        <el-button 
          @click="handleButtonAction('assign')"
          :disabled="!selectedItem"
        >
          Связи объекта
        </el-button>
        
        <el-button 
          @click="handleRefresh"
          :loading="isRefreshing"
          title="Обновить данные (принудительная синхронизация)"
        >
          <el-icon>
            <Refresh/>
          </el-icon>
        </el-button>

        <el-dropdown @command="handleReportAction">
          <el-button>
            Отчеты
            <el-icon>
              <ArrowDown/>
            </el-icon>
          </el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item v-if="canViewReport('period')" command="periodReport">Отчет по проекту
              </el-dropdown-item>
              <el-dropdown-item
                  command="resourceReport"
              >
                Ресурсный отчет
              </el-dropdown-item>
              <el-dropdown-item
                  v-if="canViewReport('efficiency')"
                  command="efficiencyReport"
              >
                Эффективность сотрудников
              </el-dropdown-item>
              <el-dropdown-item
                  v-if="canViewReport('asupd1c')"
                  command="asupd1cReport"
              >
                Отчёт табелей АСУ ПД vs 1С
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>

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
              :default-sort="{ prop: 'id', order: 'ascending' }"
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

    <!-- Resource Report Dialog -->
    <ResourceReportDialog
      v-model="showResourceReportDialog"
      @generate="handleResourceReportGeneration"
    />
    
    <!-- TimeSheet Dialog -->
    <TimeSheetView
      v-model="showTimeSheetDialog"
      :selected-record="selectedTimeSheetRecord"
    />
    
    <!-- Edit Views - Full Page -->
    <div v-if="showEditDialog" class="edit-view-container">
      <!-- Task Edit -->
      <TaskView 
        v-if="editDialogComponent === 'TaskEditView'"
        :is-edit-mode="true"
        :selected-record="selectedEditRecord"
        @close="handleEditDialogClose"
      />
      
      <!-- User Edit -->
      <UserView 
        v-if="editDialogComponent === 'UserEditView'"
        :is-edit-mode="true"
        :selected-record="selectedEditRecord"
        @close="handleEditDialogClose"
      />
      
      <!-- Request Edit -->
      <RequestView 
        v-if="editDialogComponent === 'RequestEditView'"
        :is-edit-mode="true"
        :selected-record="selectedEditRecord"
        @close="handleEditDialogClose"
      />
      
      <!-- Project Edit -->
      <ProjectView 
        v-if="editDialogComponent === 'ProjectEditView'"
        :is-edit-mode="true"
        :selected-record="selectedEditRecord"
        @close="handleEditDialogClose"
      />
      
      <!-- Contract Edit -->
      <ContractView 
        v-if="editDialogComponent === 'ContractEditView'"
        :is-edit-mode="true"
        :selected-record="selectedEditRecord"
        @close="handleEditDialogClose"
      />
      
      <!-- Customer Edit -->
      <CustomerView 
        v-if="editDialogComponent === 'CustomerEditView'"
        :is-edit-mode="true"
        :selected-record="selectedEditRecord"
        @close="handleEditDialogClose"
      />
      
      <!-- TechAct Edit -->
      <TechActView 
        v-if="editDialogComponent === 'TechActEditView'"
        :is-edit-mode="true"
        :selected-record="selectedEditRecord"
        @close="handleEditDialogClose"
      />
    </div>
    
  </div>
</template>

<script setup>
import {ref, reactive, computed, onMounted, onUnmounted, watch, nextTick} from 'vue'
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
import ResourceReportDialog from '../components/ResourceReportDialog.vue'
import TimeSheetView from './TimeSheetView.vue'

// Create components (used for both create and edit)
import TaskView from './TaskView.vue'
import UserView from './UserView.vue'
import RequestView from './RequestView.vue'
import ContractView from './ContractView.vue'
import ProjectView from './ProjectView.vue'
import CustomerView from './CustomerView.vue'
import TechActView from './TechActView.vue'

// All EditView components have been deleted - using unified approach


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
const showResourceReportDialog = ref(false)
const showTimeSheetDialog = ref(false)
const selectedTimeSheetRecord = ref({})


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


// Edit dialog functions
const openEditDialog = (viewId) => {
  const editComponentMap = {
    'myTasks': 'TaskEditView',
    'inWork': 'TaskEditView',
    'done': 'TaskEditView',
    'reviewed': 'TaskEditView',
    'approved': 'TaskEditView',
    'pending': 'TaskEditView',
    'employees': 'UserEditView',
    'requests': 'RequestEditView',
    'myProjects': 'ProjectEditView',
    'contracts': 'ContractEditView',
    'customers': 'CustomerEditView',
    'techActs': 'TechActEditView'
  }
  
  const componentName = editComponentMap[viewId]
  
  if (componentName) {
    editDialogComponent.value = componentName
    selectedEditRecord.value = selectedItem.value
    showEditDialog.value = true
  } else {
    ElMessage.info('Функция редактирования недоступна для данного типа данных')
  }
}

const getEditDialogTitle = () => {
  const titleMap = {
    'TaskEditView': 'задачи',
    'UserEditView': 'сотрудника',
    'RequestEditView': 'заявки',
    'ProjectEditView': 'проекта',
    'ContractEditView': 'контракта',
    'CustomerEditView': 'заказчика',
    'TechActEditView': 'техакта'
  }
  return titleMap[editDialogComponent.value] || 'записи'
}

const handleEditDialogClose = () => {
  console.log('=== CLOSING EDIT DIALOG ===')
  console.log('selectedItem:', selectedItem.value)
  
  showEditDialog.value = false
  editDialogComponent.value = ''
  selectedEditRecord.value = {}
  
  // The table will be re-rendered when showEditDialog becomes false
  // We'll restore selection after the table is visible again
  if (selectedItem.value) {
    console.log('Will restore selection after table is re-rendered')
    // Use a longer timeout to ensure the table is fully rendered
    setTimeout(() => {
      restoreTableSelection()
    }, 200)
  }
}

const restoreTableSelection = () => {
  console.log('=== RESTORING TABLE SELECTION ===')
  console.log('selectedItem:', selectedItem.value)
  console.log('tableRef exists:', !!tableRef.value)
  console.log('tableData length:', tableData.value.length)
  
  if (selectedItem.value && tableRef.value) {
    console.log('Attempting to restore selection for:', selectedItem.value)
    
    // Set flag to prevent selection change events during restoration
    isRestoringSelection.value = true
    
    // Clear all selections first
    tableRef.value.clearSelection()
    
    // Wait a bit for the clear to take effect, then select the row
    setTimeout(() => {
      console.log('Selecting row:', selectedItem.value)
      tableRef.value.toggleRowSelection(selectedItem.value, true)
      
      // Clear the restoration flag after a short delay
      setTimeout(() => {
        isRestoringSelection.value = false
        console.log('Selection restoration completed')
      }, 100)
    }, 50)
  } else {
    console.log('Cannot restore selection - selectedItem:', selectedItem.value, 'tableRef:', !!tableRef.value)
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

const canViewReport = (type) => {
  const permissions = {
    resource: ['admin', 'manager'],
    efficiency: ['admin', 'manager'],
    asupd1c: ['admin']
  }
  return permissions[type]?.includes(userRole.value) || false
}

const handleMenuAction = (action) => {
  switch (action) {
    case 'exit':
      authStore.logout()
      router.push('/login')
      break
    case 'calendar':
      ElMessage.info('Функция календаря в разработке')
      break
    case 'access':
      ElMessage.info('Функция прав доступа в разработке')
      break
    case 'changePassword':
      ElMessage.info('Функция смены пароля в разработке')
      break
    case 'about':
      ElMessage.info('АСУ ПД v2.3.1 - Система управления проектами')
      break
    case 'help':
      ElMessage.info('Справка в разработке')
      break
    case 'whatsnew':
      ElMessage.info('Что нового в разработке')
      break
  }
}

const handleCreateAction = (command) => {
  const routes = {
    createContract: '/contract',
    createRequest: '/request',
    createTechAct: '/techact',
    createProject: '/project',
    createTask: '/task',
    createCustomer: '/customer',
    createEmployee: '/employee',
    createSite: '/site',
    createUser: '/user'
  }

  if (routes[command]) {
    router.push(routes[command])
  }
}

const handleButtonAction = (action) => {
  if (!selectedItem.value) return

  switch (action) {
    case 'delete':
      ElMessage.warning('Функция удаления в разработке')
      break
    case 'view':
      // Open TimeSheet dialog only for timeSheet node
      if (appStore.currentView === 'timeSheet') {
        selectedTimeSheetRecord.value = selectedItem.value
        showTimeSheetDialog.value = true
      } else {
        ElMessage.info('Функция просмотра в разработке')
      }
      break
    case 'edit':
      // Open appropriate edit dialog based on current view
      if (appStore.currentView === 'timeSheet') {
        selectedTimeSheetRecord.value = selectedItem.value
        showTimeSheetDialog.value = true
      } else {
        openEditDialog(appStore.currentView)
      }
      break
    case 'clone':
      ElMessage.info('Функция клонирования в разработке')
      break
    case 'assign':
      ElMessage.info('Функция связей объекта в разработке')
      break
    case 'plan':
      ElMessage.info('Функция планирования в разработке')
      break
  }
}

const handleRefresh = async () => {
  try {
    isRefreshing.value = true
    
    // Force refresh cache (clears cache and reloads all data)
    // userId and role are obtained from ContextController on backend
    await taskCacheService.forceRefresh()
    
    // Reload current view
    await loadDataForView(appStore.currentView)
    
    ElMessage.success('Данные успешно обновлены')
  } catch (error) {
    console.error('Error refreshing data:', error)
    ElMessage.error('Ошибка при обновлении данных')
  } finally {
    isRefreshing.value = false
  }
}

const handleReportAction = (command) => {
  switch (command) {
    case 'resourceReport':
      showResourceReportDialog.value = true
      break
    default:
      ElMessage.info(`Функция отчета ${command} в разработке`)
  }
}

const handleSearch = () => {
  // Перезагружаем данные с новым поисковым запросом
  loadDataForView(appStore.currentView)
}

const handleSearchClear = () => {
  // Очищаем поисковый запрос и перезагружаем данные
  appStore.searchQuery = ''
  loadDataForView(appStore.currentView)
}

const handleResourceReportGeneration = (reportData) => {
  console.log('Resource report generated:', reportData)
  
  // Handle the API response
  if (reportData.apiResponse) {
    console.log('API Response:', reportData.apiResponse)
    
    // Check if the response contains file download information
    if (reportData.apiResponse.downloadUrl) {
      // Create download link
      const link = document.createElement('a')
      link.href = reportData.apiResponse.downloadUrl
      link.download = reportData.apiResponse.filename || 'resource-report.xlsx'
      document.body.appendChild(link)
      link.click()
      document.body.removeChild(link)
    }
    
    // Check if the response contains report data to display
    if (reportData.apiResponse.data) {
      console.log('Report data received:', reportData.apiResponse.data)
      // You could show the data in a modal or navigate to a report view
    }
  }
  
  // Log the report parameters for debugging
  console.log('Report parameters sent to API:', {
    type: reportData.type,
    startDate: reportData.startDate,
    endDate: reportData.endDate,
    month: reportData.month,
    quarter: reportData.quarter,
    halfYear: reportData.halfYear,
    year: reportData.year,
    approvalCheck: reportData.approvalCheck
  })
}


const handleTreeNodeClick = (data) => {
  // Обновляем текущий вид в store
  appStore.setCurrentView(data.id)

  // Очищаем выбранный элемент при смене вида
  selectedItem.value = null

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
    console.log('Ignoring selection change during restoration')
    return
  }
  
  // Implement single selection: if more than 1 item is selected, keep only the last one
  if (selection.length > 1) {
    // Clear all selections and select only the last selected item
    const lastSelected = selection[selection.length - 1]
    if (tableRef.value) {
      tableRef.value.clearSelection()
      nextTick(() => {
        tableRef.value.toggleRowSelection(lastSelected, true)
      })
    }
    selectedItem.value = lastSelected
  } else {
    selectedItem.value = selection.length > 0 ? selection[0] : null
  }
}

const handleRowClick = (row) => {
  // Simply update the selected item - let the table handle visual selection
  selectedItem.value = row
  
  // Clear all previous selections and select only this row
  if (tableRef.value) {
    tableRef.value.clearSelection()
    nextTick(() => {
      tableRef.value.toggleRowSelection(row, true)
    })
  }
}

const handleRowDoubleClick = (row) => {
  // Simply update the selected item - let the table handle visual selection
  selectedItem.value = row
  
  // Clear all previous selections and select only this row
  if (tableRef.value) {
    tableRef.value.clearSelection()
    nextTick(() => {
      tableRef.value.toggleRowSelection(row, true)
    })
  }
  
  // Open TimeSheet dialog only for timeSheet node
  if (appStore.currentView === 'timeSheet') {
    selectedTimeSheetRecord.value = row
    showTimeSheetDialog.value = true
  }
}

const handleSortChange = ({column, prop, order}) => {
  console.log('Sort changed:', {column, prop, order})
  
  // Don't handle sorting if TimeSheet dialog is open
  if (showTimeSheetDialog.value) {
    console.log('TimeSheet dialog is open, ignoring sort change')
    return
  }
  
  // Sorting is now handled locally by DataTable component
  // No need to reload data from server
}


const handleColumnResize = ({prop, newWidth, oldWidth}) => {
  console.log('Column resized:', {prop, newWidth, oldWidth})
  // Save column width preferences to localStorage
  const savedWidths = JSON.parse(localStorage.getItem('columnWidths') || '{}')
  savedWidths[prop] = newWidth
  localStorage.setItem('columnWidths', JSON.stringify(savedWidths))
}

const handleColumnVisibilityChange = ({prop, visible}) => {
  console.log('Column visibility changed:', {prop, visible})
  // Save column visibility preferences to localStorage
  const savedVisibility = JSON.parse(localStorage.getItem('columnVisibility') || '{}')
  savedVisibility[prop] = visible
  localStorage.setItem('columnVisibility', JSON.stringify(savedVisibility))
}

const handleTableExport = ({data, columns}) => {
  console.log('Export table:', {data, columns})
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
    console.log(`Request for ${viewId} is already in progress, waiting for existing request...`)
    try {
      const existingResponse = await getActiveRequest(requestKey)
      // Use the existing response
      tableData.value = existingResponse.data.data || existingResponse.data || []
      tableColumns.value = generateColumnsForView(viewId)
      return
    } catch (err) {
      console.error('Error with existing request:', err)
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
      
      // Use cache service for tasks
      // userId and role are obtained from ContextController on backend
      const tasks = await taskCacheService.syncTasks(statusFilter)
      tableData.value = tasks || []
      
      // Wait for browser to actually render the table
      await nextTick()
      await new Promise(resolve => requestAnimationFrame(() => {
        requestAnimationFrame(resolve)
      }))
      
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
      tableData.value = response.data.data || response.data || []
    }
    
    tableColumns.value = generateColumnsForView(viewId)

    // Показываем сообщение только если данных нет
    if (tableData.value.length === 0) {
      ElMessage.info('Данные не найдены')
    }

  } catch (err) {
    console.error('Ошибка загрузки данных:', err)
    error.value = err

    // Показываем пользователю понятное сообщение об ошибке
    const errorMessage = err.response?.data?.message || err.message || 'Неизвестная ошибка'
    ElMessage.error(`Ошибка загрузки данных: ${errorMessage}`)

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
      taskName: {minWidth: 200},
      projectName: {width: 150},
      customerName: {width: 150},
      contractNumber: {width: 120},
      startDate: {width: 120},
      endDate: {width: 120},
      intensity: {width: 120},
      statusName: {width: 100}
    },
    contracts: {
      contractNumber: {width: 120},
      customerName: {width: 150},
      projectName: {width: 150},
      statusName: {width: 100},
      startDate: {width: 120},
      endDate: {width: 120},
      intensity: {width: 120}
    },
    requests: {
      requestNumber: {width: 120},
      taskName: {minWidth: 200},
      customerName: {width: 150},
      statusName: {width: 100},
      taskIncomeDate: {width: 120},
      intensity: {width: 120}
    },
    techActs: {
      techActNumber: {width: 120},
      taskName: {minWidth: 200},
      projectName: {width: 150},
      statusName: {width: 100},
      taskIncomeDate: {width: 120}
    },
    myProjects: {
      projectName: {minWidth: 200},
      customerName: {width: 150},
      statusName: {width: 100},
      startDate: {width: 120},
      endDate: {width: 120},
      intensity: {width: 120}
    },
    inWork: {
      taskName: {minWidth: 200},
      projectName: {width: 150},
      customerName: {width: 150},
      startDate: {width: 120},
      endDate: {width: 120},
      intensity: {width: 120}
    },
    done: {
      taskName: {minWidth: 200},
      projectName: {width: 150},
      customerName: {width: 150},
      endDate: {width: 120},
      intensity: {width: 120}
    },
    reviewed: {
      taskName: {minWidth: 200},
      projectName: {width: 150},
      customerName: {width: 150},
      endDate: {width: 120},
      intensity: {width: 120}
    },
    approved: {
      taskName: {minWidth: 200},
      projectName: {width: 150},
      customerName: {width: 150},
      endDate: {width: 120},
      intensity: {width: 120}
    },
    pending: {
      taskName: {minWidth: 200},
      projectName: {width: 150},
      customerName: {width: 150},
      taskIncomeDate: {width: 120},
      intensity: {width: 120}
    },
    employees: {
      userFullname: {minWidth: 200},
      userTel: {width: 120},
      userEmail: {width: 200},
      userRoleName: {width: 150},
      userActivityName: {width: 150}
    },
    customers: {
      customerName: {minWidth: 200},
      customerFullName: {width: 150},
      userEmail: {width: 200},
      userTel: {width: 120},
      userAdress: {minWidth: 200}
    },
    sites: {siteName: {minWidth: 200}, userAdress: {minWidth: 200}, userTel: {width: 120}, statusName: {width: 100}},
    timeSheet: {
      userFullname: {minWidth: 200},
      projectName: {width: 150},
      startDate: {width: 120},
      intensity: {width: 120},
      taskState: {width: 150}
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

  return columns
}

onMounted(() => {
  // По умолчанию не загружаем данные, пока пользователь не выберет конкретный узел
  tableData.value = []
  tableColumns.value = []
})

// Watch for when the edit dialog closes and table becomes visible
watch(() => showEditDialog.value, (newValue, oldValue) => {
  // When edit dialog closes (goes from true to false)
  if (oldValue === true && newValue === false) {
    console.log('Edit dialog closed, table should be visible now')
    // Give the table time to render, then restore selection
    setTimeout(() => {
      restoreTableSelection()
    }, 100)
  }
})

onUnmounted(() => {
  // Cleanup: clear all active requests and timeouts
  activeRequests.value.clear()
  requestTimeouts.value.forEach(timeoutId => clearTimeout(timeoutId))
  requestTimeouts.value.clear()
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
  overflow: auto;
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
