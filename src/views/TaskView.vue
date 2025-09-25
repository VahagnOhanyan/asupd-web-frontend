<template>
  <div class="task-container">
    <el-card class="task-card">
      <template #header>
        <div class="card-header">
          <h2>{{ isEditMode ? 'Редактирование задачи' : 'Создание задачи' }}</h2>
        </div>
      </template>
      
      <el-form
        ref="taskFormRef"
        :model="taskForm"
        :rules="rules"
        label-width="140px"
        class="task-form"
      >
        <!-- Основная информация -->
        <div class="form-section">
          <div class="form-row">
            <el-form-item label="Заказчик" prop="customer" class="form-item">
              <el-select
                v-model="taskForm.customer"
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
                v-model="taskForm.contract"
                placeholder="выберите контракт"
                style="width: 100%"
                :disabled="!taskForm.customer"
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
            <el-form-item label="Проект" prop="project" class="form-item">
              <el-select
                v-model="taskForm.project"
                placeholder="выберите проект"
                style="width: 100%"
                :disabled="!taskForm.contract"
                @change="handleProjectChange"
              >
                <el-option
                  v-for="project in projectOptions"
                  :key="project.value"
                  :label="project.label"
                  :value="project.value"
                />
              </el-select>
            </el-form-item>
          </div>
          
          <div class="form-row">
            <el-form-item label="Номер задачи" prop="taskNumber" class="form-item">
              <el-input
                v-model="taskForm.taskNumber"
                placeholder="впишите номер"
                :disabled="!taskForm.project"
              />
            </el-form-item>
          </div>
          
          <div class="form-row">
            <el-form-item label="Наименование" prop="name" class="form-item">
              <el-input
                v-model="taskForm.name"
                type="textarea"
                :rows="3"
                placeholder="впишите название задачи"
                :disabled="!taskForm.project"
              />
            </el-form-item>
          </div>
          
          <div class="form-row">
            <el-form-item label="Описание" prop="description" class="form-item">
              <el-input
                v-model="taskForm.description"
                type="textarea"
                :rows="2"
                placeholder="впишите описание задачи (необяз.)"
                :disabled="!taskForm.project"
              />
            </el-form-item>
          </div>
        </div>
        
        <!-- Даты и настройки -->
        <div class="form-section">
          <div class="form-row">
            <el-form-item label="Дата получения" prop="taskDate" class="form-item">
              <el-date-picker
                v-model="taskForm.taskDate"
                type="date"
                placeholder="выберите дату"
                style="width: 100%"
                :disabled="!taskForm.project"
              />
            </el-form-item>
            
            <div class="form-item">
              <div class="toggle-group">
                <el-form-item label="Аутсорс" class="toggle-item">
                  <el-switch
                    v-model="taskForm.isOutsource"
                    :disabled="!taskForm.project"
                  />
                </el-form-item>
                
                <el-form-item label="Индив.план" class="toggle-item">
                  <el-switch
                    v-model="taskForm.isIndividualPlan"
                    :disabled="!taskForm.project"
                  />
                </el-form-item>
              </div>
            </div>
          </div>
        </div>
        
        <!-- Трудозатраты -->
        <div class="form-section">
          <div class="form-row">
            <el-form-item label="Тр.-ть план. внутр." prop="internalHours" class="form-item">
              <el-input-number
                v-model="taskForm.internalHours"
                :min="0"
                :precision="1"
                :disabled="!taskForm.project"
                style="width: 100%"
              />
            </el-form-item>
            
            <el-form-item label="Тр.-ть план. внешн." prop="externalHours" class="form-item">
              <el-input-number
                v-model="taskForm.externalHours"
                :min="0"
                :precision="1"
                :disabled="!taskForm.project"
                style="width: 100%"
              />
            </el-form-item>
          </div>
          
          <div class="form-row">
            <el-form-item label="Ед. изм." prop="unitOfMeasure" class="form-item">
              <el-select
                v-model="taskForm.unitOfMeasure"
                placeholder="Ед. изм."
                :disabled="!taskForm.project"
                style="width: 100%"
              >
                <el-option
                  v-for="uom in unitOptions"
                  :key="uom.value"
                  :label="uom.label"
                  :value="uom.value"
                />
              </el-select>
            </el-form-item>
            
            <div class="form-item">
              <div class="uom-inputs">
                <div class="uom-input">
                  <label>план</label>
                  <el-input-number
                    v-model="taskForm.planQuantity"
                    :min="0"
                    :precision="1"
                    :disabled="!taskForm.project"
                    style="width: 100%"
                  />
                </div>
                <div class="uom-input">
                  <label>факт</label>
                  <el-input-number
                    v-model="taskForm.factQuantity"
                    :min="0"
                    :precision="1"
                    :disabled="!taskForm.project"
                    style="width: 100%"
                  />
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <!-- Статус и количество -->
        <div class="form-section">
          <div class="form-row">
            <el-form-item label="Статус" prop="status" class="form-item">
              <el-select
                v-model="taskForm.status"
                placeholder="Выберите статус"
                style="width: 100%"
                :disabled="!taskForm.project"
              >
                <el-option
                  v-for="status in statusOptions"
                  :key="status.value"
                  :label="status.label"
                  :value="status.value"
                />
              </el-select>
            </el-form-item>
            
            <el-form-item label="Количество" prop="count" class="form-item">
              <el-input-number
                v-model="taskForm.count"
                :min="1"
                :max="10"
                :disabled="!taskForm.project"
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
import { createAPI, taskAPI } from '../api'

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
const taskFormRef = ref()
const isLoading = ref(false)

