extension ToastType {
  /// The SF Symbol drawn for this type, or `nil` when it has none.
  var symbolName: String? {
    switch self {
    case .success: return "checkmark.circle.fill"
    case .error: return "xmark.octagon.fill"
    case .warning: return "exclamationmark.triangle.fill"
    case .info: return "info.circle.fill"
    case .default, .loading: return nil
    }
  }
}
