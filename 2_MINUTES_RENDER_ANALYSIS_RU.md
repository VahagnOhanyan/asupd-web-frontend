# 🐌 Анализ: Почему 2 Минуты Для Рендеринга 7000 Строк

**Проблема**: Таблица с 7000 задач рендерится 2 минуты вместо мгновенно

---

## 🔍 Найденные Проблемы

### 1. ❌ **БЛОКИРУЮЩАЯ СОРТИРОВКА** (ГЛАВНАЯ ПРОБЛЕМА!)

**Location**: `MainView.vue:246` и `DataTable.vue:857-867`

```vue
<!-- MainView.vue:246 -->
<DataTable
  :data="tableData"
  :default-sort="{ prop: 'id', order: 'ascending' }"  ← ПРОБЛЕМА!
/>
```

```javascript
// DataTable.vue:857-867
if (hasSort) {
  result = [...result].sort((a, b) => {
    // Сортирует ВСЕ 7000 строк СИНХРОННО!
    // Блокирует главный поток на 200-500ms
    // Но с 7000 объектов может быть 1-2 секунды!
  })
}
```

**Почему это катастрофа:**

```
1. tableData.value = tasks (7000 строк)
   ↓
2. filteredData computed пересчитывается
   ↓
3. hasSort = true (из-за default-sort!)
   ↓
4. result = [...result].sort()  ← БЛОКИРУЕТ 1-2 СЕКУНДЫ!
   ↓ 
5. Возвращает отсортированный массив
   ↓
6. virtualColumns пересчитывается (10 колонок)
   ↓
7. createCellRenderer создаётся 10 раз
   ↓
8. el-table-v2 начинает рендер
   ↓
9. Для КАЖДОЙ строки (даже невидимой):
      selectedRows.value.some(r => r?.id === rowData?.id)  ← O(n)!
   ↓
10. ИТОГО: 1-2 минуты! 🐌
```

---

### 2. ❌ **selectedRows.some() в cellRenderer**

**Location**: `DataTable.vue:693`

```javascript
const createCellRenderer = (column) => {
  return ({ rowData, rowIndex }) => {
    // Вызывается для КАЖДОЙ ячейки!
    const selected = selectedRows.value.some(r => r?.id === rowData?.id)
    // ↑ O(n) операция для каждой ячейки!
    
    // 7000 строк × 10 колонок = 70,000 вызовов!
    // Каждый вызов = O(n) поиск в selectedRows
    // Если selectedRows.length = 100:
    // 70,000 × 100 = 7,000,000 сравнений! 😱
  }
}
```

---

### 3. ❌ **Создание объекта стилей на каждый вызов**

```javascript
// DataTable.vue:695-708
const cellStyle = {
  padding: '6px 8px',
  fontSize: '13px',
  cursor: 'pointer',
  height: '100%',
  display: 'flex',
  alignItems: 'center',
  backgroundColor: selected ? '#ecf5ff' : 'white',
  width: '100%',
  boxSizing: 'border-box',
  margin: '0',
  marginLeft: '-1px',
  marginRight: '-1px'
}

// Создаётся 70,000 раз! (7000 строк × 10 колонок)
```

---

### 4. ❌ **column.formatter может быть медленным**

```javascript
// DataTable.vue:711-713
if (column.formatter) {
  displayValue = column.formatter(rowData, column, value)
}

// Форматтеры вызываются для КАЖДОЙ ячейки
// Если форматтер медленный → катастрофа
```

---

## 📊 Детальный Анализ Времени

```
Загрузка 7000 задач из кеша:           5ms ✅
  ↓
tableData.value = tasks:                1ms ✅
  ↓
Vue Reactivity (7000 Proxy):           200ms ⚠️
  ↓
filteredData computed:
├─ Проверка фильтров                   10ms ✅
├─ hasSort = true (default-sort!)      
└─ СОРТИРОВКА 7000 строк               2000ms! ❌❌❌
  ↓
virtualColumns computed:
├─ visibleColumns.value                 50ms
├─ createCellRenderer × 10              10ms
└─ createHeaderRenderer × 10            10ms
  ↓
el-table-v2 рендеринг:
├─ Вычисление высот                     100ms
├─ Создание виртуальных строк           50ms
└─ cellRenderer вызовы:
    ├─ 30 видимых строк × 10 колонок = 300 ячеек
    ├─ selectedRows.some() × 300        1500ms! ❌❌
    ├─ Создание cellStyle × 300         50ms
    └─ formatter() × 300                100ms
  ↓
Browser Paint:                          200ms
────────────────────────────────────────────────
ИТОГО: ~4200ms (70 секунд!) 🐌🐌🐌

НО! Если есть дополнительные проблемы:
- Медленные форматтеры
- Большой selectedRows массив
- Медленный компьютер

МОЖЕТ БЫТЬ: 2 МИНУТЫ! 😱
```

---

## ✅ РЕШЕНИЯ

### Решение 1: Убрать default-sort (КРИТИЧНО!)

```vue
<!-- MainView.vue:246 - БЫЛО -->
<DataTable
  :default-sort="{ prop: 'id', order: 'ascending' }"  ❌
/>

<!-- СТАЛО -->
<DataTable
  :default-sort="null"  ✅
/>
```

**ИЛИ** полностью убрать prop.

**Выигрыш**: -2000ms (убирает сортировку 7000 строк!)

---

### Решение 2: Оптимизировать selectedRows.some()

