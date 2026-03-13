<template>
  <DetachedWindow
    v-model="visible"
    :title="'Задачи и Технические акты'"
    :subtitle="`Заявка: ${requestName}`"
    width="1000px"
    min-width="800px"
    @close="handleClose"
  >
    <div class="form-container">
      <div class="form-header">
        <el-input
          v-model="searchText"
          placeholder="Введите значение"
          clearable
          class="search-input"
        />
      </div>

      <div class="transfers-container">
        <!-- Tasks Transfer -->
        <div class="transfer-section">
          <div class="transfer-header">Задачи</div>
          <el-transfer
            v-model="selectedTasks"
            :data="filteredTaskItems"
            :titles="['Доступные', 'Выбранные']"
            :button-texts="['<', '>']"
            :format="{
              noChecked: '0/${total}',
              hasChecked: '${checked}/${total}'
            }"
            class="task-transfer"
          />
        </div>

        <!-- Tech Acts Transfer -->
        <div class="transfer-section">
          <div class="transfer-header">Технические акты</div>
          <el-transfer
            v-model="selectedTechActs"
            :data="filteredTechActItems"
            :titles="['Доступные', 'Выбранные']"
            :button-texts="['<', '>']"
            :format="{
              noChecked: '0/${total}',
              hasChecked: '${checked}/${total}'
            }"
            class="techact-transfer"
          />
        </div>
      </div>

      <div class="form-actions">
        <el-button
          @click="handleClose"
          class="cancel-button"
        >
          Отмена
        </el-button>
        <el-button
          type="primary"
          @click="saveData"
          :loading="isSaving"
          class="save-button"
        >
          Сохранить
        </el-button>
      </div>
    </div>
  </DetachedWindow>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { requestLinkAPI } from '../api'
import DetachedWindow from './DetachedWindow.vue'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  requestId: {
    type: [Number, String, null],
    default: null
  },
  requestName: {
    type: String,
    default: 'Заявка'
  }
})

const emit = defineEmits(['update:modelValue', 'save', 'close'])

const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

const searchText = ref('')
const selectedTasks = ref([])
const selectedTechActs = ref([])
const isSaving = ref(false)
const isLoading = ref(false)

// Available and linked items
const availableTasks = ref([])
const linkedTasks = ref([])
const availableTechActs = ref([])
const linkedTechActs = ref([])

// Convert items to transfer format
const taskItems = computed(() => {
  const allTasks = [...availableTasks.value, ...linkedTasks.value]
  const taskMap = new Map()
  
  allTasks.forEach(task => {
    const key = task.taskNumber?.toString() || task.number?.toString() || task.id?.toString()
    if (key && !taskMap.has(key)) {
      taskMap.set(key, {
        key,
        label: `${task.taskNumber || task.number || ''} - ${task.taskName || task.name || ''}`.trim()
      })
    }
  })
  
  return Array.from(taskMap.values())
})

const techActItems = computed(() => {
  const allTechActs = [...availableTechActs.value, ...linkedTechActs.value]
  const techActMap = new Map()
  
  allTechActs.forEach(techAct => {
    const key = techAct.techActNumber?.toString() || techAct.number?.toString() || techAct.id?.toString()
    if (key && !techActMap.has(key)) {
      techActMap.set(key, {
        key,
        label: `${techAct.techActNumber || techAct.number || ''} - ${techAct.techActName || techAct.name || ''}`.trim()
      })
    }
  })
  
  return Array.from(techActMap.values())
})

// Filter items based on search text
const filteredTaskItems = computed(() => {
  const allItems = taskItems.value
  
  if (!searchText.value) {
    return allItems
  }

  const query = searchText.value.toLowerCase()
  const selectedSet = new Set((selectedTasks.value || []).map(k => k?.toString()))
  
  return allItems.filter(item => selectedSet.has(item.key) || item.label.toLowerCase().includes(query))
})

const filteredTechActItems = computed(() => {
  const allItems = techActItems.value
  
  if (!searchText.value) {
    return allItems
  }

  const query = searchText.value.toLowerCase()
  const selectedSet = new Set((selectedTechActs.value || []).map(k => k?.toString()))
  
  return allItems.filter(item => selectedSet.has(item.key) || item.label.toLowerCase().includes(query))
})

