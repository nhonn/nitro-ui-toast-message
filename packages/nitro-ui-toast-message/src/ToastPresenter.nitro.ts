import { Android, iOS, type HybridObject } from 'nitro-core'
import type { Toaster } from './Toaster.nitro'
import type { ToastContent } from './types/ToastContent'
import type { ToastEvent } from './types/ToastEvent'

export * from '#nitro/ToastPresenter'

/**
 * Draws toasts with UIKit or Android views. It owns views, animations, gestures and timers, and
 * leaves queueing and callbacks to the {@linkcode Toaster} that drives it.
 * All members run on the main thread.
 */
@iOS({ language: 'swift', implementation: { className: 'HybridToastPresenter' } })
@Android({ language: 'kotlin', implementation: { className: 'HybridToastPresenter' } })
export declare class ToastPresenter extends HybridObject {
  public constructor()

  /** Animates a new toast into its position's stack. */
  present(content: ToastContent, onEvent: (event: ToastEvent) => void): void
  /** Replaces the content of a presented toast and restarts its timer. */
  update(content: ToastContent): void
  /**
   * Stores an encoded image (PNG or JPEG) as the icon `name`, and redraws presented toasts that
   * use it. Until it arrives, those toasts show their type icon.
   */
  registerIcon(name: string, data: ArrayBuffer): void
  /** Animates a presented toast out. Unknown keys are ignored. */
  hide(key: number): void
}
