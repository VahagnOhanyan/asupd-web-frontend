<template>
  <el-dialog
    v-model="visible"
    title="Пользователь"
    width="600px"
    :before-close="handleClose"
    :show-close="false"
    align-center
    class="user-form-dialog"
  >
    <!-- Custom Header -->
    <div class="dialog-header">
      <h3 class="dialog-title">Пользователь</h3>
      <el-button 
        type="text" 
        @click="handleClose"
        class="close-button"
      >
        <el-icon size="18"><Close /></el-icon>
      </el-button>
    </div>

    <div class="form-container">
      <!-- Personal Information Section -->
      <div class="form-section">
        <div class="form-row">
          <div class="form-group">
            <label class="form-label required">Таб. номер</label>
            <el-input
              v-model="formData.tabel"
              placeholder="XXXX"
              class="form-input"
            />
          </div>
        </div>

        <div class="form-row">
          <div class="form-group">
            <label class="form-label required">Фамилия</label>
            <el-input
              v-model="formData.surname"
              class="form-input"
            />
          </div>
          <div class="form-group">
            <label class="form-label">Телефон</label>
            <el-input
              v-model="formData.telephone"
              class="form-input"
            />
          </div>
        </div>

        <div class="form-row">
          <div class="form-group">
            <label class="form-label">Имя</label>
            <el-input
              v-model="formData.name"
              class="form-input"
            />
          </div>
          <div class="form-group">
            <label class="form-label">Адрес</label>
            <el-input
              v-model="formData.address"
              class="form-input"
            />
          </div>
        </div>

        <div class="form-row">
          <div class="form-group">
            <label class="form-label">Отчество</label>
            <el-input
              v-model="formData.midname"
              class="form-input"
            />
          </div>
          <div class="form-group">
            <label class="form-label">Email</label>
            <el-input
              v-model="formData.email"
              class="form-input"
            />
          </div>
        </div>
      </div>

      <!-- Separator -->
      <el-divider />

      <!-- System Access Section -->
      <div class="form-section">
        <div class="form-row">
          <div class="form-group">
            <label class="form-label required">Login</label>
            <el-input
              v-model="formData.login"
              class="form-input"
            />
          </div>
          <div class="form-group">
            <label class="form-label required">Password</label>
            <el-input
              v-model="formData.password"
              type="password"
              class="form-input"
            />
          </div>
        </div>

        <div class="form-row">
          <div class="form-group">
            <label class="form-label required">Площадка</label>
            <el-select
              v-model="formData.site"
              placeholder="Выберите площадку"
              class="form-input"
            >
              <el-option
                v-for="site in siteOptions"
                :key="site.value"
                :label="site.label"
                :value="site.value"
              />
            </el-select>
          </div>
          <div class="form-group">
            <label class="form-label required">Статус</label>
            <el-select
              v-model="formData.status"
              placeholder="Выберите статус"
              class="form-input"
            >
              <el-option
                v-for="status in statusOptions"
                :key="status.value"
                :label="status.label"
                :value="status.value"
              />
            </el-select>
          </div>
        </div>

        <div class="form-row">
          <div class="form-group">
            <el-button
              type="primary"
              @click="editAccess"
              class="edit-access-button"
            >
              Редактировать доступ
            </el-button>
          </div>
          <div class="form-group">
            <label class="form-label required">Роль</label>
            <el-input
              v-model="formData.role"
              readonly
              class="form-input"
            />
          </div>
        </div>
      </div>

      <!-- Separator -->
      <el-divider />

      <!-- Action Buttons -->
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
  </el-dialog>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { Close } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  userData: {
    type: Object,
    default: () => ({})
  }
})

const emit = defineEmits(['update:modelValue', 'save', 'editAccess'])

// Dialog visibility
const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

// Form data
const formData = ref({
  tabel: '',
  surname: '',
  name: '',
  midname: '',
  telephone: '',
  address: '',
  email: '',
  login: '',
  password: '',
  site: '',
  status: '',
  role: ''
})

// Loading state
const isSaving = ref(false)

// Options for dropdowns
const siteOptions = ref([
  { label: 'Площадка 1', value: 'site1' },
  { label: 'Площадка 2', value: 'site2' },
  { label: 'Площадка 3', value: 'site3' }
])

