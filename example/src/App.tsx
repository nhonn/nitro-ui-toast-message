import { useCallback, useState } from 'react'
import { ToastDismissReason, ToastPosition, toast } from 'nitro-ui-toast-message'
import {
  ScrollView,
  ScrollViewContent,
  Text,
  useColorScheme,
  useSafeAreaInsets,
} from 'nitro-ui-renderer'

import sparkles from './assets/sparkles.svg'
import { Button } from './Button'

const wait = (ms: number) => new Promise<void>((resolve) => setTimeout(resolve, ms))

export function App() {
  const insets = useSafeAreaInsets()
  const colorScheme = useColorScheme()
  const textColor = colorScheme === 'dark' ? 'white' : 'black'
  const [status, setStatus] = useState('Ready.')

  const success = useCallback(
    () => toast.success('Saved', { message: 'Your changes are live.' }),
    [],
  )
  const error = useCallback(
    () =>
      toast.error('Upload failed', {
        message: 'Tap to dismiss.',
        dismissOnPress: true,
        onDismiss: (reason) => setStatus(`Dismissed: ${ToastDismissReason[reason]}`),
      }),
    [],
  )
  const promise = useCallback(() => {
    toast
      .promise(wait(1500), { loading: 'Syncing…', success: 'Synced', error: 'Sync failed' })
      .catch(() => {})
  }, [])
  const custom = useCallback(
    () =>
      toast('Custom style', {
        message: 'Shown at the bottom with brand colors.',
        position: ToastPosition.Bottom,
        style: { backgroundColor: 0x1a73e8ff, titleColor: 0xffffffff, messageColor: 0xffffffcc },
        onPress: () => setStatus('Pressed the custom toast'),
      }),
    [],
  )
  const symbolIcon = useCallback(
    () =>
      toast('Starred', {
        message: 'SF Symbol on iOS. Android looks for a drawable named "star.fill".',
        icon: 'star.fill',
        style: { accentColor: 0xffb300ff },
      }),
    [],
  )
  const svgIcon = useCallback(
    () => toast.success('Feature unlocked', { message: 'Bundled SVG icon.', icon: sparkles }),
    [],
  )
  const urlIcon = useCallback(
    () =>
      toast('New follower', {
        message: 'Icon downloaded from a URL.',
        icon: 'https://avatars.githubusercontent.com/u/9919?s=96',
        style: { cornerRadius: 24 },
      }),
    [],
  )
  const promiseIcon = useCallback(() => {
    toast
      .promise(
        wait(1500),
        { loading: 'Publishing…', success: 'Published', error: 'Publish failed' },
        { icon: sparkles },
      )
      .catch(() => {})
  }, [])
  const undo = useCallback(
    () =>
      toast('Message deleted', {
        action: { label: 'Undo', onPress: () => setStatus('Undid the delete') },
      }),
    [],
  )
  const burst = useCallback(() => {
    for (let i = 1; i <= 6; i++) toast.info(`Queued toast ${i}`, { duration: 1500 })
  }, [])
  const dismissAll = useCallback(() => toast.dismiss(), [])

  return (
    <ScrollView layout={{ flex: 1 }}>
      <ScrollViewContent
        layout={{
          paddingTop: insets.top + 24,
          paddingBottom: insets.bottom + 24,
          paddingHorizontal: 20,
        }}
      >
        <Text fontSize={28} fontWeight="bold" color={textColor}>
          nitro-ui-toast-message
        </Text>
        <Text color={0x666666ff} layout={{ marginTop: 8 }}>
          {status}
        </Text>
        <Button title="Success" onPress={success} />
        <Button title="Error (tap to dismiss)" onPress={error} />
        <Button title="Promise" onPress={promise} />
        <Button title="Custom, bottom" onPress={custom} />
        <Button title="Icon: SF Symbol / drawable" onPress={symbolIcon} />
        <Button title="Icon: bundled SVG" onPress={svgIcon} />
        <Button title="Icon: image URL" onPress={urlIcon} />
        <Button title="Promise with icon" onPress={promiseIcon} />
        <Button title="Action: Undo" onPress={undo} />
        <Button title="Queue 6 toasts" onPress={burst} />
        <Button title="Dismiss all" onPress={dismissAll} />
      </ScrollViewContent>
    </ScrollView>
  )
}
