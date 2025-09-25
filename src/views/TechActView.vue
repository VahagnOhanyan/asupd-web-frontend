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
            :loading="isLoading"
            :disabled="!canSave"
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
import { createAPI, techActAPI } from '../api'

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
const contractOptions = ref([
  { value: 'contract1', label: 'Контракт 1' },
  { value: 'contract2', label: 'Контракт 2' },
  { value: 'contract3', label: 'Контракт 3' }
])

const statusOptions = ref([
  { value: 'draft', label: 'Черновик' },
  { value: 'pending', label: 'На рассмотрении' },
  { value: 'approved', label: 'Утвержден' },
  { value: 'rejected', label: 'Отклонен' }
])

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

// Methods
const populateForm = (record) => {
  techActForm.contract = record.contractId || record['Контракт:'] || ''
  techActForm.techActNumber = record.techActNumber || record['Номер техакта:'] || ''
  techActForm.description = record.description || record['Описание:'] || ''
  techActForm.periodStart = record.periodStart || record['Период с:'] || null
  techActForm.periodEnd = record.periodEnd || record['Период по:'] || null
}

const handleSave = async () => {
  if (!techActFormRef.value) return
  
  try {
    await techActFormRef.value.validate()
    isLoading.value = true
    
    // Prepare data for API using columnMapping field names
    const techActData = {
      contractId: techActForm.contract,
      techActNumber: techActForm.techActNumber,
      techActDescription: techActForm.description,
      periodStart: techActForm.periodStart,
      periodEnd: techActForm.periodEnd,
      approved: techActForm.approvedDate,
      intensityTz: techActForm.intensity,
      inherited: techActForm.inheritFromTasks,
      techActState: techActForm.status
    }
    
    // Call API
    if (props.isEditMode) {
      // Update existing tech act
      await techActAPI.updateTechAct(props.selectedRecord.id, techActData)
      ElMessage.success('ТехАкт успешно изменен')
      emit('close')
    } else {
      // Create new tech act
      await createAPI.createTechAct(techActData)
      ElMessage.success('ТехАкт успешно создан')
      router.back()
    }
  } catch (error) {
    console.error('Error creating techact:', error)
    const errorMessage = error.response?.data?.message || error.message || 'Ошибка создания техакта'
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
    await new Promise(resolve => setTimeout(resolve, 500))
    console.log('Initial data loaded')
  } catch (error) {
    ElMessage.error('Ошибка загрузки данных')
  }
}

// Watch for selectedRecord changes in edit mode
watch(() => props.selectedRecord, (newRecord) => {
  if (newRecord && props.isEditMode) {
    populateForm(newRecord)
  }
}, { immediate: true })

onMounted(() => {
  if (props.isEditMode && props.selectedRecord) {
    populateForm(props.selectedRecord)
  } else {
    loadInitialData()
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
