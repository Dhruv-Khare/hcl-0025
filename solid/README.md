# SOLID Refactoring Lab (Java)

HCL Tech Training — Java Full Stack Development (`Part A: SOLID Principles`).

## Tasks & Principles Applied

1. **Task 1 — Single Responsibility Principle (SRP)** (`com.hcl.solid.task1_srp`):
   Split `UserService` into dedicated collaborators—`UserValidator`, `UserRepository` (`InMemoryUserRepository`), and `EmailService` (`ConsoleEmailService`)—so each class has a single reason to change.
2. **Task 2 — Open/Closed Principle (OCP)** (`com.hcl.solid.task2_ocp`):
   Replaced shipping-cost `if/else` branching with the `ShippingRule` interface so new rules (such as `FreeOverThresholdShippingRule`) can be added without modifying `ShippingCostCalculator`.
3. **Task 3 — Liskov Substitution & Interface Segregation Principles (LSP + ISP)** (`com.hcl.solid.task3_lsp_isp`):
   Separated `Bird` from `Flyable` and `Swimmable` so `Ostrich` and `Penguin` never throw unsupported-flight errors, and split a fat `Machine` interface into `Printer`, `Scanner`, and `FaxMachine` so `SimplePrinter` and `BasicPhotocopier` only implement capabilities they support.
4. **Task 4 — Dependency Inversion Principle (DIP)** (`com.hcl.solid.task4_dip`):
   Injected the `Notifier` abstraction into `OrderNotificationService` via its constructor so new notification channels (`EmailNotifier`, `SmsNotifier`, `PushNotifier`) plug in without editing the service and unit tests verify behavior with `FakeNotifier`.

## Compile & Run

```powershell
mkdir out -Force
javac -d out (Get-ChildItem -Recurse -Filter *.java src\main\java | ForEach-Object FullName)
java -cp out com.hcl.solid.Main
```

## Run Tests

```powershell
mkdir out-test -Force
javac -d out-test (Get-ChildItem -Recurse -Filter *.java src\main\java, src\test\java | ForEach-Object FullName)
java -cp out-test com.hcl.solid.TestRunner
```
