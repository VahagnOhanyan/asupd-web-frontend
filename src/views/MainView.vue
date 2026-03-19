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
            :disabled="true"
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
            :disabled="true"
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

        <el-dropdown @command="handleReportAction">
          <el-button>
            Отчеты
            <el-icon>
              <ArrowDown/>
            </el-icon>
          </el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item
                  command="resourceReport"
              >
                Ресурсный отчет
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
            :current-node-key="appStore.currentView"
            :expand-on-click-node="false"
            @node-click="handleTreeNodeClick"
            class="navigation-tree"
        />
      </div>

      <!-- Main Content Area -->
      <div class="main-content">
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
              :view-id="appStore.currentView"
              @selection-change="handleSelectionChange"
              @row-click="handleRowClick"
              @row-dblclick="handleRowDoubleClick"
          @sort-change="handleSortChange"
          @column-resize="handleColumnResize"
          @column-visibility-change="handleColumnVisibilityChange"
          @export="handleTableExport"
          @data-count="handleDataCount"
          />
        </div>
      </div>
    </div>

    <!-- Footer -->
    <div class="footer">
      <span>Количество записей: {{ filteredRowCount !== null ? filteredRowCount : tableData.length }}</span>
    </div>
    

    <!-- Resource Report Dialog -->
    <ResourceReportDialog
      v-model="showResourceReportDialog"
      @generate="handleResourceReportGenerate"
    />

    <!-- Edit Views - Multiple Non-Modal Floating Windows (Task Only) -->
    <div class="edit-dialog-backdrop">
      <transition-group name="edit-dialog-fade">
        <div 
          v-for="dialog in openDialogs"
          :key="dialog.id"
          class="edit-view-container"
          :class="{ 
            'minimized': dialog.isMinimized,
            'dragging': isDragging && draggingDialogId === dialog.id
          }"
          :style="{ ...dialog.position, zIndex: dialog.zIndex }"
          @mousedown="bringDialogToFront(dialog.id)"
        >
          <!-- Window Title Bar (draggable) -->
          <div 
            class="edit-dialog-titlebar"
            @mousedown="(e) => startDrag(e, dialog.id)"
          >
            <div class="titlebar-content">
              <div class="titlebar-info">
                <span class="titlebar-title">
                  {{ getDialogTitle(dialog) }}
                </span>
                <span v-if="getDialogSubtitle(dialog)" class="titlebar-subtitle">
                  {{ getDialogSubtitle(dialog) }}
                </span>
              </div>
            </div>
            <div class="titlebar-buttons">
              <el-button 
                class="titlebar-btn minimize-btn"
                circle
                size="small"
                @click.stop="toggleMinimize(dialog.id)"
                :title="dialog.isMinimized ? 'Развернуть' : 'Свернуть'"
              >
                <el-icon v-if="dialog.isMinimized"><ArrowUp /></el-icon>
                <span v-else class="minimize-icon">−</span>
              </el-button>
              <el-button 
                class="titlebar-btn close-btn"
                circle
                size="small"
                @click.stop="handleEditDialogClose(dialog.id, false)"
                title="Закрыть окно"
              >
                <el-icon><Close /></el-icon>
              </el-button>
            </div>
          </div>
          
          <!-- Window Content -->
          <div v-show="!dialog.isMinimized" class="edit-dialog-content">
            <TaskView 
              v-if="dialog.component === 'TaskEditView'"
              :is-edit-mode="!!(dialog.record.taskId || dialog.record.id)"
              :selected-record="dialog.record"
              @close="(shouldReload, updatedTaskData) => {
                console.log('[MainView] TaskView close event received:', {
                  dialogId: dialog.id,
                  shouldReload,
                  updatedTaskData,
                  taskId: updatedTaskData?.taskId,
                  statusName: updatedTaskData?.statusName
                })
                handleEditDialogClose(dialog.id, shouldReload, updatedTaskData)
              }"
            />
            <UserView 
              v-else-if="dialog.component === 'UserEditView'"
              :is-edit-mode="!!dialog.record.id"
              :selected-record="dialog.record"
              @close="(shouldReload) => handleEditDialogClose(dialog.id, shouldReload)"
            />
            <RequestView 
              v-else-if="dialog.component === 'RequestEditView'"
              :is-edit-mode="!!dialog.record.id"
              :selected-record="dialog.record"
              @close="(shouldReload) => handleEditDialogClose(dialog.id, shouldReload)"
            />
            <ProjectView 
              v-else-if="dialog.component === 'ProjectEditView'"
              :is-edit-mode="!!dialog.record.id"
              :selected-record="dialog.record"
              @close="(shouldReload) => handleEditDialogClose(dialog.id, shouldReload)"
            />
            <ContractView 
              v-else-if="dialog.component === 'ContractEditView'"
              :is-edit-mode="!!dialog.record.id"
              :selected-record="dialog.record"
              @close="(shouldReload) => handleEditDialogClose(dialog.id, shouldReload)"
            />
            <CustomerView 
              v-else-if="dialog.component === 'CustomerEditView'"
              :is-edit-mode="!!(dialog.record.customerId || dialog.record.id || dialog.record['ID заказчика:'])"
              :selected-record="dialog.record"
              @close="(shouldReload) => handleEditDialogClose(dialog.id, shouldReload)"
            />
            <SiteView 
              v-else-if="dialog.component === 'SiteEditView'"
              :is-edit-mode="!!(dialog.record.siteId || dialog.record.id || dialog.record['ID площадки:'])"
              :selected-record="dialog.record"
              @close="(shouldReload) => handleEditDialogClose(dialog.id, shouldReload)"
            />
            <TechActView 
              v-else-if="dialog.component === 'TechActEditView'"
              :is-edit-mode="!!dialog.record.id"
              :selected-record="dialog.record"
              @close="(shouldReload) => handleEditDialogClose(dialog.id, shouldReload)"
            />
          </div>
        </div>
      </transition-group>
    </div>

    <!-- Executor Dialog -->
    <ExecutorDialog
      v-model="showExecutorDialog"
      :available-executors="availableExecutors"
      :initial-selected="selectedExecutors"
      :task-name="selectedItem?.taskName || selectedItem?.['Наименование задачи:'] || `Задача №${currentTaskNumber || ''}`"
      @save="handleExecutorSave"
      @close="handleExecutorDialogClose"
    />

    <!-- TechAct Link Dialog -->
    <TechActLinkDialog
      v-model="showTechActLinkDialog"
      :tech-act-title="techActTitle"
      :free-tasks="freeTasks"
      :linked-tasks="linkedTasks"
      @save="handleTechActLinkSave"
      @close="handleTechActLinkClose"
    />

    <!-- Project Access Dialog -->
    <ProjectAccessDialog
      v-model="showProjectAccessDialog"
      :project-title="projectTitle"
      :available-users="availableProjectUsers"
      :initial-selected="selectedProjectUsers"
      @save="handleProjectAccessSave"
      @close="handleProjectAccessClose"
    />

    <!-- User Subordination Dialog -->
    <UserSubordinationDialog
      v-model="showUserSubordinationDialog"
      :user-tabel-number="userTabelNumber"
      :available-users="availableUsers"
      :subordinate-users="subordinateUsers"
      @save="handleUserSubordinationSave"
      @close="handleUserSubordinationClose"
    />

    <!-- Request Link Dialog -->
    <RequestLinkDialog
      v-model="showRequestLinkDialog"
      :request-id="requestId"
      :request-name="requestName"
      @save="handleRequestLinkSave"
      @close="handleRequestLinkClose"
    />
    
  </div>
</template>

