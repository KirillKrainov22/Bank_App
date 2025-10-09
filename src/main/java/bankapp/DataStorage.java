package bankapp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DataStorage {
    private static final String DATA_FILE = "bank_data.json";
    private final ObjectMapper objectMapper;

    public DataStorage() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT); // Красивое форматирование JSON
        this.objectMapper.registerModule(new JavaTimeModule()); // Поддержка Java 8 Time API
    }

    // Внутренний класс для хранения всех данных банка
    public static class BankData {
        public Map<UUID, BankAccount> accounts = new HashMap<>();

        public BankData() {}
    }

    public void saveData(BankData data) {
        try {
            objectMapper.writeValue(new File(DATA_FILE), data);
            System.out.println("Данные успешно сохранены в " + DATA_FILE);
        } catch (IOException e) {
            System.out.println("Ошибка сохранения данных: " + e.getMessage());
        }
    }

    public BankData loadData() {
        try {
            File file = new File(DATA_FILE);
            if (file.exists()) {
                BankData data = objectMapper.readValue(file, BankData.class);
                System.out.println("Данные загружены из " + DATA_FILE);
                return data;
            } else {
                System.out.println("Файл данных не найден, создается новый");
            }
        } catch (IOException e) {
            System.out.println("Ошибка загрузки данных: " + e.getMessage());
        }
        return new BankData(); // Возвращаем пустые данные если файла нет
    }
}
