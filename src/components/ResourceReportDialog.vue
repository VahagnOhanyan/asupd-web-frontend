<template>
  <DetachedWindow
    v-model="visible"
    title="Ресурсный отчет"
    width="420px"
    min-width="400px"
    class="resource-report-window"
    :before-close="beforeClose"
    @close="handleClose"
  >
    <div class="form-container">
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
            :disabled="true"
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

      <div class="form-actions">
        <el-button 
          @click="handleCancelClick"
          class="cancel-button"
        >
          {{ isGenerating ? 'Отменить генерацию' : 'Отмена' }}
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
    </div>
  </DetachedWindow>
 
  <!-- Download Success Dialog -->
  <el-dialog
    v-model="showDownloadDialog"
    title="Файл успешно скачан"
    width="500px"
    align-center
    :close-on-click-modal="false"
    :append-to-body="true"
    :z-index="200000"
    modal-class="download-success-modal-overlay"
    class="download-success-dialog"
    @close="handleDownloadDialogClose"
  >
    <div class="download-dialog-content">
      <el-icon class="success-icon" :size="48" color="#67c23a">
        <Check />
      </el-icon>
      <div class="download-info-text">
        <div class="filename-label">Имя файла:</div>
        <div class="filename-value">{{ lastDownloadedFilename }}</div>
        <div class="location-label">Место сохранения:</div>
        <div class="location-value">Папка "Загрузки" на вашем компьютере</div>
      </div>
    </div>
    <template #footer>
      <el-button type="primary" @click="handleDownloadDialogClose">
        OK
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { Close, Check } from '@element-plus/icons-vue'
import { reportAPI } from '../api'
import { ElMessage } from 'element-plus'
import DetachedWindow from './DetachedWindow.vue'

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

// Date selection - initialize with default values for 'date' type
const startDate = ref('2018-01-01')
const endDate = ref(new Date().toISOString().split('T')[0])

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

// Abort controller for cancelling requests
let abortController = null

// Download info
const lastDownloadUrl = ref('')
const lastDownloadBlob = ref(null)
const lastDownloadedFilename = ref('')
const showDownloadDialog = ref(false)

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

