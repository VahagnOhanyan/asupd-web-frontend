/**
 * Константы приложения
 */

// Статусы задач
export const TASK_STATUS = {
  PENDING: 'pending',
  IN_PROGRESS: 'in_progress',
  REVIEW: 'review',
  COMPLETED: 'completed',
  APPROVED: 'approved',
  CANCELLED: 'cancelled',
  // Backend statuses (English)
  IN_WORK: 'in_work',
  DONE: 'done',
  REVIEWED: 'reviewed'
}

export const TASK_STATUS_LABELS = {
  [TASK_STATUS.PENDING]: 'В ожидании',
  [TASK_STATUS.IN_PROGRESS]: 'В работе',
  [TASK_STATUS.REVIEW]: 'На проверке',
  [TASK_STATUS.COMPLETED]: 'Выполнено',
  [TASK_STATUS.APPROVED]: 'Утверждено',
  [TASK_STATUS.CANCELLED]: 'Отменено'
}

// Приоритеты задач
export const TASK_PRIORITY = {
  LOW: 'low',
  MEDIUM: 'medium',
  HIGH: 'high',
  CRITICAL: 'critical'
}

export const TASK_PRIORITY_LABELS = {
  [TASK_PRIORITY.LOW]: 'Низкий',
  [TASK_PRIORITY.MEDIUM]: 'Средний',
  [TASK_PRIORITY.HIGH]: 'Высокий',
  [TASK_PRIORITY.CRITICAL]: 'Критический'
}

// Роли пользователей
export const USER_ROLES = {
  ADMIN: 'admin',
  MANAGER: 'manager',
  USER: 'user',
  GUEST: 'guest'
}

export const USER_ROLE_LABELS = {
  [USER_ROLES.ADMIN]: 'Администратор',
  [USER_ROLES.MANAGER]: 'Менеджер',
  [USER_ROLES.USER]: 'Пользователь',
  [USER_ROLES.GUEST]: 'Гость'
}

// Статусы пользователей
export const USER_STATUS = {
  ACTIVE: 'active',
  INACTIVE: 'inactive',
  BLOCKED: 'blocked',
  PENDING: 'pending'
}

export const USER_STATUS_LABELS = {
  [USER_STATUS.ACTIVE]: 'Активный',
  [USER_STATUS.INACTIVE]: 'Неактивный',
  [USER_STATUS.BLOCKED]: 'Заблокирован',
  [USER_STATUS.PENDING]: 'В ожидании'
}

// Статусы проектов
export const PROJECT_STATUS = {
  PLANNING: 'planning',
  IN_PROGRESS: 'in_progress',
  ON_HOLD: 'on_hold',
  COMPLETED: 'completed',
  CANCELLED: 'cancelled'
}

export const PROJECT_STATUS_LABELS = {
  [PROJECT_STATUS.PLANNING]: 'Планирование',
  [PROJECT_STATUS.IN_PROGRESS]: 'В работе',
  [PROJECT_STATUS.ON_HOLD]: 'Приостановлен',
  [PROJECT_STATUS.COMPLETED]: 'Завершен',
  [PROJECT_STATUS.CANCELLED]: 'Отменен'
}

// Статусы контрактов
export const CONTRACT_STATUS = {
  DRAFT: 'draft',
  ACTIVE: 'active',
  EXPIRED: 'expired',
  TERMINATED: 'terminated'
}

export const CONTRACT_STATUS_LABELS = {
  [CONTRACT_STATUS.DRAFT]: 'Черновик',
  [CONTRACT_STATUS.ACTIVE]: 'Активный',
  [CONTRACT_STATUS.EXPIRED]: 'Истек',
  [CONTRACT_STATUS.TERMINATED]: 'Расторгнут'
}

// Единицы измерения
export const UNITS_OF_MEASURE = {
  HOURS: 'hours',
  DAYS: 'days',
  PIECES: 'pieces',
  METERS: 'meters',
  SQUARE_METERS: 'square_meters',
  CUBIC_METERS: 'cubic_meters'
}

export const UNITS_OF_MEASURE_LABELS = {
  [UNITS_OF_MEASURE.HOURS]: 'Часы',
  [UNITS_OF_MEASURE.DAYS]: 'Дни',
  [UNITS_OF_MEASURE.PIECES]: 'Штуки',
  [UNITS_OF_MEASURE.METERS]: 'Метры',
  [UNITS_OF_MEASURE.SQUARE_METERS]: 'Квадратные метры',
  [UNITS_OF_MEASURE.CUBIC_METERS]: 'Кубические метры'
}

