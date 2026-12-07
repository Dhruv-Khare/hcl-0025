# Day 3 — Java Collections Framework

Hands-on programs exploring core `java.util` collection interfaces and implementations (`List`, `Stack`, `Queue`, `Deque`, `PriorityQueue`, `Set`, `Map`) along with custom object sorting.

## Files

| File | Collection / Concept | Description |
| :--- | :--- | :--- |
| [Student.java](./Student.java) | `ArrayList<Student>`, `Collections.sort` | Sorts a list of `Student` objects using a lambda comparator (ascending `age`, then descending `marks`). |
| [StackImp.java](./StackImp.java) | `Stack<Integer>` | LIFO operations (`push`, `pop`). |
| [QueueClass.java](./QueueClass.java) | `Queue<Integer>` (`LinkedList`) | FIFO operations (`add`, `poll`). |
| [DequeueImp.java](./DequeueImp.java) | `Deque<Integer>` (`LinkedList`) | Double-ended queue operations (`offerFirst`, `offerLast`, `pollFirst`, `pollLast`). |
| [pqimp.java](./pqimp.java) | `PriorityQueue<Integer>` | Min-heap priority ordering. |
| [Setimp.java](./Setimp.java) | `Set<Integer>` (`HashSet`) | Unique element storage / deduplication. |
| [map.java](./map.java) | `Map<Integer, String>` (`HashMap`) | Key-value pair insertion and retrieval. |

## Compile & Run

From the `Day 3` directory:

```bash
javac *.java
java Student
java StackImp
java QueueClass
java DequeueImp
java pqimp
java Setimp
java map
```
