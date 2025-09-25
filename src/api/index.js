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
  
  // Paginated APIs
  getTasksPaginated: (params) => api.get('/tasks/paginated', { params }),
  getAssignedTasksPaginated: (params) => api.get('/tasks/assigned/paginated', { params })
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
