<template>
  <el-dialog
    v-model="visible"
    title="Табель рабочего времени"
    width="90%"
    :before-close="handleClose"
    :show-close="false"
    align-center
    class="timesheet-dialog"
  >
      
      <div class="timesheet-content">
        <!-- Month Navigation -->
        <div class="month-navigation">
          <el-button 
            @click="goToPreviousMonth" 
            icon="ArrowLeft"
            size="small"
            circle
            class="nav-button compact-nav"
          />
          <div class="month-display">
            <span class="current-month">{{ currentMonthName }}</span>
          </div>
          <el-button 
            @click="goToNextMonth" 
            icon="ArrowRight"
            size="small"
            circle
            class="nav-button compact-nav"
          />
        </div>
        
        <!-- Фильтры -->
        <div class="filters-section">
          <div class="filter-controls">
            <div class="filter-item">
              <label class="filter-label">Сотрудник</label>
              <el-select
                v-model="filters.employee"
                placeholder="Все"
                clearable
                @change="handleFilterChange"
                @clear="handleFilterClear('employee')"
              >
                <el-option
                  v-for="employee in employeeOptions"
                  :key="employee.value"
                  :label="employee.label"
                  :value="employee.value"
                />
              </el-select>
            </div>
            
            <div class="filter-item">
              <label class="filter-label">Проект</label>
              <el-select
                v-model="filters.project"
                placeholder="Все"
                clearable
                @change="handleFilterChange"
                @clear="handleFilterClear('project')"
              >
                <el-option
                  v-for="project in projectOptions"
                  :key="project.value"
                  :label="project.label"
                  :value="project.value"
                />
              </el-select>
            </div>
            
            <div class="filter-item">
              <label class="filter-label">Задача</label>
              <el-select
                v-model="filters.task"
                placeholder="Все"
                clearable
                @change="handleFilterChange"
                @clear="handleFilterClear('task')"
                :loading="tasksLoading"
              >
                <el-option
                  v-for="task in taskOptions"
                  :key="task.value"
                  :label="task.label"
                  :value="task.value"
                />
              </el-select>
            </div>
            
            
            <div class="filter-item">
              <label class="filter-label">Этап</label>
              <el-select
                v-model="filters.stage"
                placeholder="Все"
                clearable
                @change="handleFilterChange"
                @clear="handleFilterClear('stage')"
              >
                <el-option
                  v-for="stage in stageOptions"
                  :key="stage.value"
                  :label="stage.label"
                  :value="stage.value"
                />
              </el-select>
            </div>
            
            <div class="filter-actions">
              <el-button 
                v-if="hasActiveFilters" 
                size="small" 
                @click="clearAllFilters"
                class="clear-filters-btn"
              >
                Очистить фильтры
              </el-button>
            </div>
          </div>
          
        </div>
        
        <!-- Таблица табеля -->
        <div class="table-section" :class="{ 'edit-mode': isEditMode }">
          <div class="table-controls">
            <div class="table-controls-left">
              <el-button 
                :type="isEditMode ? 'success' : 'default'"
                @click="toggleEditMode" 
                icon="Edit"
              >
                {{ isEditMode ? 'Завершить редактирование' : 'Редактировать' }}
              </el-button>
              <el-button 
                type="primary" 
                @click="addNewRecord" 
                icon="Plus"
                :disabled="!isEditMode"
              >
                Добавить запись
              </el-button>
              <el-button 
                type="success" 
                @click="saveAllChanges" 
                icon="Document"
                :disabled="!isEditMode"
              >
                Сохранить все
              </el-button>
            </div>
            <div class="column-fix-controls">
              <span class="fix-label">Закрепить колонки:</span>
              <el-checkbox v-model="fixProject">
                Проект
              </el-checkbox>
              <el-checkbox v-model="fixTask">
                Задача
              </el-checkbox>
              <el-checkbox v-model="fixStage">
                Этап
              </el-checkbox>
            </div>
          </div>
          <el-table
            :data="filteredTimeSheetData"
            :loading="loading"
            border
            stripe
            height="500"
            @click="disableAllEditing"
            @sort-change.stop="handleSortChange"
            :class="{ 
              'fixed-project': fixProject, 
              'fixed-task': fixTask,
              'fixed-stage': fixStage,
              'fixed-both': fixProject && fixTask,
              'fixed-all': fixProject && fixTask && fixStage
            }"
          >
            <el-table-column prop="employee" label="Сотрудник" width="150" fixed="left" sortable="custom" />
            <el-table-column prop="project" label="Проект" width="120" sortable="custom" />
            <el-table-column prop="task" label="Задача" width="200" sortable="custom" />
            <el-table-column prop="stage" label="Этап" width="120" sortable="custom" />
            <el-table-column 
              v-for="dayCol in dayColumns" 
              :key="dayCol.prop"
              :prop="dayCol.prop" 
              :label="dayCol.label" 
              :width="dayCol.width"
              :align="dayCol.align"
            >
              <template #default="{ row }">
                <div
                  class="day-cell"
                  :class="{ 
                    'editable': row[`${dayCol.prop}_editable`],
                    'currently-editing': currentlyEditingCell && 
                                       currentlyEditingCell[0] === row && 
                                       currentlyEditingCell[1] === dayCol.prop,
                    'edit-disabled': !isEditMode
                  }"
                  @click.stop="isEditMode ? enableCellEdit(row, dayCol.prop) : null"
                >
                  <el-input-number
                    v-if="row[`${dayCol.prop}_editable`]"
                    v-model="row[dayCol.prop]"
                    :min="0"
                    :max="24"
                    :precision="1"
                    size="small"
                    :controls="false"
                    @blur="disableCellEdit(row, dayCol.prop)"
                    @click.stop
                    style="width: 100%"
                    autofocus
                  />
                  <span v-else class="day-value">
                    {{ row[dayCol.prop] || 0 }}
                  </span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="totalHours" label="Итого" width="80" align="center" sortable="custom" />
            <el-table-column label="Действия" width="180" align="center" fixed="right">
              <template #default="{ row }">
                <el-button 
                  size="small" 
                  type="primary"
                  @click="editEntry(row)"
                  icon="Edit"
                  :disabled="!isEditMode"
                />
                <el-button 
                  size="small" 
                  type="success"
                  @click="saveRow(row)"
                  icon="Document"
                  :disabled="!isEditMode"
                />
                <el-button 
                  size="small" 
                  type="danger"
                  @click="deleteRow(row)"
                  icon="Delete"
                  :disabled="!isEditMode"
                />
              </template>
            </el-table-column>
          </el-table>
        </div>
        
        <!-- Bottom Actions -->
        <div class="bottom-actions">
          <div class="left-buttons">
            <el-button type="success" @click="exportToExcel" icon="Download">
              Экспорт в Excel
            </el-button>
          </div>
          <div class="right-buttons">
            <el-button @click="handleClose">
              Отмена
            </el-button>
          </div>
        </div>
      </div>
    
    <!-- Диалог редактирования записи -->
    <el-dialog
      v-model="editDialogVisible"
      title="Редактирование записи табеля"
      width="600px"
    >
      <el-form
        ref="editFormRef"
        :model="editForm"
        :rules="editRules"
        label-width="120px"
      >
        <el-form-item label="Сотрудник" prop="employee">
          <el-select
            v-model="editForm.employee"
            style="width: 100%"
          >
            <el-option
              v-for="employee in employeeOptions"
              :key="employee.value"
              :label="employee.label"
              :value="employee.value"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="Проект" prop="project">
          <el-select
            v-model="editForm.project"
            style="width: 100%"
          >
            <el-option
              v-for="project in projectOptions"
              :key="project.value"
              :label="project.label"
              :value="project.value"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="Задача" prop="task">
          <el-input
            v-model="editForm.task"
            placeholder="Введите название задачи"
          />
        </el-form-item>
        
        <el-form-item label="Этап" prop="stage">
          <el-select
            v-model="editForm.stage"
            style="width: 100%"
          >
            <el-option
              v-for="stage in stageOptions"
              :key="stage.value"
              :label="stage.label"
              :value="stage.value"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="Описание" prop="description">
          <el-input
            v-model="editForm.description"
            type="textarea"
            :rows="3"
            placeholder="Введите описание работы"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="editDialogVisible = false">
          Отмена
        </el-button>
        <el-button type="primary" @click="saveEntry">
          Сохранить
        </el-button>
      </template>
    </el-dialog>
    
    <!-- Диалог добавления записи -->
    <el-dialog
      v-model="addDialogVisible"
      title="Добавление записи табеля"
      width="600px"
    >
      <el-form
        ref="addFormRef"
        :model="addForm"
        :rules="addRules"
        label-width="120px"
      >
        <el-form-item label="Сотрудник" prop="employee">
          <el-select
            v-model="addForm.employee"
            style="width: 100%"
          >
            <el-option
              v-for="employee in employeeOptions"
              :key="employee.value"
              :label="employee.label"
              :value="employee.value"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="Проект" prop="project">
          <el-select
            v-model="addForm.project"
            style="width: 100%"
          >
            <el-option
              v-for="project in projectOptions"
              :key="project.value"
              :label="project.label"
              :value="project.value"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="Задача" prop="task">
          <el-input
            v-model="addForm.task"
            placeholder="Введите название задачи"
          />
        </el-form-item>
        
        <el-form-item label="Этап" prop="stage">
          <el-select
            v-model="addForm.stage"
            style="width: 100%"
          >
            <el-option
              v-for="stage in stageOptions"
              :key="stage.value"
              :label="stage.label"
              :value="stage.value"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="Описание" prop="description">
          <el-input
            v-model="addForm.description"
            type="textarea"
            :rows="3"
            placeholder="Введите описание работы"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="addDialogVisible = false">
          Отмена
        </el-button>
        <el-button type="primary" @click="saveNewEntry">
          Добавить
        </el-button>
      </template>
    </el-dialog>
    
    <!-- Confirm Dialog -->
    <el-dialog
      v-model="confirmDialogVisible"
      title="Подтверждение"
      width="400px"
      center
    >
      <div style="text-align: center; padding: 20px 0;">
        <el-icon size="48" color="#e6a23c" style="margin-bottom: 16px;">
          <Warning />
        </el-icon>
        <p style="font-size: 16px; margin: 0;">{{ confirmMessage }}</p>
      </div>
      
      <template #footer>
        <div style="text-align: center;">
          <el-button @click="confirmDialogVisible = false">
            Отмена
          </el-button>
          <el-button type="primary" @click="executeConfirmAction">
            Подтвердить
          </el-button>
        </div>
      </template>
    </el-dialog>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, onMounted, computed, watch, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { Download, ArrowLeft, ArrowRight, Edit, Document, Plus, Delete, Warning } from '@element-plus/icons-vue'
