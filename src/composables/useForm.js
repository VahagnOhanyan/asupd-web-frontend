import { ref, reactive, computed, watch } from 'vue'

export function useForm(initialData = {}, validationRules = {}) {
  // State
  const formRef = ref()
  const loading = ref(false)
  const formData = reactive({ ...initialData })
  const errors = reactive({})
  const touched = reactive({})
  const isDirty = ref(false)
  const isValid = ref(true)

  // Computed
  const hasErrors = computed(() => Object.keys(errors).length > 0)
  const isFormValid = computed(() => !hasErrors.value && Object.keys(touched).length > 0)

  // Methods
  const setLoading = (value) => {
    loading.value = value
  }

  const setFieldValue = (field, value) => {
    formData[field] = value
    touched[field] = true
    validateField(field)
    isDirty.value = true
  }

  const getFieldValue = (field) => {
    return formData[field]
  }

  const setFieldError = (field, error) => {
    if (error) {
      errors[field] = error
    } else {
      delete errors[field]
    }
    isValid.value = Object.keys(errors).length === 0
  }

  const clearFieldError = (field) => {
    delete errors[field]
    isValid.value = Object.keys(errors).length === 0
  }

  const clearAllErrors = () => {
    Object.keys(errors).forEach(key => delete errors[key])
    isValid.value = true
  }

  const validateField = (field) => {
    const rules = validationRules[field]
    if (!rules) return true

    const value = formData[field]
    const fieldErrors = []

    for (const rule of rules) {
      if (rule.required && (!value || (typeof value === 'string' && !value.trim()))) {
        fieldErrors.push(rule.message || `${field} is required`)
        break
      }

      if (rule.min && value && value.length < rule.min) {
        fieldErrors.push(rule.message || `${field} must be at least ${rule.min} characters`)
        break
      }

      if (rule.max && value && value.length > rule.max) {
        fieldErrors.push(rule.message || `${field} must be no more than ${rule.max} characters`)
        break
      }

      if (rule.minValue && value && value < rule.minValue) {
        fieldErrors.push(rule.message || `${field} must be at least ${rule.minValue}`)
        break
      }

      if (rule.maxValue && value && value > rule.maxValue) {
        fieldErrors.push(rule.message || `${field} must be no more than ${rule.maxValue}`)
        break
      }

      if (rule.pattern && value && !rule.pattern.test(value)) {
        fieldErrors.push(rule.message || `${field} format is invalid`)
        break
      }

      if (rule.validator && typeof rule.validator === 'function') {
        const result = rule.validator(value, formData)
        if (result !== true) {
          fieldErrors.push(result || rule.message || `${field} is invalid`)
          break
        }
      }
    }

    setFieldError(field, fieldErrors[0] || null)
    return fieldErrors.length === 0
  }

  const validateForm = () => {
    clearAllErrors()
    let isFormValid = true

    Object.keys(validationRules).forEach(field => {
      const fieldValid = validateField(field)
      if (!fieldValid) {
        isFormValid = false
      }
    })

    isValid.value = isFormValid
    return isFormValid
  }

  const resetForm = () => {
    Object.keys(formData).forEach(key => {
      formData[key] = initialData[key] || ''
    })
    clearAllErrors()
    Object.keys(touched).forEach(key => delete touched[key])
    isDirty.value = false
  }

  const resetField = (field) => {
    formData[field] = initialData[field] || ''
    clearFieldError(field)
    delete touched[field]
  }

  const setFormData = (newData) => {
    Object.assign(formData, newData)
    isDirty.value = true
  }

  const getFormData = () => {
    return { ...formData }
  }

  const submit = async (submitFn) => {
    if (!validateForm()) {
      return false
    }

    setLoading(true)
    try {
      const result = await submitFn(getFormData())
      return result
    } catch (error) {
      console.error('Form submission error:', error)
      throw error
    } finally {
      setLoading(false)
    }
  }

  const handleFieldBlur = (field) => {
    touched[field] = true
    validateField(field)
  }

  const handleFieldInput = (field, value) => {
    setFieldValue(field, value)
  }

  const handleFieldChange = (field, value) => {
    setFieldValue(field, value)
  }

  // Watch for external changes
  watch(() => formData, () => {
    isDirty.value = true
  }, { deep: true })

  return {
    // Refs
    formRef,
    loading,
    formData,
    errors,
    touched,
    isDirty,
    isValid,

    // Computed
    hasErrors,
    isFormValid,

    // Methods
    setLoading,
    setFieldValue,
    getFieldValue,
    setFieldError,
    clearFieldError,
    clearAllErrors,
    validateField,
    validateForm,
    resetForm,
    resetField,
    setFormData,
    getFormData,
    submit,
    handleFieldBlur,
    handleFieldInput,
    handleFieldChange
  }
}
