import type { ToastPosition } from './ToastPosition'
import type { ToastStyle } from './ToastStyle'

/**
 * Defaults for every toast, set with {@linkcode Toaster.configure}. Missing fields keep their
 * current value.
 */
export interface ToasterConfig {
  /** Default: {@linkcode ToastPosition.Top}. */
  position?: ToastPosition
  /** Milliseconds on screen. Default: 4000. */
  duration?: number
  /** Toasts shown at once per position. Later ones wait in a queue. Default: 3. */
  maxVisible?: number
  /** Distance in points from the safe-area edge. Default: 8. */
  offset?: number
  /** Merged under each toast's own `style`. */
  style?: ToastStyle
  /** Default: `true`. */
  enableSwipeToDismiss?: boolean
  /** Default: `true`. */
  enableHaptics?: boolean
}
