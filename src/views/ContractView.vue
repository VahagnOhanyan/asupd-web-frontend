<template>
  <div class="contract-container">
    <el-card class="contract-card">
      <template #header>
        <div class="card-header">
          <h2>{{ isEditMode ? 'Редактирование контракта' : 'Контракт' }}</h2>
        </div>
      </template>
      
      <el-form
        ref="contractFormRef"
        :model="contractForm"
        :rules="rules"
        label-width="140px"
        class="contract-form"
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
import { createAPI, contractAPI } from '../api'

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

// Form data
const contractForm = reactive({
  customer: '',
  number: '',
  name: ''
})

// Options
const customerOptions = ref([
  { value: 'customer1', label: 'Заказчик 1' },
  { value: 'customer2', label: 'Заказчик 2' },
  { value: 'customer3', label: 'Заказчик 3' }
])

// Computed
const canSave = computed(() => {
  return contractForm.customer && 
         contractForm.number && 
         contractForm.name
})

// Validation rules
const rules = {
  customer: [
    { required: true, message: 'Выберите заказчика', trigger: 'change' }
  ],
  number: [
    { required: true, message: 'Введите номер контракта', trigger: 'blur' }
  ],
  name: [
    { required: true, message: 'Введите название контракта', trigger: 'blur' }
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

// Populate form for edit mode
const populateForm = (record) => {
  contractForm.customer = record.customerId || record.customerName || record['ID заказчика:'] || ''
  contractForm.number = record.contractNumber || record['Номер контракта:'] || ''
  contractForm.name = record.contractName || record['Название контракта:'] || ''
}

const handleSave = async () => {
  if (!contractFormRef.value) return
  
  try {
    await contractFormRef.value.validate()
    isLoading.value = true
    
    // Prepare data for API using columnMapping field names
    const contractData = {
      customerId: contractForm.customer,
      contractNumber: contractForm.number,
      contractName: contractForm.name
    }
    
    // Call API
    if (props.isEditMode) {
      // Update existing contract
      await contractAPI.updateContract(props.selectedRecord.id, contractData)
      ElMessage.success('Контракт успешно изменен')
      emit('close')
    } else {
      // Create new contract
      await createAPI.createContract(contractData)
      ElMessage.success('Контракт успешно создан')
      router.back()
    }
  } catch (error) {
    console.error('Error creating contract:', error)
    const action = props.isEditMode ? 'изменения' : 'создания'
    const errorMessage = error.response?.data?.message || error.message || `Ошибка ${action} контракта`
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
.contract-container {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

.contract-card {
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

.contract-form {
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
  .contract-container {
    padding: 10px;
  }
  
  .btn-group {
    flex-direction: column;
  }
}
</style>
