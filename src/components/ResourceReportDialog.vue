<template>
  <el-dialog
    v-model="visible"
    title=""
    width="420px"
    :before-close="handleClose"
    :show-close="false"
    align-center
    class="resource-report-dialog"
  >
    <!-- Custom Header -->
    <div class="dialog-header">
      <h3 class="dialog-title">Отчет по ресурсам</h3>
      <el-button 
        type="text" 
        @click="handleClose"
        class="close-button"
      >
        <el-icon size="18"><Close /></el-icon>
      </el-button>
    </div>

    <div class="report-dialog">
      <!-- Report Type Selection -->
      <div class="report-type-section">
        <h4 class="section-title">Тип отчета</h4>
        <div class="radio-group-container">
          <el-radio-group v-model="reportType" class="report-type-group">
            <div class="radio-grid">
              <el-radio value="date" class="radio-item">
                <span class="radio-label">Дата</span>
              </el-radio>
              <el-radio value="month" class="radio-item">
                <span class="radio-label">Месяц</span>
              </el-radio>
              <el-radio value="quarter" class="radio-item">
                <span class="radio-label">Квартал</span>
              </el-radio>
              <el-radio value="halfYear" class="radio-item">
                <span class="radio-label">Полугодие</span>
              </el-radio>
              <el-radio value="year" class="radio-item">
                <span class="radio-label">Год</span>
              </el-radio>
              <el-radio value="period" class="radio-item">
                <span class="radio-label">Период</span>
              </el-radio>
            </div>
          </el-radio-group>
        </div>
      </div>

      <!-- Date/Period Selection -->
      <div class="date-selection-section">
        <!-- Date Range -->
        <div v-if="reportType === 'date'" class="date-inputs">
          <el-date-picker
            v-model="startDate"
            type="date"
            placeholder="с"
            style="width: 160px"
            format="DD.MM.YYYY"
            value-format="YYYY-MM-DD"
          />
          <el-date-picker
            v-model="endDate"
            type="date"
            placeholder="по"
            style="width: 160px"
            format="DD.MM.YYYY"
            value-format="YYYY-MM-DD"
          />
        </div>

        <!-- Month Selection -->
        <div v-if="reportType === 'month'" class="period-inputs">
          <el-select
            v-model="selectedMonth"
            placeholder="Месяц"
            style="width: 160px"
          >
            <el-option
              v-for="month in months"
              :key="month.value"
              :label="month.label"
              :value="month.value"
            />
          </el-select>
          <el-select
            v-model="selectedYear"
            placeholder="Год"
            style="width: 160px"
          >
            <el-option
              v-for="year in years"
              :key="year"
              :label="year.toString()"
              :value="year"
            />
          </el-select>
        </div>

        <!-- Quarter Selection -->
        <div v-if="reportType === 'quarter'" class="period-inputs">
          <el-select
            v-model="selectedQuarter"
            placeholder="Квартал"
            style="width: 160px"
          >
            <el-option
              v-for="quarter in quarters"
              :key="quarter.value"
              :label="quarter.label"
              :value="quarter.value"
            />
          </el-select>
          <el-select
            v-model="selectedYear"
            placeholder="Год"
            style="width: 160px"
          >
            <el-option
              v-for="year in years"
              :key="year"
              :label="year.toString()"
              :value="year"
            />
          </el-select>
        </div>

        <!-- Half Year Selection -->
        <div v-if="reportType === 'halfYear'" class="period-inputs">
          <el-select
            v-model="selectedHalfYear"
            placeholder="Полугодие"
            style="width: 160px"
          >
            <el-option label="1-е полугодие" value="1" />
            <el-option label="2-е полугодие" value="2" />
          </el-select>
          <el-select
            v-model="selectedYear"
            placeholder="Год"
            style="width: 160px"
          >
            <el-option
              v-for="year in years"
              :key="year"
              :label="year.toString()"
              :value="year"
            />
          </el-select>
        </div>

        <!-- Year Selection -->
        <div v-if="reportType === 'year'" class="period-inputs">
          <el-select
            v-model="selectedYear"
            placeholder="Год"
            style="width: 160px"
          >
            <el-option
              v-for="year in years"
              :key="year"
              :label="year.toString()"
              :value="year"
            />
          </el-select>
          <div style="width: 160px"></div>
        </div>

        <!-- Period Selection -->
        <div v-if="reportType === 'period'" class="date-inputs">
          <el-date-picker
            v-model="startDate"
            type="date"
            placeholder="с"
            style="width: 160px"
            format="DD.MM.YYYY"
            value-format="YYYY-MM-DD"
          />
          <el-date-picker
            v-model="endDate"
            type="date"
            placeholder="по"
            style="width: 160px"
            format="DD.MM.YYYY"
            value-format="YYYY-MM-DD"
          />
        </div>
      </div>

      <!-- Approval Toggle -->
      <div class="approval-section">
        <label class="approval-label">Проверка согласования:</label>
        <div class="switch-container">
          <el-switch v-model="approvalCheck" />
        </div>
      </div>

      <!-- Progress Bar -->
      <div v-if="isGenerating" class="progress-section">
        <el-progress
          :percentage="progress"
          :status="progressStatus"
          :stroke-width="8"
        />
        <div class="progress-text">{{ progressText }}</div>
      </div>
    </div>

    <template #footer>
      <div class="dialog-footer">
        <el-button 
          @click="handleClose"
          class="cancel-button"
        >
          Отмена
        </el-button>
        <el-button
          type="primary"
          :disabled="!canGenerate"
          :loading="isGenerating"
          @click="generateReport"
          class="generate-button"
        >
          Создать отчет
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { Close } from '@element-plus/icons-vue'
import { reportAPI } from '../api'
import { ElMessage } from 'element-plus'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:modelValue', 'generate'])

