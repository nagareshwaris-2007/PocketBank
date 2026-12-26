// Money.java: every amount is a long that counts paise, and a double is never used for money. (Done:
// no need to change it.) 0.1 + 0.2 is 0.30000000000000004 in a double, and a bank cannot lose a paisa
// to rounding: in paise, 10 + 20 is exactly 30.

public final class Money {
    private Money() {
    }

    // parse("1250.50") gives 125050 paise. Throws IllegalArgumentException for anything that is not an
    // amount in rupees with at most two decimals.
    public static long parse(String text) {
        String t = text.trim();
        if (!t.matches("\\d{1,9}(\\.\\d{1,2})?")) {
            throw new IllegalArgumentException("Type an amount in rupees, such as 500 or 1250.50.");
        }
        String[] parts = t.split("\\.");
        long rupees = Long.parseLong(parts[0]);
        long paise = parts.length == 1 ? 0 : Long.parseLong((parts[1] + "0").substring(0, 2));
        return rupees * 100 + paise;
    }

    // format(125050) gives "Rs 1250.50"; format(-5000) gives "-Rs 50.00".
    public static String format(long paise) {
        String sign = paise < 0 ? "-" : "";
        long p = Math.abs(paise);
        return String.format("%sRs %d.%02d", sign, p / 100, p % 100);
    }
}
