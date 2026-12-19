/**
 * The kind of message a toast shows. It picks the default icon and accent color.
 *
 * @see {@linkcode ToastOptions.type}
 */
export enum ToastType {
  /** A neutral message without an icon. */
  Default,
  Success,
  Error,
  Warning,
  Info,
  /** Shows a spinner and stays until it is updated or dismissed, unless a `duration` is given. */
  Loading,
}
