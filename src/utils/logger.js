/**
 * Logging utility
 * Disables debug/info logs in production for better performance
 */

const isDev = import.meta.env.DEV

export default {
  debug: (...args) => {
    if (isDev) console.debug(...args)
  },
  
  info: (...args) => {
    if (isDev) console.log(...args)
  },
  
  warn: (...args) => {
    console.warn(...args)
  },
  
  error: (...args) => {
    console.error(...args)
  }
}