import { taskAPI } from '@/api'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  selectedRecord: {
    type: Object,
    default: () => ({})
  }
})

const emit = defineEmits(['update:modelValue'])

// Dialog visibility
const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

// Refs
const editFormRef = ref()
const addFormRef = ref()
const loading = ref(false)
const editDialogVisible = ref(false)
const addDialogVisible = ref(false)
const fixProject = ref(false)
const fixTask = ref(false)
const fixStage = ref(false)
const currentlyEditingCell = ref(null) // Track which cell is currently being edited
const isEditMode = ref(false) // Track edit mode state
const confirmDialogVisible = ref(false)
const confirmAction = ref(null)
const confirmMessage = ref('')
const currentSort = ref({ prop: null, order: null, column: null }) // Track current sorting state

// Task loading
const tasksLoading = ref(false)

// Data
const timeSheetData = ref([])
const employeeOptions = ref([
  { value: 'emp1', label: 'Иванов И.И.' },
  { value: 'emp2', label: 'Петров П.П.' },
  { value: 'emp3', label: 'Сидоров С.С.' }
])

const projectOptions = ref([
  { value: 'proj1', label: 'Проект 1' },
  { value: 'proj2', label: 'Проект 2' },
  { value: 'proj3', label: 'Проект 3' }
])

