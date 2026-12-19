#pragma once

#include <NitroUiToastMessage/ToastContent.hpp>
#include <NitroUiToastMessage/ToastOptions.hpp>
#include <NitroUiToastMessage/ToasterConfig.hpp>

namespace margelo::nitro::nitrouitoastmessage {

/** The Toaster-wide defaults, and how they merge with one toast's options. */
struct ToastDefaults final {
  ToastPosition position = ToastPosition::TOP;
  double duration = 4000;
  double maxVisible = 3;
  double offset = 8;
  ToastStyle style{std::nullopt, std::nullopt, std::nullopt, std::nullopt, std::nullopt};
  bool enableSwipeToDismiss = true;
  bool enableHaptics = true;

  /** Validates the whole config first, so an invalid one changes nothing. */
  void apply(const ToasterConfig& config);
  [[nodiscard]] ToastContent resolve(double key, const ToastOptions& options) const;
};

} // namespace margelo::nitro::nitrouitoastmessage
