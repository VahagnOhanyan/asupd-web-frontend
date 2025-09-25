<template>
  <div class="user-container">
    <el-card class="user-card">
      <template #header>
        <div class="card-header">
          <h2>{{ isEditMode ? 'Редактирование сотрудника' : 'Пользователь' }}</h2>
        </div>
      </template>
      
      <el-form
        ref="userFormRef"
        :model="userForm"
        :rules="rules"
        label-width="140px"
        class="user-form"
      >
        <!-- Personal Information Section -->
        <div class="form-section">
          <div class="form-row">
            <el-form-item label="Таб. номер" prop="tabel" class="form-item">
              <el-input
                v-model="userForm.tabel"
                placeholder="XXXX"
                style="width: 100%"
              />
            </el-form-item>
          </div>
          
          <div class="form-row">
            <el-form-item label="Фамилия" prop="surname" class="form-item">
              <el-input
                v-model="userForm.surname"
                style="width: 100%"
              />
            </el-form-item>
            
            <el-form-item label="Телефон" prop="telephone" class="form-item">
              <el-input
                v-model="userForm.telephone"
                style="width: 100%"
              />
            </el-form-item>
          </div>
          
          <div class="form-row">
            <el-form-item label="Имя" prop="name" class="form-item">
              <el-input
                v-model="userForm.name"
                style="width: 100%"
              />
            </el-form-item>
            
            <el-form-item label="Адрес" prop="address" class="form-item">
              <el-input
                v-model="userForm.address"
                style="width: 100%"
              />
            </el-form-item>
          </div>
          
          <div class="form-row">
            <el-form-item label="Отчество" prop="midname" class="form-item">
              <el-input
                v-model="userForm.midname"
                style="width: 100%"
              />
            </el-form-item>
            
            <el-form-item label="Email" prop="email" class="form-item">
              <el-input
                v-model="userForm.email"
                style="width: 100%"
              />
            </el-form-item>
          </div>
        </div>
        
        <!-- System Access Section -->
        <div class="form-section">
          <div class="form-row">
            <el-form-item label="Login" prop="login" class="form-item">
              <el-input
                v-model="userForm.login"
                style="width: 100%"
              />
            </el-form-item>
            
            <el-form-item label="Password" prop="password" class="form-item">
              <el-input
                v-model="userForm.password"
                type="password"
                style="width: 100%"
              />
            </el-form-item>
          </div>
          
          <div class="form-row">
            <el-form-item label="Площадка" prop="site" class="form-item">
              <el-select
                v-model="userForm.site"
                placeholder="Выберите площадку"
                style="width: 100%"
              >
                <el-option
                  v-for="site in siteOptions"
                  :key="site.value"
                  :label="site.label"
                  :value="site.value"
                />
              </el-select>
            </el-form-item>
            
            <el-form-item label="Статус" prop="status" class="form-item">
              <el-select
                v-model="userForm.status"
                placeholder="Выберите статус"
                style="width: 100%"
              >
                <el-option
                  v-for="status in statusOptions"
                  :key="status.value"
                  :label="status.label"
                  :value="status.value"
                />
              </el-select>
            </el-form-item>
          </div>
          
          <div class="form-row">
            <div class="form-item">
              <el-button
                type="primary"
                @click="editAccess"
                class="edit-access-button"
              >
                Редактировать доступ
              </el-button>
            </div>
            
            <el-form-item label="Роль" prop="role" class="form-item">
              <el-input
                v-model="userForm.role"
                readonly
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
import { createAPI, userAPI } from '../api'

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
const userFormRef = ref()
const isLoading = ref(false)

// Form data
const userForm = reactive({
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

// Options
const siteOptions = ref([
  { value: 'site1', label: 'Площадка 1' },
  { value: 'site2', label: 'Площадка 2' },
  { value: 'site3', label: 'Площадка 3' }
])

const statusOptions = ref([
  { value: 'active', label: 'Активный' },
  { value: 'inactive', label: 'Неактивный' },
  { value: 'blocked', label: 'Заблокирован' }
])

// Computed
const canSave = computed(() => {
  return userForm.tabel && 
         userForm.surname && 
         userForm.login && 
         userForm.password && 
         userForm.site && 
         userForm.status
})

// Validation rules
const rules = {
  tabel: [
    { required: true, message: 'Введите табельный номер', trigger: 'blur' }
  ],
  surname: [
    { required: true, message: 'Введите фамилию', trigger: 'blur' }
  ],
  login: [
    { required: true, message: 'Введите логин', trigger: 'blur' }
  ],
  password: [
    { required: true, message: 'Введите пароль', trigger: 'blur' }
  ],
  site: [
    { required: true, message: 'Выберите площадку', trigger: 'change' }
  ],
  status: [
    { required: true, message: 'Выберите статус', trigger: 'change' }
  ]
}

// Methods
const editAccess = () => {
  ElMessage.info('Функция редактирования доступа будет реализована')
}

// Populate form for edit mode
const populateForm = (record) => {
  userForm.tabel = record.userIdNumber || record['Таб. номер:'] || ''
  userForm.surname = record.userSurname || record['Фамилия:'] || ''
  userForm.name = record.userName || record['Имя:'] || ''
  userForm.midname = record.userMidname || record['Отчество:'] || ''
  userForm.telephone = record.userTel || record['Телефон:'] || ''
  userForm.address = record.userAdress || record['Адрес:'] || ''
  userForm.email = record.userEmail || record['Email:'] || ''
  userForm.login = record.userLogin || record['Login:'] || ''
  userForm.password = record.userPassword || record['Password:'] || ''
  userForm.site = record.siteId || record['Площадка:'] || ''
  userForm.status = record.userActivityName || record['Статус пользователя:'] || ''
  userForm.role = record.userRoleName || record['Роль:'] || ''
}

const handleSave = async () => {
  if (!userFormRef.value) return
  
  try {
    await userFormRef.value.validate()
    isLoading.value = true
    
    // Prepare data for API using columnMapping field names
    const userData = {
      userIdNumber: userForm.tabel,
      userSurname: userForm.surname,
      userName: userForm.name,
      userMidname: userForm.midname,
      userTel: userForm.telephone,
      userAdress: userForm.address,
      userEmail: userForm.email,
      userLogin: userForm.login,
      userPassword: userForm.password,
      siteId: userForm.site,
      userActivityName: userForm.status,
      userRoleName: userForm.role
    }
    
    // Call API
    if (props.isEditMode) {
      // Update existing user
      await userAPI.updateUser(props.selectedRecord.id, userData)
      ElMessage.success('Сотрудник успешно изменен')
      emit('close')
    } else {
      // Create new user
      await createAPI.createUser(userData)
      ElMessage.success('Пользователь успешно сохранен')
      router.back()
    }
  } catch (error) {
    console.error('Error creating user:', error)
    const action = props.isEditMode ? 'изменения' : 'создания'
    const errorMessage = error.response?.data?.message || error.message || `Ошибка ${action} пользователя`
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
.user-container {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

.user-card {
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

.user-form {
  .form-section {
    margin-bottom: 24px;
  }
  
  .form-row {
    margin-bottom: 16px;
    
    .form-item {
      width: 100%;
    }
  }
  
  .edit-access-button {
    width: 100%;
    margin-bottom: 0;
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
  .user-container {
    padding: 10px;
  }
  
  .btn-group {
    flex-direction: column;
  }
}
</style>