internal import UIKit

/// One toast: icon or spinner, title and message, with tap, swipe and its own expiry timer.
final class ToastView: UIView {
  private(set) var content: ToastContent
  /// Receives taps, swipes and expiry. Set by the presenter before the toast appears.
  var onEvent: ((ToastEvent) -> Void)?

  /// Glass (iOS 26+) or blur behind the content, used when no `backgroundColor` is set.
  private let material = UIVisualEffectView()
  private let iconView = UIImageView()
  private let spinner = UIActivityIndicatorView(style: .medium)
  private let titleLabel = UILabel()
  private let messageLabel = UILabel()
  private let actionButton = UIButton(configuration: .plain())
  private var expiry: DispatchWorkItem?
  private var isSwipedAway = false

  init(content: ToastContent) {
    self.content = content
    super.init(frame: .zero)

    layer.shadowColor = UIColor.black.cgColor
    layer.shadowOpacity = 0.15
    layer.shadowRadius = 12
    layer.shadowOffset = CGSize(width: 0, height: 4)

    material.frame = bounds
    material.autoresizingMask = [.flexibleWidth, .flexibleHeight]
    // The blur needs clipping for its corner radius; glass shapes itself and clipping cuts its shadow.
    if #unavailable(iOS 26.0) { material.clipsToBounds = true }
    material.isUserInteractionEnabled = false
    addSubview(material)

    iconView.setContentHuggingPriority(.required, for: .horizontal)
    // A fixed box keeps a large custom image from stretching the toast.
    iconView.widthAnchor.constraint(equalToConstant: 24).isActive = true
    iconView.heightAnchor.constraint(equalToConstant: 24).isActive = true
    iconView.preferredSymbolConfiguration = UIImage.SymbolConfiguration(pointSize: 20, weight: .semibold)
    spinner.hidesWhenStopped = true
    titleLabel.font = UIFontMetrics(forTextStyle: .subheadline).scaledFont(for: .systemFont(ofSize: 15, weight: .semibold))
    titleLabel.adjustsFontForContentSizeCategory = true
    titleLabel.numberOfLines = 0
    messageLabel.font = .preferredFont(forTextStyle: .footnote)
    messageLabel.adjustsFontForContentSizeCategory = true
    messageLabel.numberOfLines = 0

    let texts = UIStackView(arrangedSubviews: [titleLabel, messageLabel])
    texts.axis = .vertical
    texts.spacing = 2
    actionButton.setContentHuggingPriority(.required, for: .horizontal)
    actionButton.setContentCompressionResistancePriority(.required, for: .horizontal)
    actionButton.addTarget(self, action: #selector(handleAction), for: .primaryActionTriggered)
    let row = UIStackView(arrangedSubviews: [iconView, spinner, texts, actionButton])
    row.alignment = .center
    row.spacing = 12
    row.translatesAutoresizingMaskIntoConstraints = false
    addSubview(row)
    NSLayoutConstraint.activate([
      row.leadingAnchor.constraint(equalTo: leadingAnchor, constant: 16),
      row.trailingAnchor.constraint(equalTo: trailingAnchor, constant: -16),
      row.topAnchor.constraint(equalTo: topAnchor, constant: 14),
      row.bottomAnchor.constraint(equalTo: bottomAnchor, constant: -14),
    ])

    isAccessibilityElement = true
    accessibilityTraits = .staticText
    addGestureRecognizer(UITapGestureRecognizer(target: self, action: #selector(handleTap)))
    addGestureRecognizer(UIPanGestureRecognizer(target: self, action: #selector(handlePan)))
    apply(content)
  }

  @available(*, unavailable)
  required init?(coder: NSCoder) {
    fatalError("init(coder:) is not supported")
  }

  func apply(_ content: ToastContent) {
    self.content = content
    let accent = content.accentColor.map(UIColor.init(toastRGBA:)) ?? content.type.accentColor
    layer.cornerRadius = content.cornerRadius
    if let color = content.backgroundColor {
      backgroundColor = UIColor(toastRGBA: color)
      material.effect = nil
      material.isHidden = true
    } else {
      backgroundColor = .clear
      material.isHidden = false
      material.layer.cornerRadius = content.cornerRadius
      if #available(iOS 26.0, *) {
        material.effect = UIGlassEffect(style: .regular)
        material.cornerConfiguration = .corners(radius: .fixed(content.cornerRadius))
      } else {
        material.effect = UIBlurEffect(style: .systemMaterial)
      }
    }
    // Glass casts its own shadow; a second one makes it look heavy.
    if #available(iOS 26.0, *) {
      layer.shadowOpacity = material.isHidden ? 0.15 : 0
    }
    titleLabel.text = content.title
    titleLabel.textColor = content.titleColor.map(UIColor.init(toastRGBA:)) ?? .label
    messageLabel.text = content.message
    messageLabel.isHidden = content.message.isEmpty
    messageLabel.textColor = content.messageColor.map(UIColor.init(toastRGBA:)) ?? .secondaryLabel

    let isLoading = content.type == .loading && content.showIcon
    iconView.tintColor = accent
    refreshIcon()
    spinner.color = accent
    if isLoading { spinner.startAnimating() } else { spinner.stopAnimating() }

    var action = UIButton.Configuration.plain()
    action.title = content.actionLabel
    action.titleTextAttributesTransformer = UIConfigurationTextAttributesTransformer { attributes in
      var attributes = attributes
      attributes.font = UIFontMetrics(forTextStyle: .subheadline).scaledFont(for: .systemFont(ofSize: 15, weight: .semibold))
      return attributes
    }
    action.baseForegroundColor = accent
    action.contentInsets = NSDirectionalEdgeInsets(top: 6, leading: 8, bottom: 6, trailing: 0)
    actionButton.configuration = action
    actionButton.isHidden = content.actionLabel == nil

    accessibilityLabel = content.message.isEmpty ? content.title : "\(content.title), \(content.message)"
    // The toast is one VoiceOver element, so its button is offered as a custom action.
    accessibilityCustomActions = content.actionLabel.map { label in
      [UIAccessibilityCustomAction(name: label) { [weak self] _ in
        self?.handleAction()
        return true
      }]
    }
    scheduleExpiry()
  }

  /// Shows the custom icon when it is available, otherwise the type's symbol.
  func refreshIcon() {
    // A loading toast shows its spinner instead, so toast.promise can pass one icon for every stage.
    let custom = content.showIcon && content.type != .loading ? content.icon.flatMap(ToastIcons.image(named:)) : nil
    let symbol = content.showIcon ? content.type.symbolName.flatMap { UIImage(systemName: $0) } : nil
    iconView.image = custom ?? symbol
    // Symbols keep their point size; images scale down into the box.
    iconView.contentMode = iconView.image?.isSymbolImage == true ? .center : .scaleAspectFit
    iconView.isHidden = iconView.image == nil
  }

  func cancelExpiry() {
    expiry?.cancel()
    expiry = nil
  }

  override func layoutSubviews() {
    super.layoutSubviews()
    // An explicit path keeps the shadow off the offscreen-render path.
    layer.shadowPath = UIBezierPath(roundedRect: bounds, cornerRadius: layer.cornerRadius).cgPath
  }

  private func scheduleExpiry() {
    cancelExpiry()
    guard content.duration > 0 else { return }
    let item = DispatchWorkItem { [weak self] in self?.onEvent?(.expired) }
    expiry = item
    DispatchQueue.main.asyncAfter(deadline: .now() + content.duration / 1000, execute: item)
  }

  @objc private func handleTap() {
    onEvent?(.pressed)
  }

  @objc private func handleAction() {
    onEvent?(.action)
  }

  @objc private func handlePan(_ gesture: UIPanGestureRecognizer) {
    guard content.enableSwipeToDismiss, !isSwipedAway, let container = superview else { return }
    let translation = gesture.translation(in: container)
    // Vertical drags only travel freely toward the toast's own edge.
    let edgeSign: CGFloat = content.position == .top ? -1 : 1
    let towardEdge = max(translation.y * edgeSign, 0)
    let awayFromEdge = min(translation.y * edgeSign, 0)

    switch gesture.state {
    case .began:
      cancelExpiry()
    case .changed:
      transform = CGAffineTransform(translationX: translation.x, y: (towardEdge + awayFromEdge * 0.15) * edgeSign)
      alpha = 1 - min(abs(translation.x) / max(bounds.width, 1), 1) * 0.6
    case .ended, .cancelled, .failed:
      let velocity = gesture.velocity(in: container)
      let horizontal = abs(translation.x) > bounds.width * 0.35 || abs(velocity.x) > 800
      let vertical = towardEdge > bounds.height * 0.5 || velocity.y * edgeSign > 600
      if gesture.state == .ended && (horizontal || vertical) {
        swipeAway(horizontally: horizontal, translation: translation)
      } else {
        UIView.animate(withDuration: 0.25, delay: 0, usingSpringWithDamping: 0.8, initialSpringVelocity: 0) {
          self.transform = .identity
          self.alpha = 1
        }
        scheduleExpiry()
      }
    default:
      break
    }
  }

  private func swipeAway(horizontally: Bool, translation: CGPoint) {
    isSwipedAway = true
    cancelExpiry()
    let distance = (window?.bounds.width ?? 500) + bounds.width
    let target: CGAffineTransform = horizontally
      ? CGAffineTransform(translationX: translation.x < 0 ? -distance : distance, y: transform.ty)
      : CGAffineTransform(translationX: transform.tx, y: content.position == .top ? -distance : distance)
    onEvent?(.swiped)
    UIView.animate(withDuration: 0.2, delay: 0, options: .curveEaseIn) {
      self.transform = target
      self.alpha = 0
    } completion: { _ in
      self.removeFromSuperview()
    }
  }
}
