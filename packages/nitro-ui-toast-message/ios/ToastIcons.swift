internal import UIKit

/// Custom toast icons. NitroUI calls every member on the main thread.
enum ToastIcons {
  /// Images sent from JS with `registerIcon`, by name. Shared by every presenter.
  // shortcut: never evicted, fine for a few app icons; switch to NSCache if callers pass many distinct URLs (avatars).
  static var registered: [String: UIImage] = [:]

  /// A registered image keeps its colors. An SF Symbol or asset-catalog name is tinted like the type icon.
  static func image(named name: String) -> UIImage? {
    registered[name] ?? UIImage(systemName: name) ?? UIImage(named: name)?.withRenderingMode(.alwaysTemplate)
  }
}
