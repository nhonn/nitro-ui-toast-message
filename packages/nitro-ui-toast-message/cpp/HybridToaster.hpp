#pragma once

#include "ToastDefaults.hpp"
#include "ToastQueue.hpp"

#include <NitroUiToastMessage/HybridToasterSpec.hpp>
#include <NitroUiToastMessage/ToastDismissReason.hpp>
#include <cstdint>
#include <unordered_map>

namespace margelo::nitro::nitrouitoastmessage {

/**
 * Owns the toast queue, ids, defaults and user callbacks; a `ToastPresenter` draws.
 * NitroUI runs JavaScript on the main thread, so every member and presenter event runs there.
 */
class HybridToaster final : public HybridToasterSpec {
public:
  explicit HybridToaster(const HybridToastPresenterSpecCxx& presenter);

  double getCount() override;
  std::string show(const ToastOptions& options) override;
  void dismiss(const std::string& id) override;
  void dismissAll() override;
  void configure(const ToasterConfig& config) override;

private:
  struct Record {
    ToastContent content;
    bool dismissOnPress;
    std::optional<Callback<void()>> onPress;
    std::optional<Callback<void()>> onAction;
    std::optional<Callback<void(ToastDismissReason)>> onDismiss;
  };

  void present(double key);
  void presentAll(const std::vector<double>& keys);
  void handleEvent(double key, ToastEvent event);
  void finish(double key, ToastDismissReason reason, bool hide);

  HybridToastPresenterSpecCxx _presenter;
  ToastDefaults _defaults;
  ToastQueue _queue;
  std::unordered_map<double, Record> _records;
  std::uint64_t _nextId = 1;
};

} // namespace margelo::nitro::nitrouitoastmessage
