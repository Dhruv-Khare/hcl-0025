# Day 5 — Exception Handling & Java Streams

Practice programs demonstrating custom exceptions, `try`/`catch` and manual `throw`, and functional data processing using the Java Stream API.

## Files

| File | Package | Concepts Demonstrated |
| :--- | :--- | :--- |
| [Exception/InvalidAgeException.java](./Exception/InvalidAgeException.java) | `Exception` | Custom checked `Throwable` subclass. |
| [Exception/CustomException.java](./Exception/CustomException.java) | `Exception` | Throws `InvalidAgeException("Under Age")` when `age < 18`. |
| [Exception/ExceptionHandling.java](./Exception/ExceptionHandling.java) | `Exception` | `try`/`catch` for `ArrayIndexOutOfBoundsException` and explicit `throw new ArithmeticException(...)`. |
| [Streams/filterevenodd.java](./Streams/filterevenodd.java) | `Streams` | Stream `filter`, `forEach`, and `count` on `List<Integer>`. |
| [Streams/task.java](./Streams/task.java) | `Streams` | Stream pipeline using `filter`, `map` (`"Mr.".concat`), `sorted`, and `reduce` on `List<String>`. |

## Compile & Run

From the `Day 5` directory:

```bash
javac Exception/*.java Streams/*.java
java Exception.CustomException
java Exception.ExceptionHandling
java Streams.filterevenodd
java Streams.task
```
