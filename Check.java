// Check.java: checks your code the way a reviewer would.
//
// javac builds it together with your code. Run it in this folder:
//
//     javac -d out *.java
//     java -cp out Check
//
// Each line says PASS or FAIL, and a FAIL line says what came back instead. Build again after every change:
// the checks run the code from your last build. They type into your methods and read what they print, and
// checks that save files use temporary files, so your own files stay as they are. You do not need to
// change this file.

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

public class Check {
    static final int SECONDS = 10;                  // the most time one check may take
    static int passed = 0;
    static int failed = 0;
    static final List<Path> temporary = new ArrayList<>();

    // ---------------------------------------------------------------- what a check can report
    static class Failed extends RuntimeException {
        Failed(String message) {
            super(message);
        }
    }

    interface Body {
        void run() throws Exception;
    }

    static void expect(boolean ok, String message) {
        if (!ok) throw new Failed(message);
    }

    // expectSame(what, expected, actual): a FAIL line that shows both values
    static void expectSame(String what, Object expected, Object actual) {
        boolean same = expected == null ? actual == null
                : expected instanceof Double && actual instanceof Double
                        ? Math.abs((Double) expected - (Double) actual) < 1e-9
                        : expected.equals(actual);
        if (!same) throw new Failed(what + " gave " + show(actual) + ", expected " + show(expected));
    }

    // expectThrows(what, kind, body): body must throw kind (or a subclass); gives back what it threw
    static <T extends Throwable> T expectThrows(String what, Class<T> kind, Body body) throws Exception {
        try {
            body.run();
        } catch (Throwable thrown) {
            if (isTodo(thrown)) throw (RuntimeException) thrown;
            if (kind.isInstance(thrown)) return kind.cast(thrown);
            throw new Failed(what + " threw " + thrown.getClass().getSimpleName() + " (" + thrown.getMessage()
                    + "), expected " + kind.getSimpleName());
        }
        throw new Failed(what + " threw nothing, expected " + kind.getSimpleName());
    }

    // ---------------------------------------------------------------- how values look in a FAIL line
    static String show(Object value) {
        if (value == null) return "null";
        if (value instanceof String) {
            String text = (String) value;
            if (text.length() > 300) text = text.substring(0, 300) + " (and more)";
            return "\"" + text.replace("\n", "\\n").replace("\t", "\\t").replace("\"", "\\\"") + "\"";
        }
        if (value instanceof Character) return "'" + value + "'";
        if (value instanceof Collection) {
            List<String> parts = new ArrayList<>();
            for (Object item : (Collection<?>) value) parts.add(show(item));
            return "[" + String.join(", ", parts) + "]";
        }
        if (value instanceof Map) {
            List<String> parts = new ArrayList<>();
            for (Map.Entry<?, ?> e : ((Map<?, ?>) value).entrySet()) {
                parts.add(show(e.getKey()) + "=" + show(e.getValue()));
            }
            return "{" + String.join(", ", parts) + "}";
        }
        return String.valueOf(value);
    }

    // ---------------------------------------------------------------- typing in and reading what is printed
    // typing("85", "92"): a Scanner that reads those lines, as if a person typed them and pressed Enter
    static Scanner typing(String... lines) {
        StringBuilder text = new StringBuilder();
        for (String line : lines) text.append(line).append('\n');
        return new Scanner(text.toString());
    }

    // A screen to print on: pass screen.out where your method takes a PrintStream, then read screen.text()
    static final class Screen {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        final PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);

