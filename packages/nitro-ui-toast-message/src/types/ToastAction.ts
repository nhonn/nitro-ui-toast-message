/**
 * A button at the end of a toast, such as "Undo".
 *
 * @see {@linkcode ToastOptions.action}
 */
export interface ToastAction {
  label: string
  onPress: () => void
}