// Load request link data
const loadRequestLinks = async () => {
  if (!props.requestId) return
  
  try {
    isLoading.value = true
    const response = await requestLinkAPI.getRequestLinks(props.requestId)
    const data = response.data || {}
    
    availableTasks.value = data.availableTasks || []
    linkedTasks.value = data.linkedTasks || []
    availableTechActs.value = data.availableTechActs || []
    linkedTechActs.value = data.linkedTechActs || []
    
    // Set selected items from linked arrays
    selectedTasks.value = (linkedTasks.value || []).map(task => 
      task.taskNumber?.toString() || task.number?.toString() || task.id?.toString()
    ).filter(key => key)
    
    selectedTechActs.value = (linkedTechActs.value || []).map(techAct => 
      techAct.techActNumber?.toString() || techAct.number?.toString() || techAct.id?.toString()
    ).filter(key => key)
    
  } catch (error) {
    console.error('[RequestLinkDialog] Error loading request links:', error)
    
    if (error.response?.status === 404) {
      ElMessage.warning('API endpoint не реализован.')
    } else {
      ElMessage.error('Ошибка загрузки данных связей заявки')
    }
  } finally {
    isLoading.value = false
  }
}

const handleClose = () => {
  visible.value = false
  resetForm()
  emit('close')
}

const resetForm = () => {
  searchText.value = ''
  selectedTasks.value = []
  selectedTechActs.value = []
  isSaving.value = false
  availableTasks.value = []
  linkedTasks.value = []
  availableTechActs.value = []
  linkedTechActs.value = []
}

const saveData = async () => {
  if (!props.requestId) {
    ElMessage.error('ID заявки не указан')
    return
  }

  isSaving.value = true

  try {
    const linkedTaskNumbers = selectedTasks.value.map(key => key.toString())
    const linkedTechActNumbers = selectedTechActs.value.map(key => key.toString())
    
    // Update request links using the new API structure
    await requestLinkAPI.updateRequestLinks(props.requestId, {
      linkedTaskNumbers,
      linkedTechActNumbers
    })

    emit('save', {
      linkedTaskNumbers,
      linkedTechActNumbers
    })
    
    // Don't close dialog here, let parent handle it after successful save
  } catch (error) {
    console.error('[RequestLinkDialog] Error in saveData:', error)
    
    if (error.response?.status === 400) {
      ElMessage.error('Заявка не найдена')
    } else if (error.response?.status === 404) {
      ElMessage.error('Заявка не найдена')
    } else if (error.response?.status === 500) {
      ElMessage.error('Ошибка сервера при сохранении')
    } else {
      ElMessage.error('Ошибка при сохранении данных')
    }
  } finally {
    isSaving.value = false
  }
}

// Watch for dialog opening
watch(() => props.modelValue, (isVisible) => {
  if (isVisible && props.requestId) {
    loadRequestLinks()
    searchText.value = ''
  } else {
    resetForm()
  }
}, { immediate: true })

// Watch for requestId changes
watch(() => props.requestId, (newRequestId) => {
  if (newRequestId && visible.value) {
    loadRequestLinks()
  }
})
</script>

<style scoped>

.form-container {
  padding: 0;
  margin: 0;
  width: 100%;
  max-width: 100%;
  background-color: #ffffff;
  display: flex;
  flex-direction: column;
  height: 100%;
}

.simple-title {
  padding: 10px 16px;
  font-size: 14px;
  font-weight: 600;
  color: #212529;
}

.title-divider {
  height: 1px;
  background-color: #e9ecef;
}

.form-header {
  padding: 12px 20px;
  padding-bottom: 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
  flex-shrink: 0;
}

.request-label {
  font-size: 14px;
  font-weight: 500;
  color: #495057;
  line-height: 1.4;
  margin-bottom: 8px;
}

.search-input {
  width: 100%;
  max-width: 200px;
}

.search-input :deep(.el-input__inner) {
  height: 28px !important;
  line-height: 28px;
  font-size: 13px;
  border: 0 !important;
  box-shadow: none !important;
}

.search-input :deep(.el-input__inner:focus) {
  border-color: #ced4da !important;
  box-shadow: none !important;
  outline: none !important;
}

