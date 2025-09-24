/**
 * Sample data for testing table functionality
 */

export const sampleTasks = [
  {
    id: 1,
    taskName: 'Разработка модуля авторизации',
    projectName: 'Система управления проектами',
    statusName: 'В работе',
    customerName: 'ООО "Технологии"',
    contractNumber: 'Д-2024-001',
    startDate: '2024-01-15',
    endDate: '2024-02-15',
    intensity: 40,
    taskIncomeDate: '2024-01-10'
  },
  {
    id: 2,
    taskName: 'Создание API для мобильного приложения',
    projectName: 'Мобильная платформа',
    statusName: 'Выполнено',
    customerName: 'ИП Иванов',
    contractNumber: 'Д-2024-002',
    startDate: '2024-01-20',
    endDate: '2024-02-20',
    intensity: 60,
    taskIncomeDate: '2024-01-18'
  },
  {
    id: 3,
    taskName: 'Интеграция с внешними сервисами',
    projectName: 'Система аналитики',
    statusName: 'Проверено',
    customerName: 'АО "Инновации"',
    contractNumber: 'Д-2024-003',
    startDate: '2024-02-01',
    endDate: '2024-03-01',
    intensity: 80,
    taskIncomeDate: '2024-01-25'
  },
  {
    id: 4,
    taskName: 'Оптимизация базы данных',
    projectName: 'Платформа данных',
    statusName: 'Утверждено',
    customerName: 'ООО "Данные"',
    contractNumber: 'Д-2024-004',
    startDate: '2024-02-10',
    endDate: '2024-03-10',
    intensity: 35,
    taskIncomeDate: '2024-02-05'
  },
  {
    id: 5,
    taskName: 'Настройка CI/CD пайплайна',
    projectName: 'Инфраструктура разработки',
    statusName: 'В ожидании',
    customerName: 'ООО "Технологии"',
    contractNumber: 'Д-2024-005',
    startDate: '2024-02-15',
    endDate: '2024-03-15',
    intensity: 25,
    taskIncomeDate: '2024-02-12'
  }
]

export const sampleContracts = [
  {
    id: 1,
    contractNumber: 'Д-2024-001',
    customerName: 'ООО "Технологии"',
    projectName: 'Система управления проектами',
    statusName: 'Активен',
    startDate: '2024-01-01',
    endDate: '2024-12-31',
    intensity: 400
  },
  {
    id: 2,
    contractNumber: 'Д-2024-002',
    customerName: 'ИП Иванов',
    projectName: 'Мобильная платформа',
    statusName: 'Завершен',
    startDate: '2024-01-15',
    endDate: '2024-03-15',
    intensity: 200
  }
]

export const sampleEmployees = [
  {
    id: 1,
    userIdNumber: '001',
    userFullname: 'Иванов Иван Иванович',
    userTel: '+7 (495) 123-45-67',
    userEmail: 'ivanov@company.com',
    userRoleName: 'Администратор',
    userActivityName: 'Активен'
  },
  {
    id: 2,
    userIdNumber: '002',
    userFullname: 'Петров Петр Петрович',
    userTel: '+7 (495) 234-56-78',
    userEmail: 'petrov@company.com',
    userRoleName: 'Менеджер',
    userActivityName: 'Активен'
  },
  {
    id: 3,
    userIdNumber: '003',
    userFullname: 'Сидоров Сидор Сидорович',
    userTel: '+7 (495) 345-67-89',
    userEmail: 'sidorov@company.com',
    userRoleName: 'Пользователь',
    userActivityName: 'Неактивен'
  }
]
