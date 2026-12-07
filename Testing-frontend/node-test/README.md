# Node.js Built-in Test Runner Demo (`node-test`)

Minimal ES Module (`"type": "module"`) Node.js project demonstrating unit testing and function mocking using Node's native `node:test` and `node:assert` modules with zero external dependencies.

## Files

- [`app.js`](./app.js) — Exports:
  - `greet(name)` -> `` `Hello ${name}` ``
  - `greetInHindi(name)` -> `` `Namaste, ${name}` ``
  - `processOrder(data, dependency)` -> calls `dependency.processPayment(data.ammont)` and returns payment info
- [`test/app.test.js`](./test/app.test.js) — Uses `test`, `describe`, and `mock` from `node:test` alongside `node:assert`:
  - `Greeting Function` suite: verifies `greet` and `greetInHindi`
  - `Order Processing` suite: mocks `processPayment` via `mock.fn(...)` *(Note: the order test currently compares two separate objects containing `Math.random()` with `assert.strictEqual`, which fails unless `deepStrictEqual` / fixed transaction ID is used.)*
- [`package.json`](./package.json) — ESM configuration (`npm test` currently holds the default `npm init` placeholder script).

## Run Tests

Requires **Node.js 23+** (or Node 20+ with `--test`). From `Testing-frontend/node-test/`:

```bash
node --test
```
