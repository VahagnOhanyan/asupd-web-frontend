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
                :disabled="isEditMode"
                @change="handleCustomerChange"
                @visible-change="handleCustomerDropdownToggle"
                popper-class="task-select-dropdown"
                :popper-options="{ strategy: 'fixed' }"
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
                :disabled="isEditMode || !taskForm.customer"
                @change="handleContractChange"
                popper-class="task-select-dropdown"
                :popper-options="{ strategy: 'fixed' }"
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
                :disabled="isEditMode || !taskForm.contract"
                @change="handleProjectChange"
                popper-class="task-select-dropdown"
                :popper-options="{ strategy: 'fixed' }"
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
                popper-class="task-date-picker"
                :popper-options="{ strategy: 'fixed' }"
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
                popper-class="task-select-dropdown"
                :popper-options="{ strategy: 'fixed' }"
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
                popper-class="task-select-dropdown"
                :popper-options="{ strategy: 'fixed' }"
              >
                <el-option
                  v-for="status in statusOptions"
                  :key="status.value"
                  :label="status.label"
                  :value="status.value"
                />
              </el-select>
            </el-form-item>
            
            <el-form-item v-if="!isEditMode && selectedRecord && selectedRecord.id" label="Количество" prop="count" class="form-item">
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
      <el-button @click="handleCancel" size="small">
        Отмена
      </el-button>
      <el-button 
        type="primary" 
        size="small"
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
import { ref, reactive, computed, onMounted, watch, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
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
const isPopulatingForm = ref(false) // Flag to prevent handlers from clearing fields during prefilling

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
  { value: 'review', label: 'Проверено' },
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
  ],
  count: [
    { required: true, message: 'Укажите количество', trigger: 'blur' },
    { type: 'number', min: 1, message: 'Количество должно быть не менее 1', trigger: 'blur' }
  ]
}

// Methods
// Track last set values to detect real user changes vs programmatic changes
let lastCustomerValue = null
let lastContractValue = null

const handleCustomerChange = (customerId) => {
  // Check if this is a programmatic change (during prefilling) vs user change
  if (isPopulatingForm.value) {
    console.log('[Handle Change] Skipping reset - form being populated. Customer:', customerId)
    lastCustomerValue = customerId
    if (customerId) {
      loadContractsForCustomer(customerId)
    }
    return
  }
  
  // Check if value actually changed (prevent duplicate calls)
  if (lastCustomerValue === customerId && customerId) {
    console.log('[Handle Change] Customer unchanged, skipping')
    return
  }
  
  lastCustomerValue = customerId
  console.log('[Handle Change] User changed customer to:', customerId, '- resetting dependent fields')
  
  // Reset dependent fields only on actual user change
  taskForm.contract = ''
  taskForm.project = ''
  taskForm.taskNumber = ''
  taskForm.name = ''
  taskForm.description = ''
  
  // Load contracts for selected customer
  if (customerId) {
  loadContractsForCustomer(customerId)
  }
}

const handleCustomerDropdownToggle = (visible) => {
  // Only track user interaction when dropdown is opened/closed
  if (!visible && !isPopulatingForm.value) {
    // Dropdown closed by user - ensure lastCustomerValue is set
    lastCustomerValue = taskForm.customer
  }
}

const handleContractChange = (contractNumber) => {
  // Check if this is a programmatic change (during prefilling) vs user change
  if (isPopulatingForm.value) {
    console.log('[Handle Change] Skipping reset - form being populated. Contract:', contractNumber)
    lastContractValue = contractNumber
    if (contractNumber) {
      loadProjectsForContract(contractNumber)
    }
    return
  }
  
  // Check if value actually changed (prevent duplicate calls)
  if (lastContractValue === contractNumber && contractNumber) {
    console.log('[Handle Change] Contract unchanged, skipping')
    return
  }
  
  lastContractValue = contractNumber
  console.log('[Handle Change] User changed contract to:', contractNumber, '- resetting dependent fields')
  
  // Reset dependent fields only on actual user change
  taskForm.project = ''
  taskForm.taskNumber = ''
  taskForm.name = ''
  taskForm.description = ''
  
  // Load projects for selected contract
  if (contractNumber) {
  loadProjectsForContract(contractNumber)
  }
}

const handleProjectChange = (projectId) => {
  // Load project details if needed
  loadProjectDetails(projectId)
}

// Helper function to map status name (label) to status value (ID)
const mapStatusNameToValue = (statusName) => {
  if (!statusName || statusOptions.value.length === 0) {
    return ''
  }
  
  // Try exact match first
  let matchingStatus = statusOptions.value.find(
    status => status.label === statusName
  )
  
  // Try case-insensitive match
  if (!matchingStatus) {
    matchingStatus = statusOptions.value.find(
      status => status.label.toLowerCase() === statusName.toLowerCase()
    )
  }
  
  if (matchingStatus) {
    console.log('[Status Mapping] Mapped status:', statusName, '->', matchingStatus.value)
    return matchingStatus.value
  } else {
    console.warn('[Status Mapping] Status not found:', statusName, 'Available:', statusOptions.value.map(s => s.label))
    // Return empty string if not found - will allow user to select manually
    return ''
  }
}

