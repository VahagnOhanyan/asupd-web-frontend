/**
 * Column mapping from English field names to Russian display names
 * Based on the Java TableColumnController class
 */

export const COLUMN_MAPPING = {
    // User fields
    userIdNumber: 'Таб. номер',
    userFullname: 'ФИО',
    userTel: 'Телефон',
    userAdress: 'Адрес',
    userEmail: 'Email',
    userRoleName: 'Роль',
    userActivityName: 'Статус пользователя',

    // Task fields
    taskId: 'ID задачи',
    taskName: 'Наименование задачи',
    taskNumber: 'Номер задачи',
    taskIncomeDate: 'Дата получения',
    taskPaIntensity: 'Тр-ть план. внутр.',
    taskTzIntensity: 'Тр-ть план. внешн.',

    taskUnitPlan: 'Ед. план',
    taskUnitFact: 'Ед. факт',
    taskOut: 'Аутсорс',
    taskState: 'Состояние задач',
    taskUomName: 'Ед. изм. задачи',
    // Technical Act fields
    techActId: 'ID техакта',
    techActNumber: 'Номер техакта',
    techActName: 'Название техакта',
    techActDescription: 'Описание техакта',
    techActState: 'Статус',

    // Project and Contract fields
    projectId: 'ID проекта',
    projectName: 'Проект',
    contractId: 'ID контракта',
    contractNumber: 'Номер контракта',
    contractName: 'Название контракта',

    // Customer fields
    customerId: 'ID заказчика',
    customerName: 'Заказчик',
    customerFullName: 'Полное наименование',

    // Request fields
    requestId: 'ID заявки',
    requestNumber: 'Номер заявки',
    requestDescription: 'Описание заявки',

    // Site fields
    siteId: 'ID площадки',
    siteName: 'Площадка',
    siteCode: 'Код',

    // Status and dates
    statusName: 'Статус',
    startDate: 'Дата начала',
    endDate: 'Дата завершения',
    periodStart: 'От',
    periodEnd: 'До',
    approved: 'Дата утв.',

    // Intensity and work related
    intensity: 'Фактические затраты',
    intensityTz: 'Тр-ть план. внешн.',
    inherited: 'Унаследовано',
    hasIndPlan: 'Индивид. план',
    percentage: '% заполн.',

    // Financial fields
    effect: 'Эффективность',
    outsource: 'Аутсорс',
    sum: 'Собственные',
    totalSum: 'Полные',

    // Special categories (Russian labels)
    МП: 'МП',
    АУП: 'АУП',
    Заказчик: 'Заказчик',
    НО: 'НО',
    В: 'В',
    Итого: 'Итого',

    // Day columns (for timesheet)
    day1: '01', day2: '02', day3: '03', day4: '04', day5: '05',
    day6: '06', day7: '07', day8: '08', day9: '09', day10: '10',
    day11: '11', day12: '12', day13: '13', day14: '14', day15: '15',
    day16: '16', day17: '17', day18: '18', day19: '19', day20: '20',
    day21: '21', day22: '22', day23: '23', day24: '24', day25: '25',
    day26: '26', day27: '27', day28: '28', day29: '29', day30: '30',
    day31: '31'
}

// Alternative field name mappings (camelCase versions)
export const ALTERNATIVE_MAPPING = {
    userIdNumber: 'Таб. номер',
    taskName: 'Наименование задачи',
    taskId: 'ID задачи',
    customerName: 'Заказчик',
    contractNumber: 'Номер контракта',
    projectName: 'Проект',
    requestNumber: 'Номер заявки',
    taskNumber: 'Номер задачи',
    taskIncomeDate: 'Дата получения',
    taskPaIntensity: 'Тр-ть план. внутр.',
    taskTzIntensity: 'Тр-ть план. внешн.',
    taskOut: 'Аутсорс',
    statusName: 'Статус',
    projectId: 'ID проекта',
    contractId: 'ID контракта',
    contractName: 'Название контракта',
    userFullname: 'ФИО',
    userTel: 'Телефон',
    userAdress: 'Адрес',
    userEmail: 'Email',
    customerId: 'ID заказчика',
    customerFullName: 'Полное наименование',
    userRoleName: 'Роль',
    siteName: 'Площадка',
    userActivityName: 'Статус пользователя',
    requestId: 'ID заявки',
    requestDescription: 'Описание заявки',
    taskUnitPlan: 'Ед. план',
    taskUnitFact: 'Ед. факт',
    taskUomName: 'Ед. изм. задачи',
    taskState: 'Состояние задач',
    siteId: 'ID площадки',
    siteCode: 'Код'
}

/**
 * Get Russian label for English field name
 * @param {string} fieldName - English field name
 * @returns {string} Russian label
 */
export function getColumnLabel(fieldName) {
    // First try main mapping
    if (COLUMN_MAPPING[fieldName]) {
        return COLUMN_MAPPING[fieldName]
    }

    // Try alternative mapping
    if (ALTERNATIVE_MAPPING[fieldName]) {
        return ALTERNATIVE_MAPPING[fieldName]
    }

    // If not found, return the original field name
    return fieldName
}

/**
 * Generate table columns configuration from field names
 * @param {Array<string>} fieldNames - Array of field names
 * @param {Object} options - Additional options for columns
 * @returns {Array<Object>} Array of column configurations
 */
export function generateColumns(fieldNames, options = {}) {
    return fieldNames.map(fieldName => ({
        prop: fieldName,
        label: getColumnLabel(fieldName),
        sortable: true,
        resizable: true,
        showFilter: shouldShowFilter(fieldName),
        filterMethod: getFilterMethod(fieldName),
        filters: getFilterOptions(fieldName),
        filterMultiple: getFilterMultiple(fieldName),
        filterPlaceholder: getFilterPlaceholder(fieldName),
        ...options
    }))
}

