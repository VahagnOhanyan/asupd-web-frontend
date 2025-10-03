import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import App from './App.vue'
import router from './router'
import { useAuthStore } from './stores/auth'
import './styles/main.scss'

const app = createApp(App)

// Регистрируем все иконки Element Plus
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// Initialize Pinia first
const pinia = createPinia()
app.use(pinia)

// Check authentication status before mounting router
const authStore = useAuthStore()

// Initialize app with auth check
async function initApp() {
  // Check if user has valid token
  if (authStore.token) {
    console.log('[App] Found token in localStorage, validating...')
    await authStore.checkAuthStatus()
  }
  
  // Now mount router and app
  app.use(router)
  app.use(ElementPlus)
  app.mount('#app')
  
  console.log('[App] Application initialized')
}

// Start the app
initApp().catch(error => {
  console.error('[App] Failed to initialize:', error)
  // Mount anyway to show login screen
  app.use(router)
  app.use(ElementPlus)
  app.mount('#app')
})