// Типы событий календаря
export const CALENDAR_EVENT_TYPES = {
  MEETING: 'meeting',
  TASK: 'task',
  EVENT: 'event',
  REMINDER: 'reminder',
  DEADLINE: 'deadline'
}

export const CALENDAR_EVENT_TYPE_LABELS = {
  [CALENDAR_EVENT_TYPES.MEETING]: 'Встреча',
  [CALENDAR_EVENT_TYPES.TASK]: 'Задача',
  [CALENDAR_EVENT_TYPES.EVENT]: 'Событие',
  [CALENDAR_EVENT_TYPES.REMINDER]: 'Напоминание',
  [CALENDAR_EVENT_TYPES.DEADLINE]: 'Дедлайн'
}

// Типы отчетов
export const REPORT_TYPES = {
  PERIOD: 'period',
  RESOURCE: 'resource',
  EFFICIENCY: 'efficiency',
  ASUPD1C: 'asupd1c'
}

export const REPORT_TYPE_LABELS = {
  [REPORT_TYPES.PERIOD]: 'Отчет по проекту',
  [REPORT_TYPES.RESOURCE]: 'Ресурсный отчет',
  [REPORT_TYPES.EFFICIENCY]: 'Эффективность сотрудников',
  [REPORT_TYPES.ASUPD1C]: 'Отчёт табелей АСУ ПД vs 1С'
}

// Размеры страниц для пагинации
export const PAGE_SIZES = [10, 20, 50, 100]

// Максимальные размеры файлов
export const MAX_FILE_SIZES = {
  IMAGE: 5 * 1024 * 1024, // 5MB
  DOCUMENT: 10 * 1024 * 1024, // 10MB
  EXCEL: 20 * 1024 * 1024 // 20MB
}