const taskOptions = ref([
  { value: 'task1', label: 'Задача Проект 1' },
  { value: 'task2', label: 'Задача Проект 2' },
  { value: 'task3', label: 'Задача Проект 3' }
])

const stageOptions = ref([
  { value: 'stage1', label: 'Этап 1' },
  { value: 'stage2', label: 'Этап 2' },
  { value: 'stage3', label: 'Этап 3' },
  { value: 'stage4', label: 'Этап 4' }
])

// Current month navigation
const currentMonth = ref(new Date())
const currentMonthName = computed(() => {
  const monthYear = currentMonth.value.toLocaleDateString('ru-RU', { 
    month: 'long', 
    year: 'numeric' 
  })
  // Capitalize first letter of month
  return monthYear.charAt(0).toUpperCase() + monthYear.slice(1)
})

// Day columns for the current month
const dayColumns = computed(() => {
  const year = currentMonth.value.getFullYear()
  const month = currentMonth.value.getMonth() + 1
  const daysInMonth = new Date(year, month, 0).getDate()
  
  const columns = []
  for (let day = 1; day <= daysInMonth; day++) {
    columns.push({
      prop: `day${day}`,
      label: day.toString(),
      width: 80,
      align: 'center'
    })
  }
  return columns
})

const filters = reactive({
  employee: '',
  project: '',
  task: '',
  stage: ''
})

const editForm = reactive({
  employee: '',
  project: '',
  task: '',
  stage: '',
  description: ''
})

const addForm = reactive({
  employee: '',
  project: '',
  task: '',
  stage: '',
  description: ''
})

const editRules = {
  employee: [
    { required: true, message: 'Выберите сотрудника', trigger: 'change' }
  ],
  project: [
    { required: true, message: 'Выберите проект', trigger: 'change' }
  ],
  task: [
    { required: true, message: 'Введите название задачи', trigger: 'blur' }
  ],
  stage: [
    { required: true, message: 'Выберите этап', trigger: 'change' }
  ],
  description: [
    { required: true, message: 'Введите описание работы', trigger: 'blur' }
  ]
}

const addRules = {
  employee: [
    { required: true, message: 'Выберите сотрудника', trigger: 'change' }
  ],
  project: [
    { required: true, message: 'Выберите проект', trigger: 'change' }
  ],
  task: [
    { required: true, message: 'Введите название задачи', trigger: 'blur' }
  ],
  stage: [
    { required: true, message: 'Выберите этап', trigger: 'change' }
  ],
  description: [
    { required: true, message: 'Введите описание работы', trigger: 'blur' }
  ]
}

