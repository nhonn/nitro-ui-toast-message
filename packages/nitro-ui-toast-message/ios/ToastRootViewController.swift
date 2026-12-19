internal import UIKit

/// The overlay window's root. It reports size and safe-area changes so stacks can relayout.
final class ToastRootViewController: UIViewController {
  var onLayout: (() -> Void)?

  override func loadView() {
    view = UIView()
    view.backgroundColor = .clear
  }

  override func viewDidLayoutSubviews() {
    super.viewDidLayoutSubviews()
    onLayout?()
  }

  // Leave the status bar to the app's own windows.
  override var childForStatusBarStyle: UIViewController? { nil }
}
