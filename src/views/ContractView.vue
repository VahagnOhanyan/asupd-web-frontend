<template>
  <div class="contract-container">
    <el-card class="contract-card">
      <template #header>
        <div class="card-header">
          <h2>Создание контракта</h2>
        </div>
      </template>
      
      <el-form
        ref="contractFormRef"
        :model="contractForm"
        :rules="rules"
        label-width="100px"
        class="contract-form"
      >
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
        
        <div class="form-row">
          <el-form-item label="Номер" prop="number" class="form-item">
            <el-input
              v-model="contractForm.number"
              placeholder="впишите номер"
              :disabled="!contractForm.customer"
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
  return contractForm.customer && contractForm.number && contractForm.name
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

const handleSave = async () => {
  if (!contractFormRef.value) return
  
  try {
    await contractFormRef.value.validate()
    isLoading.value = true
    
    // Simulate API call
    await new Promise(resolve => setTimeout(resolve, 1000))
    
    ElMessage.success('Контракт успешно создан')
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
.contract-container {
  padding: 20px;
  max-width: 600px;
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
  .contract-container {
    padding: 10px;
  }
  
  .btn-group {
    flex-direction: column;
  }
}
</style>
