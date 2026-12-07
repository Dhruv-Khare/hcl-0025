# SQL Training Scripts (MySQL)

MySQL DDL, DML, and DQL practice scripts covering database creation, constraints, foreign keys, indexing, alterations, and filtering queries.

## Files

| Script | Database | Topics Covered |
| :--- | :--- | :--- |
| [schoolDB.sql](./schoolDB.sql) | `school_db` | `CREATE DATABASE`, `students` table (`AUTO_INCREMENT`, `PRIMARY KEY`, `NOT NULL`, `UNIQUE`, `CHECK`, `DEFAULT`), `marks` table with `FOREIGN KEY`, `INSERT`, `ALTER TABLE` (`ADD` / `MODIFY` / `RENAME COLUMN`), `CREATE INDEX`, `CREATE TABLE ... LIKE`, `UPDATE`, `DELETE`, `DROP TABLE`. |
| [DQL.sql](./DQL.sql) | `school_db` | `SELECT`, column aliases (`AS`), `WHERE` comparisons, `LIKE`, `IN`, `ORDER BY ... DESC`, `LIMIT`, and `DISTINCT`. |
| [hcltraining.sql](./hcltraining.sql) | `hcltraining_db` | `CREATE DATABASE`, `Trainers` table, `ALTER TABLE ... ADD COLUMN` with `CHECK (age >= 0)`. *(Note: ends with an incomplete `create table department(...)` draft statement.)* |

## Usage

Run in MySQL CLI or MySQL Workbench:

```sql
SOURCE schoolDB.sql;
SOURCE DQL.sql;
```

> **Note:** Complete or remove the trailing `department` table draft at the bottom of `hcltraining.sql` before executing it as a full script.
