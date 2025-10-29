<template>
  <div class="techact-container">
    <el-form
        ref="techActFormRef"
        :model="techActForm"
        :rules="rules"
        label-width="140px"
        class="techact-form"
        v-loading="isDataLoading"
        element-loading-text="Загрузка данных..."
      >
        <!-- Contract Section -->
        <div class="form-section">
          <div class="form-row">
            <el-form-item label="Контракт" prop="contract" class="form-item">
              <el-select
                v-model="techActForm.contract"
                placeholder="выберите контракт"
                style="width: 100%"
                @change="handleContractChange"
              >
                <el-option
                  v-for="contract in contractOptions"
                  :key="contract.value"
                  :label="contract.label"
                  :value="contract.value"
                />
              </el-select>
            </el-form-item>
          </div>
        </div>
        
        <!-- TechAct Details Section -->
        <div class="form-section">
          <div class="form-row">
            <el-form-item label="Номер TехАкта" prop="techActNumber" class="form-item">
              <el-input
                v-model="techActForm.techActNumber"
                placeholder="впишите номер"
                :disabled="!techActForm.contract"
                style="width: 100%"
              />
            </el-form-item>
          </div>
          
          <div class="form-row">
            <el-form-item label="Описание" prop="description" class="form-item">
              <el-input
                v-model="techActForm.description"
                type="textarea"
                :rows="4"
                placeholder="впишите описание техакта"
                :disabled="!techActForm.contract"
                style="width: 100%"
              />
            </el-form-item>
          </div>
        </div>
        
        <!-- Period Section -->
        <div class="form-section">
          <div class="form-row">
            <el-form-item label="Период" class="form-item">
              <div class="date-range">
                <el-date-picker
                  v-model="techActForm.periodStart"
                  type="date"
                  placeholder="Начало"
                  :disabled="!techActForm.contract"
                  style="width: 48%"
                />
                <el-date-picker
                  v-model="techActForm.periodEnd"
                  type="date"
                  placeholder="Конец"
                  :disabled="!techActForm.contract"
                  style="width: 48%"
                />
              </div>
            </el-form-item>
          </div>
        </div>
        
        <!-- Approval and Labor Section -->
        <div class="form-section">
          <div class="form-row">
            <el-form-item label="Дата утверждения" prop="approvedDate" class="form-item">
              <el-date-picker
                v-model="techActForm.approvedDate"
                type="date"
                placeholder="выберите дату"
                :disabled="!techActForm.contract"
                style="width: 100%"
              />
            </el-form-item>
            
            <el-form-item label="Трудоёмкость, ч*ч" prop="intensity" class="form-item">
              <el-input-number
                v-model="techActForm.intensity"
                :min="0"
                :precision="1"
                :disabled="!techActForm.contract"
                style="width: 100%"
              />
            </el-form-item>
          </div>
        </div>
        
        <!-- Settings Section -->
        <div class="form-section">
          <div class="form-row">
            <el-form-item label="Наследовать из задач" class="form-item">
              <el-switch
                v-model="techActForm.inheritFromTasks"
                :disabled="!techActForm.contract"
              />
            </el-form-item>
            
            <el-form-item label="Статус" prop="status" class="form-item">
              <el-select
                v-model="techActForm.status"
                placeholder="выберите статус"
                :disabled="!techActForm.contract"
                style="width: 100%"
              >
                <el-option
                  v-for="status in statusOptions"
                  :key="status.value"
                  :label="status.label"
                  :value="status.value"
                />
              </el-select>
            </el-form-item>
          </div>
        </div>
        
      </el-form>
      
      <!-- Footer -->
      <div class="techact-footer">
        <el-button @click="handleCancel" size="small">
          Отмена
        </el-button>
        <el-button 
          type="primary"
          :loading="isLoading || isDataLoading"
          :disabled="!canSave || isDataLoading"
          @click="handleSave"
          size="small"
        >
          {{ isEditMode ? 'Изменить' : 'Создать' }}
        </el-button>
      </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { createAPI, techActAPI, techActManagementAPI } from '../api'

const router = useRouter()

// Props
const props = defineProps({
  // Edit mode props
  isEditMode: {
    type: Boolean,
    default: false
  },
  selectedRecord: {
    type: Object,
    default: null
  }
})

// Emits
const emit = defineEmits(['close'])

// Refs
const techActFormRef = ref()
const isLoading = ref(false)
const isDataLoading = ref(false)

