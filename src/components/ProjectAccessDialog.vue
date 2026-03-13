<template>
  <DetachedWindow
    v-model="visible"
    :title="'Проект'"
    :subtitle="`Проект: ${projectTitle}`"
    width="750px"
    min-width="600px"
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

      <div class="transfer-container">
        <el-transfer
          v-model="selectedItems"
          :data="filteredAvailableItems"
          :titles="['Доступные', 'Выбранные']"
          :button-texts="['<', '>']"
          :format="{
            noChecked: '0/${total}',
            hasChecked: '${checked}/${total}'
          }"
          class="executor-transfer"
        />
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
import { ref, computed, watch, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import DetachedWindow from './DetachedWindow.vue'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  projectTitle: {
    type: String,
    default: ''
  },
  availableUsers: {
    type: Array,
    default: () => []
  },
  initialSelected: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['update:modelValue', 'save', 'close'])

const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

const searchText = ref('')
const selectedItems = ref([])
const isSaving = ref(false)

const availableItems = computed(() => {
  if (!props.availableUsers || props.availableUsers.length === 0) {
    return []
  }

  // Map users to transfer format
  const mapped = props.availableUsers.map(user => {
    const item = {
      key: user.userIdNumber?.toString() || user.userId?.toString() || user.id?.toString() || user.key,
      label: user.userFullname || user.name || user.label || user.toString(),
      disabled: user.disabled || false
    }
    return item
  })
  
  return mapped
})

// Build a complete data source that also includes selected items missing from availableUsers
const transferData = computed(() => {
  const base = availableItems.value
  const byKey = new Map(base.map(i => [i.key?.toString(), i]))

  // Add missing selected items using props.initialSelected as source of label
  const selectedKeys = (selectedItems.value || []).map(k => k?.toString())

  for (const key of selectedKeys) {
    if (!byKey.has(key)) {
      const src = (props.initialSelected || []).find(s => 
        (s.userIdNumber?.toString() || s.userId?.toString() || s.id?.toString() || s.key?.toString()) === key
      )
      const item = {
        key,
        label: src?.userFullname || src?.label || key,
        disabled: false
      }
      byKey.set(key, item)
    }
  }

  return Array.from(byKey.values())
})

const filteredAvailableItems = computed(() => {
  const allItems = transferData.value
  
  if (!searchText.value) {
    return allItems
  }

  const query = searchText.value.toLowerCase()
  const selectedSet = new Set((selectedItems.value || []).map(k => k?.toString()))
  
  return allItems.filter(item => selectedSet.has(item.key) || item.label.toLowerCase().includes(query))
})

const handleClose = () => {
  visible.value = false
  resetForm()
  emit('close')
}

const resetForm = () => {
  searchText.value = ''
  selectedItems.value = []
  isSaving.value = false
}

const saveData = async () => {
  isSaving.value = true

  try {
    // Use transferData (merged available + prefilled items) instead of availableItems
    // This ensures we capture prefilled users that aren't in availableUsers
    const selectedUsers = transferData.value.filter(item => 
      selectedItems.value.includes(item.key)
    )

    // Transform to format expected by parent component
    const usersToSave = selectedUsers.map(item => {
      // First try to find in availableUsers
      let originalUser = props.availableUsers.find(user => 
        (user.userIdNumber?.toString() || user.userId?.toString() || user.id?.toString() || user.key?.toString()) === item.key
      )
      
      // If not found, try initialSelected (for prefilled users not in availableUsers)
      if (!originalUser && props.initialSelected) {
        originalUser = props.initialSelected.find(user => 
          (user.userIdNumber?.toString() || user.userId?.toString() || user.id?.toString() || user.key?.toString()) === item.key
        )
      }
      
      if (originalUser) {
        return originalUser
      }
      
      // Fallback: create object from item data
      return {
        userIdNumber: parseInt(item.key) || item.key,
        userId: parseInt(item.key) || item.key,
        userFullname: item.label,
        key: item.key,
        label: item.label
      }
    })

    emit('save', usersToSave)
    
    // Don't close dialog here, let parent handle closing after successful save
  } catch (error) {
    console.error('[ProjectAccessDialog] Error in saveData:', error)
    ElMessage.error('Ошибка при сохранении данных')
  } finally {
    isSaving.value = false
  }
}

// Watch for initial selected users
watch(() => props.initialSelected, (newSelected) => {
  if (newSelected && newSelected.length > 0) {
    // Map to keys (userIdNumber or userId)
    const mappedKeys = newSelected.map(item => {
      // Check different possible formats
      if (typeof item === 'object') {
        const key = item.userIdNumber?.toString() || item.userId?.toString() || item.id?.toString() || item.key?.toString()
        return key
      }
      return item.toString()
    }).filter(key => key) // Remove undefined/null
    
    selectedItems.value = mappedKeys
    
    // Force nextTick to ensure DOM updates
    nextTick(() => {
      // DOM updated
    })
  } else {
    selectedItems.value = []
  }
}, { immediate: true })

// Reset when dialog opens/closes
watch(() => props.modelValue, (isVisible) => {
  if (isVisible) {
    // Set initial selected items when opening
    if (props.initialSelected && props.initialSelected.length > 0) {
      selectedItems.value = props.initialSelected.map(item => {
        if (typeof item === 'object') {
          return item.userIdNumber?.toString() || item.userId?.toString() || item.id?.toString() || item.key?.toString()
        }
        return item.toString()
      }).filter(key => key)
    } else {
      selectedItems.value = []
    }
    searchText.value = ''
  } else {
    resetForm()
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

.task-label {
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

.transfer-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-height: 0;
}

:deep(.executor-transfer) {
  width: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  max-width: 100%;
  margin: 0;
  padding: 0;
  flex: 1;
  min-height: 500px;
}

:deep(.el-transfer-panel) {
  width: calc(50% - 15px);
  height: 500px;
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