// Methods
const handleDateChange = (dateRange) => {
  console.log('Date range changed:', dateRange)
}

// Load tasks from API
const loadTasks = async () => {
  tasksLoading.value = true
  try {
    // Load all tasks at once
    const response = await taskAPI.getTasks({})
    const tasks = response.data.data || response.data || []
    
    // Convert to options format
    taskOptions.value = tasks.map(task => ({
      value: task.taskId,
      label: `${task.taskId} - ${task.taskName || 'Без названия'}`
    }))
    
    console.log(`Загружено всех задач: ${tasks.length}`)
  } catch (error) {
    console.error('Ошибка загрузки задач:', error)
    ElMessage.error('Ошибка загрузки задач из API')
    // Fallback to default static data
    taskOptions.value = [
      { value: 'task1', label: 'Задача Проект 1' },
      { value: 'task2', label: 'Задача Проект 2' },
      { value: 'task3', label: 'Задача Проект 3' }
    ]
  } finally {
    tasksLoading.value = false
  }
}



const loadTimeSheet = async () => {
  loading.value = true
  try {
    // Simulate API call
    await new Promise(resolve => setTimeout(resolve, 1000))
    
    // Mock data
    timeSheetData.value = [
      {
        id: 1,
        date: '2024-01-15',
        employee: 'Иванов И.И.',
        project: 'Проект 1',
        task: 'Разработка модуля',
        hours: 8,
        description: 'Разработка пользовательского интерфейса'
      },
      {
        id: 2,
        date: '2024-01-16',
        employee: 'Петров П.П.',
        project: 'Проект 2',
        task: 'Тестирование',
        hours: 6,
        description: 'Модульное тестирование компонентов'
      }
    ]
    
    ElMessage.success('Табель загружен')
  } catch (error) {
    ElMessage.error('Ошибка загрузки табеля')
  } finally {
    loading.value = false
  }
}

const exportToExcel = () => {
  ElMessage.info('Функция экспорта в Excel в разработке')
}

const handleClose = () => {
  visible.value = false
}

// Month navigation functions
const goToPreviousMonth = () => {
  const newDate = new Date(currentMonth.value)
  newDate.setMonth(newDate.getMonth() - 1)
  currentMonth.value = newDate
  loadTimeSheetForMonth()
}

const goToNextMonth = () => {
  const newDate = new Date(currentMonth.value)
  newDate.setMonth(newDate.getMonth() + 1)
  currentMonth.value = newDate
  loadTimeSheetForMonth()
}

const loadTimeSheetForMonth = () => {
  // Load timesheet data for the current month
  const year = currentMonth.value.getFullYear()
  const month = currentMonth.value.getMonth() + 1
  const daysInMonth = new Date(year, month, 0).getDate()
  
  // Generate sample data for the month
  const sampleData = []
  const employees = [
    { value: 'emp1', label: 'Иванов И.И.' },
    { value: 'emp2', label: 'Петров П.П.' },
    { value: 'emp3', label: 'Сидоров С.С.' }
  ]
  const projects = [
    { value: 'proj1', label: 'Проект 1' },
    { value: 'proj2', label: 'Проект 2' },
    { value: 'proj3', label: 'Проект 3' }
  ]
  const tasks = [
    { value: 'task1', label: 'Задача Проект 1' },
    { value: 'task2', label: 'Задача Проект 2' },
    { value: 'task3', label: 'Задача Проект 3' }
  ]
  const stages = [
    { value: 'stage1', label: 'Этап 1' },
    { value: 'stage2', label: 'Этап 2' },
    { value: 'stage3', label: 'Этап 3' },
    { value: 'stage4', label: 'Этап 4' }
  ]
  
  employees.forEach((employee, empIndex) => {
    projects.forEach((project, projIndex) => {
      const task = tasks[projIndex]
      const stage = stages[projIndex % stages.length] // Cycle through stages
      const row = {
        id: `${empIndex}-${projIndex}`,
        employee: employee.label,
        employeeValue: employee.value,
        project: project.label,
        projectValue: project.value,
        task: task.label,
        taskValue: task.value,
        stage: stage.label,
        stageValue: stage.value,
        totalHours: 0
      }
      
      // Initialize day columns with random hours
      for (let day = 1; day <= daysInMonth; day++) {
        const date = new Date(year, month - 1, day)
        // Only add hours for weekdays
        if (date.getDay() !== 0 && date.getDay() !== 6) {
          const hours = Math.floor(Math.random() * 8) + 1
          row[`day${day}`] = hours
          row[`day${day}_editable`] = false // Default to disabled
          row.totalHours += hours
        } else {
          row[`day${day}`] = 0
          row[`day${day}_editable`] = false // Default to disabled
        }
      }
      
      sampleData.push(row)
    })
  })
  
  timeSheetData.value = sampleData
}