// Form data
const techActForm = reactive({
  contract: '',
  techActNumber: '',
  description: '',
  periodStart: null,
  periodEnd: null,
  approvedDate: null,
  intensity: 0,
  inheritFromTasks: false,
  status: ''
})

// Options
const contractOptions = ref([])
const statusOptions = ref([])

// Raw data storage for filtering
const rawContracts = ref([])
const rawStatuses = ref([])

// Computed
const canSave = computed(() => {
  return techActForm.contract && 
         techActForm.techActNumber &&
         techActForm.description
})

// Validation rules
const rules = {
  contract: [
    { required: true, message: 'Выберите контракт', trigger: 'change' }
  ],
  techActNumber: [
    { required: true, message: 'Введите номер техакта', trigger: 'blur' }
  ],
  description: [
    { required: true, message: 'Введите описание', trigger: 'blur' }
  ]
}

// Methods
// Helper function to map statusName to statusId
const mapStatusNameToId = (statusName) => {
  if (!statusName || statusOptions.value.length === 0) {
    return ''
  }
  
  const matchingStatus = statusOptions.value.find(
    status => status.label === statusName
  )
  
  if (matchingStatus) {
    return matchingStatus.value
  } else {
    console.warn(`Status "${statusName}" not found in statusOptions`)
    return ''
  }
}

// Load techact data for editing
const loadTechActForEdit = async (techActId, record) => {
  try {
    isDataLoading.value = true
    const response = await techActManagementAPI.getTechAct(techActId)
    const techAct = response.data
    
    // Populate form with techact data
    techActForm.contract = techAct.contractId || ''
    techActForm.techActNumber = techAct.techActNumber || ''
    techActForm.description = techAct.techActDescription || ''
    techActForm.periodStart = techAct.periodStart ? new Date(techAct.periodStart) : null
    techActForm.periodEnd = techAct.periodEnd ? new Date(techAct.periodEnd) : null
    techActForm.approvedDate = techAct.approved ? new Date(techAct.approved) : null
    techActForm.intensity = techAct.intensityTz || 0
    techActForm.inheritFromTasks = techAct.inherited || false
    
    // Handle status - API may return statusId or statusName
    if (techAct.statusId) {
      // If statusId is provided directly, use it
      techActForm.status = techAct.statusId
    } else if (techAct.statusName) {
      // If only statusName is provided, find the matching statusId from statusOptions
      // Wait a bit if statusOptions are still loading
      if (statusOptions.value.length === 0) {
        // Wait for statusOptions to load (up to 1 second)
        let attempts = 0
        while (statusOptions.value.length === 0 && attempts < 10) {
          await new Promise(resolve => setTimeout(resolve, 100))
          attempts++
        }
      }
      techActForm.status = mapStatusNameToId(techAct.statusName)
    } else {
      techActForm.status = ''
    }
  } catch (error) {
    console.error('Error loading techact for edit:', error)
    
    // Handle 404 error - API endpoint not implemented yet
    if (error.response?.status === 404) {
      ElMessage.warning('API endpoint не реализован. Используется резервный режим.')
      // Fall back to legacy mode - populate from record
      if (record) {
        populateFormFromRecord(record)
      }
      return
    }
    
    ElMessage.error('Ошибка загрузки данных техакта')
    // Fall back to legacy mode on any error
    if (record) {
      populateFormFromRecord(record)
    }
  } finally {
    isDataLoading.value = false
  }
}

