# nitro-ui-toast-message

[![CI](https://github.com/nhonn/nitro-ui-toast-message/actions/workflows/ci.yml/badge.svg)](https://github.com/nhonn/nitro-ui-toast-message/actions/workflows/ci.yml)
[![npm](https://img.shields.io/npm/v/nitro-ui-toast-message)](https://www.npmjs.com/package/nitro-ui-toast-message)

[![license](https://img.shields.io/npm/l/nitro-ui-toast-message)](LICENSE)

Native toast notifications for [NitroUI](https://nitro-ui.com) apps on iOS and Android: a shared C++ queue with UIKit (Swift) and Android view (Kotlin) presenters, built with Nitro 1.0 (`nitro-core` `1.0.0-alpha.nightly.137`).

- **One API, two platforms**: `toast`, `toast.success`, `toast.error`, `toast.loading`, `toast.promise`.
- **Update in place**: reuse an `id` to turn a loading toast into a success or error toast.
- **Native feel**: stacking animations, swipe to dismiss, haptics, custom icons.
- **Accessible**: VoiceOver and TalkBack announcements, Reduce Motion, Dynamic Type.
- **Fast**: runs on the main thread, no bridge serialization.

```sh
bun add nitro-ui-toast-message
```

```ts
import { toast } from 'nitro-ui-toast-message'

toast.success('Saved', { message: 'Your changes are live.' })

const id = toast.loading('Uploading…')
toast.success('Uploaded', { id })
```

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

Requires `nitro-ui-renderer` 0.6.1 or later. Docs: [nitro-ui-toast-message.otterspark.xyz](https://nitro-ui-toast-message.otterspark.xyz) · setup and full API: [package README](packages/nitro-ui-toast-message/README.md).

| Path                                                                 | Contents                                                                                                                                                                                                                                               |
| -------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| [`packages/nitro-ui-toast-message`](packages/nitro-ui-toast-message) | The published package: `Toaster` (C++) and `ToastPresenter` (Swift, Kotlin) specs, the `toast` API, Swift package and Gradle dependencies. See its [README](packages/nitro-ui-toast-message/README.md).                                                |
| [`example`](example)                                                 | A NitroUI app that calls the API, and the native harness tests.                                                                                                                                                                                        |
| [`website`](website)                                                 | The documentation site, built with [Nimbus](https://nimbus-docs.com): `cd website && bun install && bun run dev`.                                                                                                                                      |
| [`.agents/skills`](.agents/skills)                                   | Nitro and NitroUI agent skills from [margelo/react-native-skills](https://github.com/margelo/react-native-skills/tree/main/skills) and [margelo/nitro-ui](https://github.com/margelo/nitro-ui/tree/main/.agents/skills), pinned in `skills-lock.json`. |

## Develop

```sh
bun install          # links the workspace and prepares the example
bun run specs        # regenerates nitrogen/generated after a spec change
bun run lint
bun run format       # or format:check in CI
bun run typecheck
bun run test         # host unit tests, including the C++ queue
bun run test:ios     # native harness tests in the example app, on a booted simulator
bun run test:android # native harness tests in the example app, on a running emulator or device
```

See [CONTRIBUTING.md](CONTRIBUTING.md) for the native tests and pull request checklist, and the [changelog](packages/nitro-ui-toast-message/CHANGELOG.md) for releases.

The root `overrides` pin `nitro-core` and `nitrogen` to the same nightly for the whole workspace, including the NitroUI CLI that prepares the example.

## Run the example

```sh
cd example
bun run nitro-ui prepare
bun run ios --device <simulator-UDID>
bun run android --device <adb-serial>
```

Restore the skills on a fresh clone with `bunx skills install`.

Part of [OtterSpark OSS](https://oss.otterspark.xyz/).

## License

[MIT](LICENSE)
