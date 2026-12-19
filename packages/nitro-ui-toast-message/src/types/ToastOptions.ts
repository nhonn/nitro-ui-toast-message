import type { ToastDismissReason } from './ToastDismissReason'
import type { ToastPosition } from './ToastPosition'
import type { ToastStyle } from './ToastStyle'
import type { ToastType } from './ToastType'

/**
 * One toast. Fields left out fall back to the {@linkcode ToasterConfig} defaults.
 *
 * @see {@linkcode Toaster.show}
 */
export interface ToastOptions {
  title: string
  message?: string
  /**
   * Identifies the toast. Showing a toast with the `id` of a toast that is still queued or
   * on screen updates that toast in place instead of adding another one.
   */
  id?: string
  type?: ToastType
  /** Ignored when updating an existing toast: it stays where it is. */
  position?: ToastPosition
  /** Milliseconds on screen. `0` keeps it until it is dismissed. */
  duration?: number
  style?: ToastStyle
  enableSwipeToDismiss?: boolean
  /** Plays a haptic matching the {@linkcode ToastType} when the toast appears. */
  enableHaptics?: boolean
  /** Hides the type icon. Default: `true` for every type but `Default`. */
  showIcon?: boolean
  /** Dismisses the toast with {@linkcode ToastDismissReason.Press} after `onPress`. Default: `false`. */
  dismissOnPress?: boolean
  onPress?: () => void
  /** Called once when the toast leaves the screen or the queue. Not called when it is updated. */
  onDismiss?: (reason: ToastDismissReason) => void
}