// Populate form from record data (fallback method)
const populateFormFromRecord = (record) => {
  // Fallback to direct property mapping
  techActForm.contract = record.contractId || record.contractNumber || record['Контракт:'] || ''
  techActForm.techActNumber = record.techActNumber || record['Номер техакта:'] || ''
  techActForm.description = record.techActDescription || record.description || record['Описание техакта:'] || record['Описание:'] || ''
  
  // Handle period dates with proper conversion
  if (record.periodStart) {
    techActForm.periodStart = record.periodStart instanceof Date ? record.periodStart : new Date(record.periodStart)
  } else if (record['Период с:']) {
    techActForm.periodStart = record['Период с:'] instanceof Date ? record['Период с:'] : new Date(record['Период с:'])
  } else {
    techActForm.periodStart = null
  }
  
  if (record.periodEnd) {
    techActForm.periodEnd = record.periodEnd instanceof Date ? record.periodEnd : new Date(record.periodEnd)
  } else if (record['Период по:']) {
    techActForm.periodEnd = record['Период по:'] instanceof Date ? record['Период по:'] : new Date(record['Период по:'])
  } else {
    techActForm.periodEnd = null
  }
  
  // Handle approved date
  if (record.approved) {
    techActForm.approvedDate = record.approved instanceof Date ? record.approved : new Date(record.approved)
  } else if (record['Дата утверждения:']) {
    techActForm.approvedDate = record['Дата утверждения:'] instanceof Date ? record['Дата утверждения:'] : new Date(record['Дата утверждения:'])
  } else {
    techActForm.approvedDate = null
  }
  
  // Handle intensity
  techActForm.intensity = record.intensity || record.intensityTz || (record['Трудоёмкость, ч*ч:'] !== undefined ? record['Трудоёмкость, ч*ч:'] : 0)
  
  // Handle inherit from tasks
  techActForm.inheritFromTasks = record.inherited || record.inheritFromTasks || record['Наследовать из задач:'] || false
  
  // Handle status - try statusId first, then statusName/techActState
  if (record.statusId) {
    techActForm.status = record.statusId
  } else if (record.statusName) {
    // Find statusId by matching statusName
    const mappedStatusId = mapStatusNameToId(record.statusName)
    techActForm.status = mappedStatusId || record.techActState || record['Статус:'] || ''
  } else {
    techActForm.status = record.techActState || record.statusName || record['Статус:'] || ''
  }
}

// Populate form for edit mode (legacy support)
const populateForm = (record) => {
  if (record.techActId && props.isEditMode) {
    // Load techact data from API
    loadTechActForEdit(record.techActId, record)
  } else {
    // Fallback to direct property mapping
    populateFormFromRecord(record)
  }
}

const handleContractChange = (contractId) => {
  // Reset dependent fields
  techActForm.techActNumber = ''
  techActForm.description = ''
  techActForm.periodStart = null
  techActForm.periodEnd = null
  techActForm.approvedDate = null
  techActForm.intensity = 0
  techActForm.inheritFromTasks = false
  techActForm.status = ''
  
  // Load contract details if needed
  loadContractDetails(contractId)
}

const loadContractDetails = async (contractId) => {
  try {
    await new Promise(resolve => setTimeout(resolve, 300))
    console.log('Loading contract details for:', contractId)
  } catch (error) {
    console.error('Error loading contract details:', error)
  }
}


