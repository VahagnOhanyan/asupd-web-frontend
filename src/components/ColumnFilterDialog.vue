<template>
  <el-dialog
    :model-value="visible"
    :title="`Фильтр: ${columnLabel}`"
    width="400px"
    @close="handleClose"
    @update:model-value="(value) => emit('update:visible', value)"
  >
    <div class="filter-dialog">
      <!-- Filter Type Selection -->
      <div class="filter-type">
        <label>Тип фильтра:</label>
        <el-select v-model="filterType" style="width: 100%">
          <el-option label="Равно" value="equals" />
          <el-option label="Содержит" value="contains" />
          <el-option label="Начинается с" value="startsWith" />
          <el-option label="Заканчивается на" value="endsWith" />
          <el-option label="В списке" value="in" />
          <el-option label="Больше" value="greater" />
          <el-option label="Меньше" value="less" />
          <el-option label="Между" value="between" />
        </el-select>
      </div>

      <!-- Filter Value Input -->
      <div class="filter-value">
        <label v-if="filterType !== 'between'">Значение:</label>
        <label v-else>Диапазон:</label>
        
        <!-- Single Value Input -->
        <el-input
          v-if="filterType === 'equals' || filterType === 'contains' || filterType === 'startsWith' || filterType === 'endsWith'"
          v-model="filterValue"
          placeholder="Введите значение"
          clearable
        />
        
        <!-- Number Input -->
        <el-input-number
          v-else-if="filterType === 'greater' || filterType === 'less'"
          v-model="filterValue"
          style="width: 100%"
          placeholder="Введите число"
        />
        
        <!-- Select for In List -->
        <el-select
          v-else-if="filterType === 'in'"
          v-model="filterValue"
          multiple
          placeholder="Выберите значения"
          style="width: 100%"
        >
          <el-option
            v-for="option in availableOptions"
            :key="option"
            :label="option"
            :value="option"
          />
        </el-select>
        
        <!-- Between Range -->
        <div v-else-if="filterType === 'between'" class="between-inputs">
          <el-input-number
            v-model="filterValueFrom"
            placeholder="От"
            style="width: 48%"
          />
          <span class="between-separator">-</span>
          <el-input-number
            v-model="filterValueTo"
            placeholder="До"
            style="width: 48%"
          />
        </div>
      </div>

      <!-- Available Values Preview -->
      <div v-if="availableOptions.length > 0" class="available-values">
        <label>Доступные значения:</label>
        <div class="values-list">
          <el-tag
            v-for="value in availableOptions.slice(0, 10)"
            :key="value"
            size="small"
            class="value-tag"
          >
            {{ value }}
          </el-tag>
          <span v-if="availableOptions.length > 10" class="more-values">
            и еще {{ availableOptions.length - 10 }}...
          </span>
        </div>
      </div>
    </div>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleClose">Отмена</el-button>
        <el-button @click="clearFilter">Очистить</el-button>
        <el-button type="primary" @click="applyFilter">Применить</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed, watch } from 'vue'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  columnProp: {
    type: String,
    required: true
  },
  columnLabel: {
    type: String,
    required: true
  },
  data: {
    type: Array,
    default: () => []
  },
  currentFilter: {
    type: [String, Number, Array],
    default: null
  }
})

const emit = defineEmits(['update:visible', 'apply-filter', 'clear-filter'])

const filterType = ref('equals')
const filterValue = ref(null)
const filterValueFrom = ref(null)
const filterValueTo = ref(null)

// Get unique values from data for this column
const availableOptions = computed(() => {
  const values = props.data
    .map(row => row[props.columnProp])
    .filter(value => value !== null && value !== undefined && (typeof value !== 'string' || value.trim() !== ''))
    .map(value => String(value))
  
  return [...new Set(values)].sort()
})

// Initialize filter values when dialog opens
watch(() => props.visible, (newVisible) => {
  if (newVisible) {
    // Reset filter values
    filterType.value = 'equals'
    filterValue.value = null
    filterValueFrom.value = null
    filterValueTo.value = null
    
    // Load current filter if exists
    if (props.currentFilter) {
      if (Array.isArray(props.currentFilter)) {
        filterType.value = 'in'
        filterValue.value = props.currentFilter
      } else {
        filterValue.value = props.currentFilter
      }
    }
  }
})

const handleClose = () => {
  emit('update:visible', false)
}

const applyFilter = () => {
  let filterValueToEmit = null
  
  if (filterType.value === 'between') {
    if (filterValueFrom.value !== null && filterValueTo.value !== null) {
      filterValueToEmit = [filterValueFrom.value, filterValueTo.value]
    }
  } else {
    filterValueToEmit = filterValue.value
  }
  
  emit('apply-filter', {
    columnProp: props.columnProp,
    filterType: filterType.value,
    filterValue: filterValueToEmit
  })
  
  handleClose()
}

const clearFilter = () => {
  emit('clear-filter', props.columnProp)
  handleClose()
}
</script>

<style scoped>
.filter-dialog {
  padding: 20px 0;
}

.filter-type,
.filter-value,
.available-values {
  margin-bottom: 20px;
}

.filter-type label,
.filter-value label,
.available-values label {
  display: block;
  margin-bottom: 8px;
  font-weight: 600;
  color: #606266;
}

.between-inputs {
  display: flex;
  align-items: center;
  gap: 8px;
}

.between-separator {
  color: #909399;
  font-weight: bold;
}

.values-list {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  max-height: 120px;
  overflow-y: auto;
  padding: 8px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  background-color: #fafafa;
}

.value-tag {
  margin: 0;
}

.more-values {
  color: #909399;
  font-size: 12px;
  align-self: center;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

/* Scrollbar for values list */
.values-list::-webkit-scrollbar {
  width: 4px;
}

.values-list::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 2px;
}

.values-list::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 2px;
}
</style>
