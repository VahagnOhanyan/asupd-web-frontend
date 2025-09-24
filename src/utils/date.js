/**
 * Утилиты для работы с датами
 */

/**
 * Форматирует дату в указанный формат
 * @param {Date|string} date - Дата для форматирования
 * @param {string} format - Формат даты (по умолчанию 'DD.MM.YYYY')
 * @returns {string} Отформатированная дата
 */
export function formatDate(date, format = 'DD.MM.YYYY') {
  if (!date) return ''
  
  const d = new Date(date)
  if (isNaN(d.getTime())) return ''
  
  const day = String(d.getDate()).padStart(2, '0')
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const year = d.getFullYear()
  const hours = String(d.getHours()).padStart(2, '0')
  const minutes = String(d.getMinutes()).padStart(2, '0')
  const seconds = String(d.getSeconds()).padStart(2, '0')
  
  return format
    .replace('DD', day)
    .replace('MM', month)
    .replace('YYYY', year)
    .replace('HH', hours)
    .replace('mm', minutes)
    .replace('ss', seconds)
}

/**
 * Форматирует время
 * @param {Date|string} date - Дата/время для форматирования
 * @param {string} format - Формат времени (по умолчанию 'HH:mm')
 * @returns {string} Отформатированное время
 */
export function formatTime(date, format = 'HH:mm') {
  if (!date) return ''
  
  const d = new Date(date)
  if (isNaN(d.getTime())) return ''
  
  const hours = String(d.getHours()).padStart(2, '0')
  const minutes = String(d.getMinutes()).padStart(2, '0')
  const seconds = String(d.getSeconds()).padStart(2, '0')
  
  return format
    .replace('HH', hours)
    .replace('mm', minutes)
    .replace('ss', seconds)
}

/**
 * Получает начало дня
 * @param {Date|string} date - Дата
 * @returns {Date} Начало дня
 */
export function startOfDay(date) {
  const d = new Date(date)
  d.setHours(0, 0, 0, 0)
  return d
}

/**
 * Получает конец дня
 * @param {Date|string} date - Дата
 * @returns {Date} Конец дня
 */
export function endOfDay(date) {
  const d = new Date(date)
  d.setHours(23, 59, 59, 999)
  return d
}

/**
 * Получает начало месяца
 * @param {Date|string} date - Дата
 * @returns {Date} Начало месяца
 */
export function startOfMonth(date) {
  const d = new Date(date)
  d.setDate(1)
  d.setHours(0, 0, 0, 0)
  return d
}

/**
 * Получает конец месяца
 * @param {Date|string} date - Дата
 * @returns {Date} Конец месяца
 */
export function endOfMonth(date) {
  const d = new Date(date)
  d.setMonth(d.getMonth() + 1, 0)
  d.setHours(23, 59, 59, 999)
  return d
}

/**
 * Добавляет дни к дате
 * @param {Date|string} date - Исходная дата
 * @param {number} days - Количество дней для добавления
 * @returns {Date} Новая дата
 */
export function addDays(date, days) {
  const d = new Date(date)
  d.setDate(d.getDate() + days)
  return d
}

/**
 * Добавляет месяцы к дате
 * @param {Date|string} date - Исходная дата
 * @param {number} months - Количество месяцев для добавления
 * @returns {Date} Новая дата
 */
export function addMonths(date, months) {
  const d = new Date(date)
  d.setMonth(d.getMonth() + months)
  return d
}

/**
 * Добавляет годы к дате
 * @param {Date|string} date - Исходная дата
 * @param {number} years - Количество лет для добавления
 * @returns {Date} Новая дата
 */
export function addYears(date, years) {
  const d = new Date(date)
  d.setFullYear(d.getFullYear() + years)
  return d
}

/**
 * Вычисляет разность в днях между двумя датами
 * @param {Date|string} date1 - Первая дата
 * @param {Date|string} date2 - Вторая дата
 * @returns {number} Разность в днях
 */
export function diffInDays(date1, date2) {
  const d1 = new Date(date1)
  const d2 = new Date(date2)
  const diffTime = Math.abs(d2 - d1)
  return Math.ceil(diffTime / (1000 * 60 * 60 * 24))
}

