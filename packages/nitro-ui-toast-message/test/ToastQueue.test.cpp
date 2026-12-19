// Host test for the pure C++ queue. Run through `bun test` (test/ToastQueue.test.ts).
#include "../cpp/ToastQueue.hpp"

#include <cstdio>
#include <cstdlib>
#include <stdexcept>
#include <vector>

using margelo::nitro::nitrouitoastmessage::ToastQueue;

#define CHECK(condition)                                                     \
  do {                                                                       \
    if (!(condition)) {                                                      \
      std::fprintf(stderr, "%s:%d: CHECK(%s) failed\n", __FILE__, __LINE__, #condition); \
      std::exit(1);                                                          \
    }                                                                        \
  } while (0)

int main() {
  // Lanes fill up to maxVisible independently; the rest wait.
  ToastQueue queue(2);
  auto a = queue.add("a", 0);
  auto b = queue.add("b", 0);
  auto c = queue.add("c", 0);
  auto d = queue.add("d", 1);
  CHECK(a.isNew && a.visible && b.visible);
  CHECK(c.isNew && !c.visible);
  CHECK(d.visible);
  CHECK(queue.size() == 4);

  // Same id reuses the entry.
  auto again = queue.add("c", 1);
  CHECK(!again.isNew && again.key == c.key && !again.visible && queue.size() == 4);

  // Removing a visible toast promotes the oldest waiting one in its lane.
  CHECK(queue.remove(a.key) == std::vector<double>{c.key});
  CHECK(queue.find("c")->visible);
  // Removing a waiting toast promotes nothing; unknown keys are ignored.
  auto e = queue.add("e", 0);
  CHECK(!e.visible);
  CHECK(queue.remove(e.key).empty());
  CHECK(queue.remove(999).empty());

  // Raising maxVisible promotes waiting toasts in order.
  auto f = queue.add("f", 0);
  auto g = queue.add("g", 0);
  CHECK(queue.setMaxVisible(4) == (std::vector<double>{f.key, g.key}));
  // Lowering it keeps toasts already on screen.
  CHECK(queue.setMaxVisible(1).empty());
  CHECK(queue.find(f.key)->visible);
  auto h = queue.add("h", 0);
  CHECK(!h.visible);

  // takeAll empties the queue in insertion order; keys never repeat.
  auto all = queue.takeAll();
  CHECK(queue.size() == 0 && all.size() == 6 && all.front().id == "b");
  CHECK(queue.add("b", 0).key > h.key);

  bool threw = false;
  try {
    queue.setMaxVisible(0);
  } catch (const std::invalid_argument&) {
    threw = true;
  }
  CHECK(threw);

  std::puts("ToastQueue: ok");
  return 0;
}