// Form data
const taskForm = reactive({
  customer: '',
  contract: '',
  project: '',
  taskNumber: '',
  name: '',
  description: '',
  taskDate: null,
  isOutsource: false,
  isIndividualPlan: false,
  internalHours: 0,
  externalHours: 0,
  unitOfMeasure: '',
  planQuantity: 0,
  factQuantity: 0,
  status: '',
  count: 1
})

// Options
const customerOptions = ref([
  { value: 'customer1', label: 'Заказчик 1' },
  { value: 'customer2', label: 'Заказчик 2' },
  { value: 'customer3', label: 'Заказчик 3' }
])

const contractOptions = ref([])
const projectOptions = ref([])

const unitOptions = ref([
  { value: 'hours', label: 'Часы' },
  { value: 'days', label: 'Дни' },
  { value: 'pieces', label: 'Штуки' },
  { value: 'meters', label: 'Метры' }
])

const statusOptions = ref([
  { value: 'pending', label: 'В ожидании' },
  { value: 'in_progress', label: 'В работе' },
  { value: 'review', label: 'На проверке' },
  { value: 'completed', label: 'Выполнено' },
  { value: 'approved', label: 'Утверждено' }
])

// Computed
const canSave = computed(() => {
  return taskForm.customer && 
         taskForm.contract && 
         taskForm.project && 
         taskForm.taskNumber && 
         taskForm.name && 
         taskForm.status
})

// Validation rules
const rules = {
  customer: [
    { required: true, message: 'Выберите заказчика', trigger: 'change' }
  ],
  contract: [
    { required: true, message: 'Выберите контракт', trigger: 'change' }
  ],
  project: [
    { required: true, message: 'Выберите проект', trigger: 'change' }
  ],
  taskNumber: [
    { required: true, message: 'Введите номер задачи', trigger: 'blur' }
  ],
  name: [
    { required: true, message: 'Введите наименование задачи', trigger: 'blur' }
  ],
  taskDate: [
    { required: true, message: 'Выберите дату получения', trigger: 'change' }
  ],
  status: [
    { required: true, message: 'Выберите статус', trigger: 'change' }
  ]
}

// Methods
const handleCustomerChange = (customerId) => {
  // Reset dependent fields
  taskForm.contract = ''
  taskForm.project = ''
  taskForm.taskNumber = ''
  taskForm.name = ''
  taskForm.description = ''
  
  // Load contracts for selected customer
  loadContractsForCustomer(customerId)
}

const handleContractChange = (contractId) => {
  // Reset dependent fields
  taskForm.project = ''
  taskForm.taskNumber = ''
  taskForm.name = ''
  taskForm.description = ''
  
  // Load projects for selected contract
  loadProjectsForContract(contractId)
}

const handleProjectChange = (projectId) => {
  // Load project details if needed
  loadProjectDetails(projectId)
}

