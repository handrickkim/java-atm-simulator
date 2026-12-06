import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class TransactionRecord {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final LocalDateTime timestamp;
    private final TransactionType type;
    private final int amount;
    private final int balanceAfter;
    private final String targetAccount;

    public TransactionRecord(TransactionType type, int amount, int balanceAfter, String targetAccount) {
        this.timestamp = LocalDateTime.now();
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.targetAccount = targetAccount;
    }

    public String format(Language language) {
        String title;
        String detail;

        switch (type) {
            case WITHDRAWAL:
                title = language == Language.KO ? "예금출금" : "Cash Withdrawal";
                detail = language == Language.KO
                    ? "출금액 " + formatMoney(amount, language)
                    : "Amount " + formatMoney(amount, language);
                break;
            case DEPOSIT:
                title = language == Language.KO ? "입금" : "Cash Deposit";
                detail = language == Language.KO
                    ? "입금액 " + formatMoney(amount, language)
                    : "Amount " + formatMoney(amount, language);
                break;
            case TRANSFER:
                title = language == Language.KO ? "계좌이체" : "Account Transfer";
                detail = language == Language.KO
                    ? "이체액 " + formatMoney(amount, language) + " -> " + targetAccount
                    : "Amount " + formatMoney(amount, language) + " -> " + targetAccount;
                break;
            case BALANCE_INQUIRY:
            default:
                title = language == Language.KO ? "예금조회" : "Balance Inquiry";
                detail = language == Language.KO ? "잔액 조회" : "Balance checked";
                break;
        }

        String balanceText = language == Language.KO
            ? "잔액 " + formatMoney(balanceAfter, language)
            : "Balance " + formatMoney(balanceAfter, language);

        return FORMATTER.format(timestamp) + " | " + title + " | " + detail + " | " + balanceText;
    }

    public static String formatMoney(int amount, Language language) {
        String formatted = NumberFormat.getNumberInstance(Locale.KOREA).format(amount);
        return language == Language.KO ? formatted + "원" : "KRW " + formatted;
    }
}
