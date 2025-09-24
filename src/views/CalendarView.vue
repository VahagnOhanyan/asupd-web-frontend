<template>
  <div class="calendar-container">
    <el-card class="calendar-card">
      <template #header>
        <div class="card-header">
          <h2>Календарь</h2>
          <div class="header-actions">
            <el-button @click="showToday">
              Сегодня
            </el-button>
            <el-button @click="addEvent">
              Добавить событие
            </el-button>
          </div>
        </div>
      </template>
      
      <div class="calendar-content">
        <!-- Навигация по месяцам -->
        <div class="calendar-nav">
          <el-button @click="previousMonth">
            <el-icon><ArrowLeft /></el-icon>
          </el-button>
          <h3>{{ currentMonthYear }}</h3>
          <el-button @click="nextMonth">
            <el-icon><ArrowRight /></el-icon>
          </el-button>
        </div>
        
        <!-- Календарная сетка -->
        <div class="calendar-grid">
          <div class="calendar-header">
            <div v-for="day in weekDays" :key="day" class="calendar-day-header">
              {{ day }}
            </div>
          </div>
          
          <div class="calendar-body">
            <div
              v-for="day in calendarDays"
              :key="day.date"
              class="calendar-day"
              :class="{
                'is-today': day.isToday,
                'is-other-month': day.isOtherMonth,
                'has-events': day.events.length > 0
              }"
              @click="selectDay(day)"
            >
              <div class="day-number">{{ day.day }}</div>
              <div class="day-events">
                <div
                  v-for="event in day.events.slice(0, 2)"
                  :key="event.id"
                  class="event-item"
                  :class="event.type"
                  @click.stop="viewEvent(event)"
                >
                  {{ event.title }}
                </div>
                <div
                  v-if="day.events.length > 2"
                  class="more-events"
                  @click.stop="viewAllEvents(day)"
                >
                  +{{ day.events.length - 2 }} еще
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </el-card>
    
    <!-- Диалог добавления/редактирования события -->
    <el-dialog
      v-model="eventDialogVisible"
      :title="isEditing ? 'Редактирование события' : 'Добавление события'"
      width="500px"
    >
      <el-form
        ref="eventFormRef"
        :model="eventForm"
        :rules="eventRules"
        label-width="100px"
      >
        <el-form-item label="Название" prop="title">
          <el-input
            v-model="eventForm.title"
            placeholder="Введите название события"
          />
        </el-form-item>
        
        <el-form-item label="Дата" prop="date">
          <el-date-picker
            v-model="eventForm.date"
            type="date"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="Время начала" prop="startTime">
          <el-time-picker
            v-model="eventForm.startTime"
            format="HH:mm"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="Время окончания" prop="endTime">
          <el-time-picker
            v-model="eventForm.endTime"
            format="HH:mm"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="Тип" prop="type">
          <el-select
            v-model="eventForm.type"
            style="width: 100%"
          >
            <el-option label="Встреча" value="meeting" />
            <el-option label="Задача" value="task" />
            <el-option label="Событие" value="event" />
            <el-option label="Напоминание" value="reminder" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="Описание" prop="description">
          <el-input
            v-model="eventForm.description"
            type="textarea"
            :rows="3"
            placeholder="Введите описание события"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="eventDialogVisible = false">
          Отмена
        </el-button>
        <el-button
          v-if="isEditing"
          type="danger"
          @click="deleteEvent"
        >
          Удалить
        </el-button>
        <el-button type="primary" @click="saveEvent">
          {{ isEditing ? 'Сохранить' : 'Добавить' }}
        </el-button>
      </template>
    </el-dialog>
    
    <!-- Диалог просмотра событий дня -->
    <el-dialog
      v-model="dayEventsDialogVisible"
      title="События дня"
      width="600px"
    >
      <div v-if="selectedDayEvents.length === 0" class="no-events">
        На этот день событий не запланировано
      </div>
      <div v-else class="day-events-list">
        <div
          v-for="event in selectedDayEvents"
          :key="event.id"
          class="event-card"
          :class="event.type"
          @click="editEvent(event)"
        >
          <div class="event-time">
            {{ formatTime(event.startTime) }} - {{ formatTime(event.endTime) }}
          </div>
          <div class="event-title">{{ event.title }}</div>
          <div v-if="event.description" class="event-description">
            {{ event.description }}
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { ArrowLeft, ArrowRight } from '@element-plus/icons-vue'

