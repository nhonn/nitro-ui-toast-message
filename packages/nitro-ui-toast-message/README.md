# nitro-ui-toast-message

Native toast messages for [NitroUI](https://nitro-ui.com) apps: a C++ queue with UIKit and Android view presenters, built on Nitro 1.0 (`nitro-core`).

## Features

| Feature                                                   | iOS                             | Android                   |
| --------------------------------------------------------- | ------------------------------- | ------------------------- |
| Types: default, success, error, warning, info, loading    | ✅                              | ✅                        |
| Update in place by `id`, `toast.promise()`                | ✅                              | ✅                        |
| Title and message                                         | ✅                              | ✅                        |
| Action button (such as "Undo")                            | ✅                              | ✅                        |
| Custom icons: native name, image URL, imported SVG or PNG | ✅ SF Symbols, asset catalog    | ✅ Drawable resources     |
| Top and bottom stacks, `maxVisible` queue                 | ✅                              | ✅                        |
| Duration, or sticky until dismissed                       | ✅                              | ✅                        |
| Swipe to dismiss, tap, dismiss on tap                     | ✅                              | ✅                        |
| `onDismiss` with the reason                               | ✅                              | ✅                        |
| Colors, corner radius, offset                             | ✅                              | ✅                        |
| Default background                                        | ✅ Liquid Glass (iOS 26+), blur | ✅ Light and dark surface |
| Haptics per type                                          | ✅                              | ✅                        |
| Screen reader announcements                               | ✅ VoiceOver                    | ✅ TalkBack               |
| Text scaling                                              | ✅ Dynamic Type                 | ✅ Font scale (`sp`)      |
| Reduced motion                                            | ✅ Reduce Motion                | ✅ System animation scale |
| Global defaults with `toast.configure()`                  | ✅                              | ✅                        |

## Install

```sh
bun add nitro-ui-toast-message
bun run nitro-ui prepare
```

The NitroUI CLI finds the package through its `nitro.json`, generates its bindings with the app's Nitrogen, links its Swift package into the iOS build and its Kotlin sources and Gradle dependencies into the Android runtime library.

The package depends on `nitro-core` `1.0.0-alpha.nightly.137.gd4793c40b8b8` exactly. The NitroUI CLI requires every module to resolve the same `nitro-core` as the SDK, which matches NitroUI 0.6.1 and 0.7.0. An app whose NitroUI release pins another nightly must override both packages in its `package.json`:

```json
"overrides": {
  "nitro-core": "1.0.0-alpha.nightly.137.gd4793c40b8b8",
  "nitrogen": "1.0.0-alpha.nightly.137.gd4793c40b8b8"
}
```

## Usage

```ts
import { toast, ToastPosition, ToastDismissReason } from 'nitro-ui-toast-message'

toast('Copied')
toast.success('Saved', { message: 'Your changes are live.' })
toast.error('Upload failed', { dismissOnPress: true })

// Same id: the toast updates in place instead of stacking a new one.
const id = toast.loading('Uploading…')
toast.success('Uploaded', { id })

// Loading until the promise settles, then success or error. Resolves like the promise.
await toast.promise(sync(), {
  loading: 'Syncing…',
  success: 'Synced',
  error: (e) => `Sync failed: ${String(e)}`,
})

toast('Custom', {
  position: ToastPosition.Bottom,
  duration: 6000,
  style: { backgroundColor: 0x1a73e8ff, titleColor: 0xffffffff, cornerRadius: 20 },
  onPress: () => openDetails(),
  onDismiss: (reason) => console.log(ToastDismissReason[reason]),
})

// A button at the end of the toast. Pressing it calls onPress, then dismisses the toast.
toast('Message deleted', { action: { label: 'Undo', onPress: () => restore() } })

toast.dismiss(id) // one toast
toast.dismiss() // every toast, including queued ones
```

Set defaults once, for example at startup:

```ts
toast.configure({ position: ToastPosition.Top, duration: 4000, maxVisible: 3, offset: 8 })
```

## API

### `toast`

| Function                                              | Returns      | Description                                                                         |
| ----------------------------------------------------- | ------------ | ----------------------------------------------------------------------------------- |
| `toast(title, options?)`                              | `string`     | Shows a toast without an icon. Returns its id.                                      |
| `toast.success` / `error` / `warning` / `info`        | `string`     | Shows a toast with the type's icon, color and haptic.                               |
| `toast.loading(title, options?)`                      | `string`     | Shows a spinner. Stays until updated or dismissed, unless `duration` is set.        |
| `toast.promise(promise, { loading, success, error })` | `Promise<T>` | Loading toast that turns into success or error. `success`/`error` can be functions. |
| `toast.dismiss(id?)`                                  | `void`       | Dismisses one toast, or all of them.                                                |
| `toast.configure(config)`                             | `void`       | Sets `ToasterConfig` defaults for later toasts.                                     |

### `ToastOptions`

| Option                 | Type                                   | Default                 |
| ---------------------- | -------------------------------------- | ----------------------- |
| `title`                | `string`                               | required                |
| `message`              | `string`                               | none                    |
| `id`                   | `string`                               | generated               |
| `type`                 | `ToastType`                            | `Default`               |
| `position`             | `ToastPosition.Top \| Bottom`          | config (`Top`)          |
| `duration`             | `number` ms, `0` = until dismissed     | config (`4000`)         |
| `style`                | `ToastStyle`                           | platform colors         |
| `enableSwipeToDismiss` | `boolean`                              | config (`true`)         |
| `enableHaptics`        | `boolean`                              | config (`true`)         |
| `icon`                 | `string \| ImageLoader`                | type icon               |
| `showIcon`             | `boolean`                              | `true` except `Default` |
| `dismissOnPress`       | `boolean`                              | `false`                 |
| `onPress`              | `() => void`                           |                         |
| `action`               | `{ label, onPress }`                   | none                    |
| `onDismiss`            | `(reason: ToastDismissReason) => void` | called once per toast   |

`ToastStyle` colors are `0xRRGGBBAA` numbers, like NitroUI's color props: `backgroundColor`, `titleColor`, `messageColor`, `accentColor` (icon and spinner), plus `cornerRadius` in points. Missing colors follow light and dark mode. Without `backgroundColor`, iOS 26+ draws Liquid Glass (a blur on older iOS). Android defaults to Material 3 colors, using the wallpaper's dynamic colors on Android 12+.

`icon` replaces the type icon:

```ts
import logo from './assets/logo.svg'

toast('Starred', { icon: 'star.fill' }) // SF Symbol or asset name on iOS, drawable resource on Android
toast('Synced', { icon: logo }) // imported SVG, PNG, JPEG or WebP
toast('New follower', { icon: 'https://example.com/avatar.png' }) // PNG or JPEG URL
```

Named icons are tinted with `accentColor`; images keep their colors. An image or URL shows the type icon until it has loaded. Loading toasts always show their spinner. Image and URL icons work with the `toast` functions; `Toaster.show` takes names only.

`ToasterConfig` sets `position`, `duration`, `maxVisible` (toasts on screen per position; the rest wait in order), `offset` (points from the safe-area edge), `style`, `enableSwipeToDismiss` and `enableHaptics`.

Invalid values (negative `duration`, `maxVisible` below 1) throw, and leave nothing queued.

`action` adds a button tinted with `accentColor`. Pressing it calls its `onPress`, then dismisses the toast with `ToastDismissReason.Action`. An update without `action` removes the button. VoiceOver offers it as a custom action.

`ToastDismissReason` is `Timeout`, `Swipe`, `Press`, `Programmatic` or `Action`. Updating a toast by id does not call `onDismiss`.

### `Toaster`

`toast` uses one shared `Toaster`, available through `getToaster()`. `Toaster` is the imperative core: `show(options)`, `dismiss(id)`, `dismissAll()`, `configure(config)` and `count` (on screen plus queued). Create your own with `new Toaster(new ToastPresenter())` only if you need a separate queue.

## How it works

- **C++ `Toaster`** (`cpp/`) owns ids, the per-position queue, defaults, validation and your callbacks. Both platforms share it, so queueing behaves the same on iOS and Android.
- **Swift and Kotlin `ToastPresenter`** only draw: views, stack animations, swipe and tap, the expiry timer and haptics. Timers pause while a toast is dragged.
- iOS draws in an overlay window that only takes touches on a toast and is hidden while no toast is shown. Android draws in an overlay on the NitroUI Activity that passes other touches through and survives Activity recreation.
- Toasts respect Reduce Motion and Dynamic Type on iOS, and are announced by VoiceOver and TalkBack.
- Every call runs on the main thread, like NitroUI's JavaScript. No thread hops, no bridge serialization.

## License

MIT