// Dialog visibility
const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

// Report type selection
const reportType = ref('date')

// Date selection
const startDate = ref('')
const endDate = ref('')

// Period selections
const selectedMonth = ref('')
const selectedQuarter = ref('')
const selectedHalfYear = ref('')
const selectedYear = ref(new Date().getFullYear())

// Approval toggle
const approvalCheck = ref(false)

// Progress tracking
const isGenerating = ref(false)
const progress = ref(0)
const progressStatus = ref('')
const progressText = ref('Ожидайте')

// Options for dropdowns
const months = ref([
  { label: 'Январь', value: 1 },
  { label: 'Февраль', value: 2 },
  { label: 'Март', value: 3 },
  { label: 'Апрель', value: 4 },
  { label: 'Май', value: 5 },
  { label: 'Июнь', value: 6 },
  { label: 'Июль', value: 7 },
  { label: 'Август', value: 8 },
  { label: 'Сентябрь', value: 9 },
  { label: 'Октябрь', value: 10 },
  { label: 'Ноябрь', value: 11 },
  { label: 'Декабрь', value: 12 }
])

const quarters = ref([
  { label: '1-й квартал', value: 1 },
  { label: '2-й квартал', value: 2 },
  { label: '3-й квартал', value: 3 },
  { label: '4-й квартал', value: 4 }
])

const years = ref(() => {
  const currentYear = new Date().getFullYear()
  const yearOptions = []
  for (let i = currentYear - 10; i <= currentYear + 1; i++) {
    yearOptions.push(i)
  }
  return yearOptions
})

// Utility function to get default dates based on current date
const getDefaultDates = () => {
  const today = new Date()
  const startOfMonth = new Date(today.getFullYear(), today.getMonth(), 1)
  const endOfMonth = new Date(today.getFullYear(), today.getMonth() + 1, 0)
  
  return {
    startDate: startOfMonth.toISOString().split('T')[0], // YYYY-MM-DD format
    endDate: endOfMonth.toISOString().split('T')[0]      // YYYY-MM-DD format
  }
}

// Computed properties
const canGenerate = computed(() => {
  switch (reportType.value) {
    case 'date':
    case 'period':
      return startDate.value && endDate.value
    case 'month':
      return selectedMonth.value && selectedYear.value
    case 'quarter':
      return selectedQuarter.value && selectedYear.value
    case 'halfYear':
      return selectedHalfYear.value && selectedYear.value
    case 'year':
      return selectedYear.value
    default:
      return false
  }
})