// Refs
const eventFormRef = ref()
const eventDialogVisible = ref(false)
const dayEventsDialogVisible = ref(false)
const isEditing = ref(false)
const currentDate = ref(new Date())
const selectedDayEvents = ref([])

// Data
const events = ref([
  {
    id: 1,
    title: 'Планирование проекта',
    date: '2024-01-15',
    startTime: '09:00',
    endTime: '10:00',
    type: 'meeting',
    description: 'Еженедельное планирование'
  },
  {
    id: 2,
    title: 'Код-ревью',
    date: '2024-01-15',
    startTime: '14:00',
    endTime: '15:00',
    type: 'task',
    description: 'Проверка кода модуля авторизации'
  },
  {
    id: 3,
    title: 'Встреча с клиентом',
    date: '2024-01-16',
    startTime: '11:00',
    endTime: '12:00',
    type: 'meeting',
    description: 'Обсуждение требований'
  }
])

const eventForm = reactive({
  id: null,
  title: '',
  date: null,
  startTime: null,
  endTime: null,
  type: 'event',
  description: ''
})

const eventRules = {
  title: [
    { required: true, message: 'Введите название события', trigger: 'blur' }
  ],
  date: [
    { required: true, message: 'Выберите дату', trigger: 'change' }
  ],
  startTime: [
    { required: true, message: 'Выберите время начала', trigger: 'change' }
  ],
  endTime: [
    { required: true, message: 'Выберите время окончания', trigger: 'change' }
  ],
  type: [
    { required: true, message: 'Выберите тип события', trigger: 'change' }
  ]
}

// Computed
const currentMonthYear = computed(() => {
  return currentDate.value.toLocaleDateString('ru-RU', {
    year: 'numeric',
    month: 'long'
  })
})

const weekDays = ['Пн', 'Вт', 'Ср', 'Чт', 'Пт', 'Сб', 'Вс']

const calendarDays = computed(() => {
  const year = currentDate.value.getFullYear()
  const month = currentDate.value.getMonth()
  
  const firstDay = new Date(year, month, 1)
  const lastDay = new Date(year, month + 1, 0)
  const startDate = new Date(firstDay)
  startDate.setDate(startDate.getDate() - (firstDay.getDay() + 6) % 7)
  
  const days = []
  const today = new Date()
  
  for (let i = 0; i < 42; i++) {
    const date = new Date(startDate)
    date.setDate(startDate.getDate() + i)
    
    const dayEvents = events.value.filter(event => {
      const eventDate = new Date(event.date)
      return eventDate.toDateString() === date.toDateString()
    })
    
    days.push({
      date: date.toISOString().split('T')[0],
      day: date.getDate(),
      isToday: date.toDateString() === today.toDateString(),
      isOtherMonth: date.getMonth() !== month,
      events: dayEvents
    })
  }
  
  return days
})

// Methods
const previousMonth = () => {
  currentDate.value = new Date(currentDate.value.getFullYear(), currentDate.value.getMonth() - 1)
}

const nextMonth = () => {
  currentDate.value = new Date(currentDate.value.getFullYear(), currentDate.value.getMonth() + 1)
}

const showToday = () => {
  currentDate.value = new Date()
}

const selectDay = (day) => {
  selectedDayEvents.value = day.events
  dayEventsDialogVisible.value = true
}

const addEvent = () => {
  isEditing.value = false
  Object.assign(eventForm, {
    id: null,
    title: '',
    date: null,
    startTime: null,
    endTime: null,
    type: 'event',
    description: ''
  })
  eventDialogVisible.value = true
}