const editEntry = (row) => {
  // Pre-populate form with row data
  editForm.employee = row.employeeValue || ''
  editForm.project = row.projectValue || ''
  editForm.task = row.task || ''
  editForm.stage = row.stageValue || ''
  editForm.description = row.description || ''
  
  editDialogVisible.value = true
}

// Cell editing functions
const enableCellEdit = (row, prop) => {
  // Only allow editing in edit mode
  if (!isEditMode.value) {
    return
  }
  
  // First, disable any currently editing cell
  if (currentlyEditingCell.value) {
    const [currentRow, currentProp] = currentlyEditingCell.value
    currentRow[`${currentProp}_editable`] = false
  }
  
  // Enable the new cell for editing
  row[`${prop}_editable`] = true
  currentlyEditingCell.value = [row, prop]
}

const disableCellEdit = (row, prop) => {
  row[`${prop}_editable`] = false
  // Clear the currently editing cell if it's the same one
  if (currentlyEditingCell.value && 
      currentlyEditingCell.value[0] === row && 
      currentlyEditingCell.value[1] === prop) {
    currentlyEditingCell.value = null
  }
}

// Function to disable all editing when clicking outside
const disableAllEditing = () => {
  if (currentlyEditingCell.value) {
    const [row, prop] = currentlyEditingCell.value
    disableCellEdit(row, prop)
  }
}

// Filter methods
const handleFilterChange = () => {
  // Filtering is handled by computed property
}

const handleSortChange = ({ column, prop, order }, event) => {
  // Stop event bubbling to prevent MainView from handling this event
  if (event) {
    event.stopPropagation()
  }
  
  if (order === null) {
    // Reset sorting
    currentSort.value = { prop: null, order: null, column: null }
  } else {
    currentSort.value = { prop, order, column }
  }
}

const handleFilterClear = (filterName) => {
  filters[filterName] = ''
}

const clearAllFilters = () => {
  filters.employee = ''
  filters.project = ''
  filters.task = ''
  filters.stage = ''
}

// Column fixing functions
const toggleColumnFix = () => {
  // This will be handled by CSS classes
  console.log('Column fix toggled:', { fixProject: fixProject.value, fixTask: fixTask.value })
}

const saveRow = (row) => {
  showConfirmDialog(
    `Вы уверены, что хотите сохранить изменения для записи "${row.employee}"?`,
    () => {
      // Save individual row data
      ElMessage.success('Строка сохранена')
    }
  )
}

const saveNewEntry = async () => {
  if (!addFormRef.value) return
  
  try {
    await addFormRef.value.validate()
    
    // Get selected options
    const selectedEmployee = employeeOptions.value.find(emp => emp.value === addForm.employee)
    const selectedProject = projectOptions.value.find(proj => proj.value === addForm.project)
    const selectedStage = stageOptions.value.find(stage => stage.value === addForm.stage)
    
    // Create new record
    const year = currentMonth.value.getFullYear()
    const month = currentMonth.value.getMonth() + 1
    const daysInMonth = new Date(year, month, 0).getDate()
    
    const newRecord = {
      id: `new-${Date.now()}`,
      employee: selectedEmployee?.label || addForm.employee,
      employeeValue: addForm.employee,
      project: selectedProject?.label || addForm.project,
      projectValue: addForm.project,
      task: addForm.task,
      taskValue: addForm.task.toLowerCase().replace(/\s+/g, '_'),
      stage: selectedStage?.label || addForm.stage,
      stageValue: addForm.stage,
      description: addForm.description,
      totalHours: 0
    }
    
    // Initialize day columns
    for (let day = 1; day <= daysInMonth; day++) {
      newRecord[`day${day}`] = 0
      newRecord[`day${day}_editable`] = false
    }
    
    // Add to the beginning of the array
    timeSheetData.value.unshift(newRecord)
    
    addDialogVisible.value = false
    ElMessage.success('Новая запись добавлена')
  } catch (error) {
    console.error('Validation failed:', error)
  }
}

const deleteRow = (row) => {
  showConfirmDialog(
    `Вы уверены, что хотите удалить запись для сотрудника "${row.employee}"?`,
    () => {
      // Find and remove the row
      const index = timeSheetData.value.findIndex(item => item.id === row.id)
      if (index > -1) {
        timeSheetData.value.splice(index, 1)
        ElMessage.success('Запись удалена')
      }
    }
  )
}

const toggleEditMode = () => {
  if (isEditMode.value) {
    // If exiting edit mode, show confirm dialog
    showConfirmDialog(
      'Вы уверены, что хотите завершить редактирование? Все несохраненные изменения будут потеряны.',
      () => {
        isEditMode.value = false
        disableAllEditing()
        ElMessage.success('Режим редактирования выключен')
      }
    )
  } else {
    // Entering edit mode
    isEditMode.value = true
    ElMessage.success('Режим редактирования включен')
  }
}

