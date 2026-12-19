import { Toaster } from './Toaster.nitro'
import { ToastPresenter } from './ToastPresenter.nitro'
import type { ToasterConfig } from './types/ToasterConfig'
import type { ToastOptions } from './types/ToastOptions'
import { ToastType } from './types/ToastType'

/** Options for the `toast` functions: everything but the title and type, which they set. */
export type ToastInput = Omit<ToastOptions, 'title' | 'type'>

/**
 * Titles for {@linkcode toast.promise}: one while it runs, and one for each outcome.
 */
export interface ToastPromiseMessages<T> {
  loading: string
  success: string | ((value: T) => string)
  error: string | ((error: unknown) => string)
}

let shared: Toaster | undefined

/** The {@linkcode Toaster} behind the `toast` functions, created on first use. */
export function getToaster(): Toaster {
  if (shared === undefined) {
    shared = new Toaster(new ToastPresenter())
  }
  return shared
}

function show(type: ToastType, title: string, options: ToastInput | undefined): string {
  return getToaster().show({ ...options, title, type })
}

/**
 * Shows a toast and returns its id. Pass an existing `id` to update that toast in place.
 *
 * @example
 * ```ts
 * toast.success('Saved', { message: 'Your changes are live.' })
 * const id = toast.loading('Uploading…')
 * toast.success('Uploaded', { id })
 * ```
 */
export const toast = Object.assign(
  (title: string, options?: ToastInput): string => show(ToastType.Default, title, options),
  {
    success: (title: string, options?: ToastInput): string =>
      show(ToastType.Success, title, options),
    error: (title: string, options?: ToastInput): string => show(ToastType.Error, title, options),
    warning: (title: string, options?: ToastInput): string =>
      show(ToastType.Warning, title, options),
    info: (title: string, options?: ToastInput): string => show(ToastType.Info, title, options),
    loading: (title: string, options?: ToastInput): string =>
      show(ToastType.Loading, title, options),

    /**
     * Shows a loading toast until `promise` settles, then turns it into a success or error toast.
     * Resolves or rejects like `promise`.
     */
    promise: async <T>(
      promise: Promise<T>,
      messages: ToastPromiseMessages<T>,
      options?: ToastInput,
    ): Promise<T> => {
      const id = show(ToastType.Loading, messages.loading, options)
      // Same id: the loading toast turns into the result, which expires like any other toast.
      const settled: ToastInput = { ...options, id }
      try {
        const value = await promise
        const title =
          typeof messages.success === 'function' ? messages.success(value) : messages.success
        show(ToastType.Success, title, settled)
        return value
      } catch (error) {
        const title = typeof messages.error === 'function' ? messages.error(error) : messages.error
        show(ToastType.Error, title, settled)
        throw error
      }
    },

    /** Dismisses one toast, or every toast when `id` is left out. */
    dismiss: (id?: string): void => {
      if (id === undefined) {
        getToaster().dismissAll()
      } else {
        getToaster().dismiss(id)
      }
    },

    /** Sets defaults for every later toast. */
    configure: (config: ToasterConfig): void => getToaster().configure(config),
  },
)
