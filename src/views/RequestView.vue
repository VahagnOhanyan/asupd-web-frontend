<template>
  <div class="request-container">
    <el-form
        ref="requestFormRef"
        :model="requestForm"
        :rules="rules"
        label-width="140px"
        class="request-form"
        v-loading="isDataLoading"
        element-loading-text="Загрузка данных..."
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
        
      </el-form>
      
      <!-- Footer -->
      <div class="request-footer">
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
import { createAPI, requestAPI, requestManagementAPI } from '../api'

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
const isDataLoading = ref(false)

// Form data
const requestForm = reactive({
  customer: '',
  contract: '',
  requestNumber: '',
  description: ''
})

// Options
const customerOptions = ref([])
const contractOptions = ref([])

// Raw data storage for filtering
const rawCustomers = ref([])

// Prevent duplicate contract loading
const isLoadingContracts = ref(false)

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
// Load request data for editing
const loadRequestForEdit = async (requestId) => {
  try {
    isDataLoading.value = true
    const response = await requestManagementAPI.getRequest(requestId)
    const request = response.data
    
    // Populate form with request data
    requestForm.customer = request.customerId || ''
    requestForm.contract = request.contractId || ''
    requestForm.requestNumber = request.requestNumber || ''
    requestForm.description = request.requestDescription || ''
    
    // Load contracts for the customer (only if not already loading)
    if (request.customerId && !isLoadingContracts.value) {
      await loadContractsForCustomer(request.customerId)
    }
  } catch (error) {
    console.error('Error loading request for edit:', error)
    
    // Handle 404 error - API endpoint not implemented yet
    if (error.response?.status === 404) {
      ElMessage.warning('API endpoint не реализован. Используется резервный режим.')
      // Fall back to legacy mode - don't load request data from API
      return
    }
    
    ElMessage.error('Ошибка загрузки данных заявки')
  } finally {
    isDataLoading.value = false
  }
}

// Populate form for edit mode (legacy support)
const populateForm = (record) => {
  if (record.requestId && props.isEditMode) {
    // Load request data from API
    loadRequestForEdit(record.requestId)
  } else {
    // Fallback to direct property mapping
    requestForm.customer = record.customerId || record.customerName || record['ID заказчика:'] || ''
    requestForm.contract = record.contractId || record.contractNumber || record['ID контракта:'] || ''
    requestForm.requestNumber = record.requestNumber || record['Номер заявки:'] || ''
    requestForm.description = record.requestDescription || record['Описание:'] || ''
    
    if (requestForm.customer) {
      loadContractsForCustomer(requestForm.customer)
    }
  }
}

const handleCustomerChange = (customerId) => {
  // Reset dependent fields
  requestForm.contract = ''
  requestForm.requestNumber = ''
  requestForm.description = ''
  
  // Clear contract options first
  contractOptions.value = []
  
  // Load contracts for selected customer only if customerId is provided
  if (customerId) {
    loadContractsForCustomer(customerId)
  }
}

const handleContractChange = (contractId) => {
  // Reset dependent fields
  requestForm.requestNumber = ''
  requestForm.description = ''
  
  // Load contract details if needed
  loadContractDetails(contractId)
}