// Load task data for editing
const loadTaskForEdit = async (taskId) => {
  try {
    isDataLoading.value = true
    console.log('[Task Edit DEBUG] Calling API with taskId:', taskId)
    const response = await taskManagementAPI.getTask(taskId)
    console.log('[Task Edit DEBUG] API response received:', response)
    console.log('[Task Edit DEBUG] Response status:', response.status)
    console.log('[Task Edit DEBUG] Response data:', response.data)
    const task = response.data
    
    // Set flag and reset tracking values to prevent handlers from clearing fields during prefilling
    console.log('[Task Edit DEBUG] Setting isPopulatingForm to true')
    isPopulatingForm.value = true
    lastCustomerValue = null
    lastContractValue = null
    console.log('[Task Edit DEBUG] isPopulatingForm set to:', isPopulatingForm.value)
    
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
    
    // Set unit of measure - ensure unitOptions are loaded first
    if (task.taskUomId !== undefined && task.taskUomId !== null) {
      console.log('[Task Edit] Setting unit of measure. taskUomId:', task.taskUomId, 'unitOptions length:', unitOptions.value.length)
      
      // Wait for unitOptions to load if they haven't yet
      if (unitOptions.value.length === 0) {
        console.log('[Task Edit] Waiting for unitOptions to load...')
        let attempts = 0
        while (unitOptions.value.length === 0 && attempts < 10) {
          await new Promise(resolve => setTimeout(resolve, 100))
          attempts++
        }
        console.log('[Task Edit] Unit options loaded:', unitOptions.value.length)
      }
      
      // Set the value - handle both string and number types
      const uomIdValue = task.taskUomId
      console.log('[Task Edit] Looking for UOM with value:', uomIdValue, 'in options:', unitOptions.value)
      
      // Try to find matching UOM - compare both as is and as strings
      const matchingUom = unitOptions.value.find(uom => {
        return uom.value === uomIdValue || String(uom.value) === String(uomIdValue)
      })
      
      if (matchingUom) {
        console.log('[Task Edit] Found matching UOM:', matchingUom)
        taskForm.unitOfMeasure = matchingUom.value
      } else {
        console.warn('[Task Edit] UOM not found in options, setting directly:', uomIdValue)
        // Set directly if not found in options (will show as selected value)
        taskForm.unitOfMeasure = uomIdValue
      }
      console.log('[Task Edit] Final unitOfMeasure value:', taskForm.unitOfMeasure)
    }
    
    taskForm.planQuantity = task.taskUnitPlan || 0
    taskForm.factQuantity = task.taskUnitFact || 0
    
    // Map status name to status value for dropdown
    if (task.statusName) {
      taskForm.status = mapStatusNameToValue(task.statusName)
      console.log('[Task Edit DEBUG] Status mapped - original:', task.statusName, 'mapped to:', taskForm.status)
    } else {
      taskForm.status = ''
    }
    
    taskForm.count = 1
    
    console.log('[Task Edit DEBUG] Task data loaded:', {
      projectId: task.projectId,
      taskNumber: task.taskNumber,
      taskName: task.taskName
    })
    
    // Set customer from task response (customerName or customerId)
    console.log('[Task Edit DEBUG] Setting customer from task response')
    console.log('[Task Edit DEBUG] Task customerName:', task.customerName)
    console.log('[Task Edit DEBUG] Task customerId:', task.customerId)
    
    if (task.customerId) {
      taskForm.customer = task.customerId
      console.log('[Task Edit DEBUG] Customer set from task.customerId:', taskForm.customer)
    } else if (task.customerName) {
      // Find customer by name to get the ID (dropdown needs ID, not name)
      console.log('[Task Edit DEBUG] Looking for customer by name:', task.customerName)
      console.log('[Task Edit DEBUG] Available customers:', rawCustomers.value.map(c => ({ id: c.customerId, name: c.customerName })))
      
      // Use better matching logic with trim and case-insensitive comparison
      const customer = rawCustomers.value.find(c => 
        c.customerName && 
        c.customerName.trim().toLowerCase() === task.customerName.trim().toLowerCase()
      )
      
      if (customer) {
        taskForm.customer = customer.customerId  // Set ID, not name
        console.log('[Task Edit DEBUG] Found customer by name:', task.customerName, 'ID:', customer.customerId)
      } else {
        console.warn('[Task Edit DEBUG] Customer not found by name:', task.customerName)
        // Try partial match as fallback
        const partialMatch = rawCustomers.value.find(c =>
          c.customerName && 
          c.customerName.toLowerCase().includes(task.customerName.toLowerCase()) ||
          task.customerName.toLowerCase().includes(c.customerName.toLowerCase())
        )
        if (partialMatch) {
          taskForm.customer = partialMatch.customerId
          console.log('[Task Edit DEBUG] Found customer by partial match:', partialMatch.customerName, 'ID:', partialMatch.customerId)
        }
      }
    }
    
    console.log('[Task Edit DEBUG] Customer after mapping:', taskForm.customer)
    console.log('[Task Edit DEBUG] Customer in customerOptions?', customerOptions.value.some(opt => String(opt.value) === String(taskForm.customer)))
    console.log('[Task Edit DEBUG] Available customerOptions:', customerOptions.value.slice(0, 5))
    console.log('[Task Edit DEBUG] Available rawCustomers:', rawCustomers.value.slice(0, 3))
    
    // Find and set customer and contract based on project
    console.log('[Task Edit DEBUG] Looking for project with ID:', task.projectId)
    console.log('[Task Edit DEBUG] Available projects count:', rawProjects.value.length)
    const project = rawProjects.value.find(p => p.projectId === task.projectId)
    
    if (project) {
      console.log('[Task Edit DEBUG] Project found:', {
        projectId: project.projectId,
        projectName: project.projectName,
        customerId: project.customerId,
        contractNumber: project.contractNumber
      })
      
      // Set contract from project (this should be reliable)
      taskForm.contract = project.contractNumber
      console.log('[Task Edit DEBUG] Contract set from project:', taskForm.contract)
      
      // Set customer - prioritize task response, then project, then contract lookup
      if (!taskForm.customer) {
        if (project.customerId) {
          taskForm.customer = project.customerId
          console.log('[Task Edit DEBUG] Customer from project:', taskForm.customer)
        } else if (project.contractNumber) {
          // Find contract to get customer ID
          console.log('[Task Edit DEBUG] Customer ID not in project, looking up contract:', project.contractNumber)
          const contract = rawContracts.value.find(c => c.contractNumber === project.contractNumber)
          if (contract) {
            taskForm.customer = contract.customerId
            console.log('[Task Edit DEBUG] Customer from contract:', taskForm.customer, 'Type:', typeof taskForm.customer)
          } else {
            console.warn('[Task Edit DEBUG] Contract not found:', project.contractNumber)
          }
        }
      } else {
        console.log('[Task Edit DEBUG] Customer already set from task response, skipping project lookup')
      }
      
      console.log('[Task Edit DEBUG] Setting taskForm.customer to:', taskForm.customer, 'Type:', typeof taskForm.customer)
      
      // Store values before loading (handlers will reset them)
      const savedCustomer = taskForm.customer
      const savedContract = taskForm.contract
      const savedProject = taskForm.project
      
      console.log('[Task Edit DEBUG] Stored values before loading options - customer:', savedCustomer, 'contract:', savedContract, 'project:', savedProject)
      
      // Load dependent options FIRST (handlers will reset fields, that's ok)
      console.log('[Task Edit DEBUG] Loading contracts for customer:', savedCustomer)
      console.log('[Task Edit DEBUG] Customer options available:', customerOptions.value.length)
      console.log('[Task Edit DEBUG] Customer in customerOptions:', customerOptions.value.some(opt => String(opt.value) === String(savedCustomer)))
      
      if (savedCustomer) {
        await loadContractsForCustomer(savedCustomer)
        console.log('[Task Edit DEBUG] Contract options loaded:', contractOptions.value.length)
        console.log('[Task Edit DEBUG] Contract options:', contractOptions.value)
      }
      
      console.log('[Task Edit DEBUG] Loading projects for contract:', savedContract)
      if (savedContract) {
        await loadProjectsForContract(savedContract)
        console.log('[Task Edit DEBUG] Project options loaded:', projectOptions.value.length)
        console.log('[Task Edit DEBUG] Project options:', projectOptions.value)
      }
      
      // Wait for handlers to complete
      await nextTick()
      
      // NOW set the values AFTER options are loaded (handlers won't fire because flag is still true)
      console.log('[Task Edit DEBUG] Setting values after loading options')
      console.log('[Task Edit DEBUG] Before setting - customer:', taskForm.customer, 'contract:', taskForm.contract, 'project:', taskForm.project)
      console.log('[Task Edit DEBUG] isPopulatingForm flag:', isPopulatingForm.value)
      
      // Ensure flag is still true when setting values
      isPopulatingForm.value = true
      
      taskForm.customer = savedCustomer
      taskForm.contract = savedContract
      taskForm.project = savedProject
      
      console.log('[Task Edit DEBUG] Values set - customer:', taskForm.customer, 'contract:', taskForm.contract, 'project:', taskForm.project)
      console.log('[Task Edit DEBUG] Customer in customerOptions?', customerOptions.value.some(opt => String(opt.value) === String(taskForm.customer)))
      console.log('[Task Edit DEBUG] Contract in options?', contractOptions.value.some(opt => opt.value === taskForm.contract))
      console.log('[Task Edit DEBUG] Project in options?', projectOptions.value.some(opt => opt.value === taskForm.project))
      
      // Additional check: if customer is not in options, try to find and set it manually
      if (taskForm.customer && !customerOptions.value.some(opt => String(opt.value) === String(taskForm.customer))) {
        console.warn('[Task Edit DEBUG] Customer not found in options, attempting to fix...')
        const customer = rawCustomers.value.find(c => String(c.customerId) === String(taskForm.customer))
        if (customer) {
          // Add customer to options if missing
          customerOptions.value.push({
            value: customer.customerId,
            label: customer.customerName
          })
          console.log('[Task Edit DEBUG] Added customer to options:', customer.customerName)
        }
      }
      
      // Same check for contract
      if (taskForm.contract && !contractOptions.value.some(opt => opt.value === taskForm.contract)) {
        console.warn('[Task Edit DEBUG] Contract not found in options, attempting to fix...')
        const contract = rawContracts.value.find(c => c.contractNumber === taskForm.contract)
        if (contract) {
          contractOptions.value.push({
            value: contract.contractNumber,
            label: contract.contractNumber
          })
          console.log('[Task Edit DEBUG] Added contract to options:', contract.contractNumber)
        }
      }
    } else {
      console.warn('[Task Edit DEBUG] Project NOT found with ID:', task.projectId)
      console.warn('[Task Edit DEBUG] Available project IDs:', rawProjects.value.map(p => p.projectId).slice(0, 10))
    }
    
    // Wait for Vue to update the DOM before resetting the flag
    await nextTick()
    await nextTick() // Double tick to ensure all reactive updates complete
    console.log('[Task Edit DEBUG] DOM updated, resetting isPopulatingForm flag')
    
    // Set last values to current values to prevent handlers from resetting
    lastCustomerValue = taskForm.customer
    lastContractValue = taskForm.contract
    
    // Reset flag after prefilling is complete
    isPopulatingForm.value = false
    console.log('[Task Edit DEBUG] isPopulatingForm set to false, lastCustomerValue:', lastCustomerValue, 'lastContractValue:', lastContractValue)
  } catch (error) {
    console.error('Error loading task for edit:', error)
    console.log('[Task Edit DEBUG] Error status:', error.response?.status)
    
    // Handle 404 error - API endpoint not implemented yet
    if (error.response?.status === 404) {
      console.warn('Task API endpoint not available, falling back to record data')
      const fallbackRecord = props.selectedRecord
      console.log('[Task Edit] Fallback record:', fallbackRecord)
      console.log('[Task Edit DEBUG] Record fields:', fallbackRecord ? Object.keys(fallbackRecord) : 'No record')
      // Fall back to using record data directly
      if (fallbackRecord) {
        isPopulatingForm.value = true
        await populateFormFallback(fallbackRecord)
        isPopulatingForm.value = false
      }
    } else {
    // ElMessage.error('Ошибка загрузки данных задачи')
    }
  } finally {
    isDataLoading.value = false
    // Make sure to reset flag even if there's an error
    isPopulatingForm.value = false
  }
}

