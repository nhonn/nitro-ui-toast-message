/**
 * Visual overrides for a toast. Colors are `0xRRGGBBAA` numbers, like NitroUI's `color` props.
 * A missing field keeps the platform default, which follows light and dark mode.
 *
 * @see {@linkcode ToastOptions.style}
 */
export interface ToastStyle {
  /** Unset: Liquid Glass on iOS 26+, a system blur on older iOS. */
  backgroundColor?: number
  titleColor?: number
  messageColor?: number
  /** Tints the icon and the spinner. Defaults to the {@linkcode ToastType}'s color. */
  accentColor?: number
  /** Corner radius in points. Default: 14. */
  cornerRadius?: number
}
