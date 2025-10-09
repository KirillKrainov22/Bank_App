package bankapp;

import java.util.List;
import java.util.Scanner;
import java.util.UUID;

public class BankAppMenu {
    private final Bank bank;
    private final Scanner scanner;

    public BankAppMenu() {
        this.bank = new Bank();
        this.scanner = new Scanner(System.in);
    }

    public void run() {
        boolean exit = false;
        while (!exit) {
            printMainMenu();
            int choice = readIntInput("Выберите пункт меню: ");
            switch (choice) {
                case 1:
                    openAccount();
                    break;
                case 2:
                    performTransaction(true); // true = пополнение
                    break;
                case 3:
                    performTransaction(false); // false = снятие
                    break;
                case 4:
                    showBalance();
                    break;
                case 5:
                    showTransactionHistory();
                    break;
                case 6:
                    searchAccounts();
                    break;
                case 7:
                    exit = true;
                    System.out.println("Выход из программы. До свидания!");
                    break;
                default:
                    System.out.println("Неверный пункт меню. Попробуйте снова.");
            }
        }
        scanner.close();
    }

    private void printMainMenu() {
        System.out.println("\n=== БАНКОВСКАЯ СИСТЕМА ===");
        System.out.println("1. Открыть новый счет");
        System.out.println("2. Положить деньги на счет");
        System.out.println("3. Снять деньги со счета");
        System.out.println("4. Показать баланс счета");
        System.out.println("5. Вывести историю транзакций счета");
        System.out.println("6. Найти счет по атрибутам");
        System.out.println("7. Выйти");
    }

    private void openAccount() {
        System.out.println("\n--- Открытие нового счета ---");

        // Валидация имени владельца (только буквы и пробелы)
        String ownerName;
        while (true) {
            System.out.print("Введите имя владельца счета: ");
            ownerName = scanner.nextLine().trim();
            if (ownerName.isEmpty()) {
                System.out.println("Ошибка: Имя владельца не может быть пустым");
                continue;
            }
            if (!ownerName.matches("[a-zA-Zа-яА-ЯёЁ\\s]+")) {
                System.out.println("Ошибка: Имя владельца должно содержать только буквы и пробелы");
                continue;
            }
            break;
        }

        // Валидация номера счета (только цифры)
        String accountNumber;
        while (true) {
            System.out.print("Введите номер счета (только цифры): ");
            accountNumber = scanner.nextLine().trim();
            if (accountNumber.isEmpty()) {
                System.out.println("Ошибка: Номер счета не может быть пустым");
                continue;
            }
            if (!accountNumber.matches("\\d+")) {
                System.out.println("Ошибка: Номер счета должен содержать только цифры");
                continue;
            }
            break;
        }

        // Валидация БИК (только цифры, обычно 9 цифр)
        String bic;
        while (true) {
            System.out.print("Введите БИК (9 цифр): ");
            bic = scanner.nextLine().trim();
            if (bic.isEmpty()) {
                bic = "000000000"; // Значение по умолчанию если пустое
                break;
            }
            if (!bic.matches("\\d{9}")) {
                System.out.println("Ошибка: БИК должен содержать ровно 9 цифр");
                continue;
            }
            break;
        }

        // Валидация КПП (только цифры, обычно 9 цифр)
        String kpp;
        while (true) {
            System.out.print("Введите КПП (9 цифр): ");
            kpp = scanner.nextLine().trim();
            if (kpp.isEmpty()) {
                kpp = "000000000"; // Значение по умолчанию если пустое
                break;
            }
            if (!kpp.matches("\\d{9}")) {
                System.out.println("Ошибка: КПП должен содержать ровно 9 цифр");
                continue;
            }
            break;
        }

        try {
            BankAccount newAccount = bank.openAccount(ownerName, accountNumber, bic, kpp);
            System.out.printf("Счет успешно открыт! ID счета: %s%n", newAccount.getAccountId());
        } catch (Exception e) {
            System.out.println("Ошибка при открытии счета: " + e.getMessage());
        }
    }

    private void performTransaction(boolean isDeposit) {
        String operationType = isDeposit ? "пополнения" : "снятия";
        System.out.printf("\n--- Операция %s ---%n", operationType);

        BankAccount account = findAccountByUserInput();
        if (account == null) return;

        double amount = readDoubleInput("Введите сумму: ");
        try {
            if (isDeposit) {
                bank.depositToAccount(account.getAccountId(), amount);
                System.out.println("Счет успешно пополнен.");
            } else {
                bank.withdrawFromAccount(account.getAccountId(), amount);
                System.out.println("Средства успешно сняты.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка операции: " + e.getMessage());
        }
    }

    private void showBalance() {
        System.out.println("\n--- Просмотр баланса ---");
        BankAccount account = findAccountByUserInput();
        if (account != null) {
            System.out.printf("Текущий баланс счета: %.2f руб.%n", account.getBalance());
        }
    }

    private void showTransactionHistory() {
        System.out.println("\n--- История транзакций ---");
        BankAccount account = findAccountByUserInput();
        if (account != null) {
            List<Transaction> transactions = account.getTransactions();
            if (transactions.isEmpty()) {
                System.out.println("По данному счету транзакций не найдено.");
            } else {
                System.out.println("История транзакций:");
                for (Transaction transaction : transactions) {
                    System.out.println(transaction);
                }
            }
        }
    }

    private void searchAccounts() {
        System.out.println("\n--- Поиск счетов ---");
        System.out.print("Введите данные для поиска (номер счета, БИК, КПП, имя владельца или ID): ");
        String searchTerm = scanner.nextLine();

        List<BankAccount> foundAccounts = bank.searchAccounts(searchTerm);
        if (foundAccounts.isEmpty()) {
            System.out.println("Счета по вашему запросу не найдены.");
        } else {
            System.out.printf("Найдено счетов: %d%n", foundAccounts.size());
            for (BankAccount account : foundAccounts) {
                System.out.printf("ID: %s | Владелец: %s | Номер: %s | Баланс: %.2f руб.%n",
                        account.getAccountId(), account.getOwnerName(), account.getAccountNumber(), account.getBalance());
            }
        }
    }

    private BankAccount findAccountByUserInput() {
        System.out.print("Введите ID счета: ");
        String accountIdInput = scanner.nextLine();
        try {
            UUID accountId = UUID.fromString(accountIdInput);
            BankAccount account = bank.findAccountById(accountId);
            if (account == null) {
                System.out.println("Счет с указанным ID не найден.");
            }
            return account;
        } catch (IllegalArgumentException e) {
            System.out.println("Неверный формат ID счета.");
            return null;
        }
    }

    // Защищенный ввод целых чисел с обработкой исключений
    private int readIntInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: необходимо ввести целое число. Попробуйте снова.");
            }
        }
    }

    // Защищенный ввод дробных чисел с обработкой исключений
    private double readDoubleInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: необходимо ввести число. Разделитель - точка. Попробуйте снова.");
            }
        }
    }

    public static void main(String[] args) {
        BankAppMenu app = new BankAppMenu();
        app.run();
    }
}
