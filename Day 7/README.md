# Day 7 — Singleton Pattern & Spring Core Fundamentals

Day 7 explores the Singleton design pattern in plain Java alongside Spring Core Dependency Injection, bean scopes, and lifecycle hooks.

## Contents

- **[SingleObjectClass/](./SingleObjectClass/)** — Eager Singleton pattern implementation (`SingleObject.java`) and identity verification via `hashCode()` / `.equals()` (`callingClass.java`).
- **[SpringCoreFundamentals/](./SpringCoreFundamentals/README.md)** — Maven project (`Spring Framework 7.0.9`, Java 27) covering `@Configuration`, `@Bean`, `@ComponentScan`, Constructor DI, Field DI, `@Primary`, `@Scope("prototype")`, `@PostConstruct`, and `@PreDestroy`.

## Running `SingleObjectClass`

From the `Day 7` directory:

```bash
javac SingleObjectClass/*.java
java SingleObjectClass.callingClass
```

For the Spring Core project, see [SpringCoreFundamentals/README.md](./SpringCoreFundamentals/README.md).
