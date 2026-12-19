import { ToastDismissReason, getToaster, toast } from 'nitro-ui-toast-message'
import { afterEach, describe, expect, it } from 'nitro-ui-harness'

// Runs inside the example app against the native module.
describe('Toaster', () => {
  afterEach(() => toast.dismiss())

  it('returns generated ids and counts toasts', () => {
    const id = toast('Hello')
    expect(id.length > 0).toBe(true)
    expect(getToaster().count).toBe(1)
  })

  it('updates a toast with the same id instead of adding one', () => {
    toast.loading('Working', { id: 'job' })
    expect(toast.success('Done', { id: 'job' })).toBe('job')
    expect(getToaster().count).toBe(1)
  })

  it('queues past maxVisible and reports programmatic dismissal', async () => {
    toast.configure({ maxVisible: 1 })
    const reasons: ToastDismissReason[] = []
    const first = toast('One', { onDismiss: (reason) => reasons.push(reason) })
    toast('Two')
    expect(getToaster().count).toBe(2)
    toast.dismiss(first)
    expect(getToaster().count).toBe(1)
    await new Promise<void>((resolve) => setTimeout(resolve, 50))
    expect(reasons).toEqual([ToastDismissReason.Programmatic])
    toast.configure({ maxVisible: 3 })
  })

  it('shows and updates a toast with an action', () => {
    const id = toast('Deleted', { action: { label: 'Undo', onPress: () => {} } })
    expect(toast('Deleted', { id, action: { label: 'Redo', onPress: () => {} } })).toBe(id)
    expect(toast('Deleted', { id })).toBe(id)
    expect(getToaster().count).toBe(1)
  })

  it('rejects invalid options', () => {
    expect(() => toast('Bad', { duration: -1 })).toThrow()
    expect(() => toast.configure({ maxVisible: 0 })).toThrow()
    expect(getToaster().count).toBe(0)
  })
})