<script setup>
import {ref, reactive, computed, onMounted, onUnmounted, watch, nextTick, markRaw} from 'vue'
import {useRouter} from 'vue-router'
import {ElMessage, ElMessageBox} from 'element-plus'
import {
  ArrowDown,
  ArrowUp,
  Delete,
  Edit,
  CopyDocument,
  Refresh,
  Close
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
  timeSheetAPI,
  taskManagementAPI,
  userManagementAPI,
  contractManagementAPI,
  customerManagementAPI,
  projectManagementAPI,
  requestManagementAPI,
  techActManagementAPI,
  taskExecutorsAPI
} from '../api'
import taskCacheService from '../services/taskCacheService'
import {generateColumns, getColumnSet} from '../constants/columnMapping'
import DataTable from '../components/DataTable.vue'
import ResourceReportDialog from '../components/ResourceReportDialog.vue'
import ExecutorDialog from '../components/ExecutorDialog.vue'
import TechActLinkDialog from '../components/TechActLinkDialog.vue'
import ProjectAccessDialog from '../components/ProjectAccessDialog.vue'
import RequestLinkDialog from '../components/RequestLinkDialog.vue'
import UserSubordinationDialog from '../components/UserSubordinationDialog.vue'
import DetachedWindow from '../components/DetachedWindow.vue'
import { techActLinksAPI, projectAccessAPI, requestLinkAPI, userSubordinationAPI, siteManagementAPI } from '../api'

// Import all view components
import TaskView from './TaskView.vue'
import UserView from './UserView.vue'
import ProjectView from './ProjectView.vue'
import ContractView from './ContractView.vue'
import CustomerView from './CustomerView.vue'
import SiteView from './SiteView.vue'
import TechActView from './TechActView.vue'
import RequestView from './RequestView.vue'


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


// Edit dialogs - Support multiple windows (unified for all entities)
const openDialogs = ref([])
let nextDialogId = 1

// Full-page edit dialog state
const showEditDialog = ref(false)
const editDialogComponent = ref('')
const selectedEditRecord = ref(null)

// Resource report dialog
const showResourceReportDialog = ref(false)

// Executor Dialog state
const showExecutorDialog = ref(false)
const availableExecutors = ref([])
const selectedExecutors = ref([])
const isLoadingExecutors = ref(false)
const currentTaskNumber = ref(null)

// TechAct Link Dialog state
const showTechActLinkDialog = ref(false)
const techActId = ref(null)
const techActTitle = ref('')
const freeTasks = ref([])
const linkedTasks = ref([])

// Project Access Dialog state
const showProjectAccessDialog = ref(false)
const projectId = ref(null)
const projectTitle = ref('')
const availableProjectUsers = ref([])
const selectedProjectUsers = ref([])
const isLoadingProjectAccess = ref(false)

// Request Link Dialog state
const showRequestLinkDialog = ref(false)
const requestId = ref(null)
const requestName = ref('')

// User Subordination Dialog state
const showUserSubordinationDialog = ref(false)
const userIdNumber = ref(null)
const userTabelNumber = ref('')
const availableUsers = ref([])
const subordinateUsers = ref([])
const isLoadingUserSubordination = ref(false)

// Dialog dragging state
const isDragging = ref(false)
const dragStart = reactive({ x: 0, y: 0 })
const dialogStart = reactive({ top: 0, left: 0 })
const draggingDialogId = ref(null)
let animationFrameId = null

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
const filteredRowCount = ref(null)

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

const viewIdFieldMap = Object.freeze({
  myTasks: 'taskId',
  inWork: 'taskId',
  done: 'taskId',
  reviewed: 'taskId',
  approved: 'taskId',
  pending: 'taskId',
  employees: 'userIdNumber',
  customers: 'customerId',
  sites: 'siteId',
  contracts: 'contractId',
  requests: 'requestId',
  techActs: 'techActId',
  myProjects: 'projectId',
  timeSheet: 'userIdNumber'
})

const hasValidIdValue = (value) => {
  return value !== undefined && value !== null && value !== ''
}

const normalizeRowId = (row, viewId) => {
  if (!row || typeof row !== 'object') {
    return row
  }

  if (hasValidIdValue(row.id)) {
    return row
  }

  const preferredIdField = viewIdFieldMap[viewId]
  if (preferredIdField && hasValidIdValue(row[preferredIdField])) {
    return { ...row, id: row[preferredIdField] }
  }

  const fallbackIdFields = ['taskId', 'customerId', 'siteId', 'userIdNumber', 'contractId', 'requestId', 'techActId', 'projectId']
  for (const field of fallbackIdFields) {
    if (hasValidIdValue(row[field])) {
      return { ...row, id: row[field] }
    }
  }

  return row
}

const normalizeRowsId = (rows, viewId) => {
  if (!Array.isArray(rows)) {
    return []
  }
  return rows.map(row => normalizeRowId(row, viewId))
}


// Edit dialog functions
const openEditDialog = (viewId) => {
  console.log('[MainView] openEditDialog called with viewId:', viewId)
  console.log('[MainView] selectedItem.value:', selectedItem.value)
  
  if (!selectedItem.value) {
    ElMessage.warning('Пожалуйста, выберите запись для редактирования')
    return
  }

  // Unified floating window system for ALL entities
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
    'sites': 'SiteEditView',
    'techActs': 'TechActEditView'
  }
  
  const componentName = editComponentMap[viewId]
  
  if (!componentName) {
    ElMessage.info('Функция редактирования недоступна для данного типа данных')
    return
  }
  
  // Check if this dialog is already open
  const existingDialog = openDialogs.value.find(d => d.record.id === selectedItem.value.id)
  if (existingDialog) {
    // Bring to front by updating z-index
    bringDialogToFront(existingDialog.id)
    return
  }
  
  // Calculate staggered position for new window
  const offset = (openDialogs.value.length * 30) % 150
  
  // Get title based on component and record
  let title = 'Редактирование'
  let subtitle = ''
  
  if (componentName === 'TaskEditView') {
    const taskNumber = selectedItem.value.taskNumber || selectedItem.value['Номер задачи:']
    title = taskNumber ? `Редактирование: Задача №${taskNumber}` : 'Создание новой задачи'
    subtitle = selectedItem.value.taskName || selectedItem.value['Наименование задачи:'] || ''
  } else if (componentName === 'UserEditView') {
    title = 'Редактирование пользователя'
    subtitle = selectedItem.value.name || selectedItem.value.userFullname || ''
  } else if (componentName === 'RequestEditView') {
    title = 'Редактирование заявки'
    subtitle = selectedItem.value.requestNumber || selectedItem.value['Номер заявки'] || ''
  } else if (componentName === 'ProjectEditView') {
    title = 'Редактирование проекта'
    subtitle = selectedItem.value.projectName || selectedItem.value['Название проекта'] || ''
  } else if (componentName === 'ContractEditView') {
    title = 'Редактирование контракта'
    subtitle = selectedItem.value.contractNumber || selectedItem.value['Номер контракта'] || ''
  } else if (componentName === 'CustomerEditView') {
    title = 'Редактирование заказчика'
    subtitle = selectedItem.value.customerName || selectedItem.value['Название заказчика'] || ''
  } else if (componentName === 'TechActEditView') {
    title = 'Редактирование техакта'
    subtitle = selectedItem.value.techActNumber || selectedItem.value['Номер техакта'] || ''
  }
  
  const newDialog = {
    id: nextDialogId++,
    component: componentName,
    record: { ...selectedItem.value },
    isMinimized: false,
    position: {
      position: 'fixed',
      top: `calc(50% + ${offset}px)`,
      left: `calc(50% + ${offset}px)`,
      transform: 'translate(-50%, -50%)',
      right: 'auto',
      bottom: 'auto'
    },
    zIndex: 10000 + openDialogs.value.length
  }
  
  openDialogs.value.push(newDialog)
}

// TechAct links dialog open
const openTechActLinkDialog = async (item) => {
  try {
    techActId.value = item.techActId || item['ID техакта'] || item.id
    techActTitle.value = item.techActNumber || item['Номер техакта'] || `Техакт ${techActId.value}`

    const { data } = await techActLinksAPI.getLinks(techActId.value)
    freeTasks.value = data?.freeTasks || []
    linkedTasks.value = data?.linkedTasks || []

    showTechActLinkDialog.value = true
  } catch (error) {
    console.error('[MainView] Error loading techact links:', error)
    if (error.response?.status === 404) {
      ElMessage.error('Техакт не найден')
    } else {
      ElMessage.error('Ошибка при загрузке связей техакта')
    }
  }
}