// Fallback method to populate form from record when API is not available
const populateFormFallback = async (record) => {
  console.log('[Task Fallback] Starting populateFormFallback with record:', record)
  console.log('[Task Fallback] Available record fields:', Object.keys(record))
  
  // Map basic fields
  taskForm.taskNumber = record.taskNumber || record['Номер задачи:'] || ''
    taskForm.name = record.taskName || record['Наименование задачи:'] || ''
  taskForm.description = record.taskDescription || record['Описание:'] || ''
    taskForm.taskDate = record.taskIncomeDate ? new Date(record.taskIncomeDate) : null
  taskForm.planQuantity = record.taskUnitPlan || record['Ед. план:'] || 0
  taskForm.factQuantity = record.taskUnitFact || record['Ед. факт:'] || 0
  
  // Map status name to status value for dropdown
  const statusFromRecord = record.taskState || record.statusName || record['Состояние задач:'] || ''
  if (statusFromRecord) {
    taskForm.status = mapStatusNameToValue(statusFromRecord)
    console.log('[Task Fallback DEBUG] Status mapped - original:', statusFromRecord, 'mapped to:', taskForm.status)
  } else {
    taskForm.status = ''
  }
  
  taskForm.count = record.count || 1
  
  // Add missing fields for ind plan and outsource
  taskForm.isOutsource = record.taskOut !== undefined ? record.taskOut : (record.isOutsource || false)
  taskForm.isIndividualPlan = record.hasIndPlan !== undefined ? record.hasIndPlan : (record.isIndividualPlan || false)
  taskForm.internalHours = record.taskPaIntensity || 0
  taskForm.externalHours = record.taskTzIntensity || 0
  
  // Map customer - try ID first, then find by name
  console.log('[Task Fallback DEBUG] === CUSTOMER MAPPING START ===')
  console.log('[Task Fallback DEBUG] rawCustomers loaded:', rawCustomers.value.length, 'customers')
  console.log('[Task Fallback DEBUG] customerOptions loaded:', customerOptions.value.length, 'options')
  console.log('[Task Fallback DEBUG] Record customerName:', record.customerName)
  console.log('[Task Fallback DEBUG] Record customerId:', record.customerId)
  console.log('[Task Fallback DEBUG] Record ID заказчика:', record['ID заказчика:'])
  
  if (record.customerId || record['ID заказчика:']) {
    taskForm.customer = record.customerId || record['ID заказчика:']
    console.log('[Task Fallback DEBUG] Customer set from ID:', taskForm.customer)
    console.log('[Task Fallback DEBUG] Customer ID in options?', customerOptions.value.some(opt => opt.value === taskForm.customer))
  } else if (record.customerName) {
    console.log('[Task Fallback DEBUG] Looking for customer by name:', record.customerName)
    console.log('[Task Fallback DEBUG] Available customer names:', rawCustomers.value.map(c => c.customerName))
    
    // Use better matching logic with trim and case-insensitive comparison
    const customer = rawCustomers.value.find(c => 
      c.customerName && 
      c.customerName.trim().toLowerCase() === record.customerName.trim().toLowerCase()
    )
    
    if (customer) {
      taskForm.customer = customer.customerId
      console.log('[Task Fallback DEBUG] Found customer by name:', record.customerName, 'ID:', customer.customerId)
      console.log('[Task Fallback DEBUG] Customer ID in options?', customerOptions.value.some(opt => opt.value === taskForm.customer))
      console.log('[Task Fallback DEBUG] Setting taskForm.customer to:', taskForm.customer, 'Type:', typeof taskForm.customer)
    } else {
      console.warn('[Task Fallback DEBUG] Customer NOT found by name. Searched for:', record.customerName)
      // Try partial match as fallback
      const partialMatch = rawCustomers.value.find(c =>
        c.customerName && 
        c.customerName.toLowerCase().includes(record.customerName.toLowerCase()) ||
        record.customerName.toLowerCase().includes(c.customerName.toLowerCase())
      )
      if (partialMatch) {
        taskForm.customer = partialMatch.customerId
        console.log('[Task Fallback DEBUG] Found customer by partial match:', partialMatch.customerName, 'ID:', partialMatch.customerId)
      } else {
        console.warn('[Task Fallback DEBUG] Available customers:', rawCustomers.value.map(c => ({
          id: c.customerId,
          name: c.customerName,
          match: c.customerName === record.customerName
        })))
      }
    }
  } else {
    console.warn('[Task Fallback DEBUG] No customerId or customerName in record')
  }
  
  console.log('[Task Fallback DEBUG] Final taskForm.customer after mapping:', taskForm.customer)
  console.log('[Task Fallback DEBUG] === CUSTOMER MAPPING END ===')
  
  // Map contract - try ID first, then find by number
  if (record.contractId || record['ID контракта:']) {
    taskForm.contract = record.contractId || record.contractNumber || record['ID контракта:']
  } else if (record.contractNumber) {
    // Find contract by number
    const contract = rawContracts.value.find(c => c.contractNumber === record.contractNumber)
    if (contract) {
      taskForm.contract = contract.contractNumber
      console.log('[Task Fallback] Found contract by number:', record.contractNumber)
    } else {
      // Use contract number directly
      taskForm.contract = record.contractNumber
    }
  }
  
  // Map project - try ID first, then find by name
  if (record.projectId || record['ID проекта:']) {
    taskForm.project = record.projectId || record['ID проекта:']
  } else if (record.projectName) {
    // Find project by name and contract
    let project = null
    if (taskForm.contract) {
      project = rawProjects.value.find(p => 
        p.projectName === record.projectName && p.contractNumber === taskForm.contract
      )
    }
    if (!project && record.projectName) {
      project = rawProjects.value.find(p => p.projectName === record.projectName)
    }
    if (project) {
      taskForm.project = project.projectId
      console.log('[Task Fallback] Found project by name:', record.projectName, 'ID:', project.projectId)
      // Also set customer and contract if not already set
      if (!taskForm.customer && project.customerId) {
        taskForm.customer = project.customerId
      }
      if (!taskForm.contract && project.contractNumber) {
        taskForm.contract = project.contractNumber
      }
    }
  }
  
  // Set unit of measure - check multiple possible field names
  const taskUomId = record.taskUomId || record.taskUomName || record['Ед. изм. задачи:'] || record['Ед. изм.'] || ''
  console.log('[Task Fallback] Looking for UOM. Found:', taskUomId, 'from fields:', {
    taskUomId: record.taskUomId,
    taskUomName: record.taskUomName,
    'Ед. изм. задачи:': record['Ед. изм. задачи:'],
    'Ед. изм.': record['Ед. изм.']
  })
  
  if (taskUomId) {
    console.log('[Task Fallback] Setting unit of measure. taskUomId:', taskUomId, 'unitOptions length:', unitOptions.value.length)
    
    // Wait for unitOptions to load if they haven't yet
    if (unitOptions.value.length === 0) {
      console.log('[Task Fallback] Waiting for unitOptions to load...')
      let attempts = 0
      while (unitOptions.value.length === 0 && attempts < 10) {
        await new Promise(resolve => setTimeout(resolve, 100))
        attempts++
      }
      console.log('[Task Fallback] Unit options loaded:', unitOptions.value.length)
    }
    
    // If taskUomId is a name, find the ID - otherwise use it as ID
    let uomValueToSet = taskUomId
    if (typeof taskUomId === 'string' && !taskUomId.match(/^\d+$/)) {
      // It's a name, find the matching ID
      const uomByName = unitOptions.value.find(uom => uom.label === taskUomId || uom.label === String(taskUomId))
      if (uomByName) {
        uomValueToSet = uomByName.value
        console.log('[Task Fallback] Found UOM by name, using ID:', uomValueToSet)
      }
    } else {
      // It's an ID, find matching UOM
      const matchingUom = unitOptions.value.find(uom => {
        return uom.value === taskUomId || String(uom.value) === String(taskUomId)
      })
      
      if (matchingUom) {
        console.log('[Task Fallback] Found matching UOM:', matchingUom)
        uomValueToSet = matchingUom.value
      } else {
        console.warn('[Task Fallback] UOM not found in options, setting directly:', taskUomId)
      }
    }
    
    taskForm.unitOfMeasure = uomValueToSet
    console.log('[Task Fallback] Final unitOfMeasure value:', taskForm.unitOfMeasure)
  } else {
    console.warn('[Task Fallback] No UOM found in record')
  }
  
  console.log('[Task Fallback] Form values after mapping:', {
    customer: taskForm.customer,
    contract: taskForm.contract,
    project: taskForm.project,
    taskNumber: taskForm.taskNumber,
    name: taskForm.name,
    isOutsource: taskForm.isOutsource,
    isIndividualPlan: taskForm.isIndividualPlan,
    unitOfMeasure: taskForm.unitOfMeasure
  })
  
  // Debug final state - check if values are in options
  console.log('[Task Fallback DEBUG] === FINAL FORM STATE CHECK ===')
  console.log('[Task Fallback DEBUG] taskForm.customer:', taskForm.customer, 
    'Type:', typeof taskForm.customer,
    'In customerOptions:', customerOptions.value.some(opt => String(opt.value) === String(taskForm.customer)))
  console.log('[Task Fallback DEBUG] customerOptions values:', customerOptions.value.map(opt => opt.value))
  console.log('[Task Fallback DEBUG] taskForm.contract:', taskForm.contract)
  console.log('[Task Fallback DEBUG] taskForm.project:', taskForm.project)
  console.log('[Task Fallback DEBUG] All customerOptions:', customerOptions.value)

  // Load dependent data after mapping
  if (taskForm.customer) {
    console.log('[Task Fallback DEBUG] Loading contracts for customer:', taskForm.customer)
    await loadContractsForCustomer(taskForm.customer)
    console.log('[Task Fallback DEBUG] Contracts loaded, contractOptions:', contractOptions.value.length)
  }
  if (taskForm.contract) {
    console.log('[Task Fallback DEBUG] Loading projects for contract:', taskForm.contract)
    await loadProjectsForContract(taskForm.contract)
    console.log('[Task Fallback DEBUG] Projects loaded, projectOptions:', projectOptions.value.length)
  }
}

