<template>
  <div class="reports-container">
    <el-card class="reports-card">
      <template #header>
        <div class="card-header">
          <h2>Отчеты</h2>
        </div>
      </template>
      
      <div class="reports-content">
        <!-- Выбор типа отчета -->
        <div class="report-type-selection">
          <el-radio-group v-model="selectedReportType" @change="handleReportTypeChange">
            <el-radio-button label="period">Отчет по проекту</el-radio-button>
            <el-radio-button label="resource">Ресурсный отчет</el-radio-button>
            <el-radio-button label="efficiency">Эффективность сотрудников</el-radio-button>
            <el-radio-button label="asupd1c">Отчёт табелей АСУ ПД vs 1С</el-radio-button>
          </el-radio-group>
        </div>
        
        <!-- Параметры отчета -->
        <div class="report-parameters">
          <el-form :model="reportParams" label-width="120px" inline>
            <!-- Общие параметры -->
            <el-form-item label="Период с">
              <el-date-picker
                v-model="reportParams.dateFrom"
                type="date"
                placeholder="Выберите дату"
              />
            </el-form-item>
            
            <el-form-item label="Период по">
              <el-date-picker
                v-model="reportParams.dateTo"
                type="date"
                placeholder="Выберите дату"
              />
            </el-form-item>
            
            <!-- Параметры для отчета по проекту -->
            <template v-if="selectedReportType === 'period'">
              <el-form-item label="Проект">
                <el-select
                  v-model="reportParams.project"
                  placeholder="Выберите проект"
                  clearable
                >
                  <el-option
                    v-for="project in projectOptions"
                    :key="project.value"
                    :label="project.label"
                    :value="project.value"
                  />
                </el-select>
              </el-form-item>
            </template>
            
            <!-- Параметры для ресурсного отчета -->
            <template v-if="selectedReportType === 'resource'">
              <el-form-item label="Сотрудник">
                <el-select
                  v-model="reportParams.employee"
                  placeholder="Выберите сотрудника"
                  clearable
                >
                  <el-option
                    v-for="employee in employeeOptions"
                    :key="employee.value"
                    :label="employee.label"
                    :value="employee.value"
                  />
                </el-select>
              </el-form-item>
              
              <el-form-item label="Площадка">
                <el-select
                  v-model="reportParams.site"
                  placeholder="Выберите площадку"
                  clearable
                >
                  <el-option
                    v-for="site in siteOptions"
                    :key="site.value"
                    :label="site.label"
                    :value="site.value"
                  />
                </el-select>
              </el-form-item>
            </template>
            
            <!-- Параметры для отчета по эффективности -->
            <template v-if="selectedReportType === 'efficiency'">
              <el-form-item label="Отдел">
                <el-select
                  v-model="reportParams.department"
                  placeholder="Выберите отдел"
                  clearable
                >
                  <el-option
                    v-for="dept in departmentOptions"
                    :key="dept.value"
                    :label="dept.label"
                    :value="dept.value"
                  />
                </el-select>
              </el-form-item>
            </template>
            
            <!-- Кнопки действий -->
            <el-form-item>
              <el-button type="primary" @click="generateReport" :loading="generating">
                Сформировать отчет
              </el-button>
              <el-button @click="exportReport" :disabled="!reportData.length">
                Экспорт в Excel
              </el-button>
              <el-button @click="clearReport">
                Очистить
              </el-button>
            </el-form-item>
          </el-form>
        </div>
        
        <!-- Результаты отчета -->
        <div v-if="reportData.length > 0" class="report-results">
          <div class="report-summary">
            <el-statistic
              title="Всего записей"
              :value="reportData.length"
            />
            <el-statistic
              title="Общее время (часы)"
              :value="totalHours"
              :precision="1"
            />
          </div>
          
          <el-table
            :data="reportData"
            :loading="generating"
            border
            stripe
            height="400"
          >
            <el-table-column
              v-for="column in reportColumns"
              :key="column.prop"
              :prop="column.prop"
              :label="column.label"
              :width="column.width"
              :min-width="column.minWidth"
              :formatter="column.formatter"
            />
          </el-table>
        </div>
        
        <!-- Пустое состояние -->
        <div v-else-if="!generating" class="empty-state">
          <el-empty description="Выберите параметры и сформируйте отчет" />
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'