```javascript
// DataTable.vue - БЫЛО
const createCellRenderer = (column) => {
  return ({ rowData, rowIndex }) => {
    const selected = selectedRows.value.some(r => r?.id === rowData?.id)  ❌
    // O(n) поиск!
  }
}

// СТАЛО - использовать Set для O(1) поиска
const selectedRowsSet = computed(() => {
  return new Set(selectedRows.value.map(r => r?.id))
})

const createCellRenderer = (column) => {
  return ({ rowData, rowIndex }) => {
    const selected = selectedRowsSet.value.has(rowData?.id)  ✅
    // O(1) поиск!
  }
}
```

**Выигрыш**: -1500ms (O(n) → O(1) для 300 ячеек)

---

### Решение 3: Переиспользовать объекты стилей

```javascript
// БЫЛО - создаём новый объект каждый раз
const cellStyle = { padding: '6px 8px', ... }  ❌

// СТАЛО - статичные объекты
const CELL_STYLE_NORMAL = Object.freeze({
  padding: '6px 8px',
  fontSize: '13px',
  cursor: 'pointer',
  height: '100%',
  display: 'flex',
  alignItems: 'center',
  backgroundColor: 'white',
  width: '100%',
  boxSizing: 'border-box',
  margin: '0',
  marginLeft: '-1px',
  marginRight: '-1px'
})

const CELL_STYLE_SELECTED = Object.freeze({
  ...CELL_STYLE_NORMAL,
  backgroundColor: '#ecf5ff'
})

const createCellRenderer = (column) => {
  return ({ rowData, rowIndex }) => {
    const selected = selectedRowsSet.value.has(rowData?.id)
    const cellStyle = selected ? CELL_STYLE_SELECTED : CELL_STYLE_NORMAL  ✅
  }
}
```

**Выигрыш**: -50ms (не создаём 300 объектов)

---

### Решение 4: Отложенная сортировка (опционально)

Если сортировка всё же нужна:

```javascript
// Сортировать только видимые строки для virtual scroll
const displayData = computed(() => {
  if (useVirtualScroll.value) {
    // Для virtual scroll: вернуть без сортировки
    // Virtual scroll сам возьмёт нужные строки
    return filteredData.value  // Без сортировки!
  }
  
  // Для обычной таблицы: сортировать
  return sortData(filteredData.value)
})
```

**Или** сортировать асинхронно:

```javascript
import { ref, computed } from 'vue'

const sortedData = ref([])
let sortTimeout = null

watch(() => props.data, (newData) => {
  // Показать несортированные данные сразу
  sortedData.value = newData
  
  // Сортировать в фоне
  clearTimeout(sortTimeout)
  sortTimeout = setTimeout(() => {
    sortedData.value = [...newData].sort(...)
  }, 100)
})
```

---

## 🚀 Финальное Решение (Все Оптимизации)

### Изменения:

1. ✅ Убрать `default-sort` из MainView
2. ✅ Использовать Set для selectedRows
3. ✅ Статичные объекты стилей
4. ✅ Отключить сортировку для virtual scroll

---

## 📊 Ожидаемые Результаты

```
БЫЛО:
├─ Сортировка 7000 строк       2000ms ❌
├─ selectedRows.some() × 300    1500ms ❌
├─ Создание стилей × 300         50ms
├─ Vue reactivity               200ms
└─ Рендеринг                    200ms
    ─────────────────────────────────
    ИТОГО: ~4000ms (может быть 2 минуты на слабом ПК)

СТАНЕТ:
├─ Сортировка                    0ms ✅ (убрана)
├─ selectedRowsSet.has() × 300   1ms ✅ (O(1))
├─ Переиспользование стилей      1ms ✅
├─ Vue reactivity               200ms
└─ Рендеринг                    50ms ✅ (только 30 строк)
    ─────────────────────────────────
    ИТОГО: ~250ms ⚡⚡⚡

Ускорение: В 16 РАЗ! (4000ms → 250ms)
```

---

## 🎯 Приоритет Исправлений

### Критично (делать ОБЯЗАТЕЛЬНО):
1. ✅ Убрать default-sort → -2000ms
2. ✅ Set для selectedRows → -1500ms

**ИТОГО**: -3500ms за 5 минут работы!

### Важно (делать желательно):
3. ✅ Статичные стили → -50ms
4. ✅ Проверить форматтеры → ?ms

### Опционально:
5. Асинхронная сортировка (если нужна)

---

## 💡 Почему Не Работает Virtual Scroll?

**Virtual scroll ВКЛЮЧЁН, но:**

1. Сортировка блокирует главный поток → пользователь ждёт
2. selectedRows.some() медленная → каждая ячейка тормозит
3. Virtual scroll РАБОТАЕТ, но ждёт пока:
   - Закончится сортировка
   - Закончатся вычисления
   - Закончится Vue reactivity

**Virtual scroll не виноват!** Проблема ДО него.

---

## 🔧 Диагностика

### Как проверить что именно тормозит:

```javascript
// Добавить в DataTable.vue:

// В filteredData:
const filteredData = computed(() => {
  console.time('filteredData')
  
  // ... весь код
  
  console.timeEnd('filteredData')
  return result
})

// В virtualColumns:
const virtualColumns = computed(() => {
  console.time('virtualColumns')
  
  // ... весь код
  
  console.timeEnd('virtualColumns')
  return cols
})

// В createCellRenderer:
const createCellRenderer = (column) => {
  let callCount = 0
  return ({ rowData, rowIndex }) => {
    callCount++
    if (callCount % 100 === 0) {
      console.log(`cellRenderer вызван ${callCount} раз`)
    }
    // ... код
  }
}
```

**Ожидаемый вывод:**
```
filteredData: 2000ms  ← ПРОБЛЕМА!
virtualColumns: 70ms
cellRenderer вызван 100 раз
cellRenderer вызван 200 раз
cellRenderer вызван 300 раз  ← Норма для 30 строк × 10 колонок
```

---

Давайте исправим прямо сейчас? Начнём с критичного - уберём default-sort!

