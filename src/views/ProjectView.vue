<template>
  <div class="project-container">
    <el-form
        ref="projectFormRef"
        :model="projectForm"
        :rules="rules"
        label-width="140px"
        class="project-form"
        v-loading="isDataLoading"
        element-loading-text="Загрузка данных..."
      >
        <!-- Customer and Contract Section -->
        <div class="form-section">
          <div class="form-row">
            <el-form-item label="Заказчик" prop="customer" class="form-item">
              <el-select
                v-model="projectForm.customer"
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
                v-model="projectForm.contract"
                placeholder="выберите контракт"
                style="width: 100%"
                :disabled="!projectForm.customer"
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
        
        <!-- Project Details Section -->
        <div class="form-section">
          <div class="form-row">
            <el-form-item label="Название проекта" prop="projectName" class="form-item">
              <el-input
                v-model="projectForm.projectName"
                placeholder="впишите название"
                :disabled="!projectForm.contract"
                style="width: 100%"
              />
            </el-form-item>
          </div>
        </div>
        
      </el-form>
      
      <!-- Footer -->
      <div class="project-footer">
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
import { createAPI, projectAPI, projectManagementAPI } from '../api'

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
const projectFormRef = ref()
const isLoading = ref(false)
const isDataLoading = ref(false)

// Form data
const projectForm = reactive({
  customer: '',
  contract: '',
  projectName: ''
})

// Options
const customerOptions = ref([])
const contractOptions = ref([])

// Raw data storage for filtering
const rawCustomers = ref([])

// Computed
const canSave = computed(() => {
  return projectForm.customer && 
         projectForm.contract && 
         projectForm.projectName
})

// Validation rules
const rules = {
  customer: [
    { required: true, message: 'Выберите заказчика', trigger: 'change' }
  ],
  contract: [
    { required: true, message: 'Выберите контракт', trigger: 'change' }
  ],
  projectName: [
    { required: true, message: 'Введите название проекта', trigger: 'blur' }
  ]
}

// Methods
// Load project data for editing
const loadProjectForEdit = async (projectId) => {
  try {
    isDataLoading.value = true
    const response = await projectManagementAPI.getProject(projectId)
    const project = response.data
    
    // Populate form with project data
    projectForm.customer = project.customerId || ''
    projectForm.contract = project.contractId || ''
    projectForm.projectName = project.projectName || ''
    
    // Load contracts for the customer
    if (project.customerId) {
      await loadContractsForCustomer(project.customerId)
    }
  } catch (error) {
    console.error('Error loading project for edit:', error)
    
    // Handle 404 error - API endpoint not implemented yet
    if (error.response?.status === 404) {
      ElMessage.warning('API endpoint не реализован. Используется резервный режим.')
      // Fall back to legacy mode - don't load project data from API
      return
    }
    
    ElMessage.error('Ошибка загрузки данных проекта')
  } finally {
    isDataLoading.value = false
  }
}

// Populate form for edit mode (legacy support)
const populateForm = (record) => {
  if (record.projectId && props.isEditMode) {
    // Load project data from API
    loadProjectForEdit(record.projectId)
  } else {
    // Fallback to direct property mapping
    projectForm.customer = record.customerId || record['ID заказчика:'] || ''
    projectForm.contract = record.contractId || record['ID контракта:'] || ''
    projectForm.projectName = record.projectName || record['Название проекта:'] || ''
  }
}

const handleCustomerChange = (customerId) => {
  // Reset dependent fields
  projectForm.contract = ''
  projectForm.projectName = ''
  
  // Load contracts for selected customer
  loadContractsForCustomer(customerId)
}

const handleContractChange = (contractId) => {
  // Reset dependent fields
  projectForm.projectName = ''
  
  // Load contract details if needed
  loadContractDetails(contractId)
}

const loadContractsForCustomer = async (customerId) => {
  try {
    isDataLoading.value = true
    
    // Use the dedicated endpoint for getting contracts by customer
    const response = await projectManagementAPI.getContractsByCustomer(customerId)
    const contracts = response.data || []
    
    contractOptions.value = contracts.map(contract => ({
      value: contract.contractId || contract.id,
      label: `${contract.customerName || contract.customer?.customerName || ''} / ${contract.contractNumber || contract.number || ''}`
    }))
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
  if (!projectFormRef.value) return
  
  try {
    await projectFormRef.value.validate()
    isLoading.value = true
    
    // Prepare data for API based on the Java controller structure
    const projectData = {
      customerId: projectForm.customer,
      contractId: projectForm.contract,
      projectName: projectForm.projectName
    }
    
    // Call API
    if (props.isEditMode) {
      // Show confirmation dialog for edit mode (based on JavaFX controller logic)
      try {
        await ElMessageBox.confirm(
          'Вы действительно хотите изменить параметры проекта? Это приведет к изменениям во всех связанных структурах системы.',
          'Подтвердите выбор',
          {
            confirmButtonText: 'Да, изменить',
            cancelButtonText: 'Отмена',
            type: 'warning',
          }
        )
        
        // Update existing project
        try {
          const success = await projectManagementAPI.updateProject(props.selectedRecord.projectId, projectData)
          if (success) {
            ElMessage.success('Проект успешно изменен')
            emit('close')
          } else {
            ElMessage.error('Ошибка изменения проекта')
          }
        } catch (updateError) {
          if (updateError.response?.status === 404) {
            ElMessage.warning('API endpoint для обновления проекта не реализован.')
            return
          } else if (updateError.response?.status === 409) {
            const message = updateError.response?.data?.message || 'Проект с таким названием уже зарегистрирован'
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
      // Create new project
      try {
        const response = await projectManagementAPI.createProject(projectData)
        ElMessage.success('Проект успешно создан')
        router.back()
      } catch (createError) {
        if (createError.response?.status === 404) {
          ElMessage.warning('API endpoint для создания проекта не реализован.')
          return
        } else if (createError.response?.status === 409) {
          const message = createError.response?.data?.message || 'Проект с таким названием уже зарегистрирован'
          ElMessage.error(message)
          return
        } else {
          throw createError
        }
      }
    }
  } catch (error) {
    console.error('Error saving project:', error)
    // Handle 409 conflict separately
    if (error.response?.status === 409) {
      const message = error.response?.data?.message || 'Проект с таким названием уже зарегистрирован'
      ElMessage.error(message)
    } else {
      const action = props.isEditMode ? 'изменения' : 'создания'
      const errorMessage = error.response?.data?.message || error.message || `Ошибка ${action} проекта`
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
    
    // Load customers using the dedicated project management endpoint
    const customersResponse = await projectManagementAPI.getCustomersForProject()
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
  // Load initial data if needed
  await loadInitialData()
  
  // Then populate form if in edit mode
  if (props.isEditMode && props.selectedRecord) {
    populateForm(props.selectedRecord)
  }
})
</script>

<style scoped>
.project-container {
  display: flex;
  flex-direction: column;
  height: 100%;
  overflow: hidden;
  background: white;
}

.project-form {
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

.project-footer {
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