/**
 * Проверяет, является ли дата сегодняшней
 * @param {Date|string} date - Дата для проверки
 * @returns {boolean} true, если дата сегодняшняя
 */
export function isToday(date) {
  const d = new Date(date)
  const today = new Date()
  return d.toDateString() === today.toDateString()
}

/**
 * Проверяет, является ли дата вчерашней
 * @param {Date|string} date - Дата для проверки
 * @returns {boolean} true, если дата вчерашняя
 */
export function isYesterday(date) {
  const d = new Date(date)
  const yesterday = addDays(new Date(), -1)
  return d.toDateString() === yesterday.toDateString()
}

/**
 * Проверяет, является ли дата завтрашней
 * @param {Date|string} date - Дата для проверки
 * @returns {boolean} true, если дата завтрашняя
 */
export function isTomorrow(date) {
  const d = new Date(date)
  const tomorrow = addDays(new Date(), 1)
  return d.toDateString() === tomorrow.toDateString()
}

/**
 * Получает относительное время (например, "2 дня назад")
 * @param {Date|string} date - Дата
 * @returns {string} Относительное время
 */
export function getRelativeTime(date) {
  if (!date) return ''
  
  const d = new Date(date)
  const now = new Date()
  const diffMs = now - d
  const diffDays = Math.floor(diffMs / (1000 * 60 * 60 * 24))
  const diffHours = Math.floor(diffMs / (1000 * 60 * 60))
  const diffMinutes = Math.floor(diffMs / (1000 * 60))
  
  if (diffMinutes < 1) return 'только что'
  if (diffMinutes < 60) return `${diffMinutes} мин. назад`
  if (diffHours < 24) return `${diffHours} ч. назад`
  if (diffDays === 1) return 'вчера'
  if (diffDays < 7) return `${diffDays} дн. назад`
  if (diffDays < 30) return `${Math.floor(diffDays / 7)} нед. назад`
  if (diffDays < 365) return `${Math.floor(diffDays / 30)} мес. назад`
  return `${Math.floor(diffDays / 365)} г. назад`
}

/**
 * Получает массив дат в диапазоне
 * @param {Date|string} startDate - Начальная дата
 * @param {Date|string} endDate - Конечная дата
 * @returns {Date[]} Массив дат
 */
export function getDateRange(startDate, endDate) {
  const dates = []
  const start = new Date(startDate)
  const end = new Date(endDate)
  
  for (let d = new Date(start); d <= end; d.setDate(d.getDate() + 1)) {
    dates.push(new Date(d))
  }
  
  return dates
}

/**
 * Получает рабочие дни в диапазоне (исключая выходные)
 * @param {Date|string} startDate - Начальная дата
 * @param {Date|string} endDate - Конечная дата
 * @returns {Date[]} Массив рабочих дней
 */
export function getWorkDays(startDate, endDate) {
  return getDateRange(startDate, endDate).filter(date => {
    const day = date.getDay()
    return day !== 0 && day !== 6 // Исключаем воскресенье (0) и субботу (6)
  })
}

/**
 * Проверяет, является ли день выходным
 * @param {Date|string} date - Дата для проверки
 * @returns {boolean} true, если день выходной
 */
export function isWeekend(date) {
  const d = new Date(date)
  const day = d.getDay()
  return day === 0 || day === 6
}

/**
 * Получает название дня недели
 * @param {Date|string} date - Дата
 * @param {string} locale - Локаль (по умолчанию 'ru-RU')
 * @returns {string} Название дня недели
 */
export function getDayName(date, locale = 'ru-RU') {
  const d = new Date(date)
  return d.toLocaleDateString(locale, { weekday: 'long' })
}

/**
 * Получает название месяца
 * @param {Date|string} date - Дата
 * @param {string} locale - Локаль (по умолчанию 'ru-RU')
 * @returns {string} Название месяца
 */
export function getMonthName(date, locale = 'ru-RU') {
  const d = new Date(date)
  return d.toLocaleDateString(locale, { month: 'long' })
}
