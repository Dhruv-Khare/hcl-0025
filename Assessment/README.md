# Core Java Assessment — Library Management System

Core Java OOPS assessment implementing a Library Management domain model with abstract base classes, interfaces, polymorphism, email validation, and custom exception hierarchy.

## Structure

- **`HCL_Assessment_2_COREJAVA(2300320310177)/Assignment2/`** — Maven project (`in.com:Assignment2:1.0-SNAPSHOT`, Java 8):
  - `src/main/java/in/com/Main.java` — Application entry point stub.
  - `src/main/java/in/com/model/`:
    - `Borrowable.java` — Interface declaring `isAvailable()`, `borrow()`, and `giveFeedback(String)`.
    - `LibraryItem.java` — Abstract base class implementing `Borrowable` (`id`, `Title`, `year`, `available`, `feedBacks`, abstract `lateFeee(int dayslate)` and `giveFeedback(String)`).
    - `Dvd.java` — Subclass of `LibraryItem` (`durationMinutes`, late fee rate `5`/day).
    - `Magazine.java` — Subclass of `LibraryItem` (`issueNumber`, late fee rate `1`/day).
    - `Member.java` — Library member model (`id`, `name`, `email`, borrowed `List<LibraryItem>`) with basic email validation.
  - `src/main/java/in/com/Exception/`:
    - `LibraryException.java` (`RuntimeException`)
    - `BorrrowLimitExceededException.java`
    - `ItemNotAvailableException.java`
    - `ItemNotFoundException.java`
- **`in/com/model/Book.java`** — `Book extends LibraryItem` (`author`, `isbn`, late fee rate `2`/day). Stored outside `Assignment2/src/main/java/`.

## Build

From `Assessment/HCL_Assessment_2_COREJAVA(2300320310177)/Assignment2` (JDK 8+):

```bash
mvn compile
```

To also compile `Assessment/in/com/model/Book.java` against the compiled classes:

```bash
javac -cp target/classes -d target/classes ../../in/com/model/Book.java
```
