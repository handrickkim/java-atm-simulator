import java.util.Map;

public class AtmCoreTest {
    private static int checks;

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        checks++;
    }

    private static void reject(Runnable action, String message) {
        try {
            action.run();
        } catch (IllegalArgumentException expected) {
            checks++;
            return;
        }
        throw new AssertionError(message);
    }

    public static void main(String[] args) {
        Account account = new Account("Demo Bank", "Demo User", "000-000-000001", "0000", 100000);
        AtmCashInventory cash = new AtmCashInventory();
        check(account.matchesPin("0000") && !account.matchesPin("1111"), "PIN comparison");
        check(account.canWithdraw(100000) && !account.canWithdraw(100001) && !account.canWithdraw(0), "Balance boundary");
        reject(() -> account.withdraw(-1000), "Negative withdrawal accepted");
        reject(() -> account.withdraw(100001), "Overdraw accepted");
        reject(() -> account.deposit(0), "Zero deposit accepted");
        reject(() -> account.deposit(Integer.MAX_VALUE), "Balance overflow accepted");
        reject(() -> account.transfer(1000, "000000000001"), "Formatted self-transfer accepted");
        reject(() -> account.transfer(1000, ""), "Blank destination accepted");
        reject(() -> account.transfer(100001, "000-000-000002"), "Transfer overdraft accepted");
        check(account.getBalance() == 100000 && account.getTransactionRecords().isEmpty(), "Rejected account transactions must not mutate state");
        account.withdraw(10000);
        account.deposit(5000);
        account.transfer(10000, "000-000-000002");
        account.recordBalanceInquiry();
        check(account.getBalance() == 85000 && account.getTransactionRecords().size() == 4, "Transaction balances and history");
        check(account.getTransactionRecords().get(2).format(Language.EN).contains("000-000-000002"), "Destination in history");
        check(account.getTransactionRecords().get(0).format(Language.KO).contains("10,000"), "Korean transaction formatting");
        check(cash.getTotalCash() == 1800000, "Initial ATM cash");
        check(cash.calculateDispensePlan(56000).equals(Map.of(50000, 1, 5000, 1, 1000, 1)), "Mixed banknote plan");
        reject(() -> cash.dispense(500), "Unsupported denomination accepted");
        reject(() -> cash.dispense(1801000), "Excessive dispense accepted");
        reject(() -> cash.deposit(Map.of(50000, 1, 1000, -1)), "Negative note count accepted");
        reject(() -> cash.deposit(Map.of(1234, 1)), "Unknown denomination accepted");
        reject(() -> cash.deposit(Map.of(50000, Integer.MAX_VALUE)), "Cash overflow accepted");
        reject(() -> cash.deposit(Map.of(1000, 0)), "Zero cash deposit accepted");
        check(cash.getTotalCash() == 1800000, "Rejected cash operations must not mutate state");
        cash.dispense(56000);
        cash.deposit(Map.of(10000, 2));
        check(cash.getTotalCash() == 1764000, "Cash inventory changes");
        check(ShinhanAtmApp.parseNumber(" 10,000 ") == 10000 && ShinhanAtmApp.parseNumber("0") == 0, "Valid numeric input");
        check(ShinhanAtmApp.parseNumber("1a000") == -1 && ShinhanAtmApp.parseNumber("12,34") == -1 && ShinhanAtmApp.parseNumber("-1") == -1, "Malformed numeric input");
        check(ShinhanAtmApp.parseNumber("2147483648") == -1, "Input overflow");
        System.out.println("CORE TEST PASSED: " + checks + " checks");
    }
}
