// Desk.java: the menu, where a person tries everything. The accounts are kept in one ArrayList of Account,
// savings accounts included: a SavingsAccount is an Account, so it fits in the same list.

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Desk {
    static final String MENU = "1 List   2 Deposit   3 Withdraw   4 Interest   5 Statement   0 Exit";

    // Two made-up accounts to try things on.
    static List<Account> sampleAccounts() {
        List<Account> accounts = new ArrayList<>();
        SavingsAccount meera = new SavingsAccount("SB-1001", "Meera Nair", 3.5);
        meera.deposit(500000);
        Account kiran = new Account("CA-2001", "Kiran Das");
        kiran.deposit(1200000);
        accounts.add(meera);
        accounts.add(kiran);
        return accounts;
    }

    // The account with this number (any capitals), or null when there is none.
    static Account find(List<Account> accounts, String number) {
        for (Account account : accounts) {
            if (account.getNumber().equalsIgnoreCase(number.trim())) {
                return account;
            }
        }
        return null;
    }

    // Asks for an account number. When there is no such account it throws, so the menu says why and comes
    // back, where 1 lists the accounts.
    static Account askAccount(Scanner in, PrintStream out, List<Account> accounts) {
        out.print("Account number: ");
        Account account = find(accounts, in.nextLine());
        if (account == null) {
            throw new IllegalArgumentException("There is no account with that number. Choose 1 to see them.");
        }
        return account;
    }

    // Asks for an amount until it gets one Money.parse accepts.
    static long askAmount(Scanner in, PrintStream out) {
        while (true) {
            out.print("Amount in rupees: ");
            try {
                return Money.parse(in.nextLine());
            } catch (IllegalArgumentException e) {
                out.println(e.getMessage());
            }
        }
    }

    // printStatement prints an account's history: a header, then one line per transaction.
    
static void printStatement(Account account, PrintStream out) {
    out.println("Statement for " + account.getNumber() + ", " + account.getHolder());
    out.printf("%-12s %14s %14s%n", "", "Amount", "Balance");

    if (account.getTransactions().isEmpty()) {
        out.println("No transactions yet.");
        return;
    }

    for (Transaction t : account.getTransactions()) {
        String amount = Money.format(t.amount());

        if (t.kind().equals(Transaction.WITHDRAWAL)) {
            amount = Money.format(-t.amount());
        }

        out.printf("%-12s %14s %14s%n",
                t.kind(),
                amount,
                Money.format(t.balanceAfter()));
    }
}


    // run: the menu loop. It shows the menu, reads a choice and does it, until 0 or the end of the input.
    
static void run(Scanner in, PrintStream out, List<Account> accounts) {
    out.println("Pocket Bank: accounts in rupees, made up for practice.");

    while (true) {
        out.println();
        out.println(MENU);
        out.print("Choose 0-5: ");

        if (!in.hasNextLine()) {
            return;
        }

        String choice = in.nextLine().trim();

        try {
            switch (choice) {

                case "1" -> {
                    for (Account account : accounts) {
                        out.println(account);
                    }
                }

                case "2" -> {
                    Account account = askAccount(in, out, accounts);
                    long amount = askAmount(in, out);

                    account.deposit(amount);

                   out.println("Done. The balance is "
        + Money.format(account.getBalance()) + ".");
                }

                case "3" -> {
                    Account account = askAccount(in, out, accounts);
                    long amount = askAmount(in, out);

                    account.withdraw(amount);

                    out.println("Done. The balance is "
        + Money.format(account.getBalance()) + ".");
                }

                case "4" -> {
                    for (Account account : accounts) {
                        if (account instanceof SavingsAccount savings) {
                            long interest = savings.addMonthlyInterest();

                            out.println(savings.getNumber()
                                    + ": interest added "
                                    + Money.format(interest));
                        }
                    }
                }

                case "5" -> {
                    Account account = askAccount(in, out, accounts);
                    printStatement(account, out);
                }

                case "0" -> {
                    out.println("Goodbye.");
                    return;
                }

                default -> out.println("Choose a number from 0 to 5.");
            }

        } catch (IllegalArgumentException e) {
            out.println("Not done: " + e.getMessage());
        }
    }
}
}