// Refs
const selectedReportType = ref('period')
const generating = ref(false)
const reportData = ref([])

// Data
const reportParams = reactive({
  dateFrom: null,
  dateTo: null,
  project: '',
  employee: '',
  site: '',
  department: ''
})

const projectOptions = ref([
  { value: 'proj1', label: 'Проект 1' },
  { value: 'proj2', label: 'Проект 2' },
  { value: 'proj3', label: 'Проект 3' }
])

const employeeOptions = ref([
  { value: 'emp1', label: 'Иванов И.И.' },
  { value: 'emp2', label: 'Петров П.П.' },
  { value: 'emp3', label: 'Сидоров С.С.' }
])

const siteOptions = ref([
  { value: 'site1', label: 'Площадка 1' },
  { value: 'site2', label: 'Площадка 2' },
  { value: 'site3', label: 'Площадка 3' }
])

const departmentOptions = ref([
  { value: 'dev', label: 'Разработка' },
  { value: 'test', label: 'Тестирование' },
  { value: 'design', label: 'Дизайн' }
])

// Computed
const reportColumns = computed(() => {
  const baseColumns = [
    { prop: 'date', label: 'Дата', width: 120 },
    { prop: 'employee', label: 'Сотрудник', minWidth: 150 }
  ]
  
  switch (selectedReportType.value) {
    case 'period':
      return [
        ...baseColumns,
        { prop: 'project', label: 'Проект', minWidth: 150 },
        { prop: 'task', label: 'Задача', minWidth: 200 },
        { prop: 'hours', label: 'Часы', width: 80, formatter: (row) => row.hours.toFixed(1) },
        { prop: 'description', label: 'Описание', minWidth: 200 }
      ]
    
    case 'resource':
      return [
        ...baseColumns,
        { prop: 'site', label: 'Площадка', width: 120 },
        { prop: 'role', label: 'Роль', width: 100 },
        { prop: 'hours', label: 'Часы', width: 80, formatter: (row) => row.hours.toFixed(1) },
        { prop: 'efficiency', label: 'Эффективность', width: 100, formatter: (row) => `${row.efficiency}%` }
      ]
    
    case 'efficiency':
      return [
        { prop: 'employee', label: 'Сотрудник', minWidth: 150 },
        { prop: 'department', label: 'Отдел', width: 120 },
        { prop: 'totalHours', label: 'Общее время', width: 100, formatter: (row) => row.totalHours.toFixed(1) },
        { prop: 'completedTasks', label: 'Выполнено задач', width: 120 },
        { prop: 'efficiency', label: 'Эффективность', width: 100, formatter: (row) => `${row.efficiency}%` },
        { prop: 'rating', label: 'Оценка', width: 80 }
      ]
    
    case 'asupd1c':
      return [
        { prop: 'employee', label: 'Сотрудник', minWidth: 150 },
        { prop: 'asupdHours', label: 'АСУ ПД (часы)', width: 120, formatter: (row) => row.asupdHours.toFixed(1) },
        { prop: 'onecHours', label: '1С (часы)', width: 120, formatter: (row) => row.onecHours.toFixed(1) },
        { prop: 'difference', label: 'Разница', width: 100, formatter: (row) => row.difference.toFixed(1) },
        { prop: 'status', label: 'Статус', width: 100 }
      ]
    
    default:
      return baseColumns
  }
})

const totalHours = computed(() => {
  return reportData.value.reduce((sum, row) => sum + (row.hours || row.totalHours || 0), 0)
})

