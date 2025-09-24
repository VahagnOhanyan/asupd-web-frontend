import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAppStore = defineStore('app', () => {
  const currentView = ref('main')
  const selectedItem = ref(null)
  const searchQuery = ref('')
  const filters = ref({
    customer: [],
    contract: [],
    project: [],
    request: [],
    techAct: [],
    site: [],
    role: [],
    state: []
  })
  const showDetails = ref(false)
  const assignedToCurrentUser = ref(false)

  const setCurrentView = (view) => {
    currentView.value = view
  }

  const setSelectedItem = (item) => {
    selectedItem.value = item
  }

  const setSearchQuery = (query) => {
    searchQuery.value = query
  }

  const updateFilters = (filterType, values) => {
    filters.value[filterType] = values
  }

  const clearFilters = () => {
    filters.value = {
      customer: [],
      contract: [],
      project: [],
      request: [],
      techAct: [],
      site: [],
      role: [],
      state: []
    }
  }

  const toggleDetails = () => {
    showDetails.value = !showDetails.value
  }

  const toggleAssignedToCurrentUser = () => {
    assignedToCurrentUser.value = !assignedToCurrentUser.value
  }

  return {
    currentView,
    selectedItem,
    searchQuery,
    filters,
    showDetails,
    assignedToCurrentUser,
    setCurrentView,
    setSelectedItem,
    setSearchQuery,
    updateFilters,
    clearFilters,
    toggleDetails,
    toggleAssignedToCurrentUser
  }
})