const saveAllChanges = () => {
  showConfirmDialog(
    'Вы уверены, что хотите сохранить все изменения?',
    () => {
      // Save all changes logic here
      ElMessage.success('Все изменения сохранены')
    }
  )
}

const showConfirmDialog = (message, action) => {
  confirmMessage.value = message
  confirmAction.value = action
  confirmDialogVisible.value = true
}

const executeConfirmAction = () => {
  if (confirmAction.value) {
    confirmAction.value()
  }
  confirmDialogVisible.value = false
  confirmAction.value = null
}

const addNewRecord = () => {
  // Reset form and open dialog
  addForm.employee = ''
  addForm.project = ''
  addForm.task = ''
  addForm.stage = ''
  addForm.description = ''
  addDialogVisible.value = true
}

// Pre-populate form when dialog opens
const prePopulateForm = () => {
  if (props.selectedRecord && Object.keys(props.selectedRecord).length > 0) {
    // Pre-populate the main form with selected record data
    Object.assign(filters, {
      employee: props.selectedRecord.employee,
      dateRange: props.selectedRecord.dateRange
    })
    
    // Pre-populate edit form if needed
    Object.assign(editForm, props.selectedRecord)
  }
}

// Watch for dialog opening to pre-populate
watch(() => props.modelValue, (newValue) => {
  if (newValue) {
    prePopulateForm()
    // Load tasks when dialog opens
    loadTasks()
  }
})

// Watch for changes in day values to recalculate total
watch(timeSheetData, (newData) => {
  newData.forEach(row => {
    let total = 0
    const daysInMonth = new Date(currentMonth.value.getFullYear(), currentMonth.value.getMonth() + 1, 0).getDate()
    for (let day = 1; day <= daysInMonth; day++) {
      total += row[`day${day}`] || 0
    }
    row.totalHours = total
  })
}, { deep: true })

// Filtered data
const filteredTimeSheetData = computed(() => {
  let filtered = timeSheetData.value

  if (filters.employee) {
    filtered = filtered.filter(row => 
      row.employeeValue === filters.employee
    )
  }

  if (filters.project) {
    filtered = filtered.filter(row => 
      row.projectValue === filters.project
    )
  }

  if (filters.task) {
    filtered = filtered.filter(row => 
      row.taskValue === filters.task
    )
  }

  if (filters.stage) {
    filtered = filtered.filter(row => 
      row.stageValue === filters.stage
    )
  }

  // Apply sorting
  if (currentSort.value.prop && currentSort.value.order) {
    filtered = filtered.sort((a, b) => {
      const aVal = a[currentSort.value.prop]
      const bVal = b[currentSort.value.prop]
      
      // Handle null/undefined values
      if (aVal === null || aVal === undefined) return 1
      if (bVal === null || bVal === undefined) return -1
      
      // Try to convert to numbers for numeric comparison
      const aNum = Number(aVal)
      const bNum = Number(bVal)
      
      let comparison = 0
      
      // If both values are valid numbers, compare numerically
      if (!isNaN(aNum) && !isNaN(bNum) && aVal !== '' && bVal !== '') {
        comparison = aNum - bNum
      } else {
        // Try to parse as dates
        const aDate = new Date(aVal)
        const bDate = new Date(bVal)
        
        if (!isNaN(aDate.getTime()) && !isNaN(bDate.getTime())) {
          // Both are valid dates
          comparison = aDate.getTime() - bDate.getTime()
        } else {
          // String comparison (case-insensitive)
          const aStr = String(aVal).toLowerCase()
          const bStr = String(bVal).toLowerCase()
          
          if (aStr < bStr) comparison = -1
          else if (aStr > bStr) comparison = 1
          else comparison = 0
        }
      }
      
      return currentSort.value.order === 'ascending' ? comparison : -comparison
    })
  }

  return filtered
})

// Check if there are active filters
const hasActiveFilters = computed(() => {
  return filters.employee || filters.project || filters.task || filters.stage
})

const saveEntry = async () => {
  if (!editFormRef.value) return
  
  try {
    await editFormRef.value.validate()
    
    // Update the row in the table
    const rowIndex = timeSheetData.value.findIndex(row => 
      row.employeeValue === editForm.employee && 
      row.projectValue === editForm.project
    )
    
    if (rowIndex !== -1) {
      // Update the row
      timeSheetData.value[rowIndex].employee = employeeOptions.value.find(emp => emp.value === editForm.employee)?.label || editForm.employee
      timeSheetData.value[rowIndex].project = projectOptions.value.find(proj => proj.value === editForm.project)?.label || editForm.project
      timeSheetData.value[rowIndex].task = editForm.task
      timeSheetData.value[rowIndex].stage = stageOptions.value.find(stage => stage.value === editForm.stage)?.label || editForm.stage
      timeSheetData.value[rowIndex].stageValue = editForm.stage
      timeSheetData.value[rowIndex].description = editForm.description
    }
    
    editDialogVisible.value = false
    ElMessage.success('Запись обновлена')
  } catch (error) {
    console.error('Validation failed:', error)
  }
}