// Methods
const handleReportTypeChange = (type) => {
  // Reset parameters when changing report type
  Object.assign(reportParams, {
    dateFrom: null,
    dateTo: null,
    project: '',
    employee: '',
    site: '',
    department: ''
  })
  reportData.value = []
}

const generateReport = async () => {
  if (!reportParams.dateFrom || !reportParams.dateTo) {
    ElMessage.warning('Выберите период для отчета')
    return
  }
  
  generating.value = true
  
  try {
    // Simulate API call
    await new Promise(resolve => setTimeout(resolve, 2000))
    
    // Generate mock data based on report type
    reportData.value = generateMockReportData()
    
    ElMessage.success('Отчет сформирован')
  } catch (error) {
    ElMessage.error('Ошибка формирования отчета')
  } finally {
    generating.value = false
  }
}

const generateMockReportData = () => {
  const data = []
  const startDate = new Date(reportParams.dateFrom)
  const endDate = new Date(reportParams.dateTo)
  
  for (let d = new Date(startDate); d <= endDate; d.setDate(d.getDate() + 1)) {
    const dateStr = d.toISOString().split('T')[0]
    
    switch (selectedReportType.value) {
      case 'period':
        data.push({
          date: dateStr,
          employee: 'Иванов И.И.',
          project: 'Проект 1',
          task: 'Разработка модуля',
          hours: Math.random() * 8,
          description: 'Описание работы'
        })
        break
      
      case 'resource':
        data.push({
          date: dateStr,
          employee: 'Петров П.П.',
          site: 'Площадка 1',
          role: 'Разработчик',
          hours: Math.random() * 8,
          efficiency: Math.floor(Math.random() * 40) + 60
        })
        break
      
      case 'efficiency':
        data.push({
          employee: 'Сидоров С.С.',
          department: 'Разработка',
          totalHours: Math.random() * 160 + 40,
          completedTasks: Math.floor(Math.random() * 10) + 5,
          efficiency: Math.floor(Math.random() * 30) + 70,
          rating: Math.floor(Math.random() * 2) + 4
        })
        break
      
      case 'asupd1c':
        const asupdHours = Math.random() * 8
        const onecHours = asupdHours + (Math.random() - 0.5) * 2
        data.push({
          employee: 'Иванов И.И.',
          asupdHours: asupdHours,
          onecHours: onecHours,
          difference: Math.abs(asupdHours - onecHours),
          status: Math.abs(asupdHours - onecHours) < 0.5 ? 'Совпадает' : 'Расхождение'
        })
        break
    }
  }
  
  return data
}

const exportReport = () => {
  ElMessage.info('Функция экспорта в Excel в разработке')
}

const clearReport = () => {
  reportData.value = []
  ElMessage.info('Отчет очищен')
}

onMounted(() => {
  // Initialize default date range (current month)
  const today = new Date()
  const firstDay = new Date(today.getFullYear(), today.getMonth(), 1)
  const lastDay = new Date(today.getFullYear(), today.getMonth() + 1, 0)
  
  reportParams.dateFrom = firstDay
  reportParams.dateTo = lastDay
})
</script>

<style scoped>
.reports-container {
  padding: 20px;
}

.reports-card {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.card-header h2 {
  margin: 0;
  color: #2c3e50;
}

.report-type-selection {
  margin-bottom: 24px;
  text-align: center;
}

.report-parameters {
  margin-bottom: 24px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 4px;
}

.report-results {
  margin-top: 24px;
}

.report-summary {
  display: flex;
  gap: 40px;
  margin-bottom: 20px;
  padding: 20px;
  background: #f0f9ff;
  border-radius: 4px;
}

.empty-state {
  margin-top: 40px;
}

:deep(.el-table) {
  font-size: 14px;
}

:deep(.el-table th) {
  background-color: #fafafa;
  color: #606266;
  font-weight: 600;
}

:deep(.el-statistic__content) {
  color: #409eff;
}

:deep(.el-statistic__title) {
  color: #606266;
  font-size: 14px;
}
</style>