const years = computed(() => {
  const currentYear = new Date().getFullYear()
  const yearOptions = []
  for (let i = 2018; i <= currentYear; i++) {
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
      // For date type, only end date is required
      return endDate.value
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
const handleDownloadDialogClose = () => {
  // Just close dialog, don't open file automatically
  // Keep URL alive so user can click the link if dialog is opened again
  showDownloadDialog.value = false
}

const beforeClose = () => {
  // Prevent closing if report is being generated
  if (isGenerating.value) {
    ElMessage.warning('Дождитесь завершения генерации отчета или нажмите "Отменить генерацию"')
    return false // Prevent closing
  }
  return true // Allow closing
}

const handleCancelClick = async () => {
  if (isGenerating.value) {
    try {
      // First, tell the server to cancel processing
      await reportAPI.cancelResourceReport()
      
      // Then abort the client-side HTTP request
      if (abortController) {
        abortController.abort()
      }
      
      // Update UI state
      ElMessage.info('Генерация отчета отменена')
      isGenerating.value = false
      progress.value = 0
      progressStatus.value = ''
      progressText.value = 'Ожидайте'
    } catch (error) {
      console.error('Error cancelling report:', error)
      // Still update UI even if cancel request failed
      if (abortController) {
        abortController.abort()
      }
      isGenerating.value = false
      progress.value = 0
      progressStatus.value = ''
      progressText.value = 'Ожидайте'
      ElMessage.warning('Генерация остановлена')
    }
  } else {
    // Close the dialog when not generating
    handleClose()
  }
}

const handleClose = () => {
  // Don't automatically open file when closing main dialog
  showDownloadDialog.value = false
  
  // Clean up if URL and blob still exist
  if (lastDownloadUrl.value) {
    window.URL.revokeObjectURL(lastDownloadUrl.value)
    lastDownloadUrl.value = ''
  }
  lastDownloadBlob.value = null
  lastDownloadedFilename.value = ''
  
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

  // Clear previous download info and revoke old URL
  if (lastDownloadUrl.value) {
    window.URL.revokeObjectURL(lastDownloadUrl.value)
  }
  lastDownloadUrl.value = ''
  lastDownloadBlob.value = null
  lastDownloadedFilename.value = ''
  showDownloadDialog.value = false

  isGenerating.value = true
  progress.value = 0
  progressStatus.value = '' // Empty string for active progress animation
  progressText.value = 'Генерация отчета...'

  // Create new AbortController for this request
  abortController = new AbortController()

  let progressInterval = null

  try {
    // Prepare report parameters for API (matching Spring Boot controller)
    const reportParams = {}

    // Add type-specific parameters to match Spring Boot controller
    switch (reportType.value) {
      case 'date':
        // For date type, report from 2018-01-01 to chosen date
        reportParams.startDate = '2018-01-01'
        reportParams.endDate = endDate.value
        break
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
    progressInterval = setInterval(() => {
      if (progress.value < 90) {
        progress.value += 10
      }
    }, 150)

    // Call the API with abort signal
    const response = await reportAPI.getResourceReport(reportParams, abortController.signal)
    
    if (progressInterval) {
      clearInterval(progressInterval)
      progressInterval = null
    }
    progress.value = 100
    progressStatus.value = 'success'
    progressText.value = 'Отчет готов!'

    // Handle binary file response (Excel .xls file)
    const blob = new Blob([response.data], { 
      type: 'application/vnd.ms-excel' // MIME type for .xls files
    })
    
    // Save blob for later opening
    lastDownloadBlob.value = blob
    
    // Create download link
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    
    // Generate filename based on report type and date
    const now = new Date()
    const dateStr = now.toISOString().split('T')[0].replace(/-/g, '')
    const timeStr = `${now.getHours().toString().padStart(2, '0')}${now.getMinutes().toString().padStart(2, '0')}${now.getSeconds().toString().padStart(2, '0')}`

    const buildDefaultName = () => {
      const parts = ['resource_report']
      if (reportType.value) parts.push(reportType.value)
      if (reportType.value === 'year' && selectedYear.value) parts.push(String(selectedYear.value))
      parts.push(`${dateStr}_${timeStr}`)
      return `${parts.join('_')}.xls`
    }

    let filename = buildDefaultName()

    // Try to get filename from Content-Disposition header if available
    const contentDisposition = response.headers['content-disposition']
    if (contentDisposition) {
      // RFC 5987 filename*
      const fnStarMatch = contentDisposition.match(/filename\*=(?:UTF-8''|utf-8'')([^;\n]*)/)
      if (fnStarMatch && fnStarMatch[1]) {
        try {
          const decoded = decodeURIComponent(fnStarMatch[1])
          if (decoded) filename = decoded
        } catch (_) {
          // ignore decode errors
        }
      } else {
        // Fallback to filename=
        const filenameMatch = contentDisposition.match(/filename[^;=\n]*=((['"]).*?\2|[^;\n]*)/)
        if (filenameMatch && filenameMatch[1]) {
          let candidate = filenameMatch[1].replace(/['"]/g, '')
          // Try decode percent-encoding
          try {
            if (/%[0-9A-Fa-f]{2}/.test(candidate)) {
              candidate = decodeURIComponent(candidate)
            }
          } catch (_) {
            // keep as is
          }
          filename = candidate || filename
        }
      }
    }

    // If filename looks garbled (many question marks), use default ASCII name
    if (/\?{3,}/.test(filename)) {
      filename = buildDefaultName()
    }
    
    link.setAttribute('download', filename)
    document.body.appendChild(link)
    link.click()
    
    // Remove link but keep URL for opening file later
    link.remove()
    
    // Save URL and filename for opening file after dialog closes
    lastDownloadUrl.value = url
    lastDownloadedFilename.value = filename
    showDownloadDialog.value = true

    // Prepare report data for parent component
    const reportData = {
      type: reportType.value,
      startDate: reportType.value === 'date' ? '2018-01-01' : startDate.value,
      endDate: endDate.value,
      month: selectedMonth.value,
      quarter: selectedQuarter.value,
      halfYear: selectedHalfYear.value,
      year: selectedYear.value,
      approvalCheck: approvalCheck.value,
      filename: filename
    }

    emit('generate', reportData)
    
    // Success notification removed - dialog shows success info
    
  } catch (error) {
    if (progressInterval) {
      clearInterval(progressInterval)
      progressInterval = null
    }
    
    // Check if error was due to user cancellation
    if (error.name === 'CanceledError' || error.code === 'ERR_CANCELED') {
      progressStatus.value = 'warning'
      progressText.value = 'Генерация отменена'
      console.log('Report generation was cancelled by user')
      // Don't show error message for user-initiated cancellation
      return
    }
    
    progressStatus.value = 'exception'
    progressText.value = 'Ошибка генерации'
    
    console.error('Report generation error:', error)
    
    const errorMessage = error.response?.data?.message || error.message || 'Неизвестная ошибка'
    ElMessage.error(`Ошибка генерации отчета: ${errorMessage}`)
  } finally {
    isGenerating.value = false
    abortController = null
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
      if (newType === 'date') {
        // For date type, report from 2018-01-01 to selected date
        startDate.value = '2018-01-01'
        endDate.value = new Date().toISOString().split('T')[0]
      } else {
        const defaultDates = getDefaultDates()
        startDate.value = defaultDates.startDate
        endDate.value = defaultDates.endDate
      }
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
      selectedHalfYear.value = today.getMonth() < 6 ? '1' : '2'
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

/* Form Container - match other dialogs */
.form-container {
  padding: 0;
  margin: 0;
  width: 100%;
  max-width: 100%;
  background-color: #ffffff;
}

/* Simple title pattern - match ExecutorDialog and ProjectAccessDialog */
.simple-title {
  padding: 10px 16px;
  font-size: 14px;
  font-weight: 600;
  color: #212529;
}

.title-divider {
  height: 1px;
  background-color: #e9ecef;
}

.report-dialog {
  padding: 20px 24px;
  background-color: #ffffff;
}

.report-type-section {
  margin-bottom: 24px;
}

.section-title {
  margin: 0 0 16px 0;
  font-size: 16px;
  font-weight: 600;
  color: #495057;
  text-align: center;
}

.radio-group-container {
  display: flex;
  justify-content: center;
  width: 100%;
  padding: 0 24px;
}

.report-type-group {
  width: 100%;
  max-width: 360px;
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

.date-inputs.date-single-centered {
  justify-content: center !important;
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

/* Download Success Dialog Styles */
.download-success-dialog {
  z-index: 200000 !important;
}

.download-success-dialog :deep(.el-overlay) {
  z-index: 199999 !important;
}

/* Global fix for this specific dialog and its modal overlay */
:global(.download-success-dialog),
:global(.download-success-modal-overlay),
:global(.el-overlay.download-success-modal-overlay) {
  z-index: 200000 !important;
}

.download-dialog-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 0;
}

.success-icon {
  margin-bottom: 20px;
}

.download-info-text {
  width: 100%;
  text-align: left;
}

.filename-label,
.location-label {
  font-weight: 600;
  color: #606266;
  margin-top: 16px;
  margin-bottom: 8px;
  font-size: 14px;
}

.filename-value {
  color: #303133;
  font-size: 15px;
  word-break: break-all;
  padding: 8px 12px;
  background-color: #f5f7fa;
  border-radius: 4px;
  margin-bottom: 8px;
}

.location-value {
  color: #606266;
  font-size: 14px;
  padding: 8px 12px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.form-actions {
  display: flex;
  justify-content: center;
  gap: 16px;
  margin-top: 4px;
  padding: 6px 12px;
  border-top: 1px solid #e9ecef;
}

.cancel-button {
  padding: 8px 24px !important;
  border-radius: 6px !important;
  font-weight: 500 !important;
  border: 1px solid #dee2e6 !important;
  background-color: white !important;
  color: #495057 !important;
  min-width: 120px;
}

.cancel-button:hover {
  border-color: #007bff !important;
  color: #007bff !important;
  background-color: #f8f9fa !important;
}

.generate-button {
  padding: 8px 24px !important;
  border-radius: 6px !important;
  font-weight: 500 !important;
  background-color: #007bff !important;
  border: 1px solid #007bff !important;
  min-width: 120px;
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

:deep(.el-date-picker__popper),
:deep(.el-picker__popper),
:deep(.el-date-editor .el-picker__popper),
:deep(.el-date-editor .el-date-picker__popper) {
  z-index: 20001 !important;
}

.resource-report-window :deep(.el-date-picker__popper),
.resource-report-window :deep(.el-picker__popper) {
  z-index: 20001 !important;
}

/* Global z-index fix for calendar */
:global(.el-picker__popper),
:global(.el-date-picker__popper) {
  z-index: 20001 !important;
}
</style>
