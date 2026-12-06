import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Account {
    private final String bankName;
    private final String ownerName;
    private final String accountNumber;
    private final String pin;
    private int balance;
    private final List<TransactionRecord> transactionRecords = new ArrayList<TransactionRecord>();

    public Account(String bankName, String ownerName, String accountNumber, String pin, int balance) {
        if (balance < 0) throw new IllegalArgumentException("Negative opening balance.");
        this.bankName = bankName;
        this.ownerName = ownerName;
        this.accountNumber = accountNumber;
        this.pin = pin;
        this.balance = balance;
    }

    public String getBankName() {
        return bankName;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public int getBalance() {
        return balance;
    }

    public boolean matchesPin(String input) {
        return pin.equals(input);
    }

    public boolean canWithdraw(int amount) {
        return amount > 0 && balance >= amount;
    }

    public void withdraw(int amount) {
        if (!canWithdraw(amount)) throw new IllegalArgumentException("Invalid withdrawal amount or insufficient balance.");
        balance -= amount;
        transactionRecords.add(new TransactionRecord(TransactionType.WITHDRAWAL, amount, balance, null));
    }

    public void deposit(int amount) {
        if (amount <= 0 || amount > Integer.MAX_VALUE - balance) throw new IllegalArgumentException("Invalid deposit amount.");
        balance += amount;
        transactionRecords.add(new TransactionRecord(TransactionType.DEPOSIT, amount, balance, null));
    }

    public boolean isOwnAccount(String targetAccount) {
        return targetAccount != null && accountNumber.replace("-", "").equals(targetAccount.replace("-", ""));
    }

    public void transfer(int amount, String targetAccount) {
        if (!canWithdraw(amount) || targetAccount == null || !targetAccount.matches("[0-9]+(-[0-9]+)*") || isOwnAccount(targetAccount)) {
            throw new IllegalArgumentException("Invalid transfer amount or destination.");
        }
        balance -= amount;
        transactionRecords.add(new TransactionRecord(TransactionType.TRANSFER, amount, balance, targetAccount));
    }

    public void recordBalanceInquiry() {
        transactionRecords.add(new TransactionRecord(TransactionType.BALANCE_INQUIRY, 0, balance, null));
    }

    public List<TransactionRecord> getTransactionRecords() {
        return Collections.unmodifiableList(transactionRecords);
    }
}
