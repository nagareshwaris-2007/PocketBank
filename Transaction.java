// Transaction.java: one line of an account's history. (Done: you do not need to change it.)
//
// A record is a class whose only job is to hold some values: Java writes its constructor, its getters
// (kind(), amount(), balanceAfter()), and equals and toString for it. Its values cannot change.

public record Transaction(String kind, long amount, long balanceAfter) {
    public static final String DEPOSIT = "Deposit";
    public static final String WITHDRAWAL = "Withdrawal";
    public static final String INTEREST = "Interest";
}
