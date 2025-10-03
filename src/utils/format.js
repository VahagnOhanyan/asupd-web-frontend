/**
 * Утилиты для форматирования данных
 */

/**
 * Форматирует число с разделителями тысяч
 * @param {number} value - Число для форматирования
 * @param {string} locale - Локаль (по умолчанию 'ru-RU')
 * @returns {string} Отформатированное число
 */
export function formatNumber(value, locale = 'ru-RU') {
  if (value === null || value === undefined || isNaN(value)) return '0'
  return new Intl.NumberFormat(locale).format(value)
}

/**
 * Форматирует валюту
 * @param {number} value - Сумма
 * @param {string} currency - Валюта (по умолчанию 'RUB')
 * @param {string} locale - Локаль (по умолчанию 'ru-RU')
 * @returns {string} Отформатированная валюта
 */
export function formatCurrency(value, currency = 'RUB', locale = 'ru-RU') {
  if (value === null || value === undefined || isNaN(value)) return '0 ₽'
  return new Intl.NumberFormat(locale, {
    style: 'currency',
    currency: currency
  }).format(value)
}

/**
 * Форматирует процент
 * @param {number} value - Значение (0-100)
 * @param {number} decimals - Количество знаков после запятой (по умолчанию 1)
 * @returns {string} Отформатированный процент
 */
export function formatPercent(value, decimals = 1) {
  if (value === null || value === undefined || isNaN(value)) return '0%'
  return `${Number(value).toFixed(decimals)}%`
}

/**
 * Форматирует размер файла
 * @param {number} bytes - Размер в байтах
 * @param {number} decimals - Количество знаков после запятой (по умолчанию 2)
 * @returns {string} Отформатированный размер
 */
export function formatFileSize(bytes, decimals = 2) {
  if (bytes === 0) return '0 Bytes'
  
  const k = 1024
  const dm = decimals < 0 ? 0 : decimals
  const sizes = ['Bytes', 'KB', 'MB', 'GB', 'TB', 'PB', 'EB', 'ZB', 'YB']
  
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  
  return parseFloat((bytes / Math.pow(k, i)).toFixed(dm)) + ' ' + sizes[i]
}

/**
 * Форматирует время в читаемом виде
 * @param {number} seconds - Время в секундах
 * @returns {string} Отформатированное время
 */
export function formatDuration(seconds) {
  if (seconds < 60) return `${Math.floor(seconds)} сек.`
  
  const minutes = Math.floor(seconds / 60)
  if (minutes < 60) return `${minutes} мин.`
  
  const hours = Math.floor(minutes / 60)
  const remainingMinutes = minutes % 60
  
  if (hours < 24) {
    return remainingMinutes > 0 ? `${hours} ч. ${remainingMinutes} мин.` : `${hours} ч.`
  }
  
  const days = Math.floor(hours / 24)
  const remainingHours = hours % 24
  
  return remainingHours > 0 ? `${days} дн. ${remainingHours} ч.` : `${days} дн.`
}

/**
 * Форматирует телефонный номер
 * @param {string} phone - Номер телефона
 * @returns {string} Отформатированный номер
 */
export function formatPhone(phone) {
  if (!phone) return ''
  
  // Удаляем все нецифровые символы
  const cleaned = phone.replace(/\D/g, '')
  
  // Форматируем в зависимости от длины
  if (cleaned.length === 11 && cleaned.startsWith('7')) {
    return `+7 (${cleaned.slice(1, 4)}) ${cleaned.slice(4, 7)}-${cleaned.slice(7, 9)}-${cleaned.slice(9)}`
  } else if (cleaned.length === 10) {
    return `+7 (${cleaned.slice(0, 3)}) ${cleaned.slice(3, 6)}-${cleaned.slice(6, 8)}-${cleaned.slice(8)}`
  }
  
  return phone
}

/**
 * Форматирует ФИО
 * @param {string} lastName - Фамилия
 * @param {string} firstName - Имя
 * @param {string} middleName - Отчество
 * @returns {string} Отформатированное ФИО
 */
export function formatFullName(lastName, firstName, middleName) {
  const parts = [lastName, firstName, middleName].filter(Boolean)
  return parts.join(' ')
}

/**
 * Форматирует инициалы
 * @param {string} lastName - Фамилия
 * @param {string} firstName - Имя
 * @param {string} middleName - Отчество
 * @returns {string} Инициалы
 */
export function formatInitials(lastName, firstName, middleName) {
  const parts = []
  
  if (lastName) parts.push(lastName)
  if (firstName) parts.push(`${firstName.charAt(0)}.`)
  if (middleName) parts.push(`${middleName.charAt(0)}.`)
  
  return parts.join(' ')
}

