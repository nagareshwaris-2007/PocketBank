# Pocket Bank – Bank Account Simulator

## About the Project
Pocket Bank is a Java console-based banking application developed as part of Workora Java Development Task 2.

It simulates basic banking operations using object-oriented programming concepts.

## Features
- Deposit money into bank accounts.
- Withdraw money from accounts.
- Maintain a minimum balance of Rs 1000 in savings accounts.
- Calculate monthly interest.
- View transaction statements.
- List available bank accounts.
- Handle invalid inputs and insufficient balances.

## Technologies Used
- Java
- Object-Oriented Programming
- ArrayList
- Exception Handling

## Project Files
- `Account.java` – Handles account details, deposits and withdrawals.
- `SavingsAccount.java` – Adds monthly interest and minimum balance rules.
- `Transaction.java` – Stores transaction information.
- `Money.java` – Handles money conversion and formatting.
- `Desk.java` – Provides the banking menu and operations.
- `PocketBank.java` – Main application entry point.
- `Check.java` – Automated test program.

## How to Run

Compile:
```bash
javac -d out *.java
```

Run the application:
```bash
java -cp out PocketBank
```

Run automated tests:
```bash
java -cp out Check
```

## Testing
The project passed all 16 automated checks.

## How the Classes Work Together
The Account class stores account details and manages deposits and withdrawals. SavingsAccount extends Account and adds interest calculation and a minimum balance requirement. Transaction stores the details of each account operation. Desk handles the menu and allows users to perform banking operations.

## Menu Options
1. List – Displays all bank accounts.
2. Deposit – Adds money to an account.
3. Withdraw – Withdraws money from an account.
4. Interest – Adds monthly interest to savings accounts.
5. Statement – Displays transaction history.
0. Exit – Closes the application.

## What I Learned
Through this project, I learned about inheritance, encapsulation, method overriding, and exception handling in Java. Implementing the savings account minimum balance and transaction history was an important learning experience. I also learned how to compile Java programs and test them using automated checks.

## Author
Developed as part of the Workora Java Development Program.
