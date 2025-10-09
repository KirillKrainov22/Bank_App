package bankapp;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;

public class Transaction {
    public enum Type {
        DEPOSIT, WITHDRAWAL
    }

    private final Type type;
    private final double amount;
    private final LocalDateTime timestamp;
    private final double balanceAfter;

    // Конструктор для новых транзакций - время устанавливается автоматически
    public Transaction(Type type, double amount, double balanceAfter) {
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.timestamp = LocalDateTime.now(); // Автоматическая фиксация времени операции
    }

    // Конструктор для Jackson - время берется из JSON файла
    @JsonCreator
    public Transaction(
            @JsonProperty("type") Type type,
            @JsonProperty("amount") double amount,
            @JsonProperty("timestamp") LocalDateTime timestamp,
            @JsonProperty("balanceAfter") double balanceAfter) {
        this.type = type;
        this.amount = amount;
        this.timestamp = timestamp;
        this.balanceAfter = balanceAfter;
    }

    public Type getType() { return type; }
    public double getAmount() { return amount; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public double getBalanceAfter() { return balanceAfter; }

    @Override
    public String toString() {
        return String.format("[%s] %s: %.2f руб. Баланс после операции: %.2f руб.",
                timestamp, type == Type.DEPOSIT ? "ПОПОЛНЕНИЕ" : "СНЯТИЕ", amount, balanceAfter);
    }
}
