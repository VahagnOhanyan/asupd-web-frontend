<template>
  <div class="timesheet-container">
    <el-card class="timesheet-card">
      <template #header>
        <div class="card-header">
          <h2>Табель рабочего времени</h2>
        </div>
      </template>
      
      <div class="timesheet-content">
        <!-- Фильтры -->
        <div class="filters-section">
          <el-form :model="filters" inline>
            <el-form-item label="Период">
              <el-date-picker
                v-model="filters.dateRange"
                type="monthrange"
                range-separator="до"
                start-placeholder="Начало"
                end-placeholder="Конец"
                @change="handleDateChange"
              />
            </el-form-item>
            
            <el-form-item label="Сотрудник">
              <el-select
                v-model="filters.employee"
                placeholder="Выберите сотрудника"
                clearable
                @change="handleEmployeeChange"
              >
                <el-option
                  v-for="employee in employeeOptions"
                  :key="employee.value"
                  :label="employee.label"
                  :value="employee.value"
                />
              </el-select>
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="loadTimeSheet">
                Загрузить
              </el-button>
              <el-button @click="exportToExcel">
                Экспорт в Excel
              </el-button>
            </el-form-item>
          </el-form>
        </div>
        
        <!-- Таблица табеля -->
        <div class="table-section">
          <el-table
            :data="timeSheetData"
            :loading="loading"
            border
            stripe
            height="500"
          >
            <el-table-column prop="date" label="Дата" width="120" />
            <el-table-column prop="employee" label="Сотрудник" min-width="200" />
            <el-table-column prop="project" label="Проект" min-width="150" />
            <el-table-column prop="task" label="Задача" min-width="200" />
            <el-table-column prop="hours" label="Часы" width="80" align="center" />
            <el-table-column prop="description" label="Описание" min-width="200" />
            <el-table-column label="Действия" width="120" fixed="right">
              <template #default="{ row }">
                <el-button size="small" @click="editEntry(row)">
                  Редактировать
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </el-card>
    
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
        <el-form-item label="Дата" prop="date">
          <el-date-picker
            v-model="editForm.date"
            type="date"
            style="width: 100%"
          />
        </el-form-item>
        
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
        
        <el-form-item label="Часы" prop="hours">
          <el-input-number
            v-model="editForm.hours"
            :min="0"
            :max="24"
            :precision="1"
            style="width: 100%"
          />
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'

// Refs
const editFormRef = ref()
const loading = ref(false)
const editDialogVisible = ref(false)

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

const filters = reactive({
  dateRange: [],
  employee: ''
})

const editForm = reactive({
  date: null,
  employee: '',
  project: '',
  task: '',
  hours: 0,
  description: ''
})

const editRules = {
  date: [
    { required: true, message: 'Выберите дату', trigger: 'change' }
  ],
  employee: [
    { required: true, message: 'Выберите сотрудника', trigger: 'change' }
  ],
  project: [
    { required: true, message: 'Выберите проект', trigger: 'change' }
  ],
  task: [
    { required: true, message: 'Введите название задачи', trigger: 'blur' }
  ],
  hours: [
    { required: true, message: 'Введите количество часов', trigger: 'blur' }
  ]
}

// Methods
const handleDateChange = (dateRange) => {
  console.log('Date range changed:', dateRange)
}

const handleEmployeeChange = (employee) => {
  console.log('Employee changed:', employee)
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

const editEntry = (row) => {
  Object.assign(editForm, row)
  editDialogVisible.value = true
}

const saveEntry = async () => {
  if (!editFormRef.value) return
  
  try {
    await editFormRef.value.validate()
    
    // Simulate API call
    await new Promise(resolve => setTimeout(resolve, 500))
    
    ElMessage.success('Запись сохранена')
    editDialogVisible.value = false
    loadTimeSheet() // Reload data
  } catch (error) {
    console.error('Validation error:', error)
  }
}

onMounted(() => {
  loadTimeSheet()
})
</script>

<style scoped>
.timesheet-container {
  padding: 20px;
}

.timesheet-card {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.card-header h2 {
  margin: 0;
  color: #2c3e50;
}

.filters-section {
  margin-bottom: 20px;
  padding: 16px;
  background: #f8f9fa;
  border-radius: 4px;
}

.table-section {
  margin-top: 20px;
}

:deep(.el-table) {
  font-size: 14px;
}

:deep(.el-table th) {
  background-color: #fafafa;
  color: #606266;
  font-weight: 600;
}
</style>