// Populate form for edit mode (legacy support)
const populateForm = async (record) => {
  // Get task ID - prioritize taskId over id (id might be row ID, taskId is the actual task ID)
  const taskId = record.taskId || record.id || record['ID задачи:']
  
  if (taskId && props.isEditMode) {
    console.log('[Task Edit] Loading task with ID:', taskId)
    // Load task data from API using task ID
    await loadTaskForEdit(taskId)
  } else {
    // Fallback to direct property mapping (use fallback function for consistency)
    await populateFormFallback(record)
  }
}

const loadContractsForCustomer = async (customerId) => {
  try {
    isDataLoading.value = true
    const getContractCustomerId = (contract) => (
      contract.customerId ??
      contract.customer?.customerId ??
      contract.customer?.id ??
      contract.customer_id ??
      contract.customerIdNumber ??
      contract.clientId ??
      contract.client_id
    )
    const getContractNumber = (contract) => (
      contract.contractNumber ??
      contract.number ??
      contract.contractNo ??
      contract.contractNum ??
      contract.contract_number ??
      contract.num
    )
    const getProjectCustomerId = (project) => (
      project.customerId ??
      project.customer?.customerId ??
      project.customer?.id ??
      project.customer_id ??
      project.clientId ??
      project.client_id
    )
    const getProjectCustomerName = (project) => (
      project.customerName ??
      project.customer?.customerName ??
      project.customer?.name ??
      project.clientName ??
      project.client?.name
    )
    const getProjectContractNumber = (project) => (
      project.contractNumber ??
      project.contract?.contractNumber ??
      project.contract?.number ??
      project.contract_number ??
      project.contractNum ??
      project.contractNo
    )
    
    const contracts = rawContracts.value.filter(contract => 
      String(getContractCustomerId(contract)) === String(customerId)
    )
    
    const mappedContracts = contracts
      .map(contract => {
        const contractNumber = getContractNumber(contract)
        if (!contractNumber) return null
        return {
          value: contractNumber, // Use contractNumber as value instead of contractId
          label: contractNumber
        }
      })
      .filter(Boolean)
    
    // Fallback: derive contract numbers from projects if contracts lack customer linkage
    if (mappedContracts.length === 0 && rawProjects.value.length > 0) {
      const selectedCustomer = rawCustomers.value.find(c => 
        String(c.customerId ?? c.id ?? c.customer_id) === String(customerId)
      )
      const selectedCustomerName = selectedCustomer?.customerName || selectedCustomer?.name || ''
      const selectedCustomerNameLower = selectedCustomerName.toLowerCase()
      
      const contractNumbersFromProjects = new Set(
        rawProjects.value
          .filter(project => {
            const projectCustomerId = getProjectCustomerId(project)
            if (projectCustomerId != null && String(projectCustomerId) === String(customerId)) {
              return true
            }
            const projectCustomerName = getProjectCustomerName(project)
            return selectedCustomerName && projectCustomerName &&
              projectCustomerName.toLowerCase() === selectedCustomerNameLower
          })
          .map(project => getProjectContractNumber(project))
          .filter(Boolean)
      )
      
      contractOptions.value = Array.from(contractNumbersFromProjects).map(contractNumber => ({
        value: contractNumber,
        label: contractNumber
      }))
    } else {
      contractOptions.value = mappedContracts
    }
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
    const getProjectContractNumber = (project) => (
      project.contractNumber ??
      project.contract?.contractNumber ??
      project.contract?.number ??
      project.contract_number ??
      project.contractNum ??
      project.contractNo
    )
    
    const projects = rawProjects.value.filter(project => 
      String(getProjectContractNumber(project)) === String(contractNumber)
    )
    projectOptions.value = projects.map(project => ({
      value: project.projectId,
      label: `${project.customerName} / ${getProjectContractNumber(project) || ''} / ${project.projectName}`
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
    
    // Helper function to format date for API
    const formatDateForAPI = (date) => {
      if (!date) return null
      if (date instanceof Date) {
        // Format as YYYY-MM-DD (date only, no time component)
        return date.toISOString().split('T')[0]
      }
      // If already a string, return as is
      return date
    }
    
    // Read status value directly from form at save time (ensure we get current value)
    const currentStatusValue = taskForm.status
    console.log('[Task Save] Reading status from form:', currentStatusValue)
    console.log('[Task Save] Form status field:', taskForm.status)
    console.log('[Task Save] Available status options:', statusOptions.value)
    
    // Map status value back to status name for backend
    let statusNameToSend = ''
    if (currentStatusValue) {
      const selectedStatus = statusOptions.value.find(status => 
        status.value === currentStatusValue || String(status.value) === String(currentStatusValue)
      )
      if (selectedStatus) {
        // Convert label to lowercase to match backend format
        statusNameToSend = selectedStatus.label.toLowerCase()
        console.log('[Task Save] Status mapped for backend - value:', currentStatusValue, 'name:', statusNameToSend)
      } else {
        console.warn('[Task Save] Status not found in options. Value:', currentStatusValue, 'Type:', typeof currentStatusValue)
        console.warn('[Task Save] Available values:', statusOptions.value.map(s => ({ value: s.value, label: s.label })))
        // Send the value directly if not found in options
        statusNameToSend = currentStatusValue
      }
    } else {
      console.warn('[Task Save] No status value in form!')
    }
    
    // Prepare data for API based on the Java controller structure
    const taskData = {
      projectId: taskForm.project,
      taskNumber: taskForm.taskNumber,
      taskName: taskForm.name,
      taskDescription: taskForm.description,
      taskIncomeDate: formatDateForAPI(taskForm.taskDate),
      taskOut: taskForm.isOutsource,
      hasIndPlan: taskForm.isIndividualPlan,
      taskPaIntensity: taskForm.internalHours,
      taskTzIntensity: taskForm.externalHours,
      taskUomId: taskForm.unitOfMeasure,
      taskUnitPlan: taskForm.planQuantity,
      taskUnitFact: taskForm.factQuantity,
      statusName: statusNameToSend,
      amount: taskForm.count
    }
    
    console.log('[Task Save] Full taskData being sent:', taskData)
    console.log('[Task Save] StatusName in taskData:', taskData.statusName)
    console.log('[Task Save] TaskData keys:', Object.keys(taskData))
    
    // Ensure amount is at least 1 to prevent backend validation error
    if (taskData.amount < 1) {
      taskData.amount = 1
      console.warn('[Task Save] Amount was less than 1, setting to 1')
    }
    
    // Call API
    if (props.isEditMode) {
      // Show confirmation dialog for edit mode
      try {
        await ElMessageBox.confirm(
          'Вы действительно хотите изменить параметры задачи? Это приведет к изменениям во всех связанных структурах системы.',
          'Подтвердите выбор',
          {
            confirmButtonText: 'Да, изменить',
            cancelButtonText: 'Отмена',
            type: 'warning',
          }
        )
        
        // Get task ID from record - prioritize taskId over id (id might be row ID, taskId is the actual task ID)
        const taskId = props.selectedRecord?.taskId || props.selectedRecord?.id || props.selectedRecord?.['ID задачи:']
        
        if (!taskId) {
          ElMessage.error('Не удалось определить ID задачи для обновления')
          isLoading.value = false
          return
        }
        
        console.log('[Task Save] Updating task with ID:', taskId)
        console.log('[Task Save] selectedRecord:', props.selectedRecord)
        console.log('[Task Save] Full taskData being sent:', taskData)
        
        // Update existing task
        const response = await taskManagementAPI.updateTask(taskId, taskData)
        console.log('[Task Save] Update response:', response?.data)
        
        // Show success message
        ElMessage.success('Задача успешно изменена')
        
        // Emit close with the updated task data for immediate cache update
        const updatedTask = response?.data
        console.log('[Task Save] About to emit close event with:', {
          shouldReload: true,
          updatedTask: updatedTask,
          taskId: updatedTask?.taskId,
          statusName: updatedTask?.statusName
        })
        emit('close', true, updatedTask) // true = data was saved, updatedTask = response data
      } catch (confirmError) {
        // User cancelled confirmation, do nothing
        console.log('User cancelled task update')
        return
      }
    } else if (props.selectedRecord && props.selectedRecord.id) {
      // Clone task
      await taskManagementAPI.cloneTask(props.selectedRecord.id, taskData)
      // ElMessage.success(`Создано ${taskForm.count} задач`)
      emit('close', true) // true = data was saved, need to reload
    } else {
      // Create new task
      const response = await taskManagementAPI.createTask(taskData)
      const createdTask = response?.data ? { ...response.data, __isCreated: true } : null
      // ElMessage.success('Задача успешно создана')
      
      // Check if in floating window or standalone
      if (router.currentRoute.value.name === 'Task') {
        router.back() // Standalone mode
      } else {
        emit('close', true, createdTask) // Floating window mode - reload data
      }
    }
  } catch (error) {
    console.error('Error saving task:', error)
    // Handle 409 conflict separately
    if (error.response?.status === 409) {
      const message = error.response?.data?.message || 'Задача с таким номером уже существует'
      ElMessage.error(message)
    } else if (error.response?.status === 400 && error.response?.data?.message?.includes('Amount must be at least 1')) {
      ElMessage.error('Количество задач должно быть не менее 1')
    } else {
      const action = props.isEditMode ? 'изменения' : props.selectedRecord && props.selectedRecord.id ? 'клонирования' : 'создания'
      const errorMessage = error.response?.data?.message || error.message || `Ошибка ${action} задачи`
      ElMessage.error(errorMessage)
    }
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
    
    // Load all required data with individual error handling
    try {
      const customersResponse = await taskManagementAPI.getCustomers()
      rawCustomers.value = customersResponse.data || []
      console.log('[Initial Data] Customers loaded:', rawCustomers.value.length)
    } catch (error) {
      console.error('[Initial Data] Failed to load customers:', error)
      rawCustomers.value = []
    }
    
    try {
      const contractsResponse = await taskManagementAPI.getContracts()
      rawContracts.value = contractsResponse.data || []
      console.log('[Initial Data] Contracts loaded:', rawContracts.value.length)
    } catch (error) {
      console.error('[Initial Data] Failed to load contracts:', error)
      rawContracts.value = []
    }
    
    try {
      const projectsResponse = await taskManagementAPI.getProjects()
      rawProjects.value = projectsResponse.data || []
      console.log('[Initial Data] Projects loaded:', rawProjects.value.length)
    } catch (error) {
      console.error('[Initial Data] Failed to load projects:', error)
      rawProjects.value = []
    }
    
    try {
      const uomsResponse = await taskManagementAPI.getTaskUoms()
      unitOptions.value = uomsResponse.data.map(uom => ({
        value: uom.taskUomId,
        label: uom.taskUomName
      }))
      console.log('[Initial Data] UOMs loaded:', unitOptions.value.length)
    } catch (error) {
      console.error('[Initial Data] Failed to load UOMs:', error)
      unitOptions.value = []
    }
    
    try {
      const contextResponse = await taskManagementAPI.getContext()
      userContext.value = contextResponse.data
      console.log('[Initial Data] Context loaded')
    } catch (error) {
      console.error('[Initial Data] Failed to load context:', error)
      userContext.value = null
    }
    
    // Populate customer options after data is loaded
    customerOptions.value = rawCustomers.value.map(customer => ({
      value: customer.customerId,
      label: customer.customerName
    }))
    
    console.log('[Initial Data] Customer options populated:', customerOptions.value.length)
    console.log('[Initial Data] Load completed successfully', {
      customers: rawCustomers.value.length,
      contracts: rawContracts.value.length,
      projects: rawProjects.value.length,
      uoms: unitOptions.value.length
    })
  } catch (error) {
    console.error('[Initial Data] Critical error in loadInitialData:', error)
  } finally {
    isDataLoading.value = false
  }
}

// Track if initial data is loaded
const isInitialDataLoaded = ref(false)

// Watch for selectedRecord changes in edit mode
watch(() => props.selectedRecord, (newRecord) => {
  if (newRecord && props.isEditMode && isInitialDataLoaded.value) {
    populateForm(newRecord)
  }
}, { immediate: false })

onMounted(async () => {
  // Always load initial data first
  await loadInitialData()
  isInitialDataLoaded.value = true
  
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

/* Z-index for dropdowns and date pickers in task component */
/* This ensures they appear above the floating dialog window (z-index 10000) */
:global(.task-select-dropdown),
:global(.task-date-picker),
.task-container :deep(.el-select-dropdown),
.task-container :deep(.el-popper),
.task-container :deep(.el-date-picker__popper),
.task-container :deep(.el-picker__popper),
.task-container :deep(.el-tooltip__popper),
.task-container :deep(.el-popover) {
  z-index: 20000 !important;
}
</style>