const statusOptions = ref([
  { label: 'Активный', value: 'active' },
  { label: 'Неактивный', value: 'inactive' },
  { label: 'Заблокирован', value: 'blocked' }
])

// Methods
const handleClose = () => {
  visible.value = false
  resetForm()
}

const resetForm = () => {
  formData.value = {
    tabel: '',
    surname: '',
    name: '',
    midname: '',
    telephone: '',
    address: '',
    email: '',
    login: '',
    password: '',
    site: '',
    status: '',
    role: ''
  }
  isSaving.value = false
}

const saveData = async () => {
  // Validate required fields
  if (!formData.value.tabel || !formData.value.surname || 
      !formData.value.login || !formData.value.password || 
      !formData.value.site || !formData.value.status) {
    ElMessage.error('Пожалуйста, заполните все обязательные поля')
    return
  }

  isSaving.value = true

  try {
    // Simulate API call
    await new Promise(resolve => setTimeout(resolve, 1000))
    
    emit('save', { ...formData.value })
    ElMessage.success('Данные пользователя сохранены успешно!')
    
    setTimeout(() => {
      handleClose()
    }, 1000)
    
  } catch (error) {
    console.error('Save error:', error)
    ElMessage.error('Ошибка при сохранении данных')
  } finally {
    isSaving.value = false
  }
}

const editAccess = () => {
  emit('editAccess', formData.value)
}

// Watch for userData changes to populate form
watch(() => props.userData, (newData) => {
  if (newData && Object.keys(newData).length > 0) {
    formData.value = { ...formData.value, ...newData }
  }
}, { immediate: true, deep: true })
</script>

<style scoped>
/* Dialog Container */
:deep(.el-dialog) {
  border-radius: 12px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}

:deep(.el-dialog__header) {
  display: none;
}

:deep(.el-dialog__body) {
  padding: 0;
}

:deep(.el-dialog__footer) {
  padding: 0;
  border-top: none;
}

/* Custom Header */
.dialog-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  background-color: #f8f9fa;
  border-bottom: 1px solid #e9ecef;
}

.dialog-title {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #495057;
}

.close-button {
  color: #6c757d !important;
  padding: 4px !important;
}

.close-button:hover {
  background-color: #e9ecef !important;
  color: #495057 !important;
}

/* Form Container */
.form-container {
  padding: 24px;
  background-color: #ffffff;
}

.form-section {
  margin-bottom: 24px;
}

.form-row {
  display: flex;
  gap: 24px;
  margin-bottom: 20px;
}

.form-group {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.form-label {
  font-size: 14px;
  font-weight: 500;
  color: #495057;
  margin-bottom: 6px;
  text-align: left;
}

.form-label.required {
  color: #dc3545;
  font-weight: 600;
}

.form-input {
  width: 100%;
}

/* Separators */
:deep(.el-divider) {
  margin: 20px 0;
  border-color: #dee2e6;
}

/* Action Buttons */
.form-actions {
  display: flex;
  justify-content: center;
  gap: 16px;
  margin-top: 20px;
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

.edit-access-button {
  padding: 8px 16px !important;
  border-radius: 6px !important;
  font-weight: 500 !important;
  background-color: #28a745 !important;
  border: 1px solid #28a745 !important;
  color: white !important;
  width: 100%;
}

.edit-access-button:hover {
  background-color: #218838 !important;
  border-color: #1e7e34 !important;
}

/* Input styling */
:deep(.el-input__inner) {
  height: 40px;
  border-radius: 6px;
  border: 1px solid #ced4da;
  font-size: 14px;
}

:deep(.el-input__inner:focus) {
  border-color: #007bff;
  box-shadow: 0 0 0 0.2rem rgba(0, 123, 255, 0.25);
}

:deep(.el-select .el-input__inner) {
  height: 40px;
}

/* Select styling */
:deep(.el-select) {
  width: 100%;
}

/* Responsive adjustments */
@media (max-width: 768px) {
  .form-row {
    flex-direction: column;
    gap: 16px;
  }
  
  .form-actions {
    flex-direction: column;
    align-items: center;
  }
  
  .cancel-button,
  .save-button {
    width: 100%;
    max-width: 200px;
  }
}
</style>
