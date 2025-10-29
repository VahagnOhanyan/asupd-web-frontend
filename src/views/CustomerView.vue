<template>
  <div class="customer-container">
    <el-card class="customer-card">
      <template #header>
        <div class="card-header">
          <h2>{{ isEditMode ? 'Редактирование заказчика' : 'Заказчик' }}</h2>
        </div>
      </template>
      
      <el-form
        ref="customerFormRef"
        :model="customerForm"
        :rules="rules"
        label-width="180px"
        class="customer-form"
        v-loading="isDataLoading"
        element-loading-text="Загрузка данных..."
      >
        <!-- Customer Details Section -->
        <div class="form-section">
          <div class="form-row">
            <el-form-item label="Краткое наименование" prop="customerName" class="form-item">
              <el-input
                v-model="customerForm.customerName"
                placeholder="введите краткое наименование"
                style="width: 100%"
              />
            </el-form-item>
          </div>
          
          <div class="form-row">
            <el-form-item label="Полное наименование" prop="fullName" class="form-item">
              <el-input
                v-model="customerForm.fullName"
                type="textarea"
                :rows="3"
                placeholder="введите полное наименование"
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
import { createAPI, customerAPI, customerManagementAPI } from '../api'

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
const customerFormRef = ref()
const isLoading = ref(false)
const isDataLoading = ref(false)

// Form data
const customerForm = reactive({
  customerName: '',
  fullName: ''
})

// Computed
const canSave = computed(() => {
  return customerForm.customerName.trim() !== ''
})

// Validation rules
const rules = {
  customerName: [
    { required: true, message: 'Введите краткое наименование', trigger: 'blur' }
  ]
}

// Methods
// Load customer data for editing
const loadCustomerForEdit = async (customerId) => {
  try {
    isDataLoading.value = true
    const response = await customerManagementAPI.getCustomer(customerId)
    const customer = response.data
    
    // Populate form with customer data
    customerForm.customerName = customer.customerName || ''
    customerForm.fullName = customer.customerFullName || ''
  } catch (error) {
    console.error('Error loading customer for edit:', error)
    
    // Handle 404 error - API endpoint not implemented yet
    if (error.response?.status === 404) {
      ElMessage.warning('API endpoint не реализован. Используется резервный режим.')
      // Fall back to legacy mode - don't load customer data from API
      return
    }
    
    ElMessage.error('Ошибка загрузки данных заказчика')
  } finally {
    isDataLoading.value = false
  }
}

// Populate form for edit mode (legacy support)
const populateForm = (record) => {
  if (record.customerId && props.isEditMode) {
    // Load customer data from API
    loadCustomerForEdit(record.customerId)
  } else {
    // Fallback to direct property mapping
    customerForm.customerName = record.customerName || record['Краткое наименование:'] || ''
    customerForm.fullName = record.customerFullName || record.fullName || record['Полное наименование:'] || ''
  }
}

const handleSave = async () => {
  if (!customerFormRef.value) return
  
  try {
    await customerFormRef.value.validate()
    isLoading.value = true
    
    // Prepare data for API based on the Java controller structure
    const customerData = {
      customerName: customerForm.customerName,
      customerFullName: customerForm.fullName
    }
    
    // Call API
    if (props.isEditMode) {
      // Show confirmation dialog for edit mode (based on JavaFX controller logic)
      try {
        await ElMessageBox.confirm(
          'Вы действительно хотите изменить наименование заказчика? Это приведет к изменениям во всех связанных структурах системы.',
          'Подтвердите выбор',
          {
            confirmButtonText: 'Да, изменить',
            cancelButtonText: 'Отмена',
            type: 'warning',
          }
        )
        
        // Update existing customer
        try {
          const success = await customerManagementAPI.updateCustomer(props.selectedRecord.customerId, customerData)
          if (success) {
            ElMessage.success('Заказчик успешно изменен')
            emit('close')
          } else {
            ElMessage.error('Ошибка изменения заказчика')
          }
        } catch (updateError) {
          if (updateError.response?.status === 404) {
            ElMessage.warning('API endpoint для обновления заказчика не реализован.')
            return
          } else if (updateError.response?.status === 409) {
            const message = updateError.response?.data?.message || 'Заказчик с таким наименованием уже существует'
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
      // Create new customer
      try {
        const response = await customerManagementAPI.createCustomer(customerData)
        ElMessage.success('Заказчик успешно создан')
        router.back()
      } catch (createError) {
        if (createError.response?.status === 404) {
          ElMessage.warning('API endpoint для создания заказчика не реализован.')
          return
        } else if (createError.response?.status === 409) {
          const message = createError.response?.data?.message || 'Заказчик с таким наименованием уже существует'
          ElMessage.error(message)
          return
        } else {
          throw createError
        }
      }
    }
  } catch (error) {
    console.error('Error saving customer:', error)
    // Handle 409 conflict separately
    if (error.response?.status === 409) {
      const message = error.response?.data?.message || 'Заказчик с таким наименованием уже существует'
      ElMessage.error(message)
    } else {
      const action = props.isEditMode ? 'изменения' : 'создания'
      const errorMessage = error.response?.data?.message || error.message || `Ошибка ${action} заказчика`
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
.customer-container {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

.customer-card {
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

.customer-form {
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
  .customer-container {
    padding: 10px;
  }
  
  .btn-group {
    flex-direction: column;
  }
}
</style>
