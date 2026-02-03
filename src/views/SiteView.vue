<template>
  <div class="site-container">
    <el-form
        ref="siteFormRef"
        :model="siteForm"
        :rules="rules"
        label-width="180px"
        class="site-form"
        v-loading="isDataLoading"
        element-loading-text="Загрузка данных..."
      >
        <!-- Site Details Section -->
        <div class="form-section">
          <div class="form-row">
            <el-form-item label="Наименование" prop="siteName" class="form-item">
              <el-input
                v-model="siteForm.siteName"
                placeholder="введите наименование"
                style="width: 100%"
              />
            </el-form-item>
          </div>
          
          <div class="form-row">
            <el-form-item label="Код" prop="fullName" class="form-item">
              <el-input
                v-model="siteForm.fullName"
                type="textarea"
                :rows="3"
                placeholder="введите код"
                style="width: 100%"
              />
            </el-form-item>
          </div>
        </div>
        
      </el-form>
      
      <!-- Footer -->
      <div class="site-footer">
        <el-button @click="handleCancel" size="small">
          Отмена
        </el-button>
        <el-button 
          type="primary"
          :loading="isLoading || isDataLoading"
          :disabled="!canSave || isDataLoading"
          @click="handleSave"
          size="small"
        >
          {{ isEditMode ? 'Изменить' : 'Создать' }}
        </el-button>
      </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { createAPI, siteAPI, siteManagementAPI } from '../api'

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
const siteFormRef = ref()
const isLoading = ref(false)
const isDataLoading = ref(false)

// Form data
const siteForm = reactive({
  siteName: '',
  fullName: ''
})

// Computed
const canSave = computed(() => {
  return siteForm.siteName.trim() !== ''
})

// Validation rules
const rules = {
  siteName: [
    { required: true, message: 'Введите наименование', trigger: 'blur' }
  ]
}

// Methods
// Load site data for editing
const loadSiteForEdit = async (siteId) => {
  try {
    isDataLoading.value = true
    const response = await siteManagementAPI.getSite(siteId)
    const site = response.data
    
    // Populate form with site data
    siteForm.siteName = site.siteName || ''
    siteForm.fullName = site.siteCode || site.siteFullName || ''
  } catch (error) {
    console.error('Error loading site for edit:', error)
    
    // Handle 404 error - API endpoint not implemented yet
    if (error.response?.status === 404) {
      ElMessage.warning('API endpoint не реализован. Используется резервный режим.')
      // Fall back to legacy mode - don't load site data from API
      return
    }
    
    ElMessage.error('Ошибка загрузки данных площадки')
  } finally {
    isDataLoading.value = false
  }
}

// Populate form for edit mode (legacy support)
const populateForm = (record) => {
  if (record.siteId && props.isEditMode) {
    // Load site data from API
    loadSiteForEdit(record.siteId)
  } else {
    // Fallback to direct property mapping
    siteForm.siteName = record.siteName || record['Наименование:'] || record['Краткое наименование:'] || ''
    siteForm.fullName = record.siteCode || record.siteFullName || record.fullName || record['Код:'] || record['Полное наименование:'] || ''
  }
}

const handleSave = async () => {
  if (!siteFormRef.value) return
  
  try {
    await siteFormRef.value.validate()
    isLoading.value = true
    
    // Prepare data for API based on the Java controller structure
    const siteData = {
      siteName: siteForm.siteName,
      siteCode: siteForm.fullName
    }
    
    console.log('[SiteView] handleSave called')
    console.log('[SiteView] isEditMode:', props.isEditMode)
    console.log('[SiteView] selectedRecord:', props.selectedRecord)
    console.log('[SiteView] siteData being sent:', siteData)
    
    // Call API
    if (props.isEditMode) {
      console.log('[SiteView] Attempting to update site with ID:', props.selectedRecord.siteId)
      // Show confirmation dialog for edit mode (based on JavaFX controller logic)
      try {
        await ElMessageBox.confirm(
          'Вы действительно хотите изменить наименование площадки? Это приведет к изменениям во всех связанных структурах системы.',
          'Подтвердите выбор',
          {
            confirmButtonText: 'Да, изменить',
            cancelButtonText: 'Отмена',
            type: 'warning',
          }
        )
        
        // Update existing site
        try {
          const siteId = props.selectedRecord.siteId || props.selectedRecord.id || props.selectedRecord['ID площадки:']
          console.log('[SiteView] Updating site with ID:', siteId)
          const success = await siteManagementAPI.updateSite(siteId, siteData)
          if (success) {
            ElMessage.success('Площадка успешно изменена')
            emit('close', true)
          } else {
            ElMessage.error('Ошибка изменения площадки')
          }
        } catch (updateError) {
          console.error('[SiteView] Update error details:', updateError)
          console.error('[SiteView] Error response:', updateError.response)
          console.error('[SiteView] Error data:', updateError.response?.data)
          
          if (updateError.response?.status === 404) {
            ElMessage.warning('API endpoint для обновления площадки не реализован.')
            return
          } else if (updateError.response?.status === 409) {
            const message = updateError.response?.data?.message || 'Площадка с таким наименованием уже существует'
            console.error('[SiteView] 409 Conflict message:', message)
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
      // Create new site
      console.log('[SiteView] Attempting to create new site')
      try {
        const response = await siteManagementAPI.createSite(siteData)
        console.log('[SiteView] Site created successfully:', response)
        ElMessage.success('Площадка успешно создана')
        // Close floating dialog and trigger parent reload
        emit('close', true)
      } catch (createError) {
        if (createError.response?.status === 404) {
          ElMessage.warning('API endpoint для создания площадки не реализован.')
          return
        } else if (createError.response?.status === 409) {
          const message = createError.response?.data?.message || 'Площадка с таким наименованием уже существует'
          ElMessage.error(message)
          return
        } else {
          throw createError
        }
      }
    }
  } catch (error) {
    console.error('Error saving site:', error)
    // Handle 409 conflict separately
    if (error.response?.status === 409) {
      const message = error.response?.data?.message || 'Площадка с таким наименованием уже существует'
      ElMessage.error(message)
    } else {
      const action = props.isEditMode ? 'изменения' : 'создания'
      const errorMessage = error.response?.data?.message || error.message || `Ошибка ${action} площадки`
      ElMessage.error(errorMessage)
    }
  } finally {
    isLoading.value = false
  }
}

const handleCancel = () => {
  emit('close', false)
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
.site-container {
  display: flex;
  flex-direction: column;
  height: 100%;
  overflow: hidden;
  background: white;
}

.site-form {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  padding: 16px 20px 8px 20px;
  
  scroll-behavior: smooth;
  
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
}

.site-footer {
  padding: 12px 20px;
  border-top: 1px solid #e4e7ed;
  background: #fafafa;
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}

:deep(.el-form-item__label) {
  font-weight: 600;
}

:deep(.el-form-item.is-required .el-form-item__label::before) {
  color: #f56c6c;
}

/* Z-index for dropdowns and date pickers in site component */
.site-container :deep(.el-select-dropdown),
.site-container :deep(.el-popper),
.site-container :deep(.el-date-picker__popper),
.site-container :deep(.el-picker__popper),
.site-container :deep(.el-tooltip__popper),
.site-container :deep(.el-popover) {
  z-index: 20001 !important;
}
</style>
