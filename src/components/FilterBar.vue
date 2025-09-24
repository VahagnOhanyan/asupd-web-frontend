<template>
  <div class="filter-bar">
    <div class="filter-container">
      <div class="filter-group" v-for="filter in filters" :key="filter.key">
        <span class="filter-label">{{ filter.label }}</span>
        <el-select
          v-if="filter.type === 'select'"
          v-model="filterValues[filter.key]"
          :placeholder="filter.placeholder"
          :multiple="filter.multiple"
          :clearable="filter.clearable"
          :style="{ width: filter.width || '120px' }"
          @change="handleFilterChange(filter.key, $event)"
        >
          <el-option
            v-for="option in filter.options"
            :key="option.value"
            :label="option.label"
            :value="option.value"
          />
        </el-select>
        
        <el-input
          v-else-if="filter.type === 'input'"
          v-model="filterValues[filter.key]"
          :placeholder="filter.placeholder"
          :style="{ width: filter.width || '150px' }"
          @input="handleFilterChange(filter.key, $event)"
        />
        
        <el-date-picker
          v-else-if="filter.type === 'date'"
          v-model="filterValues[filter.key]"
          :type="filter.dateType || 'date'"
          :placeholder="filter.placeholder"
          :style="{ width: filter.width || '150px' }"
          @change="handleFilterChange(filter.key, $event)"
        />
        
        <el-switch
          v-else-if="filter.type === 'switch'"
          v-model="filterValues[filter.key]"
          @change="handleFilterChange(filter.key, $event)"
        />
      </div>
      
      <div class="filter-actions">
        <el-button type="primary" @click="applyFilters">
          Применить
        </el-button>
        <el-button @click="clearFilters">
          Очистить
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, watch } from 'vue'

const props = defineProps({
  filters: {
    type: Array,
    required: true
  },
  modelValue: {
    type: Object,
    default: () => ({})
  }
})

const emit = defineEmits(['update:modelValue', 'filter-change', 'apply', 'clear'])

const filterValues = reactive({})

// Initialize filter values
const initializeFilters = () => {
  props.filters.forEach(filter => {
    if (filterValues[filter.key] === undefined) {
      filterValues[filter.key] = filter.multiple ? [] : (filter.defaultValue || '')
    }
  })
}

const handleFilterChange = (key, value) => {
  filterValues[key] = value
  emit('update:modelValue', { ...filterValues })
  emit('filter-change', key, value)
}

const applyFilters = () => {
  emit('apply', { ...filterValues })
}

const clearFilters = () => {
  props.filters.forEach(filter => {
    filterValues[filter.key] = filter.multiple ? [] : ''
  })
  emit('update:modelValue', { ...filterValues })
  emit('clear')
}

// Watch for external changes
watch(() => props.modelValue, (newValue) => {
  Object.assign(filterValues, newValue)
}, { deep: true, immediate: true })

// Initialize on mount
initializeFilters()
</script>

<style scoped>
.filter-bar {
  background: white;
  border-bottom: 1px solid #e4e7ed;
  padding: 12px 16px;
}

.filter-container {
  display: flex;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
}

.filter-group {
  display: flex;
  align-items: center;
  gap: 8px;
}

.filter-label {
  font-weight: 600;
  color: #606266;
  white-space: nowrap;
  font-size: 14px;
}

.filter-actions {
  display: flex;
  gap: 8px;
  margin-left: auto;
}

@media (max-width: 768px) {
  .filter-container {
    flex-direction: column;
    align-items: stretch;
  }
  
  .filter-group {
    justify-content: space-between;
  }
  
  .filter-actions {
    margin-left: 0;
    justify-content: center;
  }
}
</style>
