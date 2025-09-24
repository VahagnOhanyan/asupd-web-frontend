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
            Создать <el-icon><ArrowDown /></el-icon>
          </el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item 
                v-if="canCreate('contract')" 
                command="createContract"
              >
                Контракт
              </el-dropdown-item>
              <el-dropdown-item 
                v-if="canCreate('request')" 
                command="createRequest"
              >
                Заявку
              </el-dropdown-item>
              <el-dropdown-item 
                v-if="canCreate('techAct')" 
                command="createTechAct"
              >
                ТехАкт
              </el-dropdown-item>
              <el-dropdown-item 
                v-if="canCreate('project')" 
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
              <el-dropdown-item divided />
              <el-dropdown-item 
                v-if="canCreate('customer')" 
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
            </el-dropdown-menu>
          </template>
        </el-dropdown>
        
        <el-button 
          :disabled="!selectedItem" 
          @click="handleButtonAction('delete')"
        >
          <el-icon><Delete /></el-icon>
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
          <el-icon><Edit /></el-icon>
        </el-button>
        
        <el-button 
          :disabled="!selectedItem" 
          @click="handleButtonAction('clone')"
        >
          <el-icon><CopyDocument /></el-icon>
        </el-button>
        
        <el-button @click="handleButtonAction('assign')">
          Связи объекта
        </el-button>
        
        <el-dropdown @command="handleReportAction">
          <el-button>
            Отчеты <el-icon><ArrowDown /></el-icon>
          </el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="periodReport">Отчет по проекту</el-dropdown-item>
              <el-dropdown-item 
                v-if="canViewReport('resource')" 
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
        
        <el-divider direction="vertical" />
        
        <span class="search-label">Поиск в таблице:</span>
        <el-input
          v-model="appStore.searchQuery"
          placeholder="Введите значение"
          style="width: 230px"
          @input="handleSearch"
        />
        
        <span class="system-label">{{ systemInfo }}</span>
        
        <el-button 
          :disabled="!canNavigateBack" 
          @click="handleNavigation('back')"
        >
          <el-icon><ArrowLeft /></el-icon>
        </el-button>
        
        <el-button 
          :disabled="!canNavigateForward" 
          @click="handleNavigation('forward')"
        >
          <el-icon><ArrowRight /></el-icon>
        </el-button>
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
          @node-click="handleTreeNodeClick"
          class="navigation-tree"
        />
      </div>
      
      <!-- Main Content Area -->
      <div class="main-content">
        <!-- Filters Toolbar -->
        <div class="filters-toolbar" v-if="showFilters">
          <div class="filter-container">
            <span class="filter-label">Заказчик</span>
            <el-select
              v-model="appStore.filters.customer"
              multiple
              placeholder="Выберите заказчиков"
              style="width: 120px"
            />
            
            <span class="filter-label">Контракт</span>
            <el-select
              v-model="appStore.filters.contract"
              multiple
              placeholder="Выберите контракты"
              style="width: 120px"
            />
            
            <span class="filter-label">Проект</span>
            <el-select
              v-model="appStore.filters.project"
              multiple
              placeholder="Выберите проекты"
              style="width: 120px"
            />
            
            <span class="filter-label">Заявка</span>
            <el-select
              v-model="appStore.filters.request"
              multiple
              placeholder="Выберите заявки"
              style="width: 120px"
            />
            
            <span class="filter-label">ТехАкт</span>
            <el-select
              v-model="appStore.filters.techAct"
              multiple
              placeholder="Выберите техакты"
              style="width: 120px"
            />
            
            <el-button type="primary" @click="applyFilters">
              Применить
            </el-button>
            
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
            
            <el-button @click="handleExport">
              Экспорт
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
        </div>
        
        <!-- Data Table -->
        <div class="data-table">
          <!-- Error State -->
          <div v-if="error && !isLoading" class="error-state">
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
          <div v-else-if="!isLoading && tableData.length === 0 && !error" class="empty-state">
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
            :loading="isLoading"
            :selectable="true"
            :show-column-controls="true"
            :enable-resizing="true"
            :enable-sorting="true"
            :enable-filtering="true"
            :default-sort="{ prop: 'id', order: 'ascending' }"
            height="100%"
            stripe
            @selection-change="handleSelectionChange"
            @row-click="handleRowClick"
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
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { 
  ArrowDown, 
  Delete, 
  Edit, 
  CopyDocument, 
  ArrowLeft, 
  ArrowRight 
} from '@element-plus/icons-vue'
import { useAuthStore } from '../stores/auth'
import { useAppStore } from '../stores/app'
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
import { generateColumns, getColumnSet } from '../constants/columnMapping'
import DataTable from '../components/DataTable.vue'