// Watch for column fixing changes
watch([fixProject, fixTask, fixStage], () => {
  // Force re-render of table to apply CSS changes
  nextTick(() => {
    console.log('Column fixing toggled:', { 
      fixProject: fixProject.value, 
      fixTask: fixTask.value, 
      fixStage: fixStage.value 
    })
  })
})

onMounted(() => {
  loadTimeSheetForMonth()
})
</script>

<style scoped>
/* Dialog Container */
:deep(.el-dialog) {
  border-radius: 12px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}

:deep(.el-dialog__header) {
  display: none;
}

:deep(.el-dialog__body) {
  padding: 0;
}

:deep(.el-dialog__footer) {
  padding: 0;
  border-top: none;
}


.timesheet-content {
  padding: 24px;
  background-color: #ffffff;
}

/* Month Navigation */
.month-navigation {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  margin-top: -8px;
  margin-bottom: 4px;
  padding: 4px 12px;
  background: transparent;
  border: none;
  position: relative;
}

.month-display {
  display: flex;
  align-items: center;
  justify-content: center;
  min-width: 120px;
  position: relative;
  z-index: 1;
}

.current-month {
  font-size: 14px;
  font-weight: 600;
  color: #495057;
  text-align: center;
  letter-spacing: 0.3px;
}

.nav-button {
  background: #ffffff !important;
  border: 1px solid #dee2e6 !important;
  color: #495057 !important;
  transition: all 0.3s ease !important;
  position: relative;
  z-index: 1;
}

.nav-button:hover {
  background: #e9ecef !important;
  border-color: #adb5bd !important;
  transform: translateY(-1px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.15) !important;
}

.nav-button:active {
  transform: translateY(0);
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1) !important;
}

.compact-nav {
  width: 28px !important;
  height: 28px !important;
  padding: 0 !important;
}

.compact-nav .el-icon {
  font-size: 12px !important;
}

/* Bottom Actions */
.bottom-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 20px;
  padding: 16px;
  background: #f8f9fa;
  border-radius: 8px;
}

.left-buttons {
  display: flex;
  gap: 12px;
}

.right-buttons {
  display: flex;
  gap: 12px;
}

