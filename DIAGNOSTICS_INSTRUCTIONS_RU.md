# 🔍 Инструкция По Диагностике Производительности

## 🎯 Цель

Найти где именно тормозит рендеринг 7000 задач.

---

## 📝 Шаги Диагностики

### Шаг 1: Запустить Приложение

```bash
npm run dev
```

### Шаг 2: Открыть DevTools

1. **F12** или **Ctrl+Shift+I**
2. Перейти на вкладку **Console**
3. Очистить консоль (**Ctrl+L**)

### Шаг 3: Загрузить 7000 Задач

1. Войти в систему
2. Кликнуть на **"Мои задачи"** (или другой вид с 7000 строк)
3. **Смотреть в консоль!**

---

## 📊 Что Вы Должны Увидеть

### Нормальный Вывод (Быстро):

```javascript
🔄 ════════════════════════════════════════════
🔄 Loading data for view: myTasks
⏱️ Cache Load: 5ms        ← Быстро! ✅
📊 Loaded 7000 tasks from cache
⏱️ Set tableData: 1ms     ← Быстро! ✅
⏱️ filteredData computed: 2ms    ← Быстро! ✅
📊 filteredData: 7000 rows, hasSearch=false, hasFilters=false, hasSort=false
⏱️ virtualColumns computed: 50ms ← Нормально ✅
📊 virtualColumns: 10 columns, selectedId=null
🎨 cellRenderer для "id" вызван 100 раз
🎨 cellRenderer для "taskName" вызван 100 раз
🎨 cellRenderer для "id" вызван 200 раз
🎨 cellRenderer для "taskName" вызван 200 раз
🎨 cellRenderer для "id" вызван 300 раз
  ↑ Должно быть ~300 вызовов на колонку (30 строк × 10 колонок)
⏱️ Generate Columns: 1ms  ← Быстро (из кеша)! ✅
✅ Data loaded: 7000 rows
⏱️ TOTAL loadDataForView: 100-300ms  ← ОТЛИЧНО! ⚡
🔄 ════════════════════════════════════════════
```

### Проблемный Вывод (Медленно):

```javascript
🔄 ════════════════════════════════════════════
🔄 Loading data for view: myTasks
⏱️ Cache Load: 5ms        ✅
📊 Loaded 7000 tasks from cache
⏱️ Set tableData: 1ms     ✅
⏱️ filteredData computed: 2500ms  ← ПРОБЛЕМА! ❌❌
📊 filteredData: 7000 rows, hasSearch=false, hasFilters=false, hasSort=TRUE
  ↑ hasSort=TRUE означает что сортировка включена!
⏱️ Sorting: 2000ms       ← ПРОБЛЕМА! ❌❌
⏱️ virtualColumns computed: 5000ms  ← ПРОБЛЕМА! ❌❌
📊 virtualColumns: 10 columns
🎨 cellRenderer для "id" вызван 7000 раз  ← ПРОБЛЕМА! ❌❌
🎨 cellRenderer для "id" вызван 14000 раз
🎨 cellRenderer для "id" вызван 21000 раз
  ↑ Рендерит ВСЕ 7000 строк вместо 30!
⏱️ TOTAL loadDataForView: 120000ms (2 минуты!)  ← КАТАСТРОФА! ❌❌
🔄 ════════════════════════════════════════════
```

---

## 🎯 Анализ Проблем

### Проблема 1: hasSort=true

**Что это значит:**
- Сортировка включена
- Сортирует все 7000 строк
- Блокирует на 2-3 секунды

**Откуда берётся:**
```javascript
// Проверьте в выводе:
hasSort=true  // ← Откуда?

// Возможные причины:
1. currentSort.value установлен
2. props.externalSort передан
3. Сохранён в localStorage
```

**Решение:**
```javascript
// В MainView.vue добавить:
onMounted(() => {
  // Очистить сортировку при монтировании
  if (tableRef.value?.clearSort) {
    tableRef.value.clearSort()
  }
})
```

---

### Проблема 2: cellRenderer вызван >300 раз

**Что это значит:**
- Virtual scroll НЕ работает!
- Рендерятся ВСЕ строки, а не только видимые 30
- Каждая колонка вызывается 7000 раз

**Почему:**
```javascript
// Проверьте:
🎨 cellRenderer вызван 7000 раз   ← Virtual scroll не работает!
🎨 cellRenderer вызван 300 раз    ← Virtual scroll работает! ✅
```

**Причины:**
1. `useVirtualScroll` возвращает `false`
2. Данные передаются неправильно
3. el-table-v2 не монтируется

---

### Проблема 3: virtualColumns computed медленный (>1000ms)

**Что это значит:**
- Пересоздаёт колонки слишком часто
- Много вызовов createCellRenderer
- Проблема с реактивностью

**Решение:**
- Должно быть <100ms
- Если больше - проблема в visibleColumns

---

### Проблема 4: filteredData computed медленный (>500ms)

**Проверьте вывод:**
```javascript
📊 filteredData: 7000 rows, hasSort=TRUE  ← ПРОБЛЕМА!

// Должно быть:
📊 filteredData: 7000 rows, hasSort=FALSE ✅
```

**Если hasSort=true:**
```javascript
// Сортировка работает!
// Проверьте currentSort.value в MainView
// Должен быть: { prop: null, order: null }
```

---

## 🔧 Быстрые Исправления

### Исправление 1: Сбросить Сортировку

```javascript
// В MainView.vue, в handleTreeNodeClick:
const handleTreeNodeClick = (data) => {
  appStore.setCurrentView(data.id)
  selectedItem.value = null
  
  // Очистить сортировку!
  if (tableRef.value?.clearSort) {
    tableRef.value.clearSort()
  }
  
  tableData.value = []
  tableColumns.value = []
  loadDataForView(data.id)
}
```

### Исправление 2: Проверить useVirtualScroll

```javascript
// В DataTable.vue добавить логирование:
const useVirtualScroll = computed(() => {
  const rowCount = props.data?.length || 0
  const shouldUse = rowCount > 100
  console.log(`🖥️ useVirtualScroll: ${shouldUse} (${rowCount} rows)`)
  return shouldUse
})
```

---

## 📋 Чек-Лист Диагностики

После запуска проверьте в консоли:

```
✅ hasSort=false (НЕ true!)
✅ cellRenderer вызван ~300 раз (НЕ 7000!)
✅ useVirtualScroll: true (НЕ false!)
✅ filteredData computed: <50ms (НЕ 2000ms!)
✅ virtualColumns computed: <100ms (НЕ 5000ms!)
✅ TOTAL loadDataForView: <500ms (НЕ 120000ms!)
```

---

## 🚀 После Диагностики

**Скопируйте весь вывод консоли и покажите мне:**
- Я точно скажу где проблема
- Предложу решение
- Исправим за 5 минут

### Важно Показать:

1. Все ⏱️ таймеры
2. Все 📊 логи с данными
3. Особенно:
   - `hasSort=?`
   - `cellRenderer вызван ? раз`
   - `useVirtualScroll: ?`

---

**Запустите приложение, откройте 7000 задач, скопируйте вывод консоли!** 📋


