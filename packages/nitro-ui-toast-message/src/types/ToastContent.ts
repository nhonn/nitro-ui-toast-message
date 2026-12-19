import type { ToastPosition } from './ToastPosition'
import type { ToastType } from './ToastType'

/**
 * A fully resolved toast the C++ {@linkcode Toaster} hands to a {@linkcode ToastPresenter}.
 * Internal: app code passes {@linkcode ToastOptions} instead.
 */
export interface ToastContent {
  /** The Toaster's key for this toast, stable across updates. */
  key: number
  type: ToastType
  position: ToastPosition
  title: string
  /** Empty when the toast has no message. */
  message: string
  /** Milliseconds; `0` never expires. */
  duration: number
  offset: number
  cornerRadius: number
  showIcon: boolean
  enableSwipeToDismiss: boolean
  enableHaptics: boolean
  /** Missing colors use the platform's adaptive defaults. */
  backgroundColor?: number
  titleColor?: number
  messageColor?: number
  accentColor?: number
  /** Name of a native image, or of one sent with {@linkcode ToastPresenter.registerIcon}. */
  icon?: string
  /** Title of the action button; none when missing. */
  actionLabel?: string
}
