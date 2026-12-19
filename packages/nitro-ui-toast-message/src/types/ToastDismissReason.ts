/**
 * Why a toast left the screen, or left the queue before it was shown.
 *
 * @see {@linkcode ToastOptions.onDismiss}
 */
export enum ToastDismissReason {
  /** Its `duration` elapsed. */
  Timeout,
  /** The user swiped it away. */
  Swipe,
  /** The user tapped it and `dismissOnPress` was enabled. */
  Press,
  /** `Toaster.dismiss` or `Toaster.dismissAll` removed it. */
  Programmatic,
  /** The user pressed its action button. */
  Action,
}