        String text() {
            return bytes.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
        }
    }

    // A temporary file with these lines (deleted at the end), for checks that read or save files
    static Path tempFile(String suffix, String... lines) throws Exception {
        Path file = Files.createTempFile("check-temp-", suffix);
        Files.write(file, List.of(lines), StandardCharsets.UTF_8);
        temporary.add(file);
        return file;
    }

    static Path tempPath(String suffix) throws Exception {
        Path file = tempFile(suffix);
        Files.delete(file);
        return file;
    }

    // ---------------------------------------------------------------- running one check
    static boolean isTodo(Throwable thrown) {
        return thrown instanceof UnsupportedOperationException && thrown.getMessage() != null
                && thrown.getMessage().startsWith("TODO ");
    }

    static String where(Throwable thrown) {
        for (StackTraceElement frame : thrown.getStackTrace()) {
            String file = frame.getFileName();
            if (file != null && !file.equals("Check.java") && frame.getClassName().indexOf('.') < 0
                    && frame.getLineNumber() > 0) {
                return " at " + file + ":" + frame.getLineNumber();
            }
        }
        return "";
    }

    static String explain(Throwable thrown) {
        if (thrown instanceof Failed) return thrown.getMessage();
        if (isTodo(thrown)) return "not written yet: " + thrown.getMessage();
        if (thrown instanceof NoSuchElementException && String.valueOf(thrown.getMessage()).contains("No line")
                || thrown instanceof NoSuchElementException && thrown.getMessage() == null) {
            return "kept reading after the typed lines ran out" + where(thrown)
                    + ": does it ask again forever, or read one line too many?";
        }
        String message = thrown.getMessage() == null ? "" : ": " + thrown.getMessage();
        return "threw " + thrown.getClass().getSimpleName() + message + where(thrown);
    }

    static final ExecutorService worker = Executors.newCachedThreadPool(task -> {
        Thread thread = new Thread(task);
        thread.setDaemon(true);
        return thread;
    });

    static void check(String name, Body body) {
        Future<?> running = worker.submit(() -> {
            body.run();
            return null;
        });
        String problem = null;
        try {
            running.get(SECONDS, TimeUnit.SECONDS);
        } catch (TimeoutException e) {
            running.cancel(true);
            problem = "took more than " + SECONDS + " seconds: is there a loop that never ends?";
        } catch (ExecutionException e) {
            problem = explain(e.getCause());
        } catch (InterruptedException e) {
            problem = "was stopped";
        }
        if (problem == null) {
            passed++;
            System.out.println("  PASS  " + name);
        } else {
            failed++;
            System.out.println("  FAIL  " + name);
            for (String line : problem.split("\n")) System.out.println("        " + line);
        }
    }

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.US);              // 2.50, not 2,50, whatever the computer's language
        System.out.println("Checking Pocket Bank");
        System.out.println();
        all();
        System.out.println();
        System.out.println(passed + " of " + (passed + failed) + " checks passed.");
        for (Path file : temporary) Files.deleteIfExists(file);
        System.exit(0);
    }

    static void all() throws Exception {
        check("Money and Transaction work as given (done for you)", () -> {
            expectSame("Money.parse(\"1250.50\")", 125050L, Money.parse("1250.50"));
            expectSame("Money.format(125050)", "Rs 1250.50", Money.format(125050));
            expectSame("new Transaction(\"Deposit\", 500, 500).amount()", 500L, new Transaction("Deposit", 500, 500).amount());
        });

        check("Account keeps its fields private and gives them out through getters (TODO 1)", () -> {
            for (Field field : Account.class.getDeclaredFields()) {
                expect(Modifier.isPrivate(field.getModifiers()), "the field " + field.getName() + " is not private");
            }
            Account a = new Account("CA-3001", "Ravi Kumar");
            expectSame("getNumber()", "CA-3001", a.getNumber());
            expectSame("getHolder()", "Ravi Kumar", a.getHolder());
            expectSame("getBalance() of a new account", 0L, a.getBalance());
            expectSame("getTransactions().size() of a new account", 0, a.getTransactions().size());
        });

        check("getTransactions gives a copy that nobody outside can change (TODO 1)", () -> {
            Account a = new Account("CA-3002", "Nisha Jain");
            expectThrows("getTransactions().add(...)", UnsupportedOperationException.class,
                    () -> a.getTransactions().add(new Transaction("Deposit", 100, 100)));
        });

        check("deposit adds the amount and records it (TODO 2)", () -> {
            Account a = new Account("CA-3003", "Ravi Kumar");
            a.deposit(50000);
            a.deposit(12550);
            expectSame("the balance after depositing Rs 500.00 and Rs 125.50", 62550L, a.getBalance());
            expectSame("the history",
                    List.of(new Transaction("Deposit", 50000, 50000), new Transaction("Deposit", 12550, 62550)),
                    a.getTransactions());
        });

        check("deposit turns down 0 and amounts below 0, and changes nothing (TODO 2)", () -> {
            Account a = new Account("CA-3004", "Ravi Kumar");
            a.deposit(10000);
            for (long amount : new long[] {0, -500}) {
                IllegalArgumentException e = expectThrows("deposit(" + amount + ")", IllegalArgumentException.class,
                        () -> a.deposit(amount));
                expect(e.getMessage() != null && e.getMessage().contains("more than zero"),
                        "deposit(" + amount + ") said " + show(e.getMessage()));
            }
            expectSame("the balance after the turned-down deposits", 10000L, a.getBalance());
            expectSame("the number of transactions", 1, a.getTransactions().size());
        });

        check("withdraw takes the amount off and records it (TODO 3)", () -> {
            Account a = new Account("CA-3005", "Ravi Kumar");
            a.deposit(100000);
            a.withdraw(25050);
            expectSame("the balance", 74950L, a.getBalance());
            expectSame("the last transaction", new Transaction("Withdrawal", 25050, 74950),
                    a.getTransactions().get(1));
            a.withdraw(74950);
            expectSame("the balance after taking out the rest", 0L, a.getBalance());
        });

        check("withdraw turns down more than the balance, 0 and below, and changes nothing (TODO 3)", () -> {
            Account a = new Account("CA-3006", "Ravi Kumar");
            a.deposit(30000);
            IllegalArgumentException e = expectThrows("withdraw(30001) from Rs 300.00", IllegalArgumentException.class,
                    () -> a.withdraw(30001));
            expect(e.getMessage() != null && e.getMessage().contains("Rs 300.00"),
                    "the message was " + show(e.getMessage()) + ": say how much can be taken out (Rs 300.00)");
            expectThrows("withdraw(0)", IllegalArgumentException.class, () -> a.withdraw(0));
            expectThrows("withdraw(-100)", IllegalArgumentException.class, () -> a.withdraw(-100));
            expectSame("the balance", 30000L, a.getBalance());
            expectSame("the number of transactions", 1, a.getTransactions().size());
        });

        check("SavingsAccount extends Account and keeps its rate (TODO 4)", () -> {
            expect(Account.class.isAssignableFrom(SavingsAccount.class), "SavingsAccount should extend Account");
            SavingsAccount s = new SavingsAccount("SB-3007", "Asha Menon", 3.5);
            expectSame("getRatePercent()", 3.5, s.getRatePercent());
            expectSame("getHolder()", "Asha Menon", s.getHolder());
            s.deposit(200000);
            expectSame("the balance after a deposit (deposit comes from Account)", 200000L, s.getBalance());
        });

        check("addMonthlyInterest adds a month of interest, to the nearest paisa (TODO 5)", () -> {
            SavingsAccount s = new SavingsAccount("SB-3008", "Asha Menon", 3.5);
            s.deposit(12000000);                                        // Rs 120000.00
            expectSame("the interest on Rs 120000.00 at 3.5%", 35000L, s.addMonthlyInterest());
            expectSame("the balance", 12035000L, s.getBalance());
            expectSame("the last transaction", new Transaction("Interest", 35000, 12035000),
                    s.getTransactions().get(1));
            SavingsAccount t = new SavingsAccount("SB-3009", "Asha Menon", 3.5);
            t.deposit(1000000);                                         // Rs 10000.00: 29.1666 rupees a month
            expectSame("the interest on Rs 10000.00 at 3.5%", 2917L, t.addMonthlyInterest());
        });

        check("No interest, and no transaction, on an empty savings account (TODO 5)", () -> {
            SavingsAccount s = new SavingsAccount("SB-3010", "Asha Menon", 3.5);
            expectSame("addMonthlyInterest() on Rs 0.00", 0L, s.addMonthlyInterest());
            expectSame("the number of transactions", 0, s.getTransactions().size());
        });

        check("A savings account keeps Rs 1000.00; a plain account can go to zero (TODO 6)", () -> {
            SavingsAccount s = new SavingsAccount("SB-3011", "Asha Menon", 3.5);
            s.deposit(500000);
            IllegalArgumentException e = expectThrows("withdraw(400001) from Rs 5000.00 in savings",
                    IllegalArgumentException.class, () -> s.withdraw(400001));
            expect(e.getMessage() != null && e.getMessage().contains("Rs 4000.00"),
                    "the message was " + show(e.getMessage()) + ": it should say up to Rs 4000.00");
            s.withdraw(400000);
            expectSame("the balance after taking out Rs 4000.00", 100000L, s.getBalance());
            Account a = new Account("CA-3012", "Ravi Kumar");
            a.deposit(500000);
            a.withdraw(500000);
            expectSame("a plain account's balance after taking out everything", 0L, a.getBalance());
        });

        check("Through an Account variable, a savings account still keeps its minimum (TODO 6)", () -> {
            Account account = new SavingsAccount("SB-3013", "Asha Menon", 4.0);
            account.deposit(150000);
            expectThrows("withdraw(150000) through an Account variable", IllegalArgumentException.class,
                    () -> account.withdraw(150000));
            expectSame("minimumBalance() through an Account variable", 100000L, account.minimumBalance());
        });

        check("printStatement shows each transaction, withdrawals with a minus sign (TODO 7)", () -> {
            Account a = new Account("CA-3014", "Ravi Kumar");
            a.deposit(100000);
            a.withdraw(25050);
            Screen screen = new Screen();
            Desk.printStatement(a, screen.out);
            String text = screen.text();
            expect(text.contains("Statement for CA-3014, Ravi Kumar"), "no header line:\n" + text);
            expect(java.util.regex.Pattern.compile("(?m)^Deposit +Rs 1000\\.00 +Rs 1000\\.00$").matcher(text).find(),
                    "no line like \"Deposit      Rs 1000.00      Rs 1000.00\":\n" + text);
            expect(java.util.regex.Pattern.compile("(?m)^Withdrawal +-Rs 250\\.50 +Rs 749\\.50$").matcher(text).find(),
                    "no line like \"Withdrawal   -Rs 250.50     Rs 749.50\":\n" + text);
        });

        check("printStatement says so when there is nothing to show (TODO 7)", () -> {
            Screen screen = new Screen();
            Desk.printStatement(new Account("CA-3015", "Ravi Kumar"), screen.out);
            expect(screen.text().contains("No transactions yet."), "it printed:\n" + screen.text());
        });

        check("The menu: deposit, withdraw, interest and a statement (TODO 8)", () -> {
            List<Account> accounts = Desk.sampleAccounts();
            Screen screen = new Screen();
            Desk.run(typing("2", "ca-2001", "250.75", "3", "SB-1001", "100", "4", "5", "SB-1001", "0"), screen.out,
                    accounts);
            String text = screen.text();
            expectSame("CA-2001's balance after depositing Rs 250.75", 1225075L, accounts.get(1).getBalance());
            expect(text.contains("Done. The balance is Rs 12250.75."), "after the deposit it printed:\n" + text);
            expectSame("SB-1001's balance after Rs 100.00 out and a month's interest", 491429L,
                    accounts.get(0).getBalance());
            expect(text.contains("Interest") && text.contains("Goodbye."), "no statement or no Goodbye:\n" + text);
        });

        check("The menu: a refused withdrawal, a wrong account and a wrong choice are explained (TODO 8)", () -> {
            List<Account> accounts = Desk.sampleAccounts();
            Screen screen = new Screen();
            Desk.run(typing("3", "SB-1001", "4500", "5", "XX-1", "9", "1", "0"), screen.out, accounts);
            String text = screen.text();
            expect(text.contains("Not done: Not enough money: you can take out up to Rs 4000.00."),
                    "the refused withdrawal should be explained:\n" + text);
            expect(text.contains("Not done: There is no account with that number."),
                    "an account number that does not exist should be explained:\n" + text);
            expect(text.contains("Choose a number from 0 to 5."), "9 should get \"Choose a number from 0 to 5.\":\n" + text);
            expect(text.contains("Kiran Das"), "choice 1 should list the accounts:\n" + text);
        });
    }
}