const handleTechActLinkSave = async ({ taskNumbersToLink, taskNumbersToUnlink }) => {
  try {
    await techActLinksAPI.updateLinks({
      techActId: techActId.value,
      taskNumbersToLink,
      taskNumbersToUnlink
    })

    ElMessage.success('Связи успешно обновлены')

    const currentUserId = authStore.user?.userLogin || authStore.user?.username || authStore.user?.id || 'guest'
    await taskCacheService.forceRefresh(currentUserId)
    await loadDataForView(appStore.currentView)

    showTechActLinkDialog.value = false
  } catch (error) {
    console.error('[MainView] Error saving techact links:', error)
    ElMessage.error('Ошибка при сохранении связей')
  }
}

const handleTechActLinkClose = () => {
  showTechActLinkDialog.value = false
  techActId.value = null
  techActTitle.value = ''
  freeTasks.value = []
  linkedTasks.value = []
}

// Project Access Dialog handlers
const openProjectAccessDialog = async (item) => {
  try {
    isLoadingProjectAccess.value = true
    projectId.value = item.projectId || item['ID проекта'] || item.id
    projectTitle.value = item.projectName || item['Название проекта'] || item.projectNumber || `Проект ${projectId.value}`

    const response = await projectAccessAPI.getProjectAccess(projectId.value)
    const data = response.data
    
    // API returns: { projectId, projectName, usersWithAccess: [...], usersWithoutAccess: [...] }
    if (data) {
      availableProjectUsers.value = data.usersWithoutAccess || []
      selectedProjectUsers.value = data.usersWithAccess || []
      
      // Update title from API response if available
      if (data.projectName) {
        projectTitle.value = data.projectName
      }
    } else {
      // Fallback: get available users
      const usersResponse = await taskExecutorsAPI.getAvailableUsers()
      availableProjectUsers.value = usersResponse.data || []
      selectedProjectUsers.value = []
    }
    
    showProjectAccessDialog.value = true
  } catch (error) {
    console.error('[MainView] Error loading project access:', error)
    if (error.response?.status === 404) {
      ElMessage.error('Проект не найден')
    } else {
      ElMessage.error('Ошибка при загрузке доступа к проекту')
    }
  } finally {
    isLoadingProjectAccess.value = false
  }
}

const handleProjectAccessSave = async (selected) => {
  try {
    // Prepare data for API: { projectId, userIdNumbers: [...] }
    const requestBody = {
      projectId: projectId.value,
      userIdNumbers: selected.map(user => 
        user.userIdNumber || user.userId || user.key || user
      )
    }

    await projectAccessAPI.updateProjectAccess(requestBody)
    
    ElMessage.success('Доступ к проекту успешно обновлен')
    
    // Refresh cache and reload view
    const currentUserId = authStore.user?.userLogin || authStore.user?.username || authStore.user?.id || 'guest'
    await taskCacheService.forceRefresh(currentUserId)
    await loadDataForView(appStore.currentView)
    
    showProjectAccessDialog.value = false
  } catch (error) {
    console.error('[MainView] Error saving project access:', error)
    if (error.response?.status === 404) {
      ElMessage.error('Проект не найден')
    } else if (error.response?.status === 400) {
      const message = error.response?.data?.message || 'Некорректные данные'
      ElMessage.error(message)
    } else {
      ElMessage.error('Ошибка при сохранении доступа к проекту')
    }
  }
}

const handleProjectAccessClose = () => {
  showProjectAccessDialog.value = false
  projectId.value = null
  projectTitle.value = ''
  availableProjectUsers.value = []
  selectedProjectUsers.value = []
}

// User Subordination Dialog handlers
const openUserSubordinationDialog = async (item) => {
  try {
    isLoadingUserSubordination.value = true
    userIdNumber.value = item.userIdNumber || item['Таб. номер:'] || item['ID сотрудника'] || item.id
    userTabelNumber.value = item.userIdNumber || item['Таб. номер:'] || `T${userIdNumber.value}`

    // Real API call to backend
    const response = await userSubordinationAPI.getUserSubordination(userIdNumber.value)
    const data = response.data

    // API returns: { userIdNumber, userTabelNumber, availableUsers, subordinateUsers }
    if (data) {
      availableUsers.value = data.availableUsers || []
      subordinateUsers.value = data.subordinateUsers || []

      // Update title from API response if available
      if (data.userTabelNumber) {
        userTabelNumber.value = data.userTabelNumber
      }
    } else {
      // Fallback: get available users
      const usersResponse = await taskExecutorsAPI.getAvailableUsers()
      availableUsers.value = usersResponse.data || []
      subordinateUsers.value = []
    }

    showUserSubordinationDialog.value = true
  } catch (error) {
    console.error('[MainView] Error loading user subordination:', error)
    if (error.response?.status === 404) {
      ElMessage.error('Сотрудник не найден')
    } else if (error.response?.status === 401) {
      ElMessage.error('Нет доступа для просмотра подчиненности')
    } else if (error.response?.status === 403) {
      ElMessage.error('Недостаточно прав для просмотра подчиненности')
    } else {
      ElMessage.error('Ошибка при загрузке подчиненности')
    }
  } finally {
    isLoadingUserSubordination.value = false
  }
}

const handleUserSubordinationSave = async ({ usersToAdd, usersToRemove }) => {
  try {
    if (isLoadingUserSubordination.value) {
      return
    }
    isLoadingUserSubordination.value = true
    
    const buildUserIdMap = () => {
      const map = new Map()
      const users = [
        ...(availableUsers.value || []),
        ...(subordinateUsers.value || [])
      ]
      
      for (const u of users) {
        const canonical = u?.userIdNumber ?? u?.userTabelNumber ?? u?.userId ?? u?.id ?? u?.key
        if (canonical === undefined || canonical === null || canonical === '') continue
        const canonicalStr = canonical.toString()
        
        const candidates = [u?.userIdNumber, u?.userTabelNumber, u?.userId, u?.id, u?.key]
          .filter(v => v !== undefined && v !== null && v !== '')
          .map(v => v.toString())
        
        for (const c of candidates) {
          if (!map.has(c)) {
            map.set(c, canonicalStr)
          }
        }
      }
      
      return map
    }
    
    const idMap = buildUserIdMap()
    const normalizeIds = (arr) => (arr || [])
      .map(v => v?.toString()?.trim())
      .filter(v => v && v !== 'undefined' && v !== 'null')
      .map(v => idMap.get(v) || v)
    
    const addIds = normalizeIds(usersToAdd)
    const removeIds = normalizeIds(usersToRemove)
    
    if (addIds.length === 0 && removeIds.length === 0) {
      ElMessage.info('Изменений нет')
      showUserSubordinationDialog.value = false
      return
    }
    
    // Prepare data for API: { userIdNumber, usersToAdd?, usersToRemove? }
    const requestBody = {
      userIdNumber: (userIdNumber.value ?? '').toString(),
      usersToAdd: addIds,
      usersToRemove: removeIds
    }
    console.log('[UserSubordination] requestBody:', requestBody)
    
    // Real API call to backend
    await userSubordinationAPI.updateUserSubordination(requestBody)
    
    ElMessage.success('Подчиненность сотрудников успешно обновлена')

    // Refresh cache and reload view
    const currentUserId = authStore.user?.userLogin || authStore.user?.username || authStore.user?.id || 'guest'
    await taskCacheService.forceRefresh(currentUserId)
    await loadDataForView(appStore.currentView)

    showUserSubordinationDialog.value = false
  } catch (error) {
    console.error('[MainView] Error saving user subordination:', error)
    if (error.response?.status === 404) {
      ElMessage.error('Сотрудник не найден')
    } else if (error.response?.status === 400) {
      const message = error.response?.data?.message || 'Некорректные данные'
      ElMessage.error(message)
    } else if (error.response?.status === 401) {
      ElMessage.error('Нет доступа для изменения подчиненности')
    } else if (error.response?.status === 403) {
      ElMessage.error('Недостаточно прав для изменения подчиненности')
    } else if (error.response?.status === 409) {
      const message = error.response?.data?.message || 'Обнаружена циклическая зависимость в подчиненности'
      ElMessage.error(message)
    } else {
      ElMessage.error('Ошибка при сохранении подчиненности')
    }
  } finally {
    isLoadingUserSubordination.value = false
  }
}

