<template>
  <teleport to="body">
    <transition name="window-fade">
      <div
        v-if="modelValue"
        class="detached-window"
        :class="[props.class, { 'minimized': isMinimized, 'dragging': isDragging }]"
        :style="windowStyle"
        @mousedown="bringToFront"
      >
        <!-- Window Title Bar -->
        <div
          class="window-titlebar"
          @mousedown="startDrag"
        >
          <div class="titlebar-content">
            <div class="titlebar-info">
              <span class="titlebar-title">{{ title }}</span>
              <span v-if="subtitle" class="titlebar-subtitle">{{ subtitle }}</span>
            </div>
          </div>
          <div class="titlebar-buttons">
            <el-button
              class="titlebar-btn minimize-btn"
              circle
              size="small"
              @click.stop="toggleMinimize"
              :title="isMinimized ? 'Развернуть' : 'Свернуть'"
            >
              <el-icon v-if="isMinimized"><ArrowUp /></el-icon>
              <span v-else class="minimize-icon">−</span>
            </el-button>
            <el-button
              class="titlebar-btn close-btn"
              circle
              size="small"
              @click.stop="handleClose"
              title="Закрыть окно"
            >
              <el-icon><Close /></el-icon>
            </el-button>
          </div>
        </div>

        <!-- Window Content -->
        <div v-show="!isMinimized" class="window-content">
          <slot></slot>
        </div>
      </div>
    </transition>
  </teleport>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Close, ArrowUp } from '@element-plus/icons-vue'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  title: {
    type: String,
    required: true
  },
  subtitle: {
    type: String,
    default: ''
  },
  width: {
    type: String,
    default: '600px'
  },
  minWidth: {
    type: String,
    default: '400px'
  },
  height: {
    type: String,
    default: 'auto'
  },
  maxHeight: {
    type: String,
    default: 'calc(100vh - 40px)'
  },
  class: {
    type: String,
    default: ''
  },
  beforeClose: {
    type: Function,
    default: null
  }
})

const emit = defineEmits(['update:modelValue', 'close'])

const isMinimized = ref(false)
const isDragging = ref(false)
const draggingDialogId = ref(null)
const position = ref({ top: '100px', left: '150px' })
const zIndex = ref(10000)

let nextZIndex = 10001
let animationFrameId = null
const dragStart = { x: 0, y: 0 }
const dialogStart = { top: 0, left: 0 }

const windowStyle = computed(() => ({
  ...position.value,
  zIndex: zIndex.value,
  width: props.width,
  minWidth: props.minWidth,
  height: props.height,
  maxHeight: props.maxHeight
}))

const handleClose = () => {
  // If beforeClose callback is provided, call it first
  if (props.beforeClose) {
    const shouldClose = props.beforeClose()
    if (shouldClose === false) {
      return // Prevent closing
    }
  }
  
  emit('update:modelValue', false)
  emit('close')
}

const toggleMinimize = () => {
  isMinimized.value = !isMinimized.value
}

const bringToFront = () => {
  zIndex.value = nextZIndex++
}

const startDrag = (e) => {
  // Don't drag if clicking on buttons
  if (e.target.closest('.titlebar-btn')) {
    return
  }

  isDragging.value = true
  draggingDialogId.value = Date.now()
  dragStart.x = e.clientX
  dragStart.y = e.clientY

  // Get current position
  const dialogEl = e.currentTarget.parentElement
  const rect = dialogEl.getBoundingClientRect()

  dialogStart.top = rect.top
  dialogStart.left = rect.left

  // Bring dialog to front
  bringToFront()

  // Add event listeners for drag
  document.addEventListener('mousemove', onDrag)
  document.addEventListener('mouseup', stopDrag, { once: true })

  // Prevent text selection during drag
  e.preventDefault()
}

// Handle dragging with smooth animation
const onDrag = (e) => {
  if (!isDragging.value) return

  // Cancel previous animation frame if exists
  if (animationFrameId) {
    cancelAnimationFrame(animationFrameId)
  }

  // Use requestAnimationFrame for smooth 60fps updates
  animationFrameId = requestAnimationFrame(() => {
    const deltaX = e.clientX - dragStart.x
    const deltaY = e.clientY - dragStart.y

    const newTop = dialogStart.top + deltaY
    const newLeft = dialogStart.left + deltaX

    // Keep dialog within viewport bounds (with margins)
    const minTop = 0
    const maxTop = window.innerHeight - 100
    const minLeft = 0
    const maxLeft = window.innerWidth - 200

    position.value = {
      top: `${Math.max(minTop, Math.min(maxTop, newTop))}px`,
      left: `${Math.max(minLeft, Math.min(maxLeft, newLeft))}px`
    }
  })
}

