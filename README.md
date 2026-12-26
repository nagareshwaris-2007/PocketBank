# Pocket Bank

A Java console program that models bank accounts: deposits and withdrawals that turn down amounts that make no sense, a savings account with interest and a minimum balance, and a history of every transaction.

**Built for:** Workora Java Development, Task 2 (Bank Account Simulator)

![The program running in a terminal](screenshot.png)

## What it does

- An Account class with private fields: the balance changes only through deposit and withdraw
- Amounts of zero or less, and withdrawals the account cannot cover, are turned down with a message
- A SavingsAccount that extends Account: monthly interest, and a minimum balance of Rs 1000
- A history of every transaction in an ArrayList, and a statement that prints it
- Money kept in whole paise, so no rupee is ever lost to rounding

## Build and run it

You need a JDK (Java Development Kit), version 17 or newer, such as Eclipse Temurin.

1. Build it: `javac -d out *.java`
2. Run it: `java -cp out PocketBank`. It starts with two made-up accounts, SB-1001 (savings) and CA-2001. Choose from the menu by number.

## How I checked it

- `java -cp out Check` runs the checks that came with the task (after the build).
- WRITE ONE OR TWO LINES ON WHAT ELSE YOU TESTED BY HAND.

## How the classes fit together

WRITE THREE OR FOUR SENTENCES: WHAT ACCOUNT KEEPS PRIVATE AND WHY, WHAT SAVINGSACCOUNT ADDS OR CHANGES, AND WHERE THE TRANSACTIONS ARE KEPT.

## The menu

LIST THE SIX CHOICES AND WHAT EACH ONE DOES, ONE LINE EACH.

## What this project taught me

WRITE TWO OR THREE SENTENCES IN YOUR OWN WORDS: WHAT WAS NEW, WHAT WAS HARD, WHAT YOU WOULD DO NEXT.