const handleUserSubordinationClose = () => {
  showUserSubordinationDialog.value = false
  userIdNumber.value = null
  userTabelNumber.value = ''
  availableUsers.value = []
  subordinateUsers.value = []
}

// Request Link Dialog handlers
const openRequestLinkDialog = async (item) => {
  try {
    requestId.value = item.requestId || item['ID заявки'] || item.id
    requestName.value = item.requestNumber || item['Номер заявки'] || item.requestName || `Заявка ${requestId.value}`

    showRequestLinkDialog.value = true
  } catch (error) {
    console.error('[MainView] Error opening request link dialog:', error)
    ElMessage.error('Ошибка при открытии диалога связей заявки')
  }
}

const handleRequestLinkSave = async ({ linkedTaskNumbers, linkedTechActNumbers }) => {
  try {
    await requestLinkAPI.updateRequestLinks(requestId.value, {
      linkedTaskNumbers,
      linkedTechActNumbers
    })

    ElMessage.success('Связи заявки успешно обновлены')
    
    // Refresh data
    await loadDataForView(appStore.currentView)
    
    showRequestLinkDialog.value = false
  } catch (error) {
    console.error('[MainView] Error saving request links:', error)
    if (error.response?.status === 400) {
      ElMessage.error('Заявка не найдена')
    } else if (error.response?.status === 404) {
      ElMessage.error('Заявка не найдена')
    } else {
      ElMessage.error('Ошибка при сохранении связей заявки')
    }
  }
}

const handleRequestLinkClose = () => {
  showRequestLinkDialog.value = false
  requestId.value = null
  requestName.value = ''
}

const getDialogTitle = (dialog) => {
  if (dialog.component === 'TaskEditView') {
    const taskNumber = dialog.record.taskNumber || dialog.record['Номер задачи:']
    return taskNumber ? `Редактирование: Задача №${taskNumber}` : 'Создание новой задачи'
  } else if (dialog.component === 'UserEditView') {
    return dialog.record.id ? 'Редактирование пользователя' : 'Создание пользователя'
  } else if (dialog.component === 'RequestEditView') {
    return dialog.record.id ? 'Редактирование заявки' : 'Создание заявки'
  } else if (dialog.component === 'ProjectEditView') {
    return dialog.record.id ? 'Редактирование проекта' : 'Создание проекта'
  } else if (dialog.component === 'ContractEditView') {
    return dialog.record.id ? 'Редактирование контракта' : 'Создание контракта'
  } else if (dialog.component === 'CustomerEditView') {
    const customerId = dialog.record.customerId || dialog.record.id || dialog.record['ID заказчика:']
    return customerId ? 'Редактирование заказчика' : 'Создание заказчика'
  } else if (dialog.component === 'SiteEditView') {
    const siteId = dialog.record.siteId || dialog.record.id || dialog.record['ID площадки:']
    return siteId ? 'Редактирование площадки' : 'Создание площадки'
  } else if (dialog.component === 'TechActEditView') {
    return dialog.record.id ? 'Редактирование техакта' : 'Создание техакта'
  }
  return 'Редактирование'
}

const getDialogSubtitle = (dialog) => {
  if (dialog.component === 'TaskEditView') {
    return dialog.record.taskName || dialog.record['Наименование задачи:'] || ''
  } else if (dialog.component === 'UserEditView') {
    return dialog.record.name || dialog.record.userFullname || ''
  } else if (dialog.component === 'RequestEditView') {
    return dialog.record.requestNumber || dialog.record['Номер заявки'] || ''
  } else if (dialog.component === 'ProjectEditView') {
    return dialog.record.projectName || dialog.record['Название проекта'] || ''
  } else if (dialog.component === 'ContractEditView') {
    return dialog.record.contractNumber || dialog.record['Номер контракта'] || ''
  } else if (dialog.component === 'CustomerEditView') {
    return dialog.record.customerName 
      || dialog.record['Название заказчика'] 
      || dialog.record['Краткое наименование:'] 
      || ''
  } else if (dialog.component === 'SiteEditView') {
    return dialog.record.siteName 
      || dialog.record['Название площадки'] 
      || dialog.record['Краткое наименование:'] 
      || ''
  } else if (dialog.component === 'TechActEditView') {
    return dialog.record.techActNumber || dialog.record['Номер техакта'] || ''
  }
  return ''
}

const handleEditDialogClose = async (dialogIdOrNothing, shouldReload = false, updatedTaskData = null) => {
  // Handle floating window dialog close (for tasks)
  if (dialogIdOrNothing && typeof dialogIdOrNothing === 'number') {
    const dialogId = dialogIdOrNothing
    const index = openDialogs.value.findIndex(d => d.id === dialogId)
    if (index !== -1) {
      openDialogs.value.splice(index, 1)
    }
    
    // Reload data only if changes were saved
    if (shouldReload) {
      console.log('[MainView] handleEditDialogClose - shouldReload is true')
      console.log('[MainView] Updated task data received:', updatedTaskData)
      console.log('[MainView] Current view:', appStore.currentView)
      
      // Force cache refresh for tasks to get latest data from server
      if (isTaskView(appStore.currentView)) {
        const currentUserId = authStore.user?.userLogin || authStore.user?.username || authStore.user?.id || 'guest'
        
        // If we have the updated task data from the response, update cache directly
        if (updatedTaskData && (updatedTaskData.taskId || updatedTaskData.id)) {
          const updatedTaskId = updatedTaskData.taskId || updatedTaskData.id
          console.log('[MainView] Updating cache with response data for taskId:', updatedTaskId)
          console.log('[MainView] Updated statusName:', updatedTaskData.statusName)
          
          // Get ALL relevant cache keys for this user (main cache + all filtered caches)
          const cacheKeys = [
            `${currentUserId}_all`,           // Main cache (myTasks)
            `${currentUserId}_in_work`,       // In work cache
            `${currentUserId}_done`,          // Done cache
            `${currentUserId}_reviewed`,      // Reviewed cache
            `${currentUserId}_approved`,      // Approved cache
            `${currentUserId}_pending`        // Pending cache
          ]
          
          console.log('[MainView] Updating caches for keys:', cacheKeys)
          
          // Update each relevant cache
          for (const cacheKey of cacheKeys) {
            console.log(`[MainView] Processing cache key: ${cacheKey}`)
            
            // Update IndexedDB cache
            const dbCacheKey = cacheKey.replace(/_.*$/, '_all').replace(`${currentUserId}_`, 'tasks_')
            const cache = await taskCacheService.getCachedTasks(currentUserId)
            
            if (cache && cache.data) {
              // Find and update the task in cache (or insert if missing)
              const taskIndex = cache.data.findIndex(t => 
                t.taskId === updatedTaskId || t.id === updatedTaskId
              )
              
              if (taskIndex >= 0) {
                // Update the task in cache with the response data
                cache.data[taskIndex] = { ...cache.data[taskIndex], ...updatedTaskData }
                console.log(`[MainView] Task updated in IndexedDB cache (${cacheKey}):`, cache.data[taskIndex].statusName)
              } else {
                // Insert new task (created task)
                cache.data.unshift(updatedTaskData)
                console.log(`[MainView] Task inserted into IndexedDB cache (${cacheKey}):`, updatedTaskData.statusName)
              }
              
              // Save updated cache
              await taskCacheService.store.setItem(taskCacheService._getCacheKey(currentUserId), cache)
            }
            
            // Update memory cache too
            if (taskCacheService.memoryCache && taskCacheService.memoryCache[cacheKey]) {
              const memCache = taskCacheService.memoryCache[cacheKey]
              const memTaskIndex = memCache.data.findIndex(t => 
                t.taskId === updatedTaskId || t.id === updatedTaskId
              )
              
              if (memTaskIndex >= 0) {
                memCache.data[memTaskIndex] = { ...memCache.data[memTaskIndex], ...updatedTaskData }
                console.log(`[MainView] Task updated in memory cache (${cacheKey}):`, memCache.data[memTaskIndex].statusName)
              } else {
                memCache.data.unshift(updatedTaskData)
                console.log(`[MainView] Task inserted into memory cache (${cacheKey}):`, updatedTaskData.statusName)
              }
            }
          }
          
          console.log('[MainView] All relevant caches updated with response data')
          
          // For newly created tasks, avoid forced refresh if backend list doesn't include it yet
          if (updatedTaskData.__isCreated) {
            console.log('[MainView] Created task detected - skipping forced refresh to preserve inserted task')
          }
        } else {
          // Fallback: Force full cache refresh if no response data
          console.log('[MainView] No updated task data, force refreshing cache...')
          await taskCacheService.forceRefresh(currentUserId)
        }
      }
      
      // Then reload the view
      console.log('[MainView] Loading data for view:', appStore.currentView)
      await loadDataForView(appStore.currentView)
      console.log('[MainView] Data loaded, tableData.length:', tableData.value.length)
      
      // Restore selection after data is loaded
      setTimeout(() => {
        restoreTableSelection()
      }, 100)
    }
  } else {
    // Handle full-page edit dialog close (for other entities)
    showEditDialog.value = false
    editDialogComponent.value = ''
    selectedEditRecord.value = null
    
    // Reload data for current view
    loadDataForView(appStore.currentView)
  }
}

