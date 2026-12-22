# Changelog

All notable changes to `nitro-ui-toast-message` are documented here. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and versions follow [Semantic Versioning](https://semver.org/spec/v2.0.0.html). Until 1.0, minor versions may contain breaking changes.

## [Unreleased]

### Changed

- The example app now uses NitroUI 0.7.0. The `nitro-ui-renderer` peer range `>=0.6.1` already covers it, and NitroUI 0.7.0 still pins `nitro-core` `1.0.0-alpha.nightly.137.gd4793c40b8b8`, so no API or native changes.

## [0.2.0] - 2026-12-19

### Added

- Action buttons: `action: { label, onPress }` adds a button such as "Undo" to a toast. Pressing it calls `onPress` and dismisses the toast with the new `ToastDismissReason.Action`. An empty label shows no button, and an update without `action` removes it. TalkBack announces the Android button as a button, and a swipe that starts on it still dismisses the toast.

### Documentation

- A feature table with iOS and Android support in the READMEs and on the docs site's Overview page.
- npm keywords, and the package homepage now points at the docs site.

## [0.1.0] - 2026-12-19

First release.

### Added

- `toast()` with typed helpers (`toast.success`, `toast.error`, and the other types), `toast.promise`, updates and dismissal by id, and `getToaster().configure()` for app-wide defaults.
- Toast queue and `Toaster` in C++, shared by iOS and Android: toasts stack and wait their turn per position, and options merge with the configured defaults.
- iOS presenter (UIKit): a pass-through overlay window with stacking, swipe and tap to dismiss, expiry timers, haptics, Reduce Motion support, and VoiceOver announcements, including for in-place updates.
- Android presenter: an overlay on the NitroUI Activity with stacking, swipe and tap to dismiss, expiry timers and haptics. It survives Activity recreation.
- Custom icons through `icon`: a native image name (SF Symbol, asset or drawable), an image URL, or an `ImageLoader`. A toast shows its type icon until the image loads. A failed load is logged and retried on the next toast.
- Per-toast and default styling with `ToastStyle`. Colors that are not finite or out of range are rejected.

[Unreleased]: https://github.com/nhonn/nitro-ui-toast-message/compare/v0.2.0...HEAD
[0.2.0]: https://github.com/nhonn/nitro-ui-toast-message/compare/v0.1.0...v0.2.0
[0.1.0]: https://github.com/nhonn/nitro-ui-toast-message/releases/tag/v0.1.0
