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
        balance -= amount;
        transactionRecords.add(new TransactionRecord(TransactionType.WITHDRAWAL, amount, balance, null));
    }

    public void deposit(int amount) {
        balance += amount;
        transactionRecords.add(new TransactionRecord(TransactionType.DEPOSIT, amount, balance, null));
    }

    public void transfer(int amount, String targetAccount) {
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
