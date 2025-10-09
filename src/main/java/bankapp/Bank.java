package bankapp;

import java.util.*;
import java.util.stream.Collectors;

public class Bank {
    private final Map<UUID, BankAccount> accounts;
    private final DataStorage dataStorage;
    private final DataStorage.BankData bankData;

    public Bank() {
        this.dataStorage = new DataStorage();
        this.bankData = dataStorage.loadData(); // Загрузка данных при создании банка
        this.accounts = bankData.accounts; // Используем загруженные данные
    }

    // Проверяет что реквизиты счета уникальны в системе
    private boolean areAccountDetailsUnique(String accountNumber, String bic, String kpp) {
        return accounts.values().stream()
                .noneMatch(account ->
                        account.getAccountNumber().equals(accountNumber) ||
                                account.getBic().equals(bic) ||
                                account.getKpp().equals(kpp)
                );
    }

    public BankAccount openAccount(String ownerName, String accountNumber, String bic, String kpp) {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Номер счета не может быть пустым");
        }

        // Проверка уникальности реквизитов перед созданием счета
        if (!areAccountDetailsUnique(accountNumber, bic, kpp)) {
            throw new IllegalArgumentException("Счет с такими реквизитами уже существует. " +
                    "Номер счета, БИК и КПП должны быть уникальными.");
        }

        BankAccount newAccount = new BankAccount(ownerName, accountNumber, bic, kpp);
        accounts.put(newAccount.getAccountId(), newAccount);
        saveData(); // Сохранение после каждого изменения
        return newAccount;
    }

    public void depositToAccount(UUID accountId, double amount) {
        BankAccount account = accounts.get(accountId);
        if (account != null) {
            account.deposit(amount);
            saveData(); // Сохранение после операции
        }
    }

    public void withdrawFromAccount(UUID accountId, double amount) {
        BankAccount account = accounts.get(accountId);
        if (account != null) {
            account.withdraw(amount);
            saveData(); // Сохранение после операции
        }
    }

    // Поиск по всем атрибутам счета (Stream API)
    public List<BankAccount> searchAccounts(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return new ArrayList<>();
        }
        final String termLower = searchTerm.toLowerCase();

        return accounts.values().stream()
                .filter(account ->
                        account.getAccountNumber().toLowerCase().contains(termLower) ||
                                account.getBic().toLowerCase().contains(termLower) ||
                                account.getKpp().toLowerCase().contains(termLower) ||
                                account.getOwnerName().toLowerCase().contains(termLower) ||
                                account.getAccountId().toString().contains(termLower))
                .collect(Collectors.toList());
    }

    public BankAccount findAccountById(UUID accountId) {
        return accounts.get(accountId);
    }

    private void saveData() {
        dataStorage.saveData(bankData);
    }

    public List<BankAccount> getAllAccounts() {
        return new ArrayList<>(accounts.values());
    }
}