const router = useRouter()
const authStore = useAuthStore()
const appStore = useAppStore()

// Refs
const treeRef = ref()
const tableRef = ref()

// State
const isLoading = ref(false)
const selectedItem = ref(null)
const statusChange = ref('')
const hasChanges = ref(false)
const canNavigateBack = ref(false)
const canNavigateForward = ref(false)
const error = ref(null)

// Computed
const userRole = computed(() => authStore.user?.role || 'user')
const systemInfo = computed(() => `Система: ${authStore.user?.site || 'Не определена'}`)
const showFilters = computed(() => appStore.currentView !== 'references')
const isParentNode = computed(() => (nodeId) => !isLeafNode(nodeId))

// Tree data
const treeData = ref([
  {
    id: 'management',
    label: 'Менеджмент',
    children: [
      { id: 'contracts', label: 'Контракты' },
      { id: 'requests', label: 'Заявки' },
      { id: 'techActs', label: 'ТехАкты' },
      { id: 'myProjects', label: 'Мои проекты' }
    ]
  },
  {
    id: 'myTasks',
    label: 'Мои задачи',
    children: [
      { id: 'inWork', label: 'В работе' },
      { id: 'done', label: 'Выполнено' },
      { id: 'reviewed', label: 'Проверено' },
      { id: 'approved', label: 'Утверждено' },
      { id: 'pending', label: 'В ожидании' }
    ]
  },
  {
    id: 'references',
    label: 'Справочники',
    children: [
      { id: 'employees', label: 'Сотрудники' },
      { id: 'customers', label: 'Заказчики' },
      { id: 'sites', label: 'Площадки' }
    ]
  },
  { id: 'timeSheet', label: 'Табель' }
])

const treeProps = {
  children: 'children',
  label: 'label'
}

const expandedKeys = ref(['management', 'myTasks', 'references'])

// Table data
const tableData = ref([])
const tableColumns = ref([])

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
    site: ['admin']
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
    createSite: '/site'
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
      ElMessage.info('Функция просмотра в разработке')
      break
    case 'edit':
      ElMessage.info('Функция редактирования в разработке')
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

const handleReportAction = (command) => {
  ElMessage.info(`Функция отчета ${command} в разработке`)
}

const handleSearch = () => {
  // Перезагружаем данные с новым поисковым запросом
  loadDataForView(appStore.currentView)
}

const handleNavigation = (direction) => {
  ElMessage.info(`Навигация ${direction} в разработке`)
}

const handleTreeNodeClick = (data) => {
  // Обновляем текущий вид в store
  appStore.setCurrentView(data.id)
  
  // Загружаем данные для выбранного узла
  loadDataForView(data.id)
  
  // Очищаем выбранный элемент при смене вида
  selectedItem.value = null
}

const handleSelectionChange = (selection) => {
  selectedItem.value = selection.length > 0 ? selection[0] : null
}

const handleRowClick = (row) => {
  selectedItem.value = row
}

const handleSortChange = ({ column, prop, order }) => {
  console.log('Sort changed:', { column, prop, order })
  // Implement server-side sorting if needed
  loadDataForView(appStore.currentView)
}

const handleColumnResize = ({ prop, newWidth, oldWidth }) => {
  console.log('Column resized:', { prop, newWidth, oldWidth })
  // Save column width preferences to localStorage
  const savedWidths = JSON.parse(localStorage.getItem('columnWidths') || '{}')
  savedWidths[prop] = newWidth
  localStorage.setItem('columnWidths', JSON.stringify(savedWidths))
}

const handleColumnVisibilityChange = ({ prop, visible }) => {
  console.log('Column visibility changed:', { prop, visible })
  // Save column visibility preferences to localStorage
  const savedVisibility = JSON.parse(localStorage.getItem('columnVisibility') || '{}')
  savedVisibility[prop] = visible
  localStorage.setItem('columnVisibility', JSON.stringify(savedVisibility))
}

