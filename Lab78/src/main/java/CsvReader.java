import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class CsvReader {
    public record Result(List<Delivery> deliveries, List<String> errors) {}

    public static Result read(Path file) throws IOException {
        List<Delivery> deliveries = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            if (reader.readLine() == null) {
                throw new IOException("В файле нет заголовка");
            }
            int number = 1;
            String line;
            while ((line = reader.readLine()) != null) {
                number++;
                try {
                    deliveries.add(parse(line));
                } catch (IllegalArgumentException e) {
                    errors.add("строка " + number + ": " + e.getMessage());
                }
            }
        }
        return new Result(deliveries, errors);
    }

    private static Delivery parse(String line) {
        if (line.isBlank()) {
            throw new IllegalArgumentException("пустая строка");
        }
        // Сохраняем пустое поле в конце строки.
        String[] fields = line.split(";", -1);
        if (fields.length != 5) {
            throw new IllegalArgumentException("полей " + fields.length + ", а нужно 5");
        }

        LocalDate date;
        try {
            date = LocalDate.parse(fields[0]);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("дата «" + fields[0] + "» не в формате ГГГГ-ММ-ДД");
        }

        int quantity;
        try {
            quantity = Integer.parseInt(fields[4]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("количество «" + fields[4] + "» не число");
        }
        return new Delivery(date, fields[1], fields[2], fields[3], quantity);
    }
}
