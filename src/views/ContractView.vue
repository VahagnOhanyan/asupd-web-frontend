<template>
  <div class="contract-container">
    <el-form
        ref="contractFormRef"
        :model="contractForm"
        :rules="rules"
        label-width="140px"
        class="contract-form"
        v-loading="isDataLoading"
        element-loading-text="Загрузка данных..."
      >
        <!-- Customer Section -->
        <div class="form-section">
          <div class="form-row">
            <el-form-item label="Заказчик" prop="customer" class="form-item">
              <el-select
                v-model="contractForm.customer"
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
        </div>
        
        <!-- Contract Details Section -->
        <div class="form-section">
          <div class="form-row">
            <el-form-item label="Номер" prop="number" class="form-item">
              <el-input
                v-model="contractForm.number"
                placeholder="впишите номер"
                :disabled="!contractForm.customer"
                style="width: 100%"
              />
            </el-form-item>
          </div>
          
          <div class="form-row">
            <el-form-item label="Название" prop="name" class="form-item">
              <el-input
                v-model="contractForm.name"
                type="textarea"
                :rows="3"
                placeholder="впишите название контракта"
                :disabled="!contractForm.customer"
                style="width: 100%"
              />
            </el-form-item>
          </div>
        </div>
        
      </el-form>
      
      <!-- Footer -->
      <div class="contract-footer">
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
import { createAPI, contractAPI, contractManagementAPI } from '../api'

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
const contractFormRef = ref()
const isLoading = ref(false)
const isDataLoading = ref(false)

// Form data
const contractForm = reactive({
  customer: '',
  number: '',
  name: ''
})

// Options
const customerOptions = ref([])

// Computed
const canSave = computed(() => {
  return contractForm.customer && 
         contractForm.number
})

// Validation rules
const rules = {
  customer: [
    { required: true, message: 'Выберите заказчика', trigger: 'change' }
  ],
  number: [
    { required: true, message: 'Введите номер контракта', trigger: 'blur' }
  ]
}

// Methods
const handleCustomerChange = (customerId) => {
  // Reset dependent fields
  contractForm.number = ''
  contractForm.name = ''
  
  // Load customer details if needed
  loadCustomerDetails(customerId)
}

const loadCustomerDetails = async (customerId) => {
  try {
    await new Promise(resolve => setTimeout(resolve, 300))
    console.log('Loading customer details for:', customerId)
  } catch (error) {
    console.error('Error loading customer details:', error)
  }
}

// Load contract data for editing
const loadContractForEdit = async (contractId) => {
  try {
    isDataLoading.value = true
    const response = await contractManagementAPI.getContract(contractId)
    const contract = response.data
    
    // Populate form with contract data
    contractForm.customer = contract.customerId || ''
    contractForm.number = contract.contractNumber || ''
    contractForm.name = contract.contractName || ''
  } catch (error) {
    console.error('Error loading contract for edit:', error)
    
    // Handle 404 error - API endpoint not implemented yet
    if (error.response?.status === 404) {
      ElMessage.warning('API endpoint не реализован. Используется резервный режим.')
      // Fall back to legacy mode - don't load contract data from API
      return
    }
    
    ElMessage.error('Ошибка загрузки данных контракта')
  } finally {
    isDataLoading.value = false
  }
}

// Populate form for edit mode (legacy support)
const populateForm = (record) => {
  if (record.contractId && props.isEditMode) {
    // Load contract data from API
    loadContractForEdit(record.contractId)
  } else {
    // Fallback to direct property mapping
    contractForm.customer = record.customerId || record.customerName || record['ID заказчика:'] || ''
    contractForm.number = record.contractNumber || record['Номер контракта:'] || ''
    contractForm.name = record.contractName || record['Название контракта:'] || ''
  }
}

const handleSave = async () => {
  if (!contractFormRef.value) return
  
  try {
    await contractFormRef.value.validate()
    isLoading.value = true
    
    // Set default value for empty contract name (based on JavaFX controller logic)
    const contractName = contractForm.name || 'нет'
    
    // Prepare data for API based on the Java controller structure
    const contractData = {
      customerId: contractForm.customer,
      contractNumber: contractForm.number,
      contractName: contractName
    }
    
    // Call API
    if (props.isEditMode) {
      // Show confirmation dialog for edit mode (based on JavaFX controller logic)
      try {
        await ElMessageBox.confirm(
          'Вы действительно хотите изменить параметры контракта? Это приведет к изменениям во всех связанных структурах системы.',
          'Подтвердите выбор',
          {
            confirmButtonText: 'Да, изменить',
            cancelButtonText: 'Отмена',
            type: 'warning',
          }
        )
        
        // Update existing contract
        try {
          const success = await contractManagementAPI.updateContract(props.selectedRecord.contractId, contractData)
          if (success) {
            ElMessage.success('Контракт успешно изменен')
            emit('close')
          } else {
            ElMessage.error('Ошибка изменения контракта')
          }
        } catch (updateError) {
          if (updateError.response?.status === 404) {
            ElMessage.warning('API endpoint для обновления контракта не реализован.')
            return
          } else if (updateError.response?.status === 409) {
            const message = updateError.response?.data?.message || 'Контракт с такими данными уже существует'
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
      // Create new contract
      try {
        const response = await contractManagementAPI.createContract(contractData)
        ElMessage.success('Контракт успешно создан')
        router.back()
      } catch (createError) {
        if (createError.response?.status === 404) {
          ElMessage.warning('API endpoint для создания контракта не реализован.')
          return
        } else if (createError.response?.status === 409) {
          const message = createError.response?.data?.message || 'Контракт уже существует'
          ElMessage.error(message)
          return
        } else {
          throw createError
        }
      }
    }
  } catch (error) {
    console.error('Error saving contract:', error)
    // Handle 409 conflict separately
    if (error.response?.status === 409) {
      const message = error.response?.data?.message || 'Контракт уже существует'
      ElMessage.error(message)
    } else {
      const action = props.isEditMode ? 'изменения' : 'создания'
      const errorMessage = error.response?.data?.message || error.message || `Ошибка ${action} контракта`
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
    
    // Load customers from API
    const customersResponse = await contractManagementAPI.getCustomers()
    
    // Populate customer options
    customerOptions.value = customersResponse.data.map(customer => ({
      value: customer.customerId,
      label: customer.customerName
    }))
    
    console.log('Initial data loaded successfully', {
      customers: customerOptions.value.length
    })
  } catch (error) {
    console.error('Error loading initial data:', error)
    
    // Handle 404 error - API endpoint not implemented yet
    if (error.response?.status === 404) {
      ElMessage.warning('API endpoint для загрузки заказчиков не реализован. Используются тестовые данные.')
      // Fall back to mock data
      customerOptions.value = [
        { value: 1, label: 'Заказчик 1' },
        { value: 2, label: 'Заказчик 2' },
        { value: 3, label: 'Заказчик 3' }
      ]
    } else {
      ElMessage.error(`Ошибка загрузки данных: ${error.response?.data?.message || error.message}`)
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
  // Always load initial data first
  await loadInitialData()
  
  // Then populate form if in edit mode
  if (props.isEditMode && props.selectedRecord) {
    populateForm(props.selectedRecord)
  }
})
</script>

<style scoped>
.contract-container {
  display: flex;
  flex-direction: column;
  height: 100%;
  overflow: hidden;
  background: white;
}

.contract-form {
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

.contract-footer {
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