const handleTableExport = ({ data, columns }) => {
  console.log('Export table:', { data, columns })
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

    let response
    const params = {
      ...appStore.filters,
      search: appStore.searchQuery
    }

    // Для задач не добавляем параметр assignedToCurrentUser, так как пользователь уже в токене
    if (viewId === 'myTasks') {
      // Загружаем все задачи для родительского узла "Мои задачи"
      response = await taskAPI.getTasks(params)
    } else {
      // Для дочерних узлов задач добавляем фильтр по статусу
      switch (viewId) {
        case 'contracts':
          response = await contractAPI.getContracts(params)
          break
        case 'requests':
          response = await requestAPI.getRequests(params)
          break
        case 'techActs':
          response = await techActAPI.getTechActs(params)
          break
        case 'myProjects':
          response = await projectAPI.getProjects({ ...params, assignedToMe: true })
          break
        case 'inWork':
          response = await taskAPI.getTasks({ ...params, status: 'in_work' })
          break
        case 'done':
          response = await taskAPI.getTasks({ ...params, status: 'done' })
          break
        case 'reviewed':
          response = await taskAPI.getTasks({ ...params, status: 'reviewed' })
          break
        case 'approved':
          response = await taskAPI.getTasks({ ...params, status: 'approved' })
          break
        case 'pending':
          response = await taskAPI.getTasks({ ...params, status: 'pending' })
          break
        case 'employees':
          response = await employeeAPI.getEmployees(params)
          break
        case 'customers':
          response = await customerAPI.getCustomers(params)
          break
        case 'sites':
          response = await siteAPI.getSites(params)
          break
        case 'timeSheet':
          response = await timeSheetAPI.getTimeSheets(params)
          break
        default:
          // Для неизвестных узлов показываем пустую таблицу
          tableData.value = []
          tableColumns.value = []
          isLoading.value = false
          return
      }
    }

    // Обновляем данные таблицы
    tableData.value = response.data.data || response.data || []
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
    myTasks: { taskName: { minWidth: 200 }, projectName: { width: 150 }, customerName: { width: 150 }, contractNumber: { width: 120 }, startDate: { width: 120 }, endDate: { width: 120 }, intensity: { width: 120 }, statusName: { width: 100 } },
    contracts: { contractNumber: { width: 120 }, customerName: { width: 150 }, projectName: { width: 150 }, statusName: { width: 100 }, startDate: { width: 120 }, endDate: { width: 120 }, intensity: { width: 120 } },
    requests: { requestNumber: { width: 120 }, taskName: { minWidth: 200 }, customerName: { width: 150 }, statusName: { width: 100 }, taskIncomeDate: { width: 120 }, intensity: { width: 120 } },
    techActs: { techActNumber: { width: 120 }, taskName: { minWidth: 200 }, projectName: { width: 150 }, statusName: { width: 100 }, taskIncomeDate: { width: 120 } },
    myProjects: { projectName: { minWidth: 200 }, customerName: { width: 150 }, statusName: { width: 100 }, startDate: { width: 120 }, endDate: { width: 120 }, intensity: { width: 120 } },
    inWork: { taskName: { minWidth: 200 }, projectName: { width: 150 }, customerName: { width: 150 }, startDate: { width: 120 }, endDate: { width: 120 }, intensity: { width: 120 } },
    done: { taskName: { minWidth: 200 }, projectName: { width: 150 }, customerName: { width: 150 }, endDate: { width: 120 }, intensity: { width: 120 } },
    reviewed: { taskName: { minWidth: 200 }, projectName: { width: 150 }, customerName: { width: 150 }, endDate: { width: 120 }, intensity: { width: 120 } },
    approved: { taskName: { minWidth: 200 }, projectName: { width: 150 }, customerName: { width: 150 }, endDate: { width: 120 }, intensity: { width: 120 } },
    pending: { taskName: { minWidth: 200 }, projectName: { width: 150 }, customerName: { width: 150 }, taskIncomeDate: { width: 120 }, intensity: { width: 120 } },
    employees: { userFullname: { minWidth: 200 }, userTel: { width: 120 }, userEmail: { width: 200 }, userRoleName: { width: 150 }, userActivityName: { width: 150 } },
    customers: { customerName: { minWidth: 200 }, customerFullName: { width: 150 }, userEmail: { width: 200 }, userTel: { width: 120 }, userAdress: { minWidth: 200 } },
    sites: { siteName: { minWidth: 200 }, userAdress: { minWidth: 200 }, userTel: { width: 120 }, statusName: { width: 100 } },
    timeSheet: { userFullname: { minWidth: 200 }, projectName: { width: 150 }, startDate: { width: 120 }, intensity: { width: 120 }, taskState: { width: 150 } }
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

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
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

.search-label,
.system-label {
  font-weight: 600;
  color: #606266;
  white-space: nowrap;
}
</style>
