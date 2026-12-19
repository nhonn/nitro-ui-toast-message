/**
 * A user or timer event a {@linkcode ToastPresenter} reports for one presented toast.
 * Internal: the presenter reports it to the C++ {@linkcode Toaster}.
 */
export enum ToastEvent {
  /** The user tapped the toast. It stays on screen. */
  Pressed,
  /** The user swiped the toast away. The presenter already removed it. */
  Swiped,
  /** The toast's duration elapsed. It stays on screen until the Toaster dismisses it. */
  Expired,
  /** The user pressed the action button. It stays on screen until the Toaster dismisses it. */
  Action,
}