const editEvent = (event) => {
  isEditing.value = true
  Object.assign(eventForm, event)
  eventDialogVisible.value = true
  dayEventsDialogVisible.value = false
}

const viewEvent = (event) => {
  editEvent(event)
}

const viewAllEvents = (day) => {
  selectDay(day)
}

const saveEvent = async () => {
  if (!eventFormRef.value) return
  
  try {
    await eventFormRef.value.validate()
    
    if (isEditing.value) {
      // Update existing event
      const index = events.value.findIndex(e => e.id === eventForm.id)
      if (index !== -1) {
        events.value[index] = { ...eventForm }
      }
      ElMessage.success('Событие обновлено')
    } else {
      // Add new event
      const newEvent = {
        ...eventForm,
        id: Date.now()
      }
      events.value.push(newEvent)
      ElMessage.success('Событие добавлено')
    }
    
    eventDialogVisible.value = false
  } catch (error) {
    console.error('Validation error:', error)
  }
}

const deleteEvent = () => {
  const index = events.value.findIndex(e => e.id === eventForm.id)
  if (index !== -1) {
    events.value.splice(index, 1)
    ElMessage.success('Событие удалено')
    eventDialogVisible.value = false
  }
}

const formatTime = (time) => {
  if (!time) return ''
  return time.toString().substring(0, 5)
}

onMounted(() => {
  // Initialize calendar
})
</script>

<style scoped>
.calendar-container {
  padding: 20px;
}

.calendar-card {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h2 {
  margin: 0;
  color: #2c3e50;
}

.header-actions {
  display: flex;
  gap: 8px;
}

.calendar-nav {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 0 20px;
}

.calendar-nav h3 {
  margin: 0;
  color: #2c3e50;
}

.calendar-grid {
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  overflow: hidden;
}

.calendar-header {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  background: #fafafa;
}

.calendar-day-header {
  padding: 12px;
  text-align: center;
  font-weight: 600;
  color: #606266;
  border-right: 1px solid #e4e7ed;
}

.calendar-day-header:last-child {
  border-right: none;
}

.calendar-body {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
}

.calendar-day {
  min-height: 100px;
  padding: 8px;
  border-right: 1px solid #e4e7ed;
  border-bottom: 1px solid #e4e7ed;
  cursor: pointer;
  transition: background-color 0.2s;
}

.calendar-day:hover {
  background-color: #f5f7fa;
}

.calendar-day.is-today {
  background-color: #e6f7ff;
}

.calendar-day.is-other-month {
  color: #c0c4cc;
  background-color: #fafafa;
}

.calendar-day.has-events {
  background-color: #f0f9ff;
}

.day-number {
  font-weight: 600;
  margin-bottom: 4px;
}

.day-events {
  font-size: 12px;
}

.event-item {
  padding: 2px 4px;
  margin-bottom: 2px;
  border-radius: 2px;
  color: white;
  cursor: pointer;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.event-item.meeting {
  background-color: #409eff;
}

.event-item.task {
  background-color: #67c23a;
}

.event-item.event {
  background-color: #e6a23c;
}

.event-item.reminder {
  background-color: #f56c6c;
}

.more-events {
  color: #909399;
  font-style: italic;
  cursor: pointer;
}

.more-events:hover {
  color: #606266;
}

.no-events {
  text-align: center;
  color: #909399;
  padding: 40px;
}

.day-events-list {
  max-height: 400px;
  overflow-y: auto;
}

.event-card {
  padding: 12px;
  margin-bottom: 8px;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.2s;
}

.event-card:hover {
  background-color: #f5f7fa;
}

.event-card.meeting {
  border-left: 4px solid #409eff;
}

.event-card.task {
  border-left: 4px solid #67c23a;
}

.event-card.event {
  border-left: 4px solid #e6a23c;
}

.event-card.reminder {
  border-left: 4px solid #f56c6c;
}

.event-time {
  font-size: 12px;
  color: #909399;
  margin-bottom: 4px;
}

.event-title {
  font-weight: 600;
  margin-bottom: 4px;
}

.event-description {
  font-size: 12px;
  color: #606266;
}
</style>
