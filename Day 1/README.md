# Day 1 — Java Basics & Packages

Introductory Core Java exercises covering `main` method execution, package structure, cross-package imports, constructor overloading, and `protected` access across classes.

## Files

| File | Package | Description |
| :--- | :--- | :--- |
| [Try.java](./Try.java) | *(default)* | Basic `"Hello World"` entry point (`Try.main`). |
| [pack1/First.java](./pack1/First.java) | `pack1` | Imports `pack2.Second`, instantiates `new Second(5)`, and prints `s.getId()`. |
| [pack2/Second.java](./pack2/Second.java) | `pack2` | Demonstrates package encapsulation, `protected int id`, overloaded constructors (`Second()`, `Second(int id)`), and `getId()`. |

## Compile & Run

From the `Day 1` directory:

```bash
javac Try.java pack2/Second.java pack1/First.java
java Try
java pack1.First
```
