import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import App from './App.vue'
import router from './router'
import { useAuthStore } from './stores/auth'
import './styles/main.scss'
import { ElMessage } from 'element-plus'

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
  // Raise base z-index so Element Plus overlays (e.g., confirmation modals)
  // appear above floating edit windows (z-index 10000+).
  app.use(ElementPlus, { zIndex: 20050 })
  
  // Make ElMessage available globally for token expiry notifications
  app.config.globalProperties.$message = ElMessage
  window.__ELEMENT_PLUS_MESSAGE__ = ElMessage
  
  app.mount('#app')
  
  console.log('[App] Application initialized')
}

// Start the app
initApp().catch(error => {
  console.error('[App] Failed to initialize:', error)
  // Mount anyway to show login screen
  app.use(router)
  app.use(ElementPlus, { zIndex: 20050 })
  
  // Make ElMessage available globally for token expiry notifications
  app.config.globalProperties.$message = ElMessage
  window.__ELEMENT_PLUS_MESSAGE__ = ElMessage
  
  app.mount('#app')
})