// Populate form for edit mode
const populateForm = (record) => {
  taskForm.customer = record.customerId || record.customerName || record['ID заказчика:'] || ''
  taskForm.contract = record.contractId || record.contractNumber || record['ID контракта:'] || ''
  taskForm.project = record.projectId || record.projectName || record['ID проекта:'] || ''
  taskForm.taskNumber = record.taskNumber || record['Номер задачи:'] || ''
  taskForm.taskName = record.taskName || record['Наименование задачи:'] || ''
  taskForm.description = record.taskDescription || record['Описание:'] || ''
  taskForm.startDate = record.taskIncomeDate ? new Date(record.taskIncomeDate) : null
  taskForm.endDate = record.endDate ? new Date(record.endDate) : null
  taskForm.planQuantity = record.taskUnitPlan || record['Ед. план:'] || 0
  taskForm.factQuantity = record.taskUnitFact || record['Ед. факт:'] || 0
  taskForm.status = record.taskState || record.statusName || record['Состояние задач:'] || ''
  taskForm.count = record.count || 1
  
  // Load dependent data
  if (taskForm.customer) {
    loadContractsForCustomer(taskForm.customer)
  }
  if (taskForm.contract) {
    loadProjectsForContract(taskForm.contract)
  }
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

const loadProjectsForContract = async (contractId) => {
  try {
    await new Promise(resolve => setTimeout(resolve, 500))
    
    const projects = {
      contract1: [
        { value: 'project1', label: 'Проект 1' },
        { value: 'project2', label: 'Проект 2' }
      ],
      contract2: [
        { value: 'project3', label: 'Проект 3' }
      ],
      contract3: [
        { value: 'project4', label: 'Проект 4' }
      ],
      contract4: [
        { value: 'project5', label: 'Проект 5' }
      ],
      contract5: [
        { value: 'project6', label: 'Проект 6' }
      ]
    }
    
    projectOptions.value = projects[contractId] || []
  } catch (error) {
    ElMessage.error('Ошибка загрузки проектов')
  }
}

const loadProjectDetails = async (projectId) => {
  try {
    await new Promise(resolve => setTimeout(resolve, 300))
    console.log('Loading project details for:', projectId)
  } catch (error) {
    console.error('Error loading project details:', error)
  }
}

const handleSave = async () => {
  if (!taskFormRef.value) return
  
  try {
    await taskFormRef.value.validate()
    isLoading.value = true
    
    // Prepare data for API using columnMapping field names
    const taskData = {
      customerId: taskForm.customer,
      contractId: taskForm.contract,
      projectId: taskForm.project,
      taskNumber: taskForm.taskNumber,
      taskName: taskForm.name,
      taskDescription: taskForm.description,
      taskIncomeDate: taskForm.taskDate,
      taskOut: taskForm.isOutsource,
      hasIndPlan: taskForm.isIndividualPlan,
      taskPaIntensity: taskForm.internalHours,
      taskTzIntensity: taskForm.externalHours,
      taskUomName: taskForm.unitOfMeasure,
      taskUnitPlan: taskForm.planQuantity,
      taskUnitFact: taskForm.factQuantity,
      statusName: taskForm.status,
      count: taskForm.count
    }
    
    // Call API
    if (props.isEditMode) {
      // Update existing task
      await taskAPI.updateTask(props.selectedRecord.id, taskData)
      ElMessage.success('Задача успешно изменена')
      emit('close')
    } else {
      // Create new task
      await createAPI.createTask(taskData)
      ElMessage.success('Задача успешно создана')
      router.back()
    }
  } catch (error) {
    console.error('Error creating task:', error)
    const action = props.isEditMode ? 'изменения' : 'создания'
    const errorMessage = error.response?.data?.message || error.message || `Ошибка ${action} задачи`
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
.task-container {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

.task-card {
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

.task-form {
  .form-section {
    margin-bottom: 24px;
  }
  
  .form-row {
    margin-bottom: 16px;
    
    .form-item {
      width: 100%;
    }
  }
  
  .toggle-group {
    display: flex;
    gap: 24px;
    align-items: center;
    
    .toggle-item {
      margin-bottom: 0;
    }
  }
  
  .uom-inputs {
    display: flex;
    gap: 12px;
    align-items: center;
    
    .uom-input {
      flex: 1;
      
      label {
        display: block;
        margin-bottom: 4px;
        font-size: 12px;
        color: #606266;
      }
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
  .task-container {
    padding: 10px;
  }
  
  .toggle-group {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .uom-inputs {
    flex-direction: column;
  }
  
  .btn-group {
    flex-direction: column;
  }
}
</style>
