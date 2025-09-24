<template>
  <div class="login-container">
    <div class="login-card">
      <div class="login-header">
        <img src="../assets/logo.png" alt="Logo" class="logo" />
        <div class="title-group">
          <h1 class="title">Центр</h1>
          <h1 class="title">Технических</h1>
          <h1 class="title">Проектов</h1>
        </div>
      </div>
      
      <el-form 
        ref="loginFormRef" 
        :model="loginForm" 
        :rules="rules" 
        class="login-form"
        @submit.prevent="handleLogin"
      >
        <el-form-item prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="Имя пользователя"
            size="large"
            :prefix-icon="User"
          />
        </el-form-item>
        
        <el-form-item prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="Пароль"
            size="large"
            :prefix-icon="Lock"
            show-password
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        
        <el-form-item>
          <el-checkbox v-model="loginForm.domainAuth" disabled>
            Доменная аутентификация
          </el-checkbox>
        </el-form-item>
        
        <div class="login-actions">
          <el-button 
            type="primary" 
            size="large" 
            :loading="authStore.isLoading"
            @click="handleLogin"
          >
            Подключиться
          </el-button>
          <el-button 
            size="large" 
            @click="handleExit"
          >
            Выход
          </el-button>
        </div>
      </el-form>
      
      <div class="version-info">
        <p>Управление проектами v 2.3.1</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const authStore = useAuthStore()

const loginFormRef = ref()
const loginForm = reactive({
  username: '',
  password: '',
  domainAuth: false
})

const rules = {
  username: [
    { required: true, message: 'Введите имя пользователя', trigger: 'blur' }
  ],
  password: [
    { required: true, message: 'Введите пароль', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  if (!loginFormRef.value) return
  
  try {
    await loginFormRef.value.validate()
    const result = await authStore.login(loginForm)
    
    if (result.success) {
      ElMessage.success('Успешный вход в систему')
      router.push('/main')
    } else {
      ElMessage.error(result.message)
    }
  } catch (error) {
    console.error('Validation error:', error)
  }
}

const handleExit = () => {
  window.close()
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.login-card {
  background: white;
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  padding: 40px;
  width: 100%;
  max-width: 400px;
}

.login-header {
  display: flex;
  align-items: center;
  margin-bottom: 30px;
  gap: 20px;
}

.logo {
  width: 71px;
  height: 73px;
  object-fit: contain;
}

.title-group {
  .title {
    color: #3eaae4;
    font-size: 18px;
    font-weight: bold;
    margin: 0;
    line-height: 1.2;
  }
}

.login-form {
  .el-form-item {
    margin-bottom: 20px;
  }
}

.login-actions {
  display: flex;
  gap: 12px;
  margin-top: 30px;
  
  .el-button {
    flex: 1;
  }
}

.version-info {
  text-align: center;
  margin-top: 20px;
  color: #909399;
  font-size: 14px;
}

@media (max-width: 480px) {
  .login-card {
    padding: 20px;
  }
  
  .login-header {
    flex-direction: column;
    text-align: center;
  }
  
  .login-actions {
    flex-direction: column;
  }
}
</style>
