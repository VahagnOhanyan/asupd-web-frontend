import axios from 'axios'
import logger from '../utils/logger'
import router from '../router'
import { useAuthStore } from '../stores/auth'

// Cache token in memory to avoid blocking localStorage reads
let cachedToken = localStorage.getItem('token')

// Log initial token load
if (cachedToken) {
  logger.debug('[API] Loaded token from localStorage:', cachedToken.substring(0, 20) + '...', 'Length:', cachedToken.length)
} else {
  logger.debug('[API] No token found in localStorage')
}

/**
 * Update the cached token and sync with localStorage
 * Call this instead of directly accessing localStorage
 */
export const updateTokenCache = (newToken) => {
  cachedToken = newToken
  if (newToken) {
    logger.debug('[API] Saving token to localStorage:', newToken.substring(0, 20) + '...', 'Length:', newToken.length)
    localStorage.setItem('token', newToken)
  } else {
    logger.debug('[API] Removing token from localStorage')
    localStorage.removeItem('token')
  }
}

// Create axios instance
const api = axios.create({
  baseURL: '/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// Request interceptor
api.interceptors.request.use(
  (config) => {
    if (cachedToken) {
      config.headers.Authorization = `${cachedToken}`
      logger.debug(`[API] Request to ${config.url} with token`)
    } else {
      logger.debug(`[API] Request to ${config.url} without token`)
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// Response interceptor
api.interceptors.response.use(
  (response) => {
    return response
  },
  async (error) => {
    // Handle both 401 (Unauthorized) and 403 (Forbidden) as auth errors
    if (error.response?.status === 401 || error.response?.status === 403) {
      // Handle unauthorized access - token expired or invalid
      logger.warn(`[API] ${error.response?.status} ${error.response?.status === 401 ? 'Unauthorized' : 'Forbidden'}: Token expired or invalid`)
      logger.debug('[API] Request URL that failed:', error.config?.url)
      logger.debug('[API] Request method:', error.config?.method)
      
      // Clear token from cache and localStorage
      const hadToken = !!cachedToken
      updateTokenCache(null)
      
      // Only redirect if we're not already on login page
      // and if we actually had a token (to avoid duplicate notifications)
      if (router.currentRoute.value.path !== '/login' && hadToken) {
        logger.warn('[API] Redirecting to login page due to token expiry')
        
        // Force logout to clear auth store and cache
        const authStore = useAuthStore()
        await authStore.forceLogout()
        
        // Use router.push for proper Vue Router navigation
        router.push('/login').then(() => {
          // Show notification after navigation
          const message = 'Срок действия сессии истек. Необходимо войти заново.'
          
          // Try to use Element Plus notification if available
          if (window.__ELEMENT_PLUS_MESSAGE__) {
            window.__ELEMENT_PLUS_MESSAGE__.warning({
              message,
              duration: 5000,
              showClose: true
            })
          } else {
            // Fallback to alert
            setTimeout(() => {
              alert(message)
            }, 100)
          }
        }).catch(err => {
          logger.error('[API] Failed to redirect to login:', err)
          // Fallback to window.location if router fails
          window.location.href = '/login'
        })
      }
    }
    
    // Handle 409 (Conflict) - duplicate resource errors
    if (error.response?.status === 409) {
      logger.warn('[API] 409 Conflict: Duplicate resource detected')
      logger.debug('[API] Request URL that failed:', error.config?.url)
      logger.debug('[API] Request method:', error.config?.method)
      // Don't handle it here, let the calling code handle it with custom messages
    }
    
    return Promise.reject(error)
  }
)

// Auth API
export const authAPI = {
  login: (credentials) => api.post('/auth/login', credentials),
  logout: () => api.post('/auth/logout'),
  changePassword: (data) => api.post('/auth/change-password', data)
}

// User API
export const userAPI = {
  getUsers: (params) => api.get('/users', { params }),
  getUser: (id) => api.get(`/users/${id}`),
  createUser: (data) => api.post('/users', data),
  updateUser: (id, data) => api.put(`/users/${id}`, data),
  deleteUser: (id) => api.delete(`/users/${id}`)
}

// Project API
export const projectAPI = {
  getProjects: (params) => api.get('/projects', { params }),
  getProject: (id) => api.get(`/projects/${id}`),
  createProject: (data) => api.post('/projects', data),
  updateProject: (id, data) => api.put(`/projects/${id}`, data),
  deleteProject: (id) => api.delete(`/projects/${id}`)
}

// Task API
export const taskAPI = {
  getTasks: (params) => api.get('/tasks', { params }),
  getTask: (id) => api.get(`/tasks/${id}`),
  createTask: (data) => api.post('/tasks', data),
  updateTask: (id, data) => api.put(`/tasks/${id}`, data),
  deleteTask: (id) => api.delete(`/tasks/${id}`),
  changeStatus: (id, status) => api.post(`/tasks/${id}/status`, { status }),
  // Cache-related endpoints
  checkChanges: (params) => api.get('/tasks/changes', { params }),
  getDelta: (params) => api.get('/tasks/delta', { params }),
  getServerTime: () => api.get('/tasks/server-time')
}

// Task Management API (new REST controller endpoints)
export const taskManagementAPI = {
  // Task CRUD operations
  createTask: (data) => api.post('/task-management/tasks', data),
  updateTask: (taskId, data) => api.put(`/task-management/tasks/${taskId}`, data),
  getTask: (taskId) => api.get(`/task-management/tasks/${taskId}`),
  deleteTask: (taskId) => api.delete(`/task-management/tasks/${taskId}`),
  cloneTask: (sourceTaskId, data) => api.post(`/task-management/tasks/${sourceTaskId}/clone`, data),
  
  // Supporting data endpoints
  getCustomers: () => api.get('/task-management/customers'),
  getContracts: () => api.get('/task-management/contracts'),
  getProjects: () => api.get('/task-management/projects'),
  getTaskUoms: () => api.get('/task-management/task-uoms'),
  getContext: () => api.get('/task-management/context')
}

// User Management API (new REST controller endpoints)
export const userManagementAPI = {
  // User CRUD operations
  createUser: (data) => api.post('/user-management/users', data),
  updateUser: (userIdNumber, data) => api.put(`/user-management/users/${userIdNumber}`, data),
  getUser: (userIdNumber) => api.get(`/user-management/users/${userIdNumber}`),
  deleteUser: (userIdNumber) => api.delete(`/user-management/users/${userIdNumber}`),
  
  // Supporting data endpoints
  getSites: () => api.get('/user-management/sites'),
  getUserActivities: () => api.get('/user-management/user-activities'),
  getUserRoles: () => api.get('/user-management/user-roles')
}

// Contract Management API (new REST controller endpoints)
export const contractManagementAPI = {
  // Contract CRUD operations
  createContract: (data) => api.post('/contract-management/contracts', data),
  updateContract: (contractId, data) => api.put(`/contract-management/contracts/${contractId}`, data),
  getContract: (contractId) => api.get(`/contract-management/contracts/${contractId}`),
  deleteContract: (contractId) => api.delete(`/contract-management/contracts/${contractId}`),
  
  // Supporting data endpoints
  getCustomers: () => api.get('/contract-management/customers')
}

// Customer Management API (new REST controller endpoints)
export const customerManagementAPI = {
  // Customer CRUD operations
  createCustomer: (data) => api.post('/customer-management/customers', data),
  updateCustomer: (customerId, data) => api.put(`/customer-management/customers/${customerId}`, data),
  getCustomer: (customerId) => api.get(`/customer-management/customers/${customerId}`),
  deleteCustomer: (customerId) => api.delete(`/customer-management/customers/${customerId}`)
}

// Site Management API (new REST controller endpoints)
export const siteManagementAPI = {
  // Site CRUD operations
  createSite: (data) => api.post('/site-management/sites', data),
  updateSite: (siteId, data) => api.put(`/site-management/sites/${siteId}`, data),
  getSite: (siteId) => api.get(`/site-management/sites/${siteId}`),
  deleteSite: (siteId) => api.delete(`/site-management/sites/${siteId}`)
}

// Project Management API (new REST controller endpoints)
export const projectManagementAPI = {
  // Project CRUD operations
  createProject: (data) => api.post('/project-management/projects', data),
  updateProject: (projectId, data) => api.put(`/project-management/projects/${projectId}`, data),
  getProject: (projectId) => api.get(`/project-management/projects/${projectId}`),
  deleteProject: (projectId) => api.delete(`/project-management/projects/${projectId}`),
  
  // Supporting data endpoints for project creation
  getCustomersForProject: () => api.get('/project-management/customers'),
  getContractsByCustomer: (customerId) => api.get(`/project-management/contracts/customer/${customerId}`)
}

// Request Management API (new REST controller endpoints)
export const requestManagementAPI = {
  // Request CRUD operations
  createRequest: (data) => api.post('/request-management/requests', data),
  updateRequest: (requestId, data) => api.put(`/request-management/requests/${requestId}`, data),
  getRequest: (requestId) => api.get(`/request-management/requests/${requestId}`),
  deleteRequest: (requestId) => api.delete(`/request-management/requests/${requestId}`),
  
  // Supporting data endpoints for request creation
  getCustomersForRequest: () => api.get('/request-management/customers'),
  getContractsByCustomer: (customerId) => api.get(`/request-management/contracts/customer/${customerId}`)
}

// TechAct Management API (new REST controller endpoints)
export const techActManagementAPI = {
  // TechAct CRUD operations
  createTechAct: (data) => api.post('/techact-management/techacts', data),
  updateTechAct: (techActId, data) => api.put(`/techact-management/techacts/${techActId}`, data),
  getTechAct: (techActId) => api.get(`/techact-management/techacts/${techActId}`),
  deleteTechAct: (techActId) => api.delete(`/techact-management/techacts/${techActId}`),
  
  // Supporting data endpoints for techact creation
  getStatuses: () => api.get('/techact-management/statuses'),
  getContracts: () => api.get('/techact-management/contracts')
}

// Contract API
export const contractAPI = {
  getContracts: (params) => api.get('/contracts', { params }),
  getContract: (id) => api.get(`/contracts/${id}`),
  createContract: (data) => api.post('/contracts', data),
  updateContract: (id, data) => api.put(`/contracts/${id}`, data),
  deleteContract: (id) => api.delete(`/contracts/${id}`)
}

// Customer API
export const customerAPI = {
  getCustomers: (params) => api.get('/customers', { params }),
  getCustomer: (id) => api.get(`/customers/${id}`),
  createCustomer: (data) => api.post('/customers', data),
  updateCustomer: (id, data) => api.put(`/customers/${id}`, data),
  deleteCustomer: (id) => api.delete(`/customers/${id}`)
}

// Request API
export const requestAPI = {
  getRequests: (params) => api.get('/requests', { params }),
  getRequest: (id) => api.get(`/requests/${id}`),
  createRequest: (data) => api.post('/requests', data),
  updateRequest: (id, data) => api.put(`/requests/${id}`, data),
  deleteRequest: (id) => api.delete(`/requests/${id}`)
}

// TechAct API
export const techActAPI = {
  getTechActs: (params) => api.get('/techacts', { params }),
  getTechAct: (id) => api.get(`/techacts/${id}`),
  createTechAct: (data) => api.post('/techacts', data),
  updateTechAct: (id, data) => api.put(`/techacts/${id}`, data),
  deleteTechAct: (id) => api.delete(`/techacts/${id}`)
}

// Employee API
export const employeeAPI = {
  getEmployees: (params) => api.get('/employees', { params }),
  getEmployee: (id) => api.get(`/employees/${id}`),
  createEmployee: (data) => api.post('/employees', data),
  updateEmployee: (id, data) => api.put(`/employees/${id}`, data),
  deleteEmployee: (id) => api.delete(`/employees/${id}`)
}

// Site API
export const siteAPI = {
  getSites: (params) => api.get('/sites', { params }),
  getSite: (id) => api.get(`/sites/${id}`),
  createSite: (data) => api.post('/sites', data),
  updateSite: (id, data) => api.put(`/sites/${id}`, data),
  deleteSite: (id) => api.delete(`/sites/${id}`)
}

// TimeSheet API
export const timeSheetAPI = {
  getTimeSheets: (params) => api.get('/timesheet/all', { params }),
  getTimeSheet: (id) => api.get(`/timesheets/${id}`),
  createTimeSheet: (data) => api.post('/timesheets', data),
  updateTimeSheet: (id, data) => api.put(`/timesheets/${id}`, data),
  deleteTimeSheet: (id) => api.delete(`/timesheets/${id}`)
}

// Report API
export const reportAPI = {
  getPeriodReport: (params) => api.get('/reports/period', { params }),
  getResourceReport: (params, signal) => api.get('/reports/resource', { 
    params,
    timeout: 180000, // 3 minutes timeout for report generation
    responseType: 'blob', // Expect binary file (Excel) response
    signal: signal // Add abort signal support
  }),
  cancelResourceReport: () => api.post('/reports/resource/cancel'),
  getEfficiencyReport: (params) => api.get('/reports/efficiency', { params }),
  getAsupd1cReport: (params) => api.get('/reports/asupd1c', { params }),
  exportToExcel: (params) => api.get('/reports/export', { 
    params, 
    responseType: 'blob',
    timeout: 180000 // 3 minutes timeout for Excel export
  })
}

// Create API - for form submissions
export const createAPI = {
  createTask: (data) => api.post('/tasks', data),
  createUser: (data) => api.post('/users', data),
  createRequest: (data) => api.post('/requests', data),
  createProject: (data) => api.post('/projects', data),
  createContract: (data) => api.post('/contracts', data),
  createCustomer: (data) => api.post('/customers', data),
  createTechAct: (data) => api.post('/techacts', data)
}

// Task Executors API
const encodeTaskNumberPath = (taskNumber) => String(taskNumber || '')
  .split('/')
  .map(segment => encodeURIComponent(segment))
  .join('/')

export const taskExecutorsAPI = {
  // Get executors for a single task (returns current executors and available users)
  getTaskExecutors: (taskNumber) => api.get(`/task-executors/tasks/${encodeTaskNumberPath(taskNumber)}`),
  
  // Get common executors across multiple tasks
  getCommonExecutors: (taskNumbers) => api.get('/task-executors/tasks/common', {
    params: { taskNumbers: taskNumbers.join(',') }
  }),
  
  // Update executors for a single task
  updateTaskExecutors: (taskNumber, executors) => api.put(`/task-executors/tasks/${encodeTaskNumberPath(taskNumber)}`, executors),
  
  // Batch update executors for multiple tasks
  batchUpdateTaskExecutors: (taskNumbers, executors) => api.put('/task-executors/tasks/batch', executors, {
    params: { taskNumbers: taskNumbers.join(',') }
  }),
  
  // Get all available users (excludes super_user)
  getAvailableUsers: () => api.get('/task-executors/users/available')
}

// TechAct Task Links API
export const techActLinksAPI = {
  // Get free and linked tasks for a tech act
  getLinks: (techActId) => api.get(`/techact-task-link/${techActId}`),
  // Update links: { techActId, taskNumbersToLink?, taskNumbersToUnlink? }
  updateLinks: (payload) => api.put('/techact-task-link', payload)
}

// Project Access API
export const projectAccessAPI = {
  // Get users with/without access for a project
  // Returns: { projectId, projectName, usersWithAccess: [...], usersWithoutAccess: [...] }
  getProjectAccess: (projectId) => api.get(`/project-access/${projectId}`),
  // Update project access: { projectId, userIdNumbers: [...] }
  updateProjectAccess: (payload) => api.put('/project-access', payload),
  // Check if user has access to project
  checkAccess: (projectId, userId) => api.get(`/project-access/${projectId}/users/${userId}/check`)
}

// Request Link API
export const requestLinkAPI = {
  // Get request link data (tasks and tech acts)
  // Returns: { requestId, requestNumber, availableTasks, linkedTasks, availableTechActs, linkedTechActs }
  getRequestLinks: (requestId) => api.get(`/request-link/requests/${requestId}`),
  
  // Update request links (tasks and tech acts)
  // Payload: { linkedTaskNumbers: [...], linkedTechActNumbers: [...] }
  // Both fields can be arrays (empty to unlink all) or null (to leave unchanged)
  updateRequestLinks: (requestId, payload) => api.put(`/request-link/requests/${requestId}`, payload)
}

// User Subordination API
export const userSubordinationAPI = {
  // Get users with/without subordination for a user
  // Returns: { userIdNumber, userTabelNumber, availableUsers, subordinateUsers }
  getUserSubordination: (userIdNumber) => api.get(`/user-subordination/${userIdNumber}`),
  
  // Update user subordination: { userIdNumber, usersToAdd?, usersToRemove? }
  updateUserSubordination: (payload) => api.put('/user-subordination', payload)
}

export default api
