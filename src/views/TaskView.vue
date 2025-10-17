<template>
  <div class="task-container">
    <!-- Content -->
      
      <el-form
        ref="taskFormRef"
        :model="taskForm"
        :rules="rules"
        label-width="110px"
        class="task-form"
        v-loading="isDataLoading"
        element-loading-text="Загрузка данных..."
        size="small"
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
          
          <div class="form-row quantity-row">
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
            
            <el-form-item label="План" prop="planQuantity" class="form-item">
              <el-input-number
                v-model="taskForm.planQuantity"
                :min="0"
                :precision="1"
                :disabled="!taskForm.project"
                style="width: 100%"
              />
            </el-form-item>
            
            <el-form-item label="Факт" prop="factQuantity" class="form-item">
              <el-input-number
                v-model="taskForm.factQuantity"
                :min="0"
                :precision="1"
                :disabled="!taskForm.project"
                style="width: 100%"
              />
            </el-form-item>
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
      </el-form>
    
    <!-- Actions Footer -->
    <div class="task-footer">
      <el-button @click="handleCancel" size="large">
        Отмена
      </el-button>
      <el-button 
        type="primary" 
        size="large"
        :loading="isLoading || isDataLoading"
        :disabled="!canSave || isDataLoading"
        @click="handleSave"
      >
        {{ isEditMode ? 'Изменить' : (selectedRecord && selectedRecord.id ? 'Клонировать' : 'Создать') }}
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createAPI, taskAPI, taskManagementAPI } from '../api'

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
const isDataLoading = ref(false)
const userContext = ref(null)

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
const customerOptions = ref([])
const contractOptions = ref([])
const projectOptions = ref([])
const unitOptions = ref([])
const statusOptions = ref([
  { value: 'pending', label: 'В ожидании' },
  { value: 'in_progress', label: 'В работе' },
  { value: 'review', label: 'На проверке' },
  { value: 'completed', label: 'Выполнено' },
  { value: 'approved', label: 'Утверждено' }
])

// Raw data from API
const rawCustomers = ref([])
const rawContracts = ref([])
const rawProjects = ref([]) // ProjectTaskDto objects from /task-management/projects endpoint (uses contractNumber field)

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

const handleContractChange = (contractNumber) => {
  // Reset dependent fields
  taskForm.project = ''
  taskForm.taskNumber = ''
  taskForm.name = ''
  taskForm.description = ''
  
  // Load projects for selected contract
  loadProjectsForContract(contractNumber)
}

const handleProjectChange = (projectId) => {
  // Load project details if needed
  loadProjectDetails(projectId)
}

// Load task data for editing
const loadTaskForEdit = async (taskId) => {
  try {
    isDataLoading.value = true
    const response = await taskManagementAPI.getTask(taskId)
    const task = response.data
    
    // Populate form with task data
    taskForm.project = task.projectId
    taskForm.taskNumber = task.taskNumber
    taskForm.name = task.taskName
    taskForm.description = task.taskDescription
    taskForm.taskDate = task.taskIncomeDate ? new Date(task.taskIncomeDate) : null
    taskForm.isOutsource = task.taskOut || false
    taskForm.isIndividualPlan = task.hasIndPlan || false
    taskForm.internalHours = task.taskPaIntensity || 0
    taskForm.externalHours = task.taskTzIntensity || 0
    taskForm.unitOfMeasure = task.taskUomId
    taskForm.planQuantity = task.taskUnitPlan || 0
    taskForm.factQuantity = task.taskUnitFact || 0
    taskForm.status = task.statusName || ''
    taskForm.count = 1
    
    // Find and set customer and contract based on project
    const project = rawProjects.value.find(p => p.projectId === task.projectId)
    if (project) {
      taskForm.customer = project.customerId
      taskForm.contract = project.contractNumber
      
      // Load dependent options
      await loadContractsForCustomer(project.customerId)
      await loadProjectsForContract(project.contractNumber)
    }
  } catch (error) {
    console.error('Error loading task for edit:', error)
    // ElMessage.error('Ошибка загрузки данных задачи')
  } finally {
    isDataLoading.value = false
  }
}