// Methods
const handleClose = () => {
  visible.value = false
  resetForm()
}

const resetForm = () => {
  reportType.value = 'date'
  startDate.value = ''
  endDate.value = ''
  selectedMonth.value = ''
  selectedQuarter.value = ''
  selectedHalfYear.value = ''
  selectedYear.value = new Date().getFullYear()
  approvalCheck.value = false
  isGenerating.value = false
  progress.value = 0
  progressStatus.value = ''
  progressText.value = 'Ожидайте'
}

const generateReport = async () => {
  if (!canGenerate.value) return

  isGenerating.value = true
  progress.value = 0
  progressStatus.value = 'active'
  progressText.value = 'Генерация отчета...'

  try {
    // Prepare report parameters for API (matching Spring Boot controller)
    const reportParams = {}

    // Add type-specific parameters to match Spring Boot controller
    switch (reportType.value) {
      case 'date':
      case 'period':
        reportParams.startDate = startDate.value
        reportParams.endDate = endDate.value
        break
      case 'month':
        reportParams.month = selectedMonth.value.toString()
        reportParams.year = selectedYear.value.toString()
        break
      case 'quarter':
        reportParams.quarter = selectedQuarter.value.toString()
        reportParams.year = selectedYear.value.toString()
        break
      case 'halfYear':
        reportParams.halfyear = selectedHalfYear.value.toString()
        reportParams.year = selectedYear.value.toString()
        break
      case 'year':
        reportParams.year = selectedYear.value.toString()
        break
    }

    // Simulate progress while API call is in progress
    const progressInterval = setInterval(() => {
      if (progress.value < 90) {
        progress.value += 10
      }
    }, 150)

    // Call the API
    const response = await reportAPI.getResourceReport(reportParams)
    
    clearInterval(progressInterval)
    progress.value = 100
    progressStatus.value = 'success'
    progressText.value = 'Отчет готов!'

    // Prepare report data for parent component
    const reportData = {
      type: reportType.value,
      startDate: startDate.value,
      endDate: endDate.value,
      month: selectedMonth.value,
      quarter: selectedQuarter.value,
      halfYear: selectedHalfYear.value,
      year: selectedYear.value,
      approvalCheck: approvalCheck.value,
      apiResponse: response.data
    }

    emit('generate', reportData)
    
    ElMessage.success('Ресурсный отчет успешно сгенерирован!')
    
    setTimeout(() => {
      handleClose()
    }, 1000)
    
  } catch (error) {
    clearInterval(progressInterval)
    progressStatus.value = 'exception'
    progressText.value = 'Ошибка генерации'
    
    console.error('Report generation error:', error)
    
    const errorMessage = error.response?.data?.message || error.message || 'Неизвестная ошибка'
    ElMessage.error(`Ошибка генерации отчета: ${errorMessage}`)
  }
}

// Watch for report type changes to set default values
watch(reportType, (newType, oldType) => {
  if (newType !== oldType) {
    // Clear all fields first
    startDate.value = ''
    endDate.value = ''
    selectedMonth.value = ''
    selectedQuarter.value = ''
    selectedHalfYear.value = ''
    
    // Set default dates for date and period types
    if (newType === 'date' || newType === 'period') {
      const defaultDates = getDefaultDates()
      startDate.value = defaultDates.startDate
      endDate.value = defaultDates.endDate
    }
    
    // Set current month and year for month type
    if (newType === 'month') {
      const today = new Date()
      selectedMonth.value = today.getMonth() + 1
      selectedYear.value = today.getFullYear()
    }
    
    // Set current quarter and year for quarter type
    if (newType === 'quarter') {
      const today = new Date()
      selectedQuarter.value = Math.ceil((today.getMonth() + 1) / 3)
      selectedYear.value = today.getFullYear()
    }
    
    // Set current half year and year for halfYear type
    if (newType === 'halfYear') {
      const today = new Date()
      selectedHalfYear.value = today.getMonth() < 6 ? 1 : 2
      selectedYear.value = today.getFullYear()
    }
    
    // Set current year for year type
    if (newType === 'year') {
      const today = new Date()
      selectedYear.value = today.getFullYear()
    }
  }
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

/* Custom Header */
.dialog-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  background-color: #f8f9fa;
  border-bottom: 1px solid #e9ecef;
}

.dialog-title {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #495057;
}

.close-button {
  color: #6c757d !important;
  padding: 4px !important;
}

.close-button:hover {
  background-color: #e9ecef !important;
  color: #495057 !important;
}

.report-dialog {
  padding: 24px;
  background-color: #ffffff;
}

.report-type-section {
  margin-bottom: 32px;
}

.section-title {
  margin: 0 0 16px 0;
  font-size: 16px;
  font-weight: 600;
  color: #2c3e50;
  text-align: center;
}

.radio-group-container {
  display: flex;
  justify-content: center;
  width: 100%;
}

.report-type-group {
  width: 100%;
  max-width: 360px;
  display: flex;
  justify-content: center;
}

.radio-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 8px;
  width: 100%;
  justify-items: center;
}

