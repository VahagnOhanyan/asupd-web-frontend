<template>
  <div class="user-container">
    <el-card class="user-card">
      <template #header>
        <div class="card-header">
          <h2>Редактирование пользователя</h2>
        </div>
      </template>
      
      <el-form
        ref="userFormRef"
        :model="userForm"
        :rules="rules"
        label-width="120px"
        class="user-form"
      >
        <!-- Основная информация -->
        <div class="form-section">
          <div class="section-title">Основная информация</div>
          
          <div class="form-row">
            <el-form-item label="Таб. номер" prop="tabelNumber" class="form-item">
              <el-input
                v-model="userForm.tabelNumber"
                placeholder="XXXX"
                maxlength="10"
              />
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
            <el-form-item label="Фамилия" prop="surname" class="form-item">
              <el-input
                v-model="userForm.surname"
                placeholder="Введите фамилию"
              />
            </el-form-item>
            
            <el-form-item label="Телефон" prop="phone" class="form-item">
              <el-input
                v-model="userForm.phone"
                placeholder="Введите телефон"
              />
            </el-form-item>
          </div>
          
          <div class="form-row">
            <el-form-item label="Имя" prop="name" class="form-item">
              <el-input
                v-model="userForm.name"
                placeholder="Введите имя"
              />
            </el-form-item>
            
            <el-form-item label="Адрес" prop="address" class="form-item">
              <el-input
                v-model="userForm.address"
                placeholder="Введите адрес"
              />
            </el-form-item>
          </div>
          
          <div class="form-row">
            <el-form-item label="Отчество" prop="middleName" class="form-item">
              <el-input
                v-model="userForm.middleName"
                placeholder="Введите отчество"
              />
            </el-form-item>
            
            <el-form-item label="Email" prop="email" class="form-item">
              <el-input
                v-model="userForm.email"
                placeholder="Введите email"
                type="email"
              />
            </el-form-item>
          </div>
        </div>
        
        <el-divider />
        
        <!-- Учетные данные -->
        <div class="form-section">
          <div class="section-title">Учетные данные</div>
          
          <div class="form-row">
            <el-form-item label="Login" prop="login" class="form-item">
              <el-input
                v-model="userForm.login"
                placeholder="Введите логин"
              />
            </el-form-item>
            
            <el-form-item label="Password" prop="password" class="form-item">
              <el-input
                v-model="userForm.password"
                type="password"
                placeholder="Введите пароль"
                show-password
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
            
            <el-form-item label="Роль" prop="role" class="form-item">
              <el-select
                v-model="userForm.role"
                placeholder="Выберите роль"
                style="width: 100%"
                :disabled="!canEditRole"
              >
                <el-option
                  v-for="role in roleOptions"
                  :key="role.value"
                  :label="role.label"
                  :value="role.value"
                />
              </el-select>
            </el-form-item>
          </div>
          
          <div class="form-row" v-if="canEditAccess">
            <el-form-item class="form-item">
              <el-button 
                type="primary" 
                @click="handleEditAccess"
                style="width: 100%"
              >
                Редактировать доступ
              </el-button>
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
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const authStore = useAuthStore()

// Refs
const userFormRef = ref()
const isLoading = ref(false)

// Form data
const userForm = reactive({
  tabelNumber: '',
  surname: '',
  name: '',
  middleName: '',
  phone: '',
  address: '',
  email: '',
  login: '',
  password: '',
  site: '',
  role: '',
  status: ''
})

// Options
const statusOptions = ref([
  { value: 'active', label: 'Активный' },
  { value: 'inactive', label: 'Неактивный' },
  { value: 'blocked', label: 'Заблокирован' }
])

const siteOptions = ref([
  { value: 'site1', label: 'Площадка 1' },
  { value: 'site2', label: 'Площадка 2' },
  { value: 'site3', label: 'Площадка 3' }
])

const roleOptions = ref([
  { value: 'admin', label: 'Администратор' },
  { value: 'manager', label: 'Менеджер' },
  { value: 'user', label: 'Пользователь' }
])

// Computed
const canEditRole = computed(() => {
  return authStore.user?.role === 'admin'
})

const canEditAccess = computed(() => {
  return authStore.user?.role === 'admin'
})

// Validation rules
const rules = {
  tabelNumber: [
    { required: true, message: 'Введите табельный номер', trigger: 'blur' }
  ],
  surname: [
    { required: true, message: 'Введите фамилию', trigger: 'blur' }
  ],
  name: [
    { required: true, message: 'Введите имя', trigger: 'blur' }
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
  role: [
    { required: true, message: 'Выберите роль', trigger: 'change' }
  ],
  status: [
    { required: true, message: 'Выберите статус', trigger: 'change' }
  ]
}

// Methods
const handleSave = async () => {
  if (!userFormRef.value) return
  
  try {
    await userFormRef.value.validate()
    isLoading.value = true
    
    // Simulate API call
    await new Promise(resolve => setTimeout(resolve, 1000))
    
    ElMessage.success('Пользователь успешно сохранен')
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

const handleEditAccess = () => {
  ElMessage.info('Функция редактирования доступа в разработке')
}

const loadUserData = () => {
  // Load user data from API or props
  // This would typically be done via props or API call
  console.log('Loading user data...')
}

onMounted(() => {
  loadUserData()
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
  
  .section-title {
    font-size: 16px;
    font-weight: 600;
    color: #2c3e50;
    margin-bottom: 16px;
    padding-bottom: 8px;
    border-bottom: 1px solid #e4e7ed;
  }
  
  .form-row {
    display: flex;
    gap: 16px;
    margin-bottom: 16px;
    
    .form-item {
      flex: 1;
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
  .user-container {
    padding: 10px;
  }
  
  .form-row {
    flex-direction: column;
  }
  
  .btn-group {
    flex-direction: column;
  }
}
</style>
