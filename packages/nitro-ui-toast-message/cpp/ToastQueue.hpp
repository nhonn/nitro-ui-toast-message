#pragma once

#include <cstddef>
#include <string>
#include <vector>

namespace margelo::nitro::nitrouitoastmessage {

/**
 * Tracks which toasts are on screen and which wait, per lane (screen position).
 * Each lane shows at most `maxVisible` toasts; the rest wait in insertion order.
 * Pure bookkeeping: it never touches views, so it is unit-tested on the host.
 */
class ToastQueue final {
public:
  struct Entry {
    double key;
    std::string id;
    int lane;
    bool visible;
  };

  struct Added {
    double key;
    /** `false` when a toast with the same id already existed and was reused. */
    bool isNew;
    bool visible;
  };

  explicit ToastQueue(std::size_t maxVisible);

  /** Adds a toast, or returns the existing entry with the same id. */
  Added add(const std::string& id, int lane);
  [[nodiscard]] const Entry* find(const std::string& id) const;
  [[nodiscard]] const Entry* find(double key) const;
  /** Removes a toast. Returns the keys of waiting toasts that just became visible. */
  std::vector<double> remove(double key);
  /** Returns the keys of waiting toasts that just became visible. */
  std::vector<double> setMaxVisible(std::size_t maxVisible);
  /** Removes every toast and returns them in insertion order. */
  std::vector<Entry> takeAll();
  [[nodiscard]] std::size_t size() const noexcept {
    return _entries.size();
  }

private:
  void promote(int lane, std::vector<double>& promoted);

  std::vector<Entry> _entries;
  std::size_t _maxVisible;
  double _nextKey = 1;
};

} // namespace margelo::nitro::nitrouitoastmessage
