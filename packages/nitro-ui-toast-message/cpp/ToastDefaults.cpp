#include "ToastDefaults.hpp"

#include <cmath>
#include <stdexcept>
#include <string>

namespace margelo::nitro::nitrouitoastmessage {

namespace {
  constexpr double kDefaultCornerRadius = 14;

  void requireNonNegative(const std::optional<double>& value, const char* name) {
    if (value.has_value() && !(std::isfinite(*value) && *value >= 0)) {
      throw std::invalid_argument(std::string(name) + " must be a finite number >= 0.");
    }
  }

  // iOS converts colors with Int64(value), which traps on NaN, Infinity or out-of-range values.
  void requireColor(const std::optional<double>& value, const char* name) {
    if (value.has_value() && !(std::isfinite(*value) && *value >= 0 && *value <= 0xFFFFFFFF)) {
      throw std::invalid_argument(std::string(name) + " must be a finite number in 0...0xFFFFFFFF.");
    }
  }

  void validate(const std::optional<ToastStyle>& style) {
    if (!style.has_value()) return;
    requireNonNegative(style->cornerRadius, "style.cornerRadius");
    requireColor(style->backgroundColor, "style.backgroundColor");
    requireColor(style->titleColor, "style.titleColor");
    requireColor(style->messageColor, "style.messageColor");
    requireColor(style->accentColor, "style.accentColor");
  }

  template <typename T>
  std::optional<T> firstOf(const std::optional<T>& preferred, const std::optional<T>& fallback) {
    return preferred.has_value() ? preferred : fallback;
  }
} // namespace

void ToastDefaults::apply(const ToasterConfig& config) {
  requireNonNegative(config.duration, "duration");
  requireNonNegative(config.offset, "offset");
  if (config.maxVisible.has_value() && !(std::isfinite(*config.maxVisible) && *config.maxVisible >= 1)) {
    throw std::invalid_argument("maxVisible must be a finite number >= 1.");
  }
  validate(config.style);

  if (config.position.has_value()) position = *config.position;
  if (config.duration.has_value()) duration = *config.duration;
  if (config.maxVisible.has_value()) maxVisible = std::floor(*config.maxVisible);
  if (config.offset.has_value()) offset = *config.offset;
  if (config.style.has_value()) {
    // Missing style fields keep their current value.
    const ToastStyle& next = *config.style;
    style = ToastStyle(firstOf(next.backgroundColor, style.backgroundColor), firstOf(next.titleColor, style.titleColor),
                       firstOf(next.messageColor, style.messageColor), firstOf(next.accentColor, style.accentColor),
                       firstOf(next.cornerRadius, style.cornerRadius));
  }
  if (config.enableSwipeToDismiss.has_value()) enableSwipeToDismiss = *config.enableSwipeToDismiss;
  if (config.enableHaptics.has_value()) enableHaptics = *config.enableHaptics;
}

ToastContent ToastDefaults::resolve(double key, const ToastOptions& options) const {
  requireNonNegative(options.duration, "duration");
  validate(options.style);

  const ToastType type = options.type.value_or(ToastType::DEFAULT);
  // A loading toast waits for its result unless the caller set a duration.
  const double resolvedDuration = options.duration.value_or(type == ToastType::LOADING ? 0 : duration);
  const ToastStyle own = options.style.value_or(ToastStyle{std::nullopt, std::nullopt, std::nullopt, std::nullopt, std::nullopt});

  return ToastContent(key, type, options.position.value_or(position), options.title, options.message.value_or(""), resolvedDuration,
                      offset, firstOf(own.cornerRadius, style.cornerRadius).value_or(kDefaultCornerRadius),
                      options.showIcon.value_or(type != ToastType::DEFAULT || options.icon.has_value()),
                      options.enableSwipeToDismiss.value_or(enableSwipeToDismiss), options.enableHaptics.value_or(enableHaptics),
                      firstOf(own.backgroundColor, style.backgroundColor), firstOf(own.titleColor, style.titleColor),
                      firstOf(own.messageColor, style.messageColor), firstOf(own.accentColor, style.accentColor), options.icon,
                      // An empty label would be an invisible tap target, so it shows no button.
                      options.action.has_value() && !options.action->label.empty() ? std::optional<std::string>(options.action->label)
                                                                                    : std::nullopt);
}

} // namespace margelo::nitro::nitrouitoastmessage
