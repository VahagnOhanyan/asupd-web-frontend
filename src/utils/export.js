/**
 * Export utilities for table data
 */
import * as XLSX from 'xlsx'

/**
 * Export table data to CSV format
 * @param {Array} data - Table data
 * @param {Array} columns - Column definitions
 * @param {string} filename - Export filename
 */
export function exportToCSV(data, columns, filename = 'export.csv') {
  if (!data || data.length === 0) {
    console.warn('No data to export')
    return
  }

  // Get visible columns
  const visibleColumns = columns.filter(col => col.prop)
  
  // Create CSV header
  const headers = visibleColumns.map(col => `"${col.label}"`).join(',')
  
  // Create CSV rows
  const rows = data.map(row => {
    return visibleColumns.map(col => {
      const value = row[col.prop] || ''
      // Escape quotes and wrap in quotes
      return `"${String(value).replace(/"/g, '""')}"`
    }).join(',')
  })
  
  // Combine header and rows
  const csvContent = [headers, ...rows].join('\n')
  
  // Add BOM for proper UTF-8 encoding
  const BOM = '\uFEFF'
  const blob = new Blob([BOM + csvContent], { type: 'text/csv;charset=utf-8;' })
  
  // Download file
  const link = document.createElement('a')
  const url = URL.createObjectURL(blob)
  link.setAttribute('href', url)
  link.setAttribute('download', filename)
  link.style.visibility = 'hidden'
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
}

/**
 * Export table data to Excel format (XLSX)
 * @param {Array} data - Table data
 * @param {Array} columns - Column definitions
 * @param {string} filename - Export filename
 */
export function exportToExcel(data, columns, filename = 'export.xlsx') {
  if (!data || data.length === 0) {
    console.warn('No data to export')
    return
  }

  // Get visible columns
  const visibleColumns = columns.filter(col => col.prop)
  
  // Transform data to include only visible columns with proper headers
  const exportData = data.map(row => {
    const exportRow = {}
    visibleColumns.forEach(col => {
      exportRow[col.label] = row[col.prop] || ''
    })
    return exportRow
  })
  
  // Create workbook and worksheet
  const ws = XLSX.utils.json_to_sheet(exportData)
  
  // Set column widths for better readability
  const colWidths = visibleColumns.map(col => {
    // Calculate width based on header length and data content
    const headerWidth = (col.label || '').length + 2 // Add padding
    
    // Sample some data rows to determine optimal width
    let maxDataWidth = 0
    const sampleSize = Math.min(10, data.length) // Sample first 10 rows
    
    for (let i = 0; i < sampleSize; i++) {
      const value = String(data[i]?.[col.prop] || '')
      maxDataWidth = Math.max(maxDataWidth, value.length)
    }
    
    // Set width: max of header, data, and minimum width
    const width = Math.max(headerWidth, maxDataWidth, 15) // Minimum 15 characters
    
    // Convert to Excel width units (approximately 8 pixels per character)
    return { width: Math.min(width * 1.2, 50) } // Cap at 50 to prevent overly wide columns
  })
  
  ws['!cols'] = colWidths
  
  // Create workbook and add worksheet
  const wb = XLSX.utils.book_new()
  XLSX.utils.book_append_sheet(wb, ws, "Data")
  
  // Generate Excel file and download
  XLSX.writeFile(wb, filename)
}

/**
 * Export table data to JSON format
 * @param {Array} data - Table data
 * @param {Array} columns - Column definitions
 * @param {string} filename - Export filename
 */
export function exportToJSON(data, columns, filename = 'export.json') {
  if (!data || data.length === 0) {
    console.warn('No data to export')
    return
  }

  // Get visible columns
  const visibleColumns = columns.filter(col => col.prop)
  
  // Transform data to include only visible columns
  const exportData = data.map(row => {
    const exportRow = {}
    visibleColumns.forEach(col => {
      exportRow[col.label] = row[col.prop] || ''
    })
    return exportRow
  })
  
  // Create JSON content
  const jsonContent = JSON.stringify(exportData, null, 2)
  
  // Download file
  const blob = new Blob([jsonContent], { type: 'application/json;charset=utf-8;' })
  const link = document.createElement('a')
  const url = URL.createObjectURL(blob)
  link.setAttribute('href', url)
  link.setAttribute('download', filename)
  link.style.visibility = 'hidden'
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
}

/**
 * Print table data
 * @param {Array} data - Table data
 * @param {Array} columns - Column definitions
 */
export function printTable(data, columns) {
  if (!data || data.length === 0) {
    console.warn('No data to print')
    return
  }

  // Get visible columns
  const visibleColumns = columns.filter(col => col.prop)
  
  // Create printable HTML
  let html = `
    <html>
      <head>
        <title>Печать таблицы</title>
        <style>
          body { font-family: Arial, sans-serif; margin: 20px; }
          table { border-collapse: collapse; width: 100%; }
          th, td { border: 1px solid #ddd; padding: 8px; text-align: left; }
          th { background-color: #f2f2f2; font-weight: bold; }
          tr:nth-child(even) { background-color: #f9f9f9; }
          @media print {
            body { margin: 0; }
            table { font-size: 12px; }
          }
        </style>
      </head>
      <body>
        <h2>Печать таблицы</h2>
        <table>
          <thead>
            <tr>
              ${visibleColumns.map(col => `<th>${col.label}</th>`).join('')}
            </tr>
          </thead>
          <tbody>
            ${data.map(row => `
              <tr>
                ${visibleColumns.map(col => `<td>${row[col.prop] || ''}</td>`).join('')}
              </tr>
            `).join('')}
          </tbody>
        </table>
        <p>Всего записей: ${data.length}</p>
        <p>Дата печати: ${new Date().toLocaleString('ru-RU')}</p>
      </body>
    </html>
  `
  
  // Open print window
  const printWindow = window.open('', '_blank')
  printWindow.document.write(html)
  printWindow.document.close()
  printWindow.focus()
  printWindow.print()
}

/**
 * Get export options for dropdown
 * @returns {Array} Export options
 */
export function getExportOptions() {
  return [
    { label: 'CSV файл', value: 'csv', icon: 'Document' },
    { label: 'JSON файл', value: 'json', icon: 'Document' },
    { label: 'Excel файл', value: 'excel', icon: 'Document' },
    { label: 'Печать', value: 'print', icon: 'Printer' }
  ]
}

/**
 * Handle export action
 * @param {string} format - Export format
 * @param {Array} data - Table data
 * @param {Array} columns - Column definitions
 * @param {string} filename - Export filename
 */
export function handleExport(format, data, columns, filename) {
  const timestamp = new Date().toISOString().slice(0, 10)
  const baseFilename = filename || `export_${timestamp}`
  
  switch (format) {
    case 'csv':
      exportToCSV(data, columns, `${baseFilename}.csv`)
      break
    case 'json':
      exportToJSON(data, columns, `${baseFilename}.json`)
      break
    case 'excel':
      exportToExcel(data, columns, `${baseFilename}.xlsx`)
      break
    case 'print':
      printTable(data, columns)
      break
    default:
      console.warn('Unknown export format:', format)
  }
}
