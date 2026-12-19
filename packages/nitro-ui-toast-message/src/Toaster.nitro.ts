import { Android, iOS, type HybridObject } from 'nitro-core'
import type { ToastPresenter } from './ToastPresenter.nitro'
import type { ToasterConfig } from './types/ToasterConfig'
import type { ToastOptions } from './types/ToastOptions'

export * from '#nitro/Toaster'

/**
 * Queues and tracks toasts in C++, and draws them through a native {@linkcode ToastPresenter}.
 * Use the `toast` functions for a ready-made shared instance.
 */
@iOS({
  language: 'c++',
  implementation: { className: 'HybridToaster', include: '"HybridToaster.hpp"' },
})
@Android({
  language: 'c++',
  implementation: { className: 'HybridToaster', include: '"HybridToaster.hpp"' },
})
export declare class Toaster extends HybridObject {
  public constructor(presenter: ToastPresenter)

  /** Shows or queues a toast, or updates the toast with the same `id`. Returns its `id`. */
  show(options: ToastOptions): string
  /** Dismisses a toast on screen or drops it from the queue. Unknown ids are ignored. */
  dismiss(id: string): void
  dismissAll(): void
  configure(config: ToasterConfig): void
  /** Toasts on screen plus queued ones. */
  readonly count: number
}
