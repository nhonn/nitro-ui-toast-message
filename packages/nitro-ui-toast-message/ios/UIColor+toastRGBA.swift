internal import UIKit

extension UIColor {
  /// Reads a NitroUI-style `0xRRGGBBAA` color number.
  convenience init(toastRGBA value: Double) {
    let rgba = UInt32(truncatingIfNeeded: Int64(value))
    self.init(
      red: CGFloat((rgba >> 24) & 0xFF) / 255,
      green: CGFloat((rgba >> 16) & 0xFF) / 255,
      blue: CGFloat((rgba >> 8) & 0xFF) / 255,
      alpha: CGFloat(rgba & 0xFF) / 255
    )
  }
}
