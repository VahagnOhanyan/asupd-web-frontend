<template>
  <div class="request-container">
    <el-card class="request-card">
      <template #header>
        <div class="card-header">
          <h2>{{ isEditMode ? 'Редактирование заявки' : 'Заявка' }}</h2>
        </div>
      </template>
      
      <el-form
        ref="requestFormRef"
        :model="requestForm"
        :rules="rules"
        label-width="140px"
        class="request-form"
      >
        <!-- Customer and Contract Section -->
        <div class="form-section">
          <div class="form-row">
            <el-form-item label="Заказчик" prop="customer" class="form-item">
              <el-select
                v-model="requestForm.customer"
                placeholder="выберите заказчика"
                style="width: 100%"
                @change="handleCustomerChange"
              >
                <el-option
                  v-for="customer in customerOptions"
                  :key="customer.value"
                  :label="customer.label"
                  :value="customer.value"
                />
              </el-select>
            </el-form-item>
          </div>
          
          <div class="form-row">
            <el-form-item label="Контракт" prop="contract" class="form-item">
              <el-select
                v-model="requestForm.contract"
                placeholder="выберите контракт"
                style="width: 100%"
                :disabled="!requestForm.customer"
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
        
        <!-- Request Details Section -->
        <div class="form-section">
          <div class="form-row">
            <el-form-item label="Номер заявки" prop="requestNumber" class="form-item">
              <el-input
                v-model="requestForm.requestNumber"
                placeholder="впишите номер"
                :disabled="!requestForm.contract"
                style="width: 100%"
              />
            </el-form-item>
          </div>
          
          <div class="form-row">
            <el-form-item label="Описание" prop="description" class="form-item">
              <el-input
                v-model="requestForm.description"
                type="textarea"
                :rows="3"
                placeholder="впишите описание заявки"
                :disabled="!requestForm.contract"
                style="width: 100%"
              />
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
import { createAPI, requestAPI } from '../api'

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
const requestFormRef = ref()
const isLoading = ref(false)

// Form data
const requestForm = reactive({
  customer: '',
  contract: '',
  requestNumber: '',
  description: ''
})

// Options
const customerOptions = ref([
  { value: 'customer1', label: 'Заказчик 1' },
  { value: 'customer2', label: 'Заказчик 2' },
  { value: 'customer3', label: 'Заказчик 3' }
])

const contractOptions = ref([])

// Computed
const canSave = computed(() => {
  return requestForm.customer && 
         requestForm.contract && 
         requestForm.requestNumber
})

// Validation rules
const rules = {
  customer: [
    { required: true, message: 'Выберите заказчика', trigger: 'change' }
  ],
  contract: [
    { required: true, message: 'Выберите контракт', trigger: 'change' }
  ],
  requestNumber: [
    { required: true, message: 'Введите номер заявки', trigger: 'blur' }
  ]
}

// Methods
const handleCustomerChange = (customerId) => {
  // Reset dependent fields
  requestForm.contract = ''
  requestForm.requestNumber = ''
  requestForm.description = ''
  
  // Load contracts for selected customer
  loadContractsForCustomer(customerId)
}

const handleContractChange = (contractId) => {
  // Reset dependent fields
  requestForm.requestNumber = ''
  requestForm.description = ''
  
  // Load contract details if needed
  loadContractDetails(contractId)
}

const loadContractsForCustomer = async (customerId) => {
  try {
    await new Promise(resolve => setTimeout(resolve, 500))
    
    const contracts = {
      customer1: [
        { value: 'contract1', label: 'Контракт 1' },
        { value: 'contract2', label: 'Контракт 2' }
      ],
      customer2: [
        { value: 'contract3', label: 'Контракт 3' },
        { value: 'contract4', label: 'Контракт 4' }
      ],
      customer3: [
        { value: 'contract5', label: 'Контракт 5' }
      ]
    }
    
    contractOptions.value = contracts[customerId] || []
  } catch (error) {
    ElMessage.error('Ошибка загрузки контрактов')
  }
}

const loadContractDetails = async (contractId) => {
  try {
    await new Promise(resolve => setTimeout(resolve, 300))
    console.log('Loading contract details for:', contractId)
  } catch (error) {
    console.error('Error loading contract details:', error)
  }
}

// Populate form for edit mode
const populateForm = (record) => {
  requestForm.customer = record.customerId || record.customerName || record['ID заказчика:'] || ''
  requestForm.contract = record.contractId || record.contractNumber || record['ID контракта:'] || ''
  requestForm.requestNumber = record.requestNumber || record['Номер заявки:'] || ''
  requestForm.description = record.requestDescription || record['Описание:'] || ''
  
  if (requestForm.customer) {
    loadContractsForCustomer(requestForm.customer)
  }
}

const handleSave = async () => {
  if (!requestFormRef.value) return
  
  try {
    await requestFormRef.value.validate()
    isLoading.value = true
    
    // Prepare data for API using columnMapping field names
    const requestData = {
      customerId: requestForm.customer,
      contractId: requestForm.contract,
      requestNumber: requestForm.requestNumber,
      requestDescription: requestForm.description
    }
    
    // Call API
    if (props.isEditMode) {
      // Update existing request
      await requestAPI.updateRequest(props.selectedRecord.id, requestData)
      ElMessage.success('Заявка успешно изменена')
      emit('close')
    } else {
      // Create new request
      await createAPI.createRequest(requestData)
      ElMessage.success('Заявка успешно создана')
      router.back()
    }
  } catch (error) {
    console.error('Error creating request:', error)
    const action = props.isEditMode ? 'изменения' : 'создания'
    const errorMessage = error.response?.data?.message || error.message || `Ошибка ${action} заявки`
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
.request-container {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

.request-card {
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

.request-form {
  .form-section {
    margin-bottom: 24px;
  }
  
  .form-row {
    margin-bottom: 16px;
    
    .form-item {
      width: 100%;
    }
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
  .request-container {
    padding: 10px;
  }
  
  .btn-group {
    flex-direction: column;
  }
}
</style>