// Toggle minimize/maximize dialog
const toggleMinimize = (dialogId) => {
  const dialog = openDialogs.value.find(d => d.id === dialogId)
  if (dialog) {
    dialog.isMinimized = !dialog.isMinimized
  }
}

// Bring dialog to front
const bringDialogToFront = (dialogId) => {
  const maxZ = Math.max(...openDialogs.value.map(d => d.zIndex), 10000)
  const dialog = openDialogs.value.find(d => d.id === dialogId)
  if (dialog && dialog.zIndex < maxZ) {
    dialog.zIndex = maxZ + 1
  }
}

// Start dragging the dialog
const startDrag = (e, dialogId) => {
  if (e.target.closest('.titlebar-btn')) {
    // Don't drag if clicking on buttons
    return
  }
  
  isDragging.value = true
  draggingDialogId.value = dialogId
  dragStart.x = e.clientX
  dragStart.y = e.clientY
  
  // Get current position (calculate from center if using transform)
  const dialogEl = e.currentTarget.parentElement
  const rect = dialogEl.getBoundingClientRect()
  
  dialogStart.top = rect.top
  dialogStart.left = rect.left
  
  // Bring dialog to front
  bringDialogToFront(dialogId)
  
  // Add event listeners for drag
  document.addEventListener('mousemove', onDrag)
  document.addEventListener('mouseup', stopDrag)
  
  // Prevent text selection during drag
  e.preventDefault()
}

// Handle dragging with smooth animation
const onDrag = (e) => {
  if (!isDragging.value || !draggingDialogId.value) return
  
  // Cancel previous animation frame if exists
  if (animationFrameId) {
    cancelAnimationFrame(animationFrameId)
  }
  
  // Use requestAnimationFrame for smooth 60fps updates
  animationFrameId = requestAnimationFrame(() => {
    const deltaX = e.clientX - dragStart.x
    const deltaY = e.clientY - dragStart.y
    
    // Update position
    const newTop = dialogStart.top + deltaY
    const newLeft = dialogStart.left + deltaX
    
    // Keep dialog within viewport bounds (with margins)
    const minTop = 0
    const maxTop = window.innerHeight - 100
    const minLeft = 0
    const maxLeft = window.innerWidth - 200
    
    const dialog = openDialogs.value.find(d => d.id === draggingDialogId.value)
    if (dialog) {
      dialog.position = {
        position: 'fixed',
        top: `${Math.max(minTop, Math.min(maxTop, newTop))}px`,
        left: `${Math.max(minLeft, Math.min(maxLeft, newLeft))}px`,
        transform: 'none',
        right: 'auto',
        bottom: 'auto'
      }
    }
  })
}

// Stop dragging
const stopDrag = () => {
  isDragging.value = false
  draggingDialogId.value = null
  
  // Cancel any pending animation frame
  if (animationFrameId) {
    cancelAnimationFrame(animationFrameId)
    animationFrameId = null
  }
  
  document.removeEventListener('mousemove', onDrag)
  document.removeEventListener('mouseup', stopDrag)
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
    
    // Clear all selections first to ensure single selection
    // This prevents double-selection when user clicks and restoration happens
    if (tableRef.value?.clearSelection) {
      tableRef.value.clearSelection()
    }
    
    // Wait a bit before selecting to ensure clear completes
    setTimeout(() => {
      // Update selectedItem first
      selectedItem.value = rowToSelect
      
      // Select the target row using toggleRowSelection (which handles single selection)
      if (tableRef.value?.toggleRowSelection) {
        tableRef.value.toggleRowSelection(rowToSelect, true)
      }
      
      // Set current row for highlighting (after selection)
      if (tableRef.value?.setCurrentRow) {
        tableRef.value.setCurrentRow(rowToSelect)
      }
      
      // Clear the restoration flag after a delay to allow selection to stabilize
      setTimeout(() => {
        isRestoringSelection.value = false
      }, 200)
    }, 100)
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
      // Manual logout: show message and clear cache
      await authStore.logout(true, true)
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
  // Map create commands to component names
  const componentMap = {
    'createTask': 'TaskEditView',
    'createUser': 'UserEditView',
    'createRequest': 'RequestEditView',
    'createProject': 'ProjectEditView',
    'createContract': 'ContractEditView',
    'createCustomer': 'CustomerEditView',
    'createSite': 'SiteEditView',
    'createTechAct': 'TechActEditView'
  }
  
  const componentName = componentMap[command]
  
  if (componentName) {
    openCreateDialog(componentName)
  }
}

const openCreateDialog = (componentName = 'TaskEditView') => {
  // Calculate staggered position for new window
  const offset = (openDialogs.value.length * 30) % 150
  
  const newDialog = {
    id: nextDialogId++,
    component: componentName,
    record: {}, // Empty record for create mode
    isMinimized: false,
    position: {
      position: 'fixed',
      top: `calc(50% + ${offset}px)`,
      left: `calc(50% + ${offset}px)`,
      transform: 'translate(-50%, -50%)',
      right: 'auto',
      bottom: 'auto'
    },
    zIndex: 10000 + openDialogs.value.length
  }
  
  openDialogs.value.push(newDialog)
}

