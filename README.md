# PocketBank
A Java-based console application that simulates a simple banking system. It supports deposits, withdrawals, savings account minimum balance rules, monthly interest calculations, and transaction statements. Developed as part of Workora Java Development Task 2.
# Pocket Bank – Bank Account Simulator

## About the Project
Pocket Bank is a simple Java console-based banking application developed as part of **Workora Java Development Task 2**.

It simulates basic banking operations and demonstrates object-oriented programming concepts in Java.

## Features
- Create and manage bank accounts.
- Deposit money into accounts.
- Withdraw money from accounts.
- Maintain a minimum balance of ₹1,000 for savings accounts.
- Calculate monthly interest for savings accounts.
- View transaction statements.
- Display account details.
- Handle invalid inputs and insufficient balance.

## Technologies Used
- Java
- Object-Oriented Programming (OOP)
- ArrayList
- Exception Handling

## Project Files
- `Account.java` – Basic bank account operations.
- `SavingsAccount.java` – Savings account and interest calculations.
- `Transaction.java` – Stores transaction details.
- `Money.java` – Handles money formatting and conversion.
- `Desk.java` – Menu and banking operations.
- `PocketBank.java` – Main application entry point.
- `Check.java` – Automated tests.

## How to Run

### 1. Compile the Java files
```bash
javac -d out *.java
```

### 2. Run the application
```bash
java -cp out PocketBank
```

### 3. Run the tests
```bash
java -cp out Check
```

## Menu Options
| Option | Operation |
|---|---|
| 1 | List Accounts |
| 2 | Deposit |
| 3 | Withdraw |
| 4 | Add Monthly Interest |
| 5 | View Statement |
| 0 | Exit |

## Testing
The application successfully passed all 16 automated checks.

**16/16 checks passed.**

## Author
Developed as part of the Workora Java Development Program.