const loadContractsForCustomer = async (customerId) => {
  // Prevent duplicate calls
  if (isLoadingContracts.value || !customerId) {
    return
  }
  
  try {
    isLoadingContracts.value = true
    isDataLoading.value = true
    
    console.log(`Loading contracts for customer: ${customerId}`)
    
    // Use the dedicated endpoint for getting contracts by customer (with user permissions)
    const response = await requestManagementAPI.getContractsByCustomer(customerId)
    const contracts = response.data || []
    
    contractOptions.value = contracts.map(contract => ({
      value: contract.contractId || contract.id,
      label: `${contract.customerName || contract.customer?.customerName || ''} / ${contract.contractNumber || contract.number || ''}`
    }))
    
    console.log(`Loaded ${contracts.length} contracts for customer ${customerId}`)
  } catch (error) {
    console.error('Error loading contracts for customer:', error)
    
    // Handle 404 error - API endpoint not implemented yet
    if (error.response?.status === 404) {
      ElMessage.warning('API endpoint для загрузки контрактов не реализован.')
      contractOptions.value = []
    } else {
      ElMessage.error('Ошибка загрузки контрактов')
    }
  } finally {
    isLoadingContracts.value = false
    isDataLoading.value = false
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


const handleSave = async () => {
  if (!requestFormRef.value) return
  
  try {
    await requestFormRef.value.validate()
    isLoading.value = true
    
    // Prepare data for API based on the Java controller structure
    const requestData = {
      customerId: requestForm.customer,
      contractId: requestForm.contract,
      requestNumber: requestForm.requestNumber,
      requestDescription: requestForm.description
    }
    
    // Call API
    if (props.isEditMode) {
      // Show confirmation dialog for edit mode
      try {
        await ElMessageBox.confirm(
          'Вы действительно хотите изменить параметры заявки? Это приведет к изменениям во всех связанных структурах системы.',
          'Подтвердите выбор',
          {
            confirmButtonText: 'Да, изменить',
            cancelButtonText: 'Отмена',
            type: 'warning',
          }
        )
        
        // Update existing request
        try {
          const success = await requestManagementAPI.updateRequest(props.selectedRecord.requestId, requestData)
          if (success) {
            ElMessage.success('Заявка успешно изменена')
            emit('close')
          } else {
            ElMessage.error('Ошибка изменения заявки')
          }
        } catch (updateError) {
          if (updateError.response?.status === 404) {
            ElMessage.warning('API endpoint для обновления заявки не реализован.')
            return
          } else if (updateError.response?.status === 409) {
            const message = updateError.response?.data?.message || 'Заявка с таким номером уже зарегистрирована'
            ElMessage.error(message)
            return
          } else {
            throw updateError
          }
        }
      } catch (confirmError) {
        // User cancelled confirmation, do nothing
        return
      }
    } else {
      // Create new request
      try {
        const response = await requestManagementAPI.createRequest(requestData)
        ElMessage.success('Заявка успешно создана')
        router.back()
      } catch (createError) {
        if (createError.response?.status === 404) {
          ElMessage.warning('API endpoint для создания заявки не реализован.')
          return
        } else if (createError.response?.status === 409) {
          const message = createError.response?.data?.message || 'Заявка с таким номером уже зарегистрирована'
          ElMessage.error(message)
          return
        } else {
          throw createError
        }
      }
    }
  } catch (error) {
    console.error('Error saving request:', error)
    // Handle 409 conflict separately
    if (error.response?.status === 409) {
      const message = error.response?.data?.message || 'Заявка с таким номером уже зарегистрирована'
      ElMessage.error(message)
    } else {
      const action = props.isEditMode ? 'изменения' : 'создания'
      const errorMessage = error.response?.data?.message || error.message || `Ошибка ${action} заявки`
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
    
    // Load customers using the dedicated request management endpoint
    const customersResponse = await requestManagementAPI.getCustomersForRequest()
    const customers = customersResponse.data || []
    
    // Handle customers
    if (customers && customers.length > 0) {
      rawCustomers.value = customers
      customerOptions.value = customers.map(customer => ({
        value: customer.customerId || customer.id,
        label: customer.customerName || customer.name || ''
      }))
    } else {
      // Fallback to mock data if API is not available
      console.warn('Customers API not available, using mock data')
      rawCustomers.value = [
        { customerId: 'customer1', customerName: 'Заказчик 1' },
        { customerId: 'customer2', customerName: 'Заказчик 2' },
        { customerId: 'customer3', customerName: 'Заказчик 3' }
      ]
      customerOptions.value = rawCustomers.value.map(customer => ({
        value: customer.customerId,
        label: customer.customerName
      }))
    }
    
    // Clear contracts data since we'll load them dynamically when customer is selected
    contractOptions.value = []
    
    console.log('Initial data loaded successfully')
  } catch (error) {
    console.error('Error loading initial data:', error)
    
    // Handle 404 error - API endpoint not implemented yet
    if (error.response?.status === 404) {
      ElMessage.warning('API endpoint для загрузки заказчиков не реализован.')
      // Fallback to mock data
      rawCustomers.value = [
        { customerId: 'customer1', customerName: 'Заказчик 1' },
        { customerId: 'customer2', customerName: 'Заказчик 2' },
        { customerId: 'customer3', customerName: 'Заказчик 3' }
      ]
      customerOptions.value = rawCustomers.value.map(customer => ({
        value: customer.customerId,
        label: customer.customerName
      }))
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
  // Load initial data first
  await loadInitialData()
  
  // Note: populateForm will be called by the watch function above
  // No need to call it again here to avoid duplicate calls
})
</script>

<style scoped>
.request-container {
  display: flex;
  flex-direction: column;
  height: 100%;
  overflow: hidden;
  background: white;
}

.request-form {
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
}

.request-footer {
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