const handleDelete = async () => {
  if (!selectedItem.value) {
    ElMessage.warning('Необходимо выбрать элемент для удаления')
    return
  }

  const currentView = appStore.currentView
  
  // Map view IDs to entity configuration
  const entityConfig = {
    // Task views (feminine - удалена)
    'myTasks': { api: taskManagementAPI, idField: 'taskId', name: 'задачу', nameField: 'taskName', gender: 'f' },
    'inWork': { api: taskManagementAPI, idField: 'taskId', name: 'задачу', nameField: 'taskName', gender: 'f' },
    'done': { api: taskManagementAPI, idField: 'taskId', name: 'задачу', nameField: 'taskName', gender: 'f' },
    'reviewed': { api: taskManagementAPI, idField: 'taskId', name: 'задачу', nameField: 'taskName', gender: 'f' },
    'approved': { api: taskManagementAPI, idField: 'taskId', name: 'задачу', nameField: 'taskName', gender: 'f' },
    'pending': { api: taskManagementAPI, idField: 'taskId', name: 'задачу', nameField: 'taskName', gender: 'f' },
    
    // Employee/User views (masculine - удален)
    'employees': { api: userManagementAPI, idField: 'userIdNumber', name: 'сотрудника', nameField: 'userFullname', gender: 'm' },
    
    // Other entity views
    'contracts': { api: contractManagementAPI, idField: 'contractId', name: 'контракт', nameField: 'contractNumber', gender: 'm' },
    'customers': { api: customerManagementAPI, idField: 'customerId', name: 'заказчика', nameField: 'customerName', gender: 'm' },
    'sites': { api: siteManagementAPI, idField: 'siteId', name: 'площадку', nameField: 'siteName', gender: 'f' },
    'myProjects': { api: projectManagementAPI, idField: 'projectId', name: 'проект', nameField: 'projectName', gender: 'm' },
    'requests': { api: requestManagementAPI, idField: 'requestId', name: 'заявка', nameField: 'requestNumber', gender: 'f' },
    'techActs': { api: techActManagementAPI, idField: 'techActId', name: 'техакт', nameField: 'techActNumber', gender: 'm' }
  }
  
  const entityDisplay = {
    'myTasks': { singular: 'Задача', gender: 'f' },
    'inWork': { singular: 'Задача', gender: 'f' },
    'done': { singular: 'Задача', gender: 'f' },
    'reviewed': { singular: 'Задача', gender: 'f' },
    'approved': { singular: 'Задача', gender: 'f' },
    'pending': { singular: 'Задача', gender: 'f' },
    'employees': { singular: 'Сотрудник', gender: 'm' },
    'contracts': { singular: 'Контракт', gender: 'm' },
    'customers': { singular: 'Заказчик', gender: 'm' },
    'sites': { singular: 'Площадка', gender: 'f' },
    'myProjects': { singular: 'Проект', gender: 'm' },
    'requests': { singular: 'Заявка', gender: 'f' },
    'techActs': { singular: 'Техакт', gender: 'm' }
  }
  
  const config = entityConfig[currentView]
  
  if (!config) {
    ElMessage.warning('Удаление недоступно для данного типа данных')
    return
  }
  
  // Get the ID - try the specific field first, fallback to generic id
  const entityId = selectedItem.value[config.idField] || selectedItem.value.id
  
  if (!entityId) {
    ElMessage.error('Не удалось определить идентификатор элемента')
    return
  }
  
  // Get entity name for confirmation message
  const entityName = selectedItem.value[config.nameField] || selectedItem.value.name || 'элемент'
  
  try {
    // Show confirmation dialog
    await ElMessageBox.confirm(
      `Вы действительно хотите удалить ${config.name} "${entityName}"? Это действие нельзя отменить.`,
      'Подтвердите удаление',
      {
        confirmButtonText: 'Да, удалить',
        cancelButtonText: 'Отмена',
        type: 'warning',
        dangerouslyUseHTMLString: false
      }
    )
    
    isLoading.value = true
    
    // Call the appropriate delete API based on the API object
    let deletePromise = null
    if (config.api.deleteTask) {
      deletePromise = config.api.deleteTask(entityId)
    } else if (config.api.deleteUser) {
      deletePromise = config.api.deleteUser(entityId)
    } else if (config.api.deleteContract) {
      deletePromise = config.api.deleteContract(entityId)
    } else if (config.api.deleteCustomer) {
      deletePromise = config.api.deleteCustomer(entityId)
    } else if (config.api.deleteSite) {
      deletePromise = config.api.deleteSite(entityId)
    } else if (config.api.deleteProject) {
      deletePromise = config.api.deleteProject(entityId)
    } else if (config.api.deleteRequest) {
      deletePromise = config.api.deleteRequest(entityId)
    } else if (config.api.deleteTechAct) {
      deletePromise = config.api.deleteTechAct(entityId)
    }
    
    if (!deletePromise) {
      throw new Error('Delete API method not found')
    }
    
    await deletePromise
    
    // For tasks, invalidate cache
    if (config.api === taskManagementAPI) {
      const currentUserId = authStore.user?.userLogin || authStore.user?.username || authStore.user?.id || 'guest'
      await taskCacheService.forceRefresh(currentUserId)
    }
    
    // Success message
    const display = entityDisplay[currentView]
    const baseName = display?.singular || 'Элемент'
    const suffix = display?.gender === 'f' ? 'а' : ''
    ElMessage.success(`${baseName} успешно удален${suffix}`)
    
    // Clear selection
    selectedItem.value = null
    if (tableRef.value?.clearSelection) {
      tableRef.value.clearSelection()
    }
    
    // Reload data
    await loadDataForView(currentView)
    
  } catch (error) {
    // Handle user cancellation - Element Plus MessageBox throws 'cancel' string
    if (error === 'cancel' || error === 'close' || (typeof error === 'string' && error.toLowerCase().includes('cancel'))) {
      // User cancelled, do nothing
      return
    }
    
    // Handle API errors
    console.error('Delete error:', error)
    
    const apiMessage = (error.response?.data?.message || '').toString()
    const apiMessageLower = apiMessage.toLowerCase()
    const isConstraintError = apiMessageLower.includes('constraint') ||
      apiMessageLower.includes('foreign key') ||
      apiMessageLower.includes('violat')

    if (error.response?.status === 404) {
      const display = entityDisplay[currentView]
      const baseName = display?.singular || 'Элемент'
      const suffix = display?.gender === 'f' ? 'а' : ''
      ElMessage.error(`${baseName} не найден${suffix}`)
    } else if (error.response?.status === 403) {
      ElMessage.error('У вас нет прав для удаления этого элемента')
    } else if (error.response?.status === 409 || isConstraintError) {
      ElMessage.error('Невозможно удалить элемент: существуют связанные записи. Сначала удалите или отвяжите связи.')
    } else {
      const errorMessage = apiMessage || error.message || 'Ошибка при удалении'
      ElMessage.error(errorMessage)
    }
  } finally {
    isLoading.value = false
  }
}

