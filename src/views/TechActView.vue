<template>
  <div class="techact-container">
    <el-card class="techact-card">
      <template #header>
        <div class="card-header">
          <h2>{{ isEditMode ? 'Редактирование техакта' : 'ТехАкт' }}</h2>
        </div>
      </template>
      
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
        
        <!-- Actions -->
        <div class="btn-group">
          <el-button @click="handleCancel">
            Отмена
          </el-button>
          <el-button 
            type="primary" 
            :loading="isLoading || isDataLoading"
            :disabled="!canSave || isDataLoading"
            @click="handleSave"
          >
            {{ isEditMode ? 'Изменить' : 'Создать' }}
          </el-button>
        </div>
      </el-form>
    </el-card>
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
// Load techact data for editing
const loadTechActForEdit = async (techActId) => {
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
    techActForm.status = techAct.statusId || ''
  } catch (error) {
    console.error('Error loading techact for edit:', error)
    
    // Handle 404 error - API endpoint not implemented yet
    if (error.response?.status === 404) {
      ElMessage.warning('API endpoint не реализован. Используется резервный режим.')
      // Fall back to legacy mode - don't load techact data from API
      return
    }
    
    ElMessage.error('Ошибка загрузки данных техакта')
  } finally {
    isDataLoading.value = false
  }
}

// Populate form for edit mode (legacy support)
const populateForm = (record) => {
  if (record.techActId && props.isEditMode) {
    // Load techact data from API
    loadTechActForEdit(record.techActId)
  } else {
    // Fallback to direct property mapping
    techActForm.contract = record.contractId || record['Контракт:'] || ''
    techActForm.techActNumber = record.techActNumber || record['Номер техакта:'] || ''
    techActForm.description = record.description || record['Описание:'] || ''
    techActForm.periodStart = record.periodStart || record['Период с:'] || null
    techActForm.periodEnd = record.periodEnd || record['Период по:'] || null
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
      return
    }
    
    // Prepare data for API based on the Java controller structure
    const techActData = {
      contractId: techActForm.contract,
      techActNumber: techActForm.techActNumber,
      techActDescription: techActForm.description,
      periodStart: techActForm.periodStart,
      periodEnd: techActForm.periodEnd,
      approved: techActForm.approvedDate,
      intensityTz: techActForm.intensity,
      inherited: techActForm.inheritFromTasks,
      statusId: techActForm.status
    }
    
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
          } else {
            throw updateError
          }
        }
      } catch (confirmError) {
        // User cancelled confirmation, do nothing
        return
      }
    } else {
      // Create new techact
      try {
        const response = await techActManagementAPI.createTechAct(techActData)
        if (response.data) {
          ElMessage.success('ТехАкт успешно создан')
          router.back()
        } else {
          ElMessage.error('Технический акт с таким номером уже существует')
        }
      } catch (createError) {
        if (createError.response?.status === 404) {
          ElMessage.warning('API endpoint для создания техакта не реализован.')
        } else {
          throw createError
        }
      }
    }
  } catch (error) {
    console.error('Error saving techact:', error)
    const action = props.isEditMode ? 'изменения' : 'создания'
    const errorMessage = error.response?.data?.message || error.message || `Ошибка ${action} техакта`
    ElMessage.error(errorMessage)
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
watch(() => props.selectedRecord, (newRecord) => {
  if (newRecord && props.isEditMode) {
    populateForm(newRecord)
  }
}, { immediate: true })

onMounted(async () => {
  // Load initial data if needed
  await loadInitialData()
  
  // Then populate form if in edit mode
  if (props.isEditMode && props.selectedRecord) {
    populateForm(props.selectedRecord)
  }
})
</script>

<style scoped>
.techact-container {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

.techact-card {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h2 {
  margin: 0;
  color: #2c3e50;
}

.techact-form {
  .form-section {
    margin-bottom: 24px;
  }
  
  .form-row {
    margin-bottom: 16px;
    
    .form-item {
      width: 100%;
    }
  }
  
  .date-range {
    display: flex;
    gap: 4%;
    width: 100%;
  }
}

.btn-group {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
  margin-top: 24px;
}

:deep(.el-form-item__label) {
  font-weight: 600;
}

:deep(.el-form-item.is-required .el-form-item__label::before) {
  color: #f56c6c;
}

@media (max-width: 768px) {
  .techact-container {
    padding: 10px;
  }
  
  .date-range {
    flex-direction: column;
    gap: 16px;
  }
  
  .date-range .el-date-editor {
    width: 100% !important;
  }
  
  .btn-group {
    flex-direction: column;
  }
}
</style>
