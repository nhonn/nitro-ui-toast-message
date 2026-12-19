internal import NitroModules
internal import UIKit

/// Draws toasts in an overlay window that exists only while toasts are on screen.
/// NitroUI calls every member on the main thread.
final class HybridToastPresenter: HybridToastPresenterSpec {
  private static let gap: CGFloat = 8
  private static let horizontalMargin: CGFloat = 16
  private static let maxWidth: CGFloat = 560

  private var window: ToastOverlayWindow?
  private var views: [Double: ToastView] = [:]
  /// Each stack, oldest first. The newest toast sits closest to the screen edge.
  private var stacks: [ToastPosition: [ToastView]] = [:]

  func present(content: ToastContent, onEvent: any Callback<(ToastEvent), Void>) throws {
    let container = try prepareContainer()
    if views[content.key] != nil { throw RuntimeError("Toast \(content.key) is already presented.") }

    let view = ToastView(content: content)
    view.onEvent = { [weak self, weak view] event in
      if event == .swiped, let view { self?.forget(view) }
      onEvent.callAndForget(event)
    }
    views[content.key] = view
    stacks[content.position, default: []].append(view)
    container.addSubview(view)

    // Start just past the edge, then let the stack layout animate it in.
    layout(stackAt: content.position, animated: false, only: view)
    let reduceMotion = UIAccessibility.isReduceMotionEnabled
    view.alpha = 0
    if !reduceMotion {
      let shift = view.bounds.height + Self.gap
      view.transform = CGAffineTransform(translationX: 0, y: content.position == .top ? -shift : shift).scaledBy(x: 0.95, y: 0.95)
    }
    UIView.animate(withDuration: reduceMotion ? 0.2 : 0.45, delay: 0, usingSpringWithDamping: 0.8, initialSpringVelocity: 0) {
      view.transform = .identity
      view.alpha = 1
    }
    layout(stackAt: content.position, animated: true)

    if content.enableHaptics { content.type.playHaptic() }
    UIAccessibility.post(notification: .announcement, argument: view.accessibilityLabel)
  }

  func update(content: ToastContent) throws {
    guard let view = views[content.key] else { return }
    view.apply(content)
    UIAccessibility.post(notification: .announcement, argument: view.accessibilityLabel)
    layout(stackAt: view.content.position, animated: true)
  }

  func registerIcon(name: String, data: ArrayBuffer) throws {
    guard let image = UIImage(data: data.toData(copyIfNeeded: true), scale: UITraitCollection.current.displayScale) else {
      throw RuntimeError("Toast icon \"\(name)\" is not a PNG or JPEG image.")
    }
    ToastIcons.registered[name] = image
    var positions = Set<ToastPosition>()
    for view in views.values where view.content.icon == name {
      view.refreshIcon()
      positions.insert(view.content.position)
    }
    // The icon column can rewrap the text, so remeasure those stacks.
    for position in positions { layout(stackAt: position, animated: true) }
  }

  func hide(key: Double) throws {
    guard let view = views[key] else { return }
    forget(view)
    view.cancelExpiry()
    view.isUserInteractionEnabled = false
    let shift = view.bounds.height * 0.5
    UIView.animate(withDuration: 0.2, delay: 0, options: .curveEaseIn) {
      view.alpha = 0
      if !UIAccessibility.isReduceMotionEnabled {
        view.transform = CGAffineTransform(translationX: 0, y: view.content.position == .top ? -shift : shift).scaledBy(x: 0.95, y: 0.95)
      }
    } completion: { [weak self] _ in
      view.removeFromSuperview()
      self?.releaseWindowIfIdle()
    }
  }

  /// Drops a toast from the bookkeeping and closes the gap it leaves. Its view animates out on its own.
  private func forget(_ view: ToastView) {
    let position = view.content.position
    guard views.removeValue(forKey: view.content.key) != nil else { return }
    stacks[position]?.removeAll { $0 === view }
    layout(stackAt: position, animated: true)
    if views.isEmpty {
      // Let the last view finish animating out first.
      DispatchQueue.main.asyncAfter(deadline: .now() + 0.3) { [weak self] in self?.releaseWindowIfIdle() }
    }
  }

  private func prepareContainer() throws -> UIView {
    if let window, let root = window.rootViewController, window.windowScene?.activationState == .foregroundActive {
      window.isHidden = false
      return root.view
    }
    let scenes = UIApplication.shared.connectedScenes.compactMap { $0 as? UIWindowScene }
    guard let scene = scenes.first(where: { $0.activationState == .foregroundActive }) ?? scenes.first else {
      throw RuntimeError("Cannot show a toast: the app has no window scene.")
    }
    if let window, window.windowScene === scene, let root = window.rootViewController {
      window.isHidden = false
      return root.view
    }
    // The scene changed: move existing toasts along with a new window.
    let root = ToastRootViewController()
    root.onLayout = { [weak self] in self?.layoutAllStacks() }
    let overlay = ToastOverlayWindow(windowScene: scene)
    overlay.windowLevel = .alert + 1
    overlay.backgroundColor = .clear
    overlay.rootViewController = root
    overlay.isHidden = false
    for view in views.values { root.view.addSubview(view) }
    window?.isHidden = true
    window = overlay
    return root.view
  }

  private func releaseWindowIfIdle() {
    guard views.isEmpty, let window, window.rootViewController?.view.subviews.isEmpty ?? true else { return }
    // Hidden windows cost nothing to draw; keep it for the next toast.
    window.isHidden = true
  }

  private func layoutAllStacks() {
    for position in stacks.keys { layout(stackAt: position, animated: false) }
  }

  /// Positions a stack's toasts from the safe-area edge, newest first. `only` limits it to one view.
  private func layout(stackAt position: ToastPosition, animated: Bool, only target: ToastView? = nil) {
    guard let container = window?.rootViewController?.view, let stack = stacks[position] else { return }
    let bounds = container.bounds
    let insets = container.safeAreaInsets
    let width = min(bounds.width - Self.horizontalMargin * 2, Self.maxWidth)
    var distance: CGFloat = 0
    var placements: [(ToastView, CGRect)] = []
    for view in stack.reversed() {
      let height = view.systemLayoutSizeFitting(
        CGSize(width: width, height: UIView.layoutFittingCompressedSize.height),
        withHorizontalFittingPriority: .required,
        verticalFittingPriority: .fittingSizeLevel
      ).height
      let edge = view.content.offset + distance
      let y = position == .top ? insets.top + edge : bounds.height - insets.bottom - edge - height
      placements.append((view, CGRect(x: (bounds.width - width) / 2, y: y, width: width, height: height)))
      distance += height + Self.gap
    }
    let apply = {
      // bounds and center, not frame: a toast being dragged has a transform.
      for (view, frame) in placements where target == nil || view === target {
        view.bounds = CGRect(origin: .zero, size: frame.size)
        view.center = CGPoint(x: frame.midX, y: frame.midY)
        view.layoutIfNeeded()
      }
    }
    if animated {
      UIView.animate(withDuration: 0.35, delay: 0, usingSpringWithDamping: 0.85, initialSpringVelocity: 0, options: [.allowUserInteraction, .beginFromCurrentState], animations: apply)
    } else {
      apply()
    }
  }
}