const handleButtonAction = (action) => {
  if (!selectedItem.value) return

  switch (action) {
    case 'delete':
      handleDelete()
      break
    case 'view':
      ElMessage.info('Функция просмотра в разработке')
      break
    case 'edit':
      // Open appropriate edit dialog based on current view
      openEditDialog(appStore.currentView)
      break
    case 'clone':
      ElMessage.info('Функция клонирования в разработке')
      break
    case 'assign':
      handleAssignExecutors()
      break
    case 'plan':
      ElMessage.info('Функция планирования в разработке')
      break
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

const handleResourceReportGenerate = (reportData) => {
  console.log('Resource report generated:', reportData)
  ElMessage.success('Ресурсный отчет успешно сгенерирован')
  // Handle report data display or download here
}

const handleDataCount = (count) => {
  filteredRowCount.value = typeof count === 'number' ? count : 0
}

// Handle assign executors
const handleAssignExecutors = async () => {
  const item = selectedItem.value
  if (!item) {
    ElMessage.warning('Необходимо выбрать элемент')
    return
  }

  // Timesheet doesn't support object links
  if (appStore.currentView === 'timeSheet') {
    ElMessage.warning('Данный функционал недоступен для выбранного элемента')
    return
  }

  // If request selected (navigation: requests), open Request Link dialog
  const isRequestView = appStore.currentView === 'requests'
  if (isRequestView) {
    const itemRequestId = item.requestId || item['ID заявки'] || item.id
    if (itemRequestId) {
      await openRequestLinkDialog(item)
      return
    }
  }

  // If techAct selected (navigation: techActs), open TechAct link dialog
  const isTechActView = appStore.currentView === 'techActs'
  const itemTechActId = item.techActId || item['ID техакта']
  if (isTechActView || itemTechActId) {
    await openTechActLinkDialog(item)
    return
  }

  // If project selected (navigation: myProjects or projects), open Project Access dialog
  const isProjectView = appStore.currentView === 'myProjects' || appStore.currentView === 'projects'
  const itemProjectId = item.projectId || item['ID проекта']
  if (isProjectView || itemProjectId) {
    await openProjectAccessDialog(item)
    return
  }

  // Check if user view for subordination management
  const isUserView = appStore.currentView === 'users'
  const itemUserIdNumber = item.userIdNumber || item['Таб. номер:'] || item['ID сотрудника']
  if (isUserView || itemUserIdNumber) {
    await openUserSubordinationDialog(item)
    return
  }

  // Otherwise, handle task executors
  const taskNumber = item.taskNumber || item['Номер задачи:']
  if (!taskNumber) {
    ElMessage.warning('Данный функционал недоступен для выбранного элемента')
    return
  }

  try {
    isLoadingExecutors.value = true
    currentTaskNumber.value = taskNumber
    
    // Получить исполнителей задачи (включая доступных пользователей)
    const response = await taskExecutorsAPI.getTaskExecutors(taskNumber)
    const data = response.data
    
    // API возвращает executors и availableUsers
    if (data) {
      // Объединяем доступных пользователей (включая уже назначенных)
      // availableUsers содержит всех доступных пользователей
      availableExecutors.value = data.availableUsers || []
      
      // Текущие исполнители задачи (используем поле 'executors')
      selectedExecutors.value = data.executors || []
    } else {
      // Fallback: получить только доступных пользователей
      const usersResponse = await taskExecutorsAPI.getAvailableUsers()
      availableExecutors.value = usersResponse.data || []
      selectedExecutors.value = []
    }
    
    // Показать диалог
    showExecutorDialog.value = true
  } catch (error) {
    console.error('Error loading executors:', error)
    
    if (error.response?.status === 404) {
      ElMessage.error('Задача не найдена')
    } else {
      ElMessage.error('Ошибка при загрузке списка исполнителей')
    }
  } finally {
    isLoadingExecutors.value = false
  }
}

// Обработчик сохранения исполнителей
const handleExecutorSave = async (selected) => {
  console.log('[MainView] handleExecutorSave called with selected:', selected)
  
  const taskNumber = currentTaskNumber.value
  
  console.log('[MainView] Current taskNumber:', taskNumber)
  
  if (!taskNumber) {
    ElMessage.error('Не удалось определить номер задачи')
    return
  }

  try {
    // Подготовить данные для API: массив объектов с userIdNumber
    const executorsData = selected.map(executor => {
      // Если executor уже имеет нужную структуру
      if (executor.userIdNumber) {
        console.log('[MainView] Using executor.userIdNumber:', executor.userIdNumber)
        return { userIdNumber: executor.userIdNumber }
      }
      // Если executor имеет key (из transfer компонента), преобразуем его
      if (executor.key) {
        console.log('[MainView] Using executor.key:', executor.key)
        return { userIdNumber: parseInt(executor.key) || executor.key }
      }
      // Если это просто строка/число
      console.log('[MainView] Using executor as-is:', executor)
      return { userIdNumber: parseInt(executor) || executor }
    })
    
    console.log('[MainView] Prepared executorsData for API:', executorsData)
    
    // Вызов API для обновления исполнителей
    // Backend expects: { userIdNumbers: ["0080", "0319", ...] }
    const requestBody = {
      userIdNumbers: executorsData.map(e => e.userIdNumber || e.key || e)
    }
    console.log('[MainView] Calling taskExecutorsAPI.updateTaskExecutors with body:', requestBody)
    await taskExecutorsAPI.updateTaskExecutors(taskNumber, requestBody)
    
    console.log('[MainView] API call successful')
    ElMessage.success('Исполнители успешно назначены')
    
    // Обновить кэш задач
    const currentUserId = authStore.user?.userLogin || authStore.user?.username || authStore.user?.id || 'guest'
    console.log('[MainView] Refreshing task cache for user:', currentUserId)
    await taskCacheService.forceRefresh(currentUserId)
    
    // Перезагрузить данные текущего представления
    await loadDataForView(appStore.currentView)
    
    // Закрыть диалог
    showExecutorDialog.value = false
    console.log('[MainView] Dialog closed after successful save')
  } catch (error) {
    console.error('[MainView] Error saving executors:', error)
    
    if (error.response?.status === 404) {
      ElMessage.error('Задача не найдена')
    } else if (error.response?.status === 400) {
      const message = error.response?.data?.message || 'Некорректные данные'
      ElMessage.error(message)
    } else {
      ElMessage.error('Ошибка при сохранении исполнителей')
    }
  }
}

// Обработчик закрытия диалога
const handleExecutorDialogClose = () => {
  showExecutorDialog.value = false
  currentTaskNumber.value = null
  availableExecutors.value = []
  selectedExecutors.value = []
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

  // Очищаем поисковый запрос при смене узла
  appStore.searchQuery = ''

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


const handleColumnResize = ({prop, newWidth, oldWidth, viewId}) => {
  // Width is now automatically saved by DataTable component
  // This handler can be used for additional logic if needed
  console.log(`🔧 Column ${prop} resized to ${newWidth}px for view ${viewId}`)
  console.log('📊 Current view:', appStore.currentView)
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
      const existingData = existingResponse.data.data || existingResponse.data || []
      tableData.value = normalizeRowsId(existingData, viewId)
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
    const isParent = !isLeafNode(viewId)

    if (isParent && viewId !== 'myTasks') {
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
      console.log('[MainView] LoadDataForView - tasks received:', tasks?.length)
      
      // Check for the task that was just edited
      const selectedTaskId = selectedItem.value?.taskId || selectedItem.value?.id
      if (selectedTaskId && tasks) {
        const updatedTask = tasks.find(t => t.taskId === selectedTaskId || t.id === selectedTaskId)
        console.log('[MainView] LoadDataForView - Looking for task ID:', selectedTaskId)
        console.log('[MainView] LoadDataForView - Found updated task:', updatedTask ? {
          taskId: updatedTask.taskId,
          id: updatedTask.id,
          statusName: updatedTask.statusName,
          taskName: updatedTask.taskName,
          allKeys: Object.keys(updatedTask)
        } : 'NOT FOUND')
      }
      
      if (tasks && tasks.length > 0) {
        console.log('[MainView] LoadDataForView - First task sample:', {
          taskId: tasks[0].taskId,
          statusName: tasks[0].statusName,
          taskName: tasks[0].taskName
        })
      }
      
      // CRITICAL: Use markRaw to prevent deep reactivity for 7770 objects
      // This prevents Vue from creating Proxy for each task (huge performance gain!)
      const normalizedTasks = normalizeRowsId(tasks, viewId)
      const nonReactiveTasks = normalizedTasks.map(task => markRaw(task))
      tableData.value = nonReactiveTasks
      console.log('[MainView] LoadDataForView - tableData set, length:', tableData.value.length)
      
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
      
      // Transform techActs data: map statusName to techActState for table display
      const transformedData = viewId === 'techActs' 
        ? responseData.map(item => {
          // Map statusName to techActState if it exists
          if (item.statusName && !item.techActState) {
            return { ...item, techActState: item.statusName }
          }
          return item
        })
        : responseData
      
      // Use markRaw to prevent deep reactivity for large datasets (performance boost!)
      const normalizedData = normalizeRowsId(transformedData, viewId)
      const nonReactiveData = normalizedData.map(item => markRaw(item))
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
      techActState: {width: 120},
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
      // For "My Tasks", always refresh regardless of statusFilter
      if (appStore.currentView === 'myTasks') {
        // When viewing "My Tasks", reload all tasks from cache to show all updates
        const currentUserId = authStore.user?.userLogin || authStore.user?.username || authStore.user?.id || 'guest'
        
        // Store current selection
        const currentSelectedId = selectedItem.value?.id
        
        // Reload data from cache service (will get all tasks regardless of status)
        taskCacheService.syncTasks(currentUserId, null).then(tasks => {
          console.log('[MainView] Cache update handler - tasks received:', tasks?.length)
          
          // Find the updated task
          if (currentSelectedId) {
            const currentTableTask = tableData.value.find(t => t.id === currentSelectedId || t.taskId === currentSelectedId)
            const taskId = currentTableTask?.taskId || currentSelectedId
            console.log('[MainView] Cache update handler - Looking for taskId:', taskId, 'currentSelectedId:', currentSelectedId)
            
            const updatedTask = tasks?.find(t => t.taskId === taskId || t.id === taskId || t.id === currentSelectedId)
            console.log('[MainView] Cache update handler - Found updated task:', updatedTask ? {
              taskId: updatedTask.taskId,
              id: updatedTask.id,
              statusName: updatedTask.statusName,
              taskName: updatedTask.taskName
            } : 'NOT FOUND')
            
            // Check current table data
            console.log('[MainView] Cache update handler - Current table task:', currentTableTask ? {
              taskId: currentTableTask.taskId,
              id: currentTableTask.id,
              statusName: currentTableTask.statusName,
              taskName: currentTableTask.taskName
            } : 'NOT FOUND')
          }
          
          const nonReactiveTasks = tasks?.map(task => markRaw(task)) || []
          tableData.value = nonReactiveTasks
          console.log('[MainView] Cache update handler - tableData updated, length:', tableData.value.length)
          
          // Check after setting
          if (currentSelectedId) {
            const taskId = tableData.value.find(t => t.id === currentSelectedId)?.taskId || currentSelectedId
            const afterUpdate = tableData.value.find(t => t.taskId === taskId || t.id === taskId || t.id === currentSelectedId)
            console.log('[MainView] Cache update handler - After update, task:', afterUpdate ? {
              taskId: afterUpdate.taskId,
              id: afterUpdate.id,
              statusName: afterUpdate.statusName
            } : 'NOT FOUND')
          }
          
          // Restore selection if possible
          if (currentSelectedId) {
            nextTick(() => {
              const selectedRow = tableData.value.find(row => row.id === currentSelectedId)
              if (selectedRow) {
                selectedItem.value = selectedRow
                console.log('[MainView] Cache update handler - Restored selection:', {
                  taskId: selectedRow.taskId,
                  id: selectedRow.id,
                  statusName: selectedRow.statusName
                })
                restoreTableSelection()
              } else {
                console.log('[MainView] Cache update handler - Could not find row to restore:', currentSelectedId)
              }
            })
          }
        })
      } else if (currentStatusFilter === updateInfo.statusFilter) {
        // For specific status views, update with the provided data
        const currentSelectedId = selectedItem.value?.id
        
        // Update table data
        tableData.value = updateInfo.data
        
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

onUnmounted(() => {
  // Cleanup: clear all active requests and timeouts
  activeRequests.value.clear()
  requestTimeouts.value.forEach(timeoutId => clearTimeout(timeoutId))
  requestTimeouts.value.clear()
  
  // Cancel any active dragging animation
  if (animationFrameId) {
    cancelAnimationFrame(animationFrameId)
  }
  
  // Remove drag event listeners if still attached
  document.removeEventListener('mousemove', onDrag)
  document.removeEventListener('mouseup', stopDrag)
  
  // Unsubscribe from cache updates
  if (unsubscribeFromCacheUpdates) {
    unsubscribeFromCacheUpdates()
  }
})
</script>

<style scoped>
.main-container {
  height: 100%;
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

/* Keep selected node highlighted even when tree loses focus */
:deep(.el-tree-node.is-current > .el-tree-node__content) {
  background-color: #e6f7ff !important;
  color: #1890ff !important;
  font-weight: 600 !important;
}

:deep(.el-tree-node.is-current > .el-tree-node__content:hover) {
  background-color: #bae7ff !important;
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

/* Non-modal backdrop - no visual backdrop, just positioning container */
.edit-dialog-backdrop {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 9999;
  pointer-events: none; /* Allow clicking through to main UI */
}

.edit-view-container {
  position: fixed;
  width: 750px;
  max-width: 90vw;
  height: auto;
  max-height: calc(100vh - 40px);
  background: white;
  overflow: hidden; /* No scrolling on container itself */
  border-radius: 8px;
  box-shadow: 
    0 30px 80px rgba(0, 0, 0, 0.4),
    0 10px 25px rgba(0, 0, 0, 0.25),
    0 0 0 1px rgba(0, 0, 0, 0.1);
  border: none;
  display: flex;
  flex-direction: column;
  pointer-events: auto; /* Dialog itself captures events */
  z-index: 10000;
  
  /* Floating window appearance */
  min-width: 650px;
  min-height: 60px;
  
  /* Smooth transitions */
  transition: height 0.3s ease, opacity 0.2s ease, box-shadow 0.2s ease;
  will-change: transform, top, left;
  
  /* Hardware acceleration for smooth movement */
  transform: translate3d(0, 0, 0);
  backface-visibility: hidden;
  perspective: 1000px;
}

/* Ensure Element Plus dropdowns and poppers appear above edit dialogs */
.edit-view-container :deep(.el-select-dropdown),
.edit-view-container :deep(.el-popper),
.edit-view-container :deep(.el-date-picker__popper),
.edit-view-container :deep(.el-picker__popper),
.edit-view-container :deep(.el-tooltip__popper),
.edit-view-container :deep(.el-popover) {
  z-index: 20001 !important;
}

/* Global z-index fix for all calendars and dropdowns in edit views */
:global(.edit-view-container .el-picker__popper),
:global(.edit-view-container .el-date-picker__popper),
:global(.edit-view-container .el-select-dropdown),
:global(.edit-view-container .el-popper) {
  z-index: 20001 !important;
}

.edit-view-container:not(.dragging) {
  transition: 
    height 0.3s ease, 
    opacity 0.2s ease, 
    box-shadow 0.2s ease, 
    top 0.15s cubic-bezier(0.2, 0.8, 0.2, 1),
    left 0.15s cubic-bezier(0.2, 0.8, 0.2, 1);
}

.edit-view-container.dragging {
  transition: box-shadow 0.15s ease;
  box-shadow: 
    0 40px 100px rgba(0, 0, 0, 0.5),
    0 15px 35px rgba(0, 0, 0, 0.3),
    0 0 0 1px rgba(0, 0, 0, 0.15);
  cursor: grabbing !important;
  opacity: 0.98;
}

.edit-view-container.minimized {
  height: 60px !important;
  min-height: 60px;
}

/* Full-page edit view overlay */
.edit-view-container[data-full-page] {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  width: 100%;
  height: 100%;
  max-width: 100%;
  max-height: 100%;
  border-radius: 0;
  z-index: 1000;
  overflow-y: auto;
  background: white;
}

/* Title bar (draggable area) */
.edit-dialog-titlebar {
  padding: 12px 16px;
  background: linear-gradient(to bottom, #f8f9fa, #e9ecef);
  border-bottom: 1px solid #dee2e6;
  display: flex;
  justify-content: space-between;
  align-items: center;
  cursor: move;
  user-select: none;
  flex-shrink: 0;
  border-radius: 8px 8px 0 0;
  transition: background 0.2s ease;
}

.edit-dialog-titlebar:hover {
  background: linear-gradient(to bottom, #ffffff, #f0f2f5);
}

.dragging .edit-dialog-titlebar {
  cursor: grabbing;
  background: linear-gradient(to bottom, #e9ecef, #dee2e6);
}

.titlebar-content {
  display: flex;
  align-items: center;
  flex: 1;
  min-width: 0;
}

.titlebar-info {
  display: flex;
  flex-direction: column;
  min-width: 0;
  flex: 1;
}

.titlebar-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.titlebar-subtitle {
  font-size: 12px;
  font-weight: normal;
  color: #909399;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  margin-top: 2px;
}

.titlebar-buttons {
  display: flex;
  gap: 6px;
  flex-shrink: 0;
}

.titlebar-btn {
  width: 28px !important;
  height: 28px !important;
  padding: 0 !important;
  background: white !important;
  border: 1px solid #ced4da !important;
  transition: all 0.2s ease;
}

.titlebar-btn:hover {
  background: #f8f9fa !important;
  transform: scale(1.05);
}

.minimize-btn:hover {
  border-color: #0d6efd !important;
  color: #0d6efd;
}

.minimize-icon {
  font-size: 18px;
  font-weight: bold;
  line-height: 1;
}

.close-btn:hover {
  border-color: #dc3545 !important;
  color: #dc3545;
  background: #ffe5e7 !important;
}

/* Content area */
.edit-dialog-content {
  flex: 1;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  transition: opacity 0.1s ease;
}

.dragging .edit-dialog-content {
  pointer-events: none; /* Prevent interaction during drag */
  opacity: 0.95;
}

/* Animation for dialog appearance */
.edit-dialog-fade-enter-active,
.edit-dialog-fade-leave-active {
  transition: all 0.3s ease;
}

.edit-dialog-fade-enter-from {
  opacity: 0;
  transform: scale(0.9);
}

.edit-dialog-fade-leave-to {
  opacity: 0;
  transform: scale(0.9);
}

.edit-dialog-fade-move {
  transition: transform 0.3s ease;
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