// Populate form for edit mode (legacy support)
const populateForm = (record) => {
  if (record.id && props.isEditMode) {
    // Load task data from API
    loadTaskForEdit(record.id)
  } else {
    // Fallback to direct property mapping
  taskForm.customer = record.customerId || record.customerName || record['ID заказчика:'] || ''
  taskForm.contract = record.contractId || record.contractNumber || record['ID контракта:'] || ''
  taskForm.project = record.projectId || record.projectName || record['ID проекта:'] || ''
  taskForm.taskNumber = record.taskNumber || record['Номер задачи:'] || ''
    taskForm.name = record.taskName || record['Наименование задачи:'] || ''
  taskForm.description = record.taskDescription || record['Описание:'] || ''
    taskForm.taskDate = record.taskIncomeDate ? new Date(record.taskIncomeDate) : null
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
}

const loadContractsForCustomer = async (customerId) => {
  try {
    isDataLoading.value = true
    const contracts = rawContracts.value.filter(contract => contract.customerId === customerId)
    contractOptions.value = contracts.map(contract => ({
      value: contract.contractNumber, // Use contractNumber as value instead of contractId
      label: contract.contractNumber
    }))
  } catch (error) {
    console.error('Error loading contracts:', error)
    // ElMessage.error('Ошибка загрузки контрактов')
  } finally {
    isDataLoading.value = false
  }
}

const loadProjectsForContract = async (contractNumber) => {
  try {
    isDataLoading.value = true
    // Filter projects by contract number - comparing contractNumber to contractNumber
    const projects = rawProjects.value.filter(project => project.contractNumber === contractNumber)
    projectOptions.value = projects.map(project => ({
      value: project.projectId,
      label: `${project.customerName} / ${project.contractNumber} / ${project.projectName}`
    }))
  } catch (error) {
    console.error('Error loading projects:', error)
    // ElMessage.error('Ошибка загрузки проектов')
  } finally {
    isDataLoading.value = false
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
    
    // Prepare data for API based on the Java controller structure
    const taskData = {
      projectId: taskForm.project,
      taskNumber: taskForm.taskNumber,
      taskName: taskForm.name,
      taskDescription: taskForm.description,
      taskIncomeDate: taskForm.taskDate,
      taskOut: taskForm.isOutsource,
      hasIndPlan: taskForm.isIndividualPlan,
      taskPaIntensity: taskForm.internalHours,
      taskTzIntensity: taskForm.externalHours,
      taskUomId: taskForm.unitOfMeasure,
      taskUnitPlan: taskForm.planQuantity,
      taskUnitFact: taskForm.factQuantity,
      amount: taskForm.count
    }
    
    // Call API
    if (props.isEditMode) {
      // Update existing task
      await taskManagementAPI.updateTask(props.selectedRecord.id, taskData)
      // ElMessage.success('Задача успешно изменена')
      emit('close', true) // true = data was saved, need to reload
    } else if (props.selectedRecord && props.selectedRecord.id) {
      // Clone task
      await taskManagementAPI.cloneTask(props.selectedRecord.id, taskData)
      // ElMessage.success(`Создано ${taskForm.count} задач`)
      emit('close', true) // true = data was saved, need to reload
    } else {
      // Create new task
      await taskManagementAPI.createTask(taskData)
      // ElMessage.success('Задача успешно создана')
      
      // Check if in floating window or standalone
      if (router.currentRoute.value.name === 'Task') {
        router.back() // Standalone mode
      } else {
        emit('close', true) // Floating window mode - reload data
      }
    }
  } catch (error) {
    console.error('Error saving task:', error)
    // const action = props.isEditMode ? 'изменения' : 'создания'
    // const errorMessage = error.response?.data?.message || error.message || `Ошибка ${action} задачи`
    // ElMessage.error(errorMessage)
  } finally {
    isLoading.value = false
  }
}

const handleCancel = () => {
  // Check if opened as standalone route or in floating window
  if (router.currentRoute.value.name === 'Task') {
    // Standalone mode (direct route) - navigate back
    router.back()
  } else {
    // Floating window mode - emit close event
    emit('close', false)
  }
}

const loadInitialData = async () => {
  try {
    isDataLoading.value = true
    
    // Load all required data in parallel
    const [customersResponse, contractsResponse, projectsResponse, uomsResponse, contextResponse] = await Promise.all([
      taskManagementAPI.getCustomers(),
      taskManagementAPI.getContracts(),
      taskManagementAPI.getProjects(),
      taskManagementAPI.getTaskUoms(),
      taskManagementAPI.getContext()
    ])
    
    // Store raw data
    rawCustomers.value = customersResponse.data || []
    rawContracts.value = contractsResponse.data || []
    rawProjects.value = projectsResponse.data || []
    userContext.value = contextResponse.data
    
    // Populate customer options
    customerOptions.value = rawCustomers.value.map(customer => ({
      value: customer.customerId,
      label: customer.customerName
    }))
    
    // Populate unit options
    unitOptions.value = uomsResponse.data.map(uom => ({
      value: uom.taskUomId,
      label: uom.taskUomName
    }))
    
    console.log('Initial data loaded successfully', {
      customers: rawCustomers.value.length,
      contracts: rawContracts.value.length,
      projects: rawProjects.value.length,
      uoms: unitOptions.value.length
    })
  } catch (error) {
    console.error('Error loading initial data:', error)
    // ElMessage.error(`Ошибка загрузки данных: ${error.response?.data?.message || error.message}`)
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
.task-container {
  display: flex;
  flex-direction: column;
  height: 100%;
  overflow: hidden;
  background: white;
}

.task-form {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  padding: 16px 20px 8px 20px;
  
  /* Smooth scrolling */
  scroll-behavior: smooth;
  
  /* Custom scrollbar */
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
  
  .toggle-group {
    display: flex;
    gap: 24px;
    align-items: center;
    
    .toggle-item {
      margin-bottom: 0;
    }
  }
  
  .quantity-row {
    grid-template-columns: 1fr 1fr 1fr !important;
    
    .form-item {
      :deep(.el-input-number) {
        width: 100%;
      }
      
      :deep(.el-input-number .el-input__inner) {
        text-align: left;
      }
    }
  }
}

.task-footer {
  padding: 12px 20px;
  border-top: 1px solid #e4e7ed;
  background: #fafafa;
  display: flex;
  gap: 10px;
  justify-content: flex-end;
  flex-shrink: 0;
}

:deep(.el-form-item__label) {
  font-weight: 600;
  font-size: 13px;
  text-align: right;
  padding-right: 12px;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  height: 32px;
}

:deep(.el-form-item.is-required .el-form-item__label::before) {
  color: #f56c6c;
}

:deep(.el-form-item) {
  margin-bottom: 10px;
  display: flex;
  align-items: flex-start;
}

:deep(.el-form-item__content) {
  flex: 1;
  display: flex;
  align-items: center;
}

:deep(.el-input__inner) {
  height: 32px;
  line-height: 32px;
}

:deep(.el-textarea__inner) {
  min-height: 60px !important;
}

:deep(.el-select) {
  width: 100%;
}

:deep(.el-select .el-input__inner) {
  height: 32px;
}

:deep(.el-date-editor) {
  width: 100%;
}

:deep(.el-date-editor .el-input__inner) {
  height: 32px;
}

@media (max-width: 768px) {
  .task-form {
    .form-row {
      grid-template-columns: 1fr;
    }
  }
  
  .toggle-group {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .task-footer {
    flex-direction: column;
  }
  
  :deep(.el-form-item__label) {
    text-align: left;
    padding-right: 0;
  }
}
</style>
