import type { ToastAction } from './ToastAction'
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
  /**
   * Replaces the type icon with a native image name: an SF Symbol or asset-catalog image on iOS,
   * a drawable resource on Android. Named icons are tinted with `accentColor`. The `toast`
   * functions also take an image URL or an `ImageLoader` (an imported SVG or PNG).
   */
  icon?: string
  /** Hides the type icon. Default: `true` for every type but `Default`, and whenever `icon` is set. */
  showIcon?: boolean
  /** Dismisses the toast with {@linkcode ToastDismissReason.Press} after `onPress`. Default: `false`. */
  dismissOnPress?: boolean
  onPress?: () => void
  /**
   * Adds a button, such as "Undo", at the end of the toast. Pressing it calls `onPress` and
   * dismisses the toast with {@linkcode ToastDismissReason.Action}. An update without `action`
   * removes the button.
   */
  action?: ToastAction
  /** Called once when the toast leaves the screen or the queue. Not called when it is updated. */
  onDismiss?: (reason: ToastDismissReason) => void
}
