# Day 4 — Functional Interfaces, Lambdas & Comparators

Examples covering Java `@FunctionalInterface`, built-in `Predicate<T>`, lambda expressions, custom `Comparator<Employee>`, and bidirectional `ListIterator` traversal.

> **Note:** `Assignment1.java` and `mycomparator.java` depend on the root [`Employee.java`](../Employee.java) class and `Day 4` is excluded from the root IntelliJ module (`HCL Training.iml`). Include the repository root (`..`) on the classpath when compiling/running them.

## Files

| File | Package | Description |
| :--- | :--- | :--- |
| [Assignment1.java](./Assignment1.java) | *(default)* | Creates a `List<Employee>`, sorts by salary using a lambda, and iterates forward/backward with `ListIterator`. |
| [mycomparator.java](./mycomparator.java) | *(default)* | Standalone `Comparator<Employee>` implementation comparing `Employee::getSalary`. |
| [FunctionalInterface/implement.java](./FunctionalInterface/implement.java) | `FunctionalInterface` | Implements `java.util.function.Predicate<Integer>` with a lambda for even/odd checks. |
| [lamdas/Calc.java](./lamdas/Calc.java) | `lamdas` | `@FunctionalInterface` defining `int calculate(int a, int b)`. |
| [lamdas/operate.java](./lamdas/operate.java) | `lamdas` | Lambda implementations of `Calc` for `+`, `-`, `*`, `/`, and `%`. |
| [lamdas/EvenOdd.java](./lamdas/EvenOdd.java) | `lamdas` | `@FunctionalInterface` defining `boolean check(int a)`. |
| [lamdas/CheckEvenOdd.java](./lamdas/CheckEvenOdd.java) | `lamdas` | Lambda implementation of `EvenOdd`. |

## Compile & Run

From the `Day 4` directory:

```bash
# Compile and run Assignment1 (depends on ../Employee.java)
javac -cp .. ../Employee.java Assignment1.java mycomparator.java
java -cp ".;.." Assignment1

# Compile and run FunctionalInterface and lamdas packages
javac FunctionalInterface/implement.java lamdas/*.java
java FunctionalInterface.implement
java lamdas.operate
java lamdas.CheckEvenOdd
```
