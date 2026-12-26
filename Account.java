// Account.java: a bank account. Its fields are private: the only way to change the balance is through
// deposit and withdraw, which turn down amounts that make no sense, and record every change.

import java.util.ArrayList;
import java.util.List;

public class Account {
    private final String number;
    private final String holder;
    private long balance;                                   // in paise
    private final List<Transaction> transactions = new ArrayList<>();

    public Account(String number, String holder) {
        this.number = number;
        this.holder = holder;
    }

    // TODO 1: four getters. getNumber() and getHolder() give back the fields, getBalance() the balance in
    // paise. getTransactions() gives back List.copyOf(transactions): a copy that cannot be changed, so no
    // code outside this class can add to the history or take from it.
    public String getNumber() {
    return number;
}

    public String getHolder() {
    return holder;
}

    public long getBalance() {
    return balance;
}

    public List<Transaction> getTransactions() {
    return List.copyOf(transactions);
}

    // The least this account must keep. A plain account can go down to zero; SavingsAccount keeps more.
    public long minimumBalance() {
        return 0;
    }

    // deposit(50000) adds Rs 500.00.

public void deposit(long amount) {
    if (amount <= 0) {
        throw new IllegalArgumentException("The amount must be more than zero.");
    }

    credit(amount, Transaction.DEPOSIT);
}



    // withdraw(20000) takes out Rs 200.00, if the account can spare it.
    

public void withdraw(long amount) {
    if (amount <= 0) {
        throw new IllegalArgumentException("The amount must be more than zero.");
    }

    long available = Math.max(0, balance - minimumBalance());

    if (amount > available) {
        throw new IllegalArgumentException(
            "Not enough money: you can take out up to "
            + Money.format(available) + "."
        );
    }

    balance -= amount;
    record(Transaction.WITHDRAWAL, amount);
}


    // Adds money and records it as kind: deposit uses it, and so does SavingsAccount for interest. protected
    // lets a subclass call it, where private would not. (Java's protected also opens it to classes in the
    // same package. All of Pocket Bank is one package, and only Account and SavingsAccount call it.)
    protected void credit(long amount, String kind) {
        balance += amount;
        record(kind, amount);
    }

    private void record(String kind, long amount) {
        transactions.add(new Transaction(kind, amount, balance));
    }

    // "SB-1001  Meera Nair  Rs 5000.00": one line for the menu's list of accounts.
    @Override
    public String toString() {
        return String.format("%-8s  %-14s  %12s", number, holder, Money.format(balance));
    }
}