.radio-item {
  margin: 0 !important;
  padding: 10px 16px;
  border: 1px solid #dee2e6;
  border-radius: 8px;
  background-color: #ffffff;
  transition: all 0.2s ease;
  cursor: pointer;
  width: 100%;
  max-width: 160px;
  text-align: center;
}

.radio-item:hover {
  border-color: #007bff;
  background-color: #f8f9fa;
}

.radio-item.is-checked {
  border-color: #007bff;
  background-color: #007bff;
  color: white;
}

.radio-label {
  font-size: 14px;
  font-weight: 500;
  color: #495057;
  margin-left: 6px;
}

.radio-item.is-checked .radio-label {
  color: white;
  font-weight: 500;
}

.date-selection-section {
  margin-bottom: 24px;
}

.date-inputs,
.period-inputs {
  display: flex;
  justify-content: space-between;
  gap: 16px;
}

.approval-section {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  margin-bottom: 24px;
  padding: 16px;
  background-color: #f8f9fa;
  border-radius: 8px;
  border: 1px solid #dee2e6;
}

.approval-label {
  font-weight: 500;
  font-size: 14px;
  color: #495057;
  margin: 0;
  white-space: nowrap;
}

.switch-container {
  display: flex;
  align-items: center;
  justify-content: center;
}

.progress-section {
  margin-bottom: 16px;
}

.progress-text {
  text-align: center;
  margin-top: 8px;
  font-size: 14px;
  color: #606266;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 20px 24px;
  background-color: #f8f9fa;
  border-top: 1px solid #dee2e6;
}

.cancel-button {
  padding: 8px 20px !important;
  border-radius: 6px !important;
  font-weight: 500 !important;
  border: 1px solid #dee2e6 !important;
  background-color: white !important;
  color: #495057 !important;
}

.cancel-button:hover {
  border-color: #007bff !important;
  color: #007bff !important;
  background-color: #f8f9fa !important;
}

.generate-button {
  padding: 8px 20px !important;
  border-radius: 6px !important;
  font-weight: 500 !important;
  background-color: #007bff !important;
  border: 1px solid #007bff !important;
}

.generate-button:hover {
  background-color: #0056b3 !important;
  border-color: #0056b3 !important;
}

.generate-button:disabled {
  opacity: 0.6 !important;
  background-color: #6c757d !important;
  border-color: #6c757d !important;
}

:deep(.el-radio) {
  margin-right: 0;
  width: 100%;
}

:deep(.el-radio__label) {
  font-size: 14px;
  color: #606266;
}

:deep(.el-radio__input) {
  margin-right: 0;
}

:deep(.el-radio__inner) {
  width: 16px;
  height: 16px;
}

:deep(.el-radio.is-checked .el-radio__inner) {
  background-color: #409eff;
  border-color: #409eff;
}

:deep(.el-radio.is-checked .el-radio__inner::after) {
  width: 6px;
  height: 6px;
  background-color: white;
}

:deep(.el-date-editor) {
  width: 160px;
}

:deep(.el-select) {
  width: 160px;
}
</style>