const handleSave = async () => {
  if (!techActFormRef.value) return
  
  try {
    await techActFormRef.value.validate()
    isLoading.value = true
    
    // Validate period dates (based on JavaFX controller logic)
    if (techActForm.periodEnd && techActForm.periodStart && techActForm.periodEnd < techActForm.periodStart) {
      ElMessage.error('Вы ввели не корректное значения для периода: дата начала периода не должна превышать дату конца периода')
      isLoading.value = false
      return
    }
    
    // Helper function to format date for API
    const formatDateForAPI = (date) => {
      if (!date) return null
      if (date instanceof Date) {
        // Format as YYYY-MM-DD (date only, no time component)
        return date.toISOString().split('T')[0]
      }
      // If already a string, return as is
      return date
    }
    
    // Prepare data for API based on the Java controller structure
    // Read status value directly to ensure we get the current reactive value
    const currentStatusValue = techActForm.status
    
    // Map statusId to statusName for sending to backend
    let statusNameToSend = null
    if (currentStatusValue) {
      if (statusOptions.value.length > 0) {
        const selectedStatus = statusOptions.value.find(
          status => status.value === currentStatusValue || String(status.value) === String(currentStatusValue)
        )
        if (selectedStatus) {
          statusNameToSend = selectedStatus.label
        } else {
          console.warn('[TechAct Save] Status not found in options. StatusId:', currentStatusValue, 'Available options:', statusOptions.value)
        }
      } else {
        console.warn('[TechAct Save] Status options not loaded yet')
      }
    }
    
    const techActData = {
      contractId: techActForm.contract,
      techActNumber: techActForm.techActNumber,
      techActDescription: techActForm.description,
      periodStart: formatDateForAPI(techActForm.periodStart),
      periodEnd: formatDateForAPI(techActForm.periodEnd),
      approved: formatDateForAPI(techActForm.approvedDate),
      intensityTz: techActForm.intensity || 0,
      inherited: techActForm.inheritFromTasks || false,
      statusName: statusNameToSend
    }
    
    // Debug logging to verify the status value being sent
    console.log('[TechAct Save] Form statusId:', currentStatusValue)
    console.log('[TechAct Save] Available statusOptions:', statusOptions.value)
    console.log('[TechAct Save] Sending statusName:', statusNameToSend)
    console.log('[TechAct Save] Full payload:', techActData)
    
    // Call API
    if (props.isEditMode) {
      // Show confirmation dialog for edit mode
      try {
        await ElMessageBox.confirm(
          'Вы действительно хотите изменить параметры техакта? Это приведет к изменениям во всех связанных структурах системы.',
          'Подтвердите выбор',
          {
            confirmButtonText: 'Да, изменить',
            cancelButtonText: 'Отмена',
            type: 'warning',
          }
        )
        
        // Update existing techact
        try {
          const success = await techActManagementAPI.updateTechAct(props.selectedRecord.techActId, techActData)
          if (success) {
            ElMessage.success('ТехАкт успешно изменен')
            emit('close')
          } else {
            ElMessage.error('Ошибка изменения техакта')
          }
        } catch (updateError) {
          if (updateError.response?.status === 404) {
            ElMessage.warning('API endpoint для обновления техакта не реализован.')
            return
          } else if (updateError.response?.status === 409) {
            const message = updateError.response?.data?.message || 'Технический акт с таким номером уже существует'
            ElMessage.error(message)
            return
          } else {
            throw updateError
          }
        }
      } catch (confirmError) {
        // User cancelled confirmation, do nothing
        isLoading.value = false
        return
      }
    } else {
      // Create new techact
      try {
        const response = await techActManagementAPI.createTechAct(techActData)
        ElMessage.success('ТехАкт успешно создан')
        router.back()
      } catch (createError) {
        if (createError.response?.status === 404) {
          ElMessage.warning('API endpoint для создания техакта не реализован.')
          isLoading.value = false
          return
        } else if (createError.response?.status === 409) {
          const message = createError.response?.data?.message || 'Технический акт с таким номером уже существует'
          ElMessage.error(message)
          isLoading.value = false
          return
        } else {
          throw createError
        }
      }
    }
  } catch (error) {
    console.error('Error saving techact:', error)
    // Handle 409 conflict separately
    if (error.response?.status === 409) {
      const message = error.response?.data?.message || 'Технический акт с таким номером уже существует'
      ElMessage.error(message)
    } else {
      const action = props.isEditMode ? 'изменения' : 'создания'
      const errorMessage = error.response?.data?.message || error.message || `Ошибка ${action} техакта`
      ElMessage.error(errorMessage)
    }
  } finally {
    isLoading.value = false
  }
}

const handleCancel = () => {
  if (props.isEditMode) {
    // Show confirmation dialog for edit mode
    ElMessageBox.confirm(
      'Вы уверены, что хотите закрыть форму? Несохраненные изменения будут потеряны.',
      'Подтверждение',
      {
        confirmButtonText: 'Да, закрыть',
        cancelButtonText: 'Отмена',
        type: 'warning',
      }
    ).then(() => {
      emit('close')
    }).catch(() => {
      // User cancelled, do nothing
    })
  } else {
    // Navigate back for create mode
    router.back()
  }
}