.search-input :deep(.el-input__wrapper) {
  padding: 0 8px;
}

.transfers-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-height: 0;
  overflow-y: auto;
}

.transfer-section {
  padding: 12px 20px;
  padding-bottom: 16px;
}

.transfer-header {
  font-size: 14px;
  font-weight: 600;
  color: #495057;
  margin-bottom: 12px;
}

:deep(.task-transfer),
:deep(.techact-transfer) {
  width: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  max-width: 100%;
  margin: 0;
  padding: 0;
  min-height: 250px;
}

:deep(.el-transfer-panel) {
  width: calc(50% - 15px);
  height: 250px;
  margin: 0;
  padding: 0;
  flex: 1;
  max-width: calc(50% - 15px);
}

:deep(.el-transfer__buttons) {
  display: flex;
  flex-direction: column-reverse;
  justify-content: center;
  align-items: center;
  padding: 0;
  gap: 8px;
  margin: 0 10px;
  height: 100%;
  flex-shrink: 0;
}

:deep(.el-transfer__button) {
  margin: 0;
  min-width: 40px;
  height: 32px;
  padding: 0;
  border-radius: 4px;
}

/* Keep only '>' and '<' text on transfer buttons */
:deep(.el-transfer__button .el-icon) {
  display: none;
}

:deep(.el-transfer-panel__list) {
  height: calc(100% - 75px);
  overflow-y: auto;
}

:deep(.el-transfer-panel__header) {
  height: 30px;
  line-height: 30px;
  min-height: 30px;
}

:deep(.el-transfer-panel__body) {
  height: 100% !important;
  flex: 1;
}

.form-actions {
  display: flex;
  justify-content: center;
  gap: 16px;
  padding: 16px 20px;
  border-top: 1px solid #e9ecef;
  background-color: #fafafa;
  flex-shrink: 0;
  position: sticky;
  bottom: 0;
  z-index: 10;
}

.cancel-button {
  padding: 8px 24px !important;
  border-radius: 6px !important;
  font-weight: 500 !important;
  border: 1px solid #dee2e6 !important;
  background-color: white !important;
  color: #495057 !important;
  min-width: 120px;
}

.cancel-button:hover {
  border-color: #007bff !important;
  color: #007bff !important;
  background-color: #f8f9fa !important;
}

.save-button {
  padding: 8px 24px !important;
  border-radius: 6px !important;
  font-weight: 500 !important;
  background-color: #007bff !important;
  border: 1px solid #007bff !important;
  min-width: 120px;
}

.save-button:hover {
  background-color: #0056b3 !important;
  border-color: #0056b3 !important;
}

/* Input styling */
:deep(.el-input__inner) {
  height: 40px;
  border-radius: 6px;
  border: none;
  box-shadow: none;
  font-size: 14px;
}

:deep(.el-input__inner:focus) {
  box-shadow: none;
  outline: none;
}

/* Transfer Panel Styling */
:deep(.el-transfer-panel__header) {
  background-color: #f8f9fa;
  border-bottom: 1px solid #e9ecef;
  height: 40px;
  line-height: 40px;
  padding: 0 15px;
}

:deep(.el-transfer-panel__title) {
  color: #495057;
  font-weight: 600;
  font-size: 14px;
}

:deep(.el-transfer-panel__body) {
  border: 1px solid #e9ecef;
  border-radius: 6px;
  overflow: hidden;
}

:deep(.el-transfer-panel__filter) {
  padding: 10px;
  border-bottom: 1px solid #e9ecef;
}

:deep(.el-checkbox__label) {
  font-size: 14px;
  color: #495057;
}

:deep(.el-checkbox__inner) {
  border-color: #ced4da;
}

:deep(.el-checkbox__inner:hover) {
  border-color: #007bff;
}

:deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
  background-color: #007bff;
  border-color: #007bff;
}

:deep(.el-transfer-panel__item) {
  height: 36px;
  line-height: 36px;
  padding: 0 15px;
}

:deep(.el-transfer-panel__item:hover) {
  background-color: #f8f9fa;
}

@media (max-width: 768px) {
  .form-actions {
    flex-direction: column;
    align-items: stretch;
  }
  
  .cancel-button,
  .save-button {
    width: 100%;
  }
}
</style>
