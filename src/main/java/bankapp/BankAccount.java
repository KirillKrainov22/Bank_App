package bankapp;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BankAccount {
    private final UUID accountId;
    private String ownerName;
    private double balance;
    private String accountNumber;
    private String bic;
    private String kpp;
    private final List<Transaction> transactions;

    // Конструктор для создания нового счета
    public BankAccount(String ownerName, String accountNumber, String bic, String kpp) {
        this.accountId = UUID.randomUUID();
        this.ownerName = ownerName;
        this.accountNumber = accountNumber;
        this.bic = bic;
        this.kpp = kpp;
        this.balance = 0.0;
        this.transactions = new ArrayList<>();
    }

    // Конструктор для Jackson (JSON) - восстанавливает объект из файла
    @JsonCreator
    public BankAccount(
            @JsonProperty("accountId") UUID accountId,
            @JsonProperty("ownerName") String ownerName,
            @JsonProperty("balance") double balance,
            @JsonProperty("accountNumber") String accountNumber,
            @JsonProperty("bic") String bic,
            @JsonProperty("kpp") String kpp,
            @JsonProperty("transactions") List<Transaction> transactions) {
        this.accountId = accountId;
        this.ownerName = ownerName;
        this.balance = balance;
        this.accountNumber = accountNumber;
        this.bic = bic;
        this.kpp = kpp;
        this.transactions = transactions != null ? transactions : new ArrayList<>();
    }

    public void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Сумма депозита должна быть положительной.");
        }
        this.balance += amount;
        transactions.add(new Transaction(Transaction.Type.DEPOSIT, amount, this.balance));
    }

    // Возвращает копию списка для защиты от внешних изменений
    public void withdraw(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Сумма снятия должна быть положительной.");
        }
        if (amount > this.balance) {
            throw new IllegalArgumentException("Недостаточно средств на счете.");
        }
        this.balance -= amount;
        transactions.add(new Transaction(Transaction.Type.WITHDRAWAL, amount, this.balance));
    }

    public UUID getAccountId() { return accountId; }
    public String getOwnerName() { return ownerName; }
    public double getBalance() { return balance; }
    public String getAccountNumber() { return accountNumber; }
    public String getBic() { return bic; }
    public String getKpp() { return kpp; }
    public List<Transaction> getTransactions() { return new ArrayList<>(transactions); }
}
