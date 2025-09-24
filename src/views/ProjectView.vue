<template>
  <div class="project-container">
    <el-card class="project-card">
      <template #header>
        <div class="card-header">
          <h2>Создание проекта</h2>
        </div>
      </template>
      
      <el-form
        ref="projectFormRef"
        :model="projectForm"
        :rules="rules"
        label-width="120px"
        class="project-form"
      >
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
        
        <div class="form-row">
          <el-form-item label="Название проекта" prop="name" class="form-item">
            <el-input
              v-model="projectForm.name"
              placeholder="впишите название"
              :disabled="!projectForm.contract"
            />
          </el-form-item>
        </div>
        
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
            Сохранить
          </el-button>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const router = useRouter()

// Refs
const projectFormRef = ref()
const isLoading = ref(false)

// Form data
const projectForm = reactive({
  customer: '',
  contract: '',
  name: ''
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
  return projectForm.customer && projectForm.contract && projectForm.name
})

// Validation rules
const rules = {
  customer: [
    { required: true, message: 'Выберите заказчика', trigger: 'change' }
  ],
  contract: [
    { required: true, message: 'Выберите контракт', trigger: 'change' }
  ],
  name: [
    { required: true, message: 'Введите название проекта', trigger: 'blur' }
  ]
}

// Methods
const handleCustomerChange = (customerId) => {
  // Reset dependent fields
  projectForm.contract = ''
  projectForm.name = ''
  
  // Load contracts for selected customer
  loadContractsForCustomer(customerId)
}

const handleContractChange = (contractId) => {
  // Reset dependent fields
  projectForm.name = ''
  
  // Load project details if needed
  loadProjectDetails(contractId)
}

const loadContractsForCustomer = async (customerId) => {
  try {
    // Simulate API call
    await new Promise(resolve => setTimeout(resolve, 500))
    
    // Mock data - in real app, this would come from API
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

const loadProjectDetails = async (contractId) => {
  try {
    // Simulate API call to get project details
    await new Promise(resolve => setTimeout(resolve, 300))
    
    // In real app, you might pre-fill some fields based on contract
    console.log('Loading project details for contract:', contractId)
  } catch (error) {
    console.error('Error loading project details:', error)
  }
}

const handleSave = async () => {
  if (!projectFormRef.value) return
  
  try {
    await projectFormRef.value.validate()
    isLoading.value = true
    
    // Simulate API call
    await new Promise(resolve => setTimeout(resolve, 1000))
    
    ElMessage.success('Проект успешно создан')
    router.back()
  } catch (error) {
    console.error('Validation error:', error)
  } finally {
    isLoading.value = false
  }
}

const handleCancel = () => {
  router.back()
}

const loadInitialData = async () => {
  try {
    // Load initial data like customers
    await new Promise(resolve => setTimeout(resolve, 500))
    console.log('Initial data loaded')
  } catch (error) {
    ElMessage.error('Ошибка загрузки данных')
  }
}

onMounted(() => {
  loadInitialData()
})
</script>

<style scoped>
.project-container {
  padding: 20px;
  max-width: 600px;
  margin: 0 auto;
}

.project-card {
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

.project-form {
  .form-row {
    margin-bottom: 20px;
    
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
  .project-container {
    padding: 10px;
  }
  
  .btn-group {
    flex-direction: column;
  }
}
</style>
