import axios from 'axios'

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
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `${token}`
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
  (error) => {
    if (error.response?.status === 401) {
      // Handle unauthorized access
      localStorage.removeItem('token')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

// Auth API
export const authAPI = {
  login: (credentials) => api.post('/auth/login', credentials),
  logout: () => api.post('/auth/logout'),
  me: () => api.get('/auth/me'),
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
  getResourceReport: (params) => api.get('/reports/resource', { params }),
  getEfficiencyReport: (params) => api.get('/reports/efficiency', { params }),
  getAsupd1cReport: (params) => api.get('/reports/asupd1c', { params }),
  exportToExcel: (params) => api.get('/reports/export', { 
    params, 
    responseType: 'blob' 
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

export default api
