internal import UIKit

extension ToastType {
  func playHaptic() {
    switch self {
    case .success: UINotificationFeedbackGenerator().notificationOccurred(.success)
    case .error: UINotificationFeedbackGenerator().notificationOccurred(.error)
    case .warning: UINotificationFeedbackGenerator().notificationOccurred(.warning)
    case .default, .info, .loading: UIImpactFeedbackGenerator(style: .light).impactOccurred()
    }
  }
}
