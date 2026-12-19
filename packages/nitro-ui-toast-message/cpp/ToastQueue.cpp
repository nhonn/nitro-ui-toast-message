#include "ToastQueue.hpp"

#include <algorithm>
#include <stdexcept>
#include <utility>

namespace margelo::nitro::nitrouitoastmessage {

ToastQueue::ToastQueue(std::size_t maxVisible) : _maxVisible(maxVisible) {
  if (maxVisible == 0) throw std::invalid_argument("maxVisible must be at least 1.");
}

ToastQueue::Added ToastQueue::add(const std::string& id, int lane) {
  if (const Entry* existing = find(id)) return {existing->key, false, existing->visible};
  std::size_t visibleInLane = 0;
  for (const Entry& entry : _entries) {
    if (entry.lane == lane && entry.visible) visibleInLane++;
  }
  const bool visible = visibleInLane < _maxVisible;
  const double key = _nextKey++;
  _entries.push_back({key, id, lane, visible});
  return {key, true, visible};
}

const ToastQueue::Entry* ToastQueue::find(const std::string& id) const {
  auto it = std::find_if(_entries.begin(), _entries.end(), [&](const Entry& entry) { return entry.id == id; });
  return it == _entries.end() ? nullptr : &*it;
}

const ToastQueue::Entry* ToastQueue::find(double key) const {
  auto it = std::find_if(_entries.begin(), _entries.end(), [&](const Entry& entry) { return entry.key == key; });
  return it == _entries.end() ? nullptr : &*it;
}

std::vector<double> ToastQueue::remove(double key) {
  std::vector<double> promoted;
  auto it = std::find_if(_entries.begin(), _entries.end(), [&](const Entry& entry) { return entry.key == key; });
  if (it == _entries.end()) return promoted;
  const int lane = it->lane;
  const bool wasVisible = it->visible;
  _entries.erase(it);
  if (wasVisible) promote(lane, promoted);
  return promoted;
}

std::vector<double> ToastQueue::setMaxVisible(std::size_t maxVisible) {
  if (maxVisible == 0) throw std::invalid_argument("maxVisible must be at least 1.");
  _maxVisible = maxVisible;
  std::vector<double> promoted;
  std::vector<int> lanes;
  for (const Entry& entry : _entries) {
    if (std::find(lanes.begin(), lanes.end(), entry.lane) == lanes.end()) lanes.push_back(entry.lane);
  }
  for (int lane : lanes) promote(lane, promoted);
  return promoted;
}

std::vector<ToastQueue::Entry> ToastQueue::takeAll() {
  return std::exchange(_entries, {});
}

void ToastQueue::promote(int lane, std::vector<double>& promoted) {
  // Lowering maxVisible never hides toasts already on screen; it only stops new ones.
  std::size_t visible = 0;
  for (const Entry& entry : _entries) {
    if (entry.lane == lane && entry.visible) visible++;
  }
  for (Entry& entry : _entries) {
    if (visible >= _maxVisible) break;
    if (entry.lane == lane && !entry.visible) {
      entry.visible = true;
      visible++;
      promoted.push_back(entry.key);
    }
  }
}

} // namespace margelo::nitro::nitrouitoastmessage
