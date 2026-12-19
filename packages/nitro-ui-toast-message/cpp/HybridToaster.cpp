#include "HybridToaster.hpp"

#include <memory>
#include <utility>

namespace margelo::nitro::nitrouitoastmessage {

namespace {
  std::optional<Callback<void()>> onAction(const ToastOptions& options) {
    if (!options.action.has_value()) return std::nullopt;
    return options.action->onPress;
  }
} // namespace

HybridToaster::HybridToaster(const HybridToastPresenterSpecCxx& presenter)
    : _presenter(presenter), _queue(static_cast<std::size_t>(_defaults.maxVisible)) {}

double HybridToaster::getCount() {
  return static_cast<double>(_queue.size());
}

std::string HybridToaster::show(const ToastOptions& options) {
  std::string id = options.id.value_or("");
  // A generated id must not take over a caller-supplied one.
  if (id.empty()) {
    do id = "toast-" + std::to_string(_nextId++);
    while (_queue.find(id) != nullptr);
  }

  const ToastQueue::Entry* existing = _queue.find(id);
  // An update keeps the toast's position, so it never jumps between stacks.
  const ToastPosition position = existing != nullptr ? _records.at(existing->key).content.position : options.position.value_or(_defaults.position);
  // Resolve before touching the queue, so invalid options leave no trace.
  ToastContent content = _defaults.resolve(existing != nullptr ? existing->key : 0, options);
  content.position = position;

  const ToastQueue::Added added = _queue.add(id, static_cast<int>(position));
  content.key = added.key;
  if (added.isNew) {
    _records.emplace(added.key, Record{std::move(content), options.dismissOnPress.value_or(false), options.onPress, onAction(options), options.onDismiss});
    if (added.visible) present(added.key);
    return id;
  }

  Record& record = _records.at(added.key);
  record.content = std::move(content);
  if (options.dismissOnPress.has_value()) record.dismissOnPress = *options.dismissOnPress;
  if (options.onPress.has_value()) record.onPress = options.onPress;
  // The button follows the content, which drops it when the update has no action.
  record.onAction = onAction(options);
  if (options.onDismiss.has_value()) record.onDismiss = options.onDismiss;
  if (added.visible) _presenter.update(record.content);
  return id;
}

void HybridToaster::dismiss(const std::string& id) {
  if (const ToastQueue::Entry* entry = _queue.find(id)) {
    finish(entry->key, ToastDismissReason::PROGRAMMATIC, entry->visible);
  }
}

void HybridToaster::dismissAll() {
  std::vector<ToastQueue::Entry> entries = _queue.takeAll();
  std::unordered_map<double, Record> records = std::exchange(_records, {});
  for (const ToastQueue::Entry& entry : entries) {
    if (entry.visible) _presenter.hide(entry.key);
  }
  for (const ToastQueue::Entry& entry : entries) {
    auto it = records.find(entry.key);
    if (it != records.end() && it->second.onDismiss.has_value()) (*it->second.onDismiss)(ToastDismissReason::PROGRAMMATIC);
  }
}

void HybridToaster::configure(const ToasterConfig& config) {
  _defaults.apply(config);
  presentAll(_queue.setMaxVisible(static_cast<std::size_t>(_defaults.maxVisible)));
}

void HybridToaster::present(double key) {
  // The presenter outlives no toast it was given, but may outlive this Toaster: hold it weakly.
  std::weak_ptr<HybridToaster> weakSelf = std::dynamic_pointer_cast<HybridToaster>(shared_from_this());
  _presenter.present(_records.at(key).content, Callback<void(ToastEvent)>::make([weakSelf, key](ToastEvent event) {
                       if (auto self = weakSelf.lock()) self->handleEvent(key, event);
                     }));
}

void HybridToaster::presentAll(const std::vector<double>& keys) {
  for (double key : keys) present(key);
}

void HybridToaster::handleEvent(double key, ToastEvent event) {
  auto it = _records.find(key);
  if (it == _records.end()) return;
  switch (event) {
    case ToastEvent::PRESSED: {
      const bool dismissOnPress = it->second.dismissOnPress;
      if (it->second.onPress.has_value()) (*it->second.onPress)();
      if (dismissOnPress) finish(key, ToastDismissReason::PRESS, true);
      break;
    }
    case ToastEvent::ACTION: {
      // Copy first: the callback may show or dismiss toasts, which changes _records.
      std::optional<Callback<void()>> onAction = it->second.onAction;
      if (onAction.has_value()) (*onAction)();
      finish(key, ToastDismissReason::ACTION, true);
      break;
    }
    case ToastEvent::SWIPED:
      finish(key, ToastDismissReason::SWIPE, false);
      break;
    case ToastEvent::EXPIRED:
      finish(key, ToastDismissReason::TIMEOUT, true);
      break;
  }
}

void HybridToaster::finish(double key, ToastDismissReason reason, bool hide) {
  auto it = _records.find(key);
  if (it == _records.end()) return;
  std::optional<Callback<void(ToastDismissReason)>> onDismiss = std::move(it->second.onDismiss);
  _records.erase(it);
  std::vector<double> promoted = _queue.remove(key);
  if (hide) _presenter.hide(key);
  presentAll(promoted);
  if (onDismiss.has_value()) (*onDismiss)(reason);
}

} // namespace margelo::nitro::nitrouitoastmessage
