import { expect, test } from 'bun:test'
import { join } from 'node:path'
import { tmpdir } from 'node:os'

// Compiles and runs the host C++ test for the queue that both platforms share.
test('ToastQueue (C++)', () => {
  const binary = join(tmpdir(), `toast-queue-test-${process.pid}`)
  const dir = import.meta.dir
  const build = Bun.spawnSync([
    'c++',
    '-std=c++20',
    '-Wall',
    '-Werror',
    join(dir, 'ToastQueue.test.cpp'),
    join(dir, '../cpp/ToastQueue.cpp'),
    '-o',
    binary,
  ])
  expect(build.stderr.toString()).toBe('')
  expect(build.exitCode).toBe(0)
  const run = Bun.spawnSync([binary])
  expect(run.stderr.toString()).toBe('')
  expect(run.stdout.toString()).toBe('ToastQueue: ok\n')
})
