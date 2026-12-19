internal import UIKit

extension ToastType {
  var accentColor: UIColor {
    switch self {
    case .success: return .systemGreen
    case .error: return .systemRed
    case .warning: return .systemOrange
    case .info: return .systemBlue
    case .default, .loading: return .label
    }
  }
}