// Stop dragging
const stopDrag = () => {
  isDragging.value = false
  draggingDialogId.value = null

  // Cancel any pending animation frame
  if (animationFrameId) {
    cancelAnimationFrame(animationFrameId)
    animationFrameId = null
  }

  document.removeEventListener('mousemove', onDrag)
}

onMounted(() => {
  // Calculate initial position to center on screen
  const width = parseInt(props.width.replace('px', ''))
  const centerX = (window.innerWidth - width) / 2
  const centerY = (window.innerHeight - 700) / 2
  position.value = {
    left: `${Math.max(0, centerX)}px`,
    top: `${Math.max(0, centerY)}px`
  }
})
</script>

<style scoped>
/* Fade transition for window appearance */
.window-fade-enter-active,
.window-fade-leave-active {
  transition: opacity 0.3s ease;
}

.window-fade-enter-from,
.window-fade-leave-to {
  opacity: 0;
}

.detached-window {
  position: fixed;
  background: white;
  overflow: hidden;
  border-radius: 8px;
  box-shadow: 
    0 30px 80px rgba(0, 0, 0, 0.4),
    0 10px 25px rgba(0, 0, 0, 0.25),
    0 0 0 1px rgba(0, 0, 0, 0.1);
  border: none;
  display: flex;
  flex-direction: column;
  pointer-events: auto;
  min-height: 60px;
  will-change: transform, top, left;
  transform: translate3d(0, 0, 0);
  backface-visibility: hidden;
  perspective: 1000px;
}

.detached-window:not(.dragging) {
  transition: 
    height 0.3s ease, 
    opacity 0.2s ease, 
    box-shadow 0.2s ease, 
    top 0.15s cubic-bezier(0.2, 0.8, 0.2, 1),
    left 0.15s cubic-bezier(0.2, 0.8, 0.2, 1);
}

.detached-window.dragging {
  transition: box-shadow 0.15s ease;
  box-shadow: 
    0 40px 100px rgba(0, 0, 0, 0.5),
    0 15px 35px rgba(0, 0, 0, 0.3),
    0 0 0 1px rgba(0, 0, 0, 0.15);
  cursor: grabbing !important;
  opacity: 0.98;
}

.detached-window.minimized {
  height: 60px !important;
  min-height: 60px;
}

.window-titlebar {
  padding: 12px 16px;
  background: linear-gradient(to bottom, #f8f9fa, #e9ecef);
  border-bottom: 1px solid #dee2e6;
  display: flex;
  justify-content: space-between;
  align-items: center;
  cursor: move;
  user-select: none;
  flex-shrink: 0;
  border-radius: 8px 8px 0 0;
  transition: background 0.2s ease;
}

.window-titlebar:hover {
  background: linear-gradient(to bottom, #ffffff, #f0f2f5);
}

.dragging .window-titlebar {
  cursor: grabbing;
  background: linear-gradient(to bottom, #e9ecef, #dee2e6);
}

.titlebar-content {
  display: flex;
  flex: 1;
  min-width: 0;
}

.titlebar-info {
  display: flex;
  flex-direction: column;
  min-width: 0;
  flex: 1;
}

.titlebar-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.titlebar-subtitle {
  font-size: 12px;
  font-weight: normal;
  color: #909399;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  margin-top: 2px;
}

.titlebar-buttons {
  display: flex;
  gap: 8px;
  margin-left: 12px;
  flex-shrink: 0;
}

.titlebar-btn {
  padding: 4px !important;
  min-width: 24px !important;
  width: 24px !important;
  height: 24px !important;
  border-radius: 50% !important;
}

.titlebar-btn:hover {
  background-color: rgba(0, 0, 0, 0.08) !important;
}

.close-btn:hover {
  background-color: #dc3545 !important;
  color: white !important;
}

.minimize-icon {
  display: inline-block;
  font-size: 18px;
  line-height: 1;
  vertical-align: middle;
}

.window-content {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
}

/* Ensure Element Plus dropdowns and poppers appear above windows */
.detached-window :deep(.el-select-dropdown),
.detached-window :deep(.el-popper),
.detached-window :deep(.el-date-picker__popper),
.detached-window :deep(.el-picker__popper),
.detached-window :deep(.el-tooltip__popper),
.detached-window :deep(.el-popover) {
  z-index: 20000 !important;
}
</style>
