
---

# Splitwise Clone (Java Backend CLI)

A robust, backend-focused clone of Splitwise built with Java and MySQL. This project demonstrates core software engineering principles including Low-Level Design (LLD), Object-Oriented Programming (OOP) design patterns, algorithmic optimization, and strict database transaction management.

## 🚀 Key Features

* **Dynamic Bill Splitting:** Split expenses equally, by exact amounts, or by percentages.
* **Optimized Debt Settlement:** Uses a Greedy Algorithm to simplify complex group debts into the absolute minimum number of transactions.
* **Data Integrity (ACID):** Strict manual database transaction management prevents orphaned data or partial expense records.
* **Defensive Business Rules:** Backend validations prevent the deletion of users or groups with unsettled financial balances.

## 🧠 Architecture & System Design

### 1. Low-Level Design (LLD) Patterns

* **Strategy Pattern:** Bill calculation logic is abstracted into a `SplitStrategy` interface (`EqualSplit`, `ExactSplitStrategy`, `PercentageSplitStrategy`). This adheres to the **Open/Closed Principle**, allowing new split behaviors to be added without modifying core business logic.
* **Data Access Object (DAO) Pattern:** The persistence layer (`UserDao`, `GroupDao`, `ExpenseDao`) is completely decoupled from the service layer, ensuring the **Single Responsibility Principle**.
* **Singleton Pattern:** Database connections are managed via a thread-safe Singleton to prevent connection pooling exhaustion.

### 2. Algorithmic Optimization (The Settlement Engine)

To prevent circular debts (e.g., A owes B, B owes C), the system utilizes a **Greedy Algorithm with a Two-Pointer approach**:

1. Aggregates all global net balances in $O(E)$ time.
2. Separates users into Creditors and Debtors, sorting them by magnitude in $O(N \log N)$ time.
3. Uses two pointers to aggressively settle the largest debts first `Math.min(creditor, debtor)` in $O(N)$ time.

### 3. Database & Transactions

* **Tech Stack:** MySQL (JDBC)
* **Transaction Management:** Auto-commit is disabled during expense creation. The system uses batch processing (`addBatch()`, `executeBatch()`) for multi-row insertions and guarantees Atomicity by utilizing `commit()` on success and `rollback()` on SQL exceptions.

---

## 🛠️ Prerequisites

Before you begin, ensure you have met the following requirements:

* **Java Development Kit (JDK):** Version 8 or higher.
* **MySQL Server:** Running locally or remotely.
* **MySQL Connector/J:** The JDBC driver for MySQL (e.g., `mysql-connector-j-9.7.0.jar`).

---

## 💻 How to Run Locally

### 1. Clone the repository

```bash
git clone https://github.com/your-username/your-repo-name.git
cd your-repo-name

```

### 2. Setup the Database

Create a MySQL database and the necessary tables for the application:

```sql
CREATE DATABASE splitwise_db;
USE splitwise_db;

-- Note: Ensure you create the following tables based on your schema:
-- 1. users
-- 2. user_groups
-- 3. group_members
-- 4. expenses
-- 5. expense_splits

```

### 3. Configure Environment

Create a `config.properties` file in the root directory of the project and add your database credentials:

```properties
DB_URL=jdbc:mysql://localhost:3306/splitwise_db
DB_USER=root
DB_PASSWORD=your_password

```

### 4. Compile and Run

Ensure your JDBC driver (`mysql-connector-j-9.7.0.jar`) is located in a `lib` folder in the root directory.

**For Windows:**

```bash
javac -cp "lib/mysql-connector-j-9.7.0.jar;." src/splitwise/*.java src/splitwise/dao/*.java src/splitwise/entities/*.java src/splitwise/strategies/*.java
java -cp "lib/mysql-connector-j-9.7.0.jar;." src.splitwise.Main

```

**For macOS/Linux:** *(Note the `:` instead of `;` for the classpath separator)*

```bash
javac -cp "lib/mysql-connector-j-9.7.0.jar:." src/splitwise/*.java src/splitwise/dao/*.java src/splitwise/entities/*.java src/splitwise/strategies/*.java
java -cp "lib/mysql-connector-j-9.7.0.jar:." src.splitwise.Main

```