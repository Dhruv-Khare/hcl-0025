# Java Practice

Standalone Java practice exercises covering Java 25+/27 syntax, `record` types, Stream API analytics pipelines, and the Collections Framework.

## Structure (`src/`)

| File | Package | Description |
| :--- | :--- | :--- |
| [src/Main.java](./src/Main.java) | *(default)* | Java 25+ compact `void main()` and `IO.println` starter. |
| [src/Assignment2/EmployeeAnalytics.java](./src/Assignment2/EmployeeAnalytics.java) | `Assignment2` | Uses `record Employee`, `BigDecimal`, `LocalDate`, `Set.of`, and Streams (`filter`, `sorted`, `limit`, `map`, `toList`) for engineering employee analytics and top-3 earners. |
| [src/Assignment2/OrderSalesPipeline.java](./src/Assignment2/OrderSalesPipeline.java) | `Assignment2` | Uses `record OrderLine`, `record Order`, and Stream `filter`/`map`/`reduce` to calculate total delivered order revenue. |
| [src/CollectionFramework/ArrayListClass.java](./src/CollectionFramework/ArrayListClass.java) | `CollectionFramework` | Empty placeholder class for `ArrayList` practice. |
| [src/CollectionFramework/Maps.java](./src/CollectionFramework/Maps.java) | `CollectionFramework` | `HashMap<Integer, String>` insertion, lookup, and `containsKey` checks. |
| [src/CollectionFramework/QueueClass.java](./src/CollectionFramework/QueueClass.java) | `CollectionFramework` | `PriorityQueue<Integer>` polling demonstration. |
| [src/CollectionFramework/Task.java](./src/CollectionFramework/Task.java) | `CollectionFramework` | `Student implements Comparable<Student>` sorted using `Comparator.comparingInt` (age) and `Comparator.comparingDouble` (marks). |

## Compile & Run

Requires **JDK 25+** (configured for **JDK 27** in `.idea/misc.xml`). From `JavaPractice/src`:

```bash
javac Main.java Assignment2/*.java CollectionFramework/*.java
java Main
java Assignment2.EmployeeAnalytics
java Assignment2.OrderSalesPipeline
java CollectionFramework.Maps
java CollectionFramework.QueueClass
java CollectionFramework.Task
```