const loadInitialData = async () => {
  try {
    isDataLoading.value = true
    
    // Load contracts and statuses in parallel
    const [contractsResponse, statusesResponse] = await Promise.allSettled([
      techActManagementAPI.getContracts(),
      techActManagementAPI.getStatuses()
    ])
    
    // Handle contracts
    if (contractsResponse.status === 'fulfilled' && contractsResponse.value.data) {
      rawContracts.value = contractsResponse.value.data
      contractOptions.value = contractsResponse.value.data.map(contract => ({
        value: contract.contractId || contract.id,
        label: `${contract.contractNumber || contract.number || ''}`
      }))
    } else {
      // Fallback to mock data if API is not available
      console.warn('Contracts API not available, using mock data')
      rawContracts.value = [
        { contractId: 'contract1', contractNumber: 'Контракт 1' },
        { contractId: 'contract2', contractNumber: 'Контракт 2' },
        { contractId: 'contract3', contractNumber: 'Контракт 3' }
      ]
      contractOptions.value = rawContracts.value.map(contract => ({
        value: contract.contractId,
        label: contract.contractNumber
      }))
    }
    
    // Handle statuses
    if (statusesResponse.status === 'fulfilled' && statusesResponse.value.data) {
      rawStatuses.value = statusesResponse.value.data
      statusOptions.value = statusesResponse.value.data
        .filter(status => status.statusHierarchy != null) // Filter statuses with hierarchy (based on JavaFX logic)
        .map(status => ({
          value: status.statusId || status.id,
          label: status.statusName || status.name || ''
        }))
    } else {
      // Fallback to mock data if API is not available
      console.warn('Statuses API not available, using mock data')
      rawStatuses.value = [
        { statusId: 'status1', statusName: 'Черновик', statusHierarchy: 'hierarchy1' },
        { statusId: 'status2', statusName: 'На рассмотрении', statusHierarchy: 'hierarchy2' },
        { statusId: 'status3', statusName: 'Утвержден', statusHierarchy: 'hierarchy3' },
        { statusId: 'status4', statusName: 'Отклонен', statusHierarchy: 'hierarchy4' }
      ]
      statusOptions.value = rawStatuses.value.map(status => ({
        value: status.statusId,
        label: status.statusName
      }))
    }
    
    console.log('Initial data loaded successfully')
  } catch (error) {
    console.error('Error loading initial data:', error)
    
    // Handle 404 error - API endpoint not implemented yet
    if (error.response?.status === 404) {
      ElMessage.warning('API endpoint для загрузки данных не реализован.')
      // Fallback to mock data
      contractOptions.value = [
        { value: 'contract1', label: 'Контракт 1' },
        { value: 'contract2', label: 'Контракт 2' },
        { value: 'contract3', label: 'Контракт 3' }
      ]
      statusOptions.value = [
        { value: 'status1', label: 'Черновик' },
        { value: 'status2', label: 'На рассмотрении' },
        { value: 'status3', label: 'Утвержден' },
        { value: 'status4', label: 'Отклонен' }
      ]
    } else {
      ElMessage.error('Ошибка загрузки данных')
    }
  } finally {
    isDataLoading.value = false
  }
}

// Watch for selectedRecord changes in edit mode
// Only populate once when component mounts or record changes, not during user editing
let hasPopulated = false
watch(() => props.selectedRecord, (newRecord) => {
  if (newRecord && props.isEditMode && !hasPopulated) {
    populateForm(newRecord)
    hasPopulated = true
  }
}, { immediate: true })

onMounted(async () => {
  // Load initial data if needed
  await loadInitialData()
  
  // Then populate form if in edit mode (watch will also handle this, but we do it here as backup)
  if (props.isEditMode && props.selectedRecord) {
    if (!hasPopulated) {
      populateForm(props.selectedRecord)
      hasPopulated = true
    }
  }
})
</script>

<style scoped>
.techact-container {
  display: flex;
  flex-direction: column;
  height: 100%;
  overflow: hidden;
  background: white;
}

.techact-form {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  padding: 16px 20px 8px 20px;
  
  scroll-behavior: smooth;
  
  &::-webkit-scrollbar {
    width: 6px;
  }
  
  &::-webkit-scrollbar-track {
    background: #f1f1f1;
    border-radius: 3px;
  }
  
  &::-webkit-scrollbar-thumb {
    background: #c1c1c1;
    border-radius: 3px;
  }
  
  &::-webkit-scrollbar-thumb:hover {
    background: #a8a8a8;
  }
  
  .form-section {
    margin-bottom: 8px;
  }
  
  .form-row {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
    gap: 12px;
    margin-bottom: 6px;
    align-items: start;
    
    &.full-width {
      grid-template-columns: 1fr;
    }
    
    .form-item {
      width: 100%;
      min-width: 0;
      
      :deep(.el-form-item) {
        margin-bottom: 6px;
      }
      
      :deep(.el-select),
      :deep(.el-input),
      :deep(.el-date-editor) {
        width: 100%;
      }
    }
  }
  
  .date-range {
    display: flex;
    gap: 4%;
    width: 100%;
  }
}

.techact-footer {
  padding: 12px 20px;
  border-top: 1px solid #e4e7ed;
  background: #fafafa;
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}

:deep(.el-form-item__label) {
  font-weight: 600;
}

:deep(.el-form-item.is-required .el-form-item__label::before) {
  color: #f56c6c;
}
</style>
