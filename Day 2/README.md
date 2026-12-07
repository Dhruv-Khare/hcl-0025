# Day 2 — Object-Oriented Programming (OOPS)

Core Java examples demonstrating constructors, constructor overloading, `static` counters, inheritance, the `super` keyword, interface-based polymorphism, and multiple inheritance via interfaces.

## Files

| File | Package | Concepts Demonstrated |
| :--- | :--- | :--- |
| [Demo.java](./Demo.java) | *(default)* | Imports `OOPS.A` and instantiates it. |
| [OOPS/A.java](./OOPS/A.java) | `OOPS` | Constructor access modifiers (public vs. default/private examples). |
| [OOPS/cons_overloading.java](./OOPS/cons_overloading.java) | `OOPS` | Constructor overloading with 0, 2, and 3 parameters (`static class A`). |
| [OOPS/instancecounter.java](./OOPS/instancecounter.java) | `OOPS` | `static int cnt` tracking instance creation across constructor chaining (`A`, `B`, `c extends A`). |
| [OOPS/learing_super.java](./OOPS/learing_super.java) | `OOPS` | Accessing hidden parent fields using `super.name` (`Animal` / `Dog`). |
| [OOPS/superclass.java](./OOPS/superclass.java) | `OOPS` | Invoking parent constructors with `super()` (`parent` / `child`). |
| [OOPS/inheritance/PaymentService.java](./OOPS/inheritance/PaymentService.java) | `OOPS.inheritance` | `PaymentService` interface (`void pay()`). |
| [OOPS/inheritance/CardPayment.java](./OOPS/inheritance/CardPayment.java) | `OOPS.inheritance` | Card implementation of `PaymentService`. |
| [OOPS/inheritance/UPIPayment.java](./OOPS/inheritance/UPIPayment.java) | `OOPS.inheritance` | UPI implementation of `PaymentService`. |
| [OOPS/inheritance/order.java](./OOPS/inheritance/order.java) | `OOPS.inheritance` | Runtime polymorphism (`PaymentService ps = new CardPayment()`). |
| [OOPS/inheritance/MultipleInheritance/PaymentService.java](./OOPS/inheritance/MultipleInheritance/PaymentService.java) | `OOPS.inheritance.MultipleInheritance` | `PaymentService` interface (`void pay()`). |
| [OOPS/inheritance/MultipleInheritance/PlaceOrder.java](./OOPS/inheritance/MultipleInheritance/PlaceOrder.java) | `OOPS.inheritance.MultipleInheritance` | `PlaceOrder` interface (`void order()`). |
| [OOPS/inheritance/MultipleInheritance/OrderService.java](./OOPS/inheritance/MultipleInheritance/OrderService.java) | `OOPS.inheritance.MultipleInheritance` | `OrderService` implementing both `PlaceOrder` and `PaymentService`. |

## Compile & Run

From the `Day 2` directory:

```bash
javac Demo.java OOPS/*.java OOPS/inheritance/*.java OOPS/inheritance/MultipleInheritance/*.java
java Demo
java OOPS.cons_overloading
java OOPS.instancecounter
java OOPS.learing_super
java OOPS.superclass
java OOPS.inheritance.order
java OOPS.inheritance.MultipleInheritance.OrderService
```