/**
 * Сокращает текст до указанной длины
 * @param {string} text - Исходный текст
 * @param {number} maxLength - Максимальная длина
 * @param {string} suffix - Суффикс для сокращенного текста (по умолчанию '...')
 * @returns {string} Сокращенный текст
 */
export function truncateText(text, maxLength, suffix = '...') {
  if (!text || text.length <= maxLength) return text
  return text.substring(0, maxLength - suffix.length) + suffix
}

// Constant maps - defined once, reused (huge performance improvement)
const STATUS_MAP = Object.freeze({
  active: Object.freeze({ text: 'Активный', color: 'success' }),
  inactive: Object.freeze({ text: 'Неактивный', color: 'info' }),
  pending: Object.freeze({ text: 'В ожидании', color: 'warning' }),
  completed: Object.freeze({ text: 'Завершен', color: 'success' }),
  cancelled: Object.freeze({ text: 'Отменен', color: 'danger' }),
  in_progress: Object.freeze({ text: 'В работе', color: 'primary' }),
  approved: Object.freeze({ text: 'Утвержден', color: 'success' }),
  rejected: Object.freeze({ text: 'Отклонен', color: 'danger' })
})

const PRIORITY_MAP = Object.freeze({
  low: Object.freeze({ text: 'Низкий', color: 'info' }),
  medium: Object.freeze({ text: 'Средний', color: 'warning' }),
  high: Object.freeze({ text: 'Высокий', color: 'danger' }),
  critical: Object.freeze({ text: 'Критический', color: 'danger' })
})

const ROLE_MAP = Object.freeze({
  admin: 'Администратор',
  manager: 'Менеджер',
  user: 'Пользователь',
  guest: 'Гость'
})

/**
 * Форматирует статус
 * @param {string} status - Статус
 * @returns {object} Объект с текстом и цветом статуса
 */
export function formatStatus(status) {
  return STATUS_MAP[status] || { text: status, color: 'info' }
}

/**
 * Форматирует приоритет
 * @param {string} priority - Приоритет
 * @returns {object} Объект с текстом и цветом приоритета
 */
export function formatPriority(priority) {
  return PRIORITY_MAP[priority] || { text: priority, color: 'info' }
}

/**
 * Форматирует роль пользователя
 * @param {string} role - Роль
 * @returns {string} Отформатированная роль
 */
export function formatRole(role) {
  return ROLE_MAP[role] || role
}

/**
 * Форматирует пол
 * @param {string} gender - Пол
 * @returns {string} Отформатированный пол
 */
export function formatGender(gender) {
  const genderMap = {
    male: 'Мужской',
    female: 'Женский',
    other: 'Другой'
  }
  
  return genderMap[gender] || gender
}

/**
 * Форматирует возраст
 * @param {Date|string} birthDate - Дата рождения
 * @returns {number} Возраст в годах
 */
export function formatAge(birthDate) {
  if (!birthDate) return 0
  
  const today = new Date()
  const birth = new Date(birthDate)
  let age = today.getFullYear() - birth.getFullYear()
  const monthDiff = today.getMonth() - birth.getMonth()
  
  if (monthDiff < 0 || (monthDiff === 0 && today.getDate() < birth.getDate())) {
    age--
  }
  
  return age
}

/**
 * Форматирует массив в строку
 * @param {Array} array - Массив
 * @param {string} separator - Разделитель (по умолчанию ', ')
 * @param {number} maxItems - Максимальное количество элементов (по умолчанию 5)
 * @returns {string} Отформатированная строка
 */
export function formatArray(array, separator = ', ', maxItems = 5) {
  if (!Array.isArray(array) || array.length === 0) return ''
  
  if (array.length <= maxItems) {
    return array.join(separator)
  }
  
  const visibleItems = array.slice(0, maxItems)
  const remainingCount = array.length - maxItems
  
  return `${visibleItems.join(separator)} и еще ${remainingCount}`
}

/**
 * Форматирует JSON в читаемый вид
 * @param {any} data - Данные для форматирования
 * @param {number} indent - Отступ (по умолчанию 2)
 * @returns {string} Отформатированный JSON
 */
export function formatJSON(data, indent = 2) {
  try {
    return JSON.stringify(data, null, indent)
  } catch (error) {
    return String(data)
  }
}

/**
 * Форматирует URL
 * @param {string} url - URL
 * @returns {string} Отформатированный URL
 */
export function formatURL(url) {
  if (!url) return ''
  
  // Добавляем протокол, если его нет
  if (!url.startsWith('http://') && !url.startsWith('https://')) {
    return `https://${url}`
  }
  
  return url
}

/**
 * Форматирует email
 * @param {string} email - Email
 * @returns {string} Отформатированный email
 */
export function formatEmail(email) {
  if (!email) return ''
  
  // Проверяем валидность email
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
  if (!emailRegex.test(email)) return email
  
  return email.toLowerCase()
}
