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
import { createAPI, customerAPI } from '../api'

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
const populateForm = (record) => {
  customerForm.customerName = record.customerName || record['Краткое наименование:'] || ''
  customerForm.fullName = record.customerFullName || record.fullName || record['Полное наименование:'] || ''
}

const handleSave = async () => {
  if (!customerFormRef.value) return
  
  try {
    await customerFormRef.value.validate()
    isLoading.value = true
    
    // Prepare data for API using columnMapping field names
    const customerData = {
      customerName: customerForm.customerName,
      customerFullName: customerForm.fullName
    }
    
    // Call API
    if (props.isEditMode) {
      // Update existing customer
      await customerAPI.updateCustomer(props.selectedRecord.id, customerData)
      ElMessage.success('Заказчик успешно изменен')
      emit('close')
    } else {
      // Create new customer
      await createAPI.createCustomer(customerData)
      ElMessage.success('Заказчик успешно создан')
      router.back()
    }
  } catch (error) {
    console.error('Error creating customer:', error)
    const action = props.isEditMode ? 'изменения' : 'создания'
    const errorMessage = error.response?.data?.message || error.message || `Ошибка ${action} заказчика`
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