/**
 * Determine if a column should show filter
 * @param {string} fieldName - Field name
 * @returns {boolean} Whether to show filter
 */
function shouldShowFilter(fieldName) {
    const filterableFields = [
        'statusName', 'customerName', 'projectName', 'contractNumber',
        'userRoleName', 'userActivityName', 'taskState', 'techActState',
        'siteName', 'customerFullName'
    ]
    return filterableFields.includes(fieldName)
}

/**
 * Get filter method for a column
 * @param {string} fieldName - Field name
 * @returns {Function|null} Filter method
 */
function getFilterMethod(fieldName) {
    if (!shouldShowFilter(fieldName)) return null
    
    return (value, row, column) => {
        const property = column.property
        return row[property] === value
    }
}

/**
 * Get filter options for a column
 * @param {string} fieldName - Field name
 * @returns {Array|null} Filter options
 */
function getFilterOptions(fieldName) {
    const filterOptions = {
        statusName: [
            { text: 'В работе', value: 'В работе' },
            { text: 'Выполнено', value: 'Выполнено' },
            { text: 'Проверено', value: 'Проверено' },
            { text: 'Утверждено', value: 'Утверждено' },
            { text: 'В ожидании', value: 'В ожидании' }
        ],
        userRoleName: [
            { text: 'Администратор', value: 'Администратор' },
            { text: 'Менеджер', value: 'Менеджер' },
            { text: 'Пользователь', value: 'Пользователь' }
        ],
        userActivityName: [
            { text: 'Активен', value: 'Активен' },
            { text: 'Неактивен', value: 'Неактивен' },
            { text: 'Заблокирован', value: 'Заблокирован' }
        ],
        taskState: [
            { text: 'Новая', value: 'Новая' },
            { text: 'В работе', value: 'В работе' },
            { text: 'Завершена', value: 'Завершена' },
            { text: 'Отменена', value: 'Отменена' }
        ],
        techActState: [
            { text: 'Черновик', value: 'Черновик' },
            { text: 'На согласовании', value: 'На согласовании' },
            { text: 'Утвержден', value: 'Утвержден' },
            { text: 'Отклонен', value: 'Отклонен' }
        ]
    }
    
    return filterOptions[fieldName] || null
}

/**
 * Get filter multiple setting for a column
 * @param {string} fieldName - Field name
 * @returns {boolean} Whether to allow multiple filter selection
 */
function getFilterMultiple(fieldName) {
    const multipleFilterFields = ['customerName', 'projectName', 'contractNumber', 'siteName']
    return multipleFilterFields.includes(fieldName)
}

/**
 * Get filter placeholder for a column
 * @param {string} fieldName - Field name
 * @returns {string} Filter placeholder
 */
function getFilterPlaceholder(fieldName) {
    const placeholders = {
        statusName: 'Выберите статус',
        customerName: 'Выберите заказчиков',
        projectName: 'Выберите проекты',
        contractNumber: 'Выберите контракты',
        userRoleName: 'Выберите роли',
        userActivityName: 'Выберите статус',
        taskState: 'Выберите состояние',
        techActState: 'Выберите статус',
        siteName: 'Выберите площадки',
        customerFullName: 'Выберите заказчиков'
    }
    
    return placeholders[fieldName] || 'Фильтр'
}

/**
 * Predefined column sets for different views
 */
export const COLUMN_SETS = {
    tasks: [
        'taskId', 'customerName', 'contractNumber', 'projectName', 'requestNumber', 'techActNumber', 'taskNumber', 'taskName',
        'startDate', 'endDate', 'taskPaIntensity', 'taskTzIntensity', 'taskUomName', 'taskUnitPlan',
        'taskUnitFact', 'taskOut', 'statusName', 'hasIndPlan'
    ],
    contracts: [
        'contractId', 'customerName', 'contractNumber',
        'contractName'
    ],
    requests: [
        'requestId', 'customerName',
        'contractNumber', 'requestNumber', 'requestDescription', 'taskState', 'МП',
        'АУП', 'Заказчик'
    ],
    techActs: [
        'techActId', 'customerName', 'contractNumber', 'requestNumber', 'techActNumber',
        'techActDescription', 'periodStart', 'periodEnd', 'techActState', 'approved',
        'intensity', 'taskTzIntensity'
    ],
    projects: [
        'projectId', 'customerName', 'contractNumber',
        'projectName'
    ],
    employees: [
        'userIdNumber', 'userFullname', 'userTel', 'userAdress', 'userEmail', 'siteName',
        'userRoleName', 'userActivityName'
    ],
    customers: [
        'customerId', 'customerName', 'customerFullName'
    ],
    sites: [
        'siteId', 'siteName', 'siteCode'
    ],
    timeSheet: [
        'userIdNumber', 'userFullname', 'siteName', 'userRoleName'
    ]
}

/**
 * Get column set for a specific view
 * @param {string} viewName - Name of the view
 * @returns {Array<string>} Array of field names
 */
export function getColumnSet(viewName) {
    // Map specific view names to column sets
    const viewMapping = {
        'myProjects': 'projects',
        'myTasks': 'tasks',
        'inWork': 'tasks',
        'done': 'tasks',
        'reviewed': 'tasks',
        'approved': 'tasks',
        'pending': 'tasks'
    }
    
    const mappedView = viewMapping[viewName] || viewName
    return COLUMN_SETS[mappedView] || COLUMN_SETS.tasks
}