// Разрешенные типы файлов
export const ALLOWED_FILE_TYPES = {
  IMAGE: ['image/jpeg', 'image/png', 'image/gif', 'image/webp'],
  DOCUMENT: ['application/pdf', 'application/msword', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document'],
  EXCEL: ['application/vnd.ms-excel', 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet']
}

// Цвета для статусов
export const STATUS_COLORS = {
  success: '#67c23a',
  warning: '#e6a23c',
  danger: '#f56c6c',
  info: '#909399',
  primary: '#409eff'
}

// Цвета для приоритетов
export const PRIORITY_COLORS = {
  [TASK_PRIORITY.LOW]: STATUS_COLORS.info,
  [TASK_PRIORITY.MEDIUM]: STATUS_COLORS.warning,
  [TASK_PRIORITY.HIGH]: STATUS_COLORS.primary,
  [TASK_PRIORITY.CRITICAL]: STATUS_COLORS.danger
}

// Цвета для статусов задач
export const TASK_STATUS_COLORS = {
  [TASK_STATUS.PENDING]: STATUS_COLORS.info,
  [TASK_STATUS.IN_PROGRESS]: STATUS_COLORS.primary,
  [TASK_STATUS.REVIEW]: STATUS_COLORS.warning,
  [TASK_STATUS.COMPLETED]: STATUS_COLORS.success,
  [TASK_STATUS.APPROVED]: STATUS_COLORS.success,
  [TASK_STATUS.CANCELLED]: STATUS_COLORS.danger
}

// Цвета для статусов пользователей
export const USER_STATUS_COLORS = {
  [USER_STATUS.ACTIVE]: STATUS_COLORS.success,
  [USER_STATUS.INACTIVE]: STATUS_COLORS.info,
  [USER_STATUS.BLOCKED]: STATUS_COLORS.danger,
  [USER_STATUS.PENDING]: STATUS_COLORS.warning
}

// Цвета для типов событий календаря
export const CALENDAR_EVENT_COLORS = {
  [CALENDAR_EVENT_TYPES.MEETING]: '#409eff',
  [CALENDAR_EVENT_TYPES.TASK]: '#67c23a',
  [CALENDAR_EVENT_TYPES.EVENT]: '#e6a23c',
  [CALENDAR_EVENT_TYPES.REMINDER]: '#f56c6c',
  [CALENDAR_EVENT_TYPES.DEADLINE]: '#909399'
}

// Настройки таблиц
export const TABLE_CONFIG = {
  DEFAULT_PAGE_SIZE: 10,
  MAX_PAGE_SIZE: 100,
  DEFAULT_SORT_ORDER: 'asc'
}

// Настройки форм
export const FORM_CONFIG = {
  DEBOUNCE_DELAY: 300,
  VALIDATION_DELAY: 500
}

// Настройки API
export const API_CONFIG = {
  TIMEOUT: 10000,
  RETRY_ATTEMPTS: 3,
  RETRY_DELAY: 1000
}

// Настройки уведомлений
export const NOTIFICATION_CONFIG = {
  DURATION: 3000,
  MAX_NOTIFICATIONS: 5
}

// Настройки календаря
export const CALENDAR_CONFIG = {
  FIRST_DAY_OF_WEEK: 1, // Понедельник
  WORK_DAYS: [1, 2, 3, 4, 5], // Пн-Пт
  WORK_HOURS: {
    start: 9,
    end: 18
  }
}

// Настройки экспорта
export const EXPORT_CONFIG = {
  EXCEL_MAX_ROWS: 10000,
  CSV_DELIMITER: ',',
  DATE_FORMAT: 'DD.MM.YYYY'
}

// Сообщения об ошибках
export const ERROR_MESSAGES = {
  NETWORK_ERROR: 'Ошибка сети. Проверьте подключение к интернету.',
  SERVER_ERROR: 'Ошибка сервера. Попробуйте позже.',
  VALIDATION_ERROR: 'Ошибка валидации данных.',
  AUTH_ERROR: 'Ошибка авторизации. Войдите в систему заново.',
  PERMISSION_ERROR: 'Недостаточно прав для выполнения операции.',
  NOT_FOUND: 'Запрашиваемый ресурс не найден.',
  UNKNOWN_ERROR: 'Произошла неизвестная ошибка.'
}

// Сообщения об успехе
export const SUCCESS_MESSAGES = {
  SAVED: 'Данные успешно сохранены',
  DELETED: 'Данные успешно удалены',
  UPDATED: 'Данные успешно обновлены',
  CREATED: 'Данные успешно созданы',
  EXPORTED: 'Данные успешно экспортированы',
  IMPORTED: 'Данные успешно импортированы'
}

// Настройки поиска
export const SEARCH_CONFIG = {
  MIN_QUERY_LENGTH: 2,
  DEBOUNCE_DELAY: 300,
  MAX_RESULTS: 50
}

// Настройки фильтров
export const FILTER_CONFIG = {
  MAX_SELECTED_ITEMS: 10,
  CLEAR_ALL_CONFIRMATION: true
}

// Настройки загрузки файлов
export const UPLOAD_CONFIG = {
  MAX_FILES: 10,
  CHUNK_SIZE: 1024 * 1024, // 1MB
  RETRY_ATTEMPTS: 3
}

// Status mapping between frontend and backend
export const STATUS_MAPPING = {
  // Frontend to Backend (English)
  [TASK_STATUS.PENDING]: TASK_STATUS.PENDING,
  [TASK_STATUS.IN_PROGRESS]: TASK_STATUS.IN_WORK,
  [TASK_STATUS.REVIEW]: TASK_STATUS.REVIEWED,
  [TASK_STATUS.COMPLETED]: TASK_STATUS.DONE,
  [TASK_STATUS.APPROVED]: TASK_STATUS.APPROVED,
  [TASK_STATUS.CANCELLED]: TASK_STATUS.CANCELLED,
  
  // Backend to Frontend
  [TASK_STATUS.IN_WORK]: TASK_STATUS.IN_PROGRESS,
  [TASK_STATUS.DONE]: TASK_STATUS.COMPLETED,
  [TASK_STATUS.REVIEWED]: TASK_STATUS.REVIEW
}

// Status mapping functions
export const mapStatusToBackend = (frontendStatus) => {
  return STATUS_MAPPING[frontendStatus] || frontendStatus
}

export const mapStatusFromBackend = (backendStatus) => {
  const mapping = Object.entries(STATUS_MAPPING).find(([_, backend]) => backend === backendStatus)
  return mapping ? mapping[0] : backendStatus
}

// Valid backend statuses for API calls
export const VALID_BACKEND_STATUSES = [
  TASK_STATUS.PENDING,
  TASK_STATUS.IN_WORK,
  TASK_STATUS.DONE,
  TASK_STATUS.REVIEWED,
  TASK_STATUS.APPROVED
]

// Pagination configuration
export const PAGINATION_CONFIG = {
  DEFAULT_PAGE_SIZE: 20,
  PAGE_SIZES: [10, 20, 50, 100],
  DEFAULT_SORT: 'taskName',
  DEFAULT_DIRECTION: 'asc',
  LAYOUT: 'total, sizes, prev, pager, next, jumper'
}

// Supported sort fields for tasks API
export const TASK_SORT_FIELDS = {
  TASK_NAME: 'taskName',
  START_DATE: 'startDate', 
  END_DATE: 'endDate',
  STATUS_NAME: 'statusName',
  CUSTOMER_NAME: 'customerName',
  PROJECT_NAME: 'projectName'
}

// Sort directions
export const SORT_DIRECTIONS = {
  ASC: 'asc',
  DESC: 'desc'
}