.filters-section {
  background: white;
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  padding: 16px;
  margin-bottom: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.filter-controls {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px;
  align-items: end;
}

.filter-item {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 4px;
  min-width: 200px;
}

.filter-label {
  font-size: 12px;
  color: #606266;
  font-weight: 500;
  white-space: nowrap;
  margin-bottom: 2px;
}

.filter-item .el-input,
.filter-item .el-select {
  width: 100%;
  min-width: 180px;
  max-width: 250px;
}

.filter-item .el-input .el-input__wrapper,
.filter-item .el-select .el-select__wrapper {
  height: 32px;
}

.filter-actions {
  display: flex;
  align-items: end;
  justify-content: flex-end;
  min-width: 200px;
}

.clear-filters-btn {
  height: 32px;
  font-size: 12px;
}


.table-section {
  margin-top: 20px;
  transition: all 0.3s ease;
}

.table-section.edit-mode {
  border: 2px solid #67c23a;
  border-radius: 8px;
  padding: 8px;
  background-color: #f0f9ff;
}

.table-controls {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  padding: 8px 0;
}

.table-controls-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.column-fix-controls {
  display: flex;
  align-items: center;
  gap: 8px;
}

.fix-label {
  font-weight: 600;
  color: #606266;
  margin-right: 8px;
}

.fix-info {
  font-size: 12px;
  color: #909399;
  font-style: italic;
  margin-left: 8px;
}

/* Fixed columns styling */
.fixed-project .el-table__header-wrapper,
.fixed-project .el-table__body-wrapper,
.fixed-task .el-table__header-wrapper,
.fixed-task .el-table__body-wrapper,
.fixed-both .el-table__header-wrapper,
.fixed-both .el-table__body-wrapper {
  overflow-x: auto;
}

/* Always fixed columns (Employee and Actions) */
.el-table__header th:first-child,
.el-table__body td:first-child {
  position: sticky;
  left: 0;
  background: #fafafa;
  z-index: 15;
  border-right: 2px solid #e4e7ed;
  box-shadow: 2px 0 4px rgba(0, 0, 0, 0.1);
}

.el-table__header th:last-child,
.el-table__body td:last-child {
  position: sticky;
  right: 0;
  background: #fafafa;
  z-index: 15;
  border-left: 2px solid #e4e7ed;
  box-shadow: -2px 0 4px rgba(0, 0, 0, 0.1);
}

/* Project column fixing */
.fixed-project .el-table__header th:nth-child(2),
.fixed-project .el-table__body td:nth-child(2) {
  position: sticky !important;
  left: 150px !important;
  background: #fafafa !important;
  z-index: 14 !important;
  border-right: 2px solid #e4e7ed !important;
  box-shadow: 2px 0 4px rgba(0, 0, 0, 0.1) !important;
}

/* Project column fixing - alternative approach */
.fixed-project :deep(.el-table__header-wrapper) th:nth-child(2),
.fixed-project :deep(.el-table__body-wrapper) td:nth-child(2) {
  position: sticky !important;
  left: 150px !important;
  background: #fafafa !important;
  z-index: 14 !important;
  border-right: 2px solid #e4e7ed !important;
  box-shadow: 2px 0 4px rgba(0, 0, 0, 0.1) !important;
}

/* Task column fixing */
.fixed-task .el-table__header th:nth-child(3),
.fixed-task .el-table__body td:nth-child(3) {
  position: sticky !important;
  left: 270px !important;
  background: #fafafa !important;
  z-index: 13 !important;
  border-right: 2px solid #e4e7ed !important;
  box-shadow: 2px 0 4px rgba(0, 0, 0, 0.1) !important;
}

/* Task column fixing - alternative approach */
.fixed-task :deep(.el-table__header-wrapper) th:nth-child(3),
.fixed-task :deep(.el-table__body-wrapper) td:nth-child(3) {
  position: sticky !important;
  left: 270px !important;
  background: #fafafa !important;
  z-index: 13 !important;
  border-right: 2px solid #e4e7ed !important;
  box-shadow: 2px 0 4px rgba(0, 0, 0, 0.1) !important;
}

/* Stage column fixing */
.fixed-stage .el-table__header th:nth-child(4),
.fixed-stage .el-table__body td:nth-child(4) {
  position: sticky !important;
  left: 470px !important;
  background: #fafafa !important;
  z-index: 12 !important;
  border-right: 2px solid #e4e7ed !important;
  box-shadow: 2px 0 4px rgba(0, 0, 0, 0.1) !important;
}

/* Stage column fixing - alternative approach */
.fixed-stage :deep(.el-table__header-wrapper) th:nth-child(4),
.fixed-stage :deep(.el-table__body-wrapper) td:nth-child(4) {
  position: sticky !important;
  left: 470px !important;
  background: #fafafa !important;
  z-index: 12 !important;
  border-right: 2px solid #e4e7ed !important;
  box-shadow: 2px 0 4px rgba(0, 0, 0, 0.1) !important;
}

/* Both columns fixed */
.fixed-both .el-table__header th:nth-child(2),
.fixed-both .el-table__body td:nth-child(2) {
  position: sticky;
  left: 150px;
  background: #fafafa;
  z-index: 14;
  border-right: 2px solid #e4e7ed;
  box-shadow: 2px 0 4px rgba(0, 0, 0, 0.1);
}

.fixed-both .el-table__header th:nth-child(3),
.fixed-both .el-table__body td:nth-child(3) {
  position: sticky;
  left: 270px;
  background: #fafafa;
  z-index: 13;
  border-right: 2px solid #e4e7ed;
  box-shadow: 2px 0 4px rgba(0, 0, 0, 0.1);
}

/* Hover effects for fixed cells */
.el-table__body tr:hover td:first-child,
.el-table__body tr:hover td:last-child {
  background: #f5f7fa !important;
}

.fixed-project .el-table__body tr:hover td:nth-child(2) {
  background: #f5f7fa !important;
}

.fixed-task .el-table__body tr:hover td:nth-child(3) {
  background: #f5f7fa !important;
}

.fixed-both .el-table__body tr:hover td:nth-child(2),
.fixed-both .el-table__body tr:hover td:nth-child(3) {
  background: #f5f7fa !important;
}

:deep(.el-table) {
  font-size: 14px;
}

/* Day cell styling */
.day-cell {
  width: 100%;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  border-radius: 4px;
  transition: all 0.2s ease;
  position: relative;
}

.day-cell:hover {
  background-color: #f5f7fa;
  border: 1px solid #e4e7ed;
}

.day-cell.editable {
  background-color: #fff;
  border: 1px solid #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
}

.day-cell.currently-editing {
  background-color: #f0f9ff;
  border: 2px solid #409eff;
  box-shadow: 0 0 0 3px rgba(64, 158, 255, 0.3);
  transform: scale(1.02);
  z-index: 10;
  position: relative;
}

.day-cell.edit-disabled {
  cursor: not-allowed;
  opacity: 0.6;
}

.day-cell.edit-disabled:hover {
  background-color: #f5f7fa;
  border: 1px solid #e4e7ed;
  transform: none;
}

.day-value {
  font-size: 14px;
  color: #606266;
  font-weight: 500;
  min-width: 20px;
  text-align: center;
}

.day-cell:hover .day-value {
  color: #409eff;
  font-weight: 600;
}

:deep(.el-table th) {
  background-color: #fafafa;
  color: #606266;
  font-weight: 600;
}
</style>
