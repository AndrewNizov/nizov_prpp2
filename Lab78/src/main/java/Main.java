import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Path file = Path.of(args.length == 0 ? "operations.csv" : args[0]);
        try {
            CsvReader.Result result = CsvReader.read(file);
            int accepted = result.deliveries().size();
            int rejected = result.errors().size();
            int total = accepted + rejected;

            List<String> errors = new ArrayList<>();
            errors.add("Разобрано строк: " + accepted + " из " + total);
            errors.addAll(result.errors());
            Files.write(file.resolveSibling("errors.txt"), errors, StandardCharsets.UTF_8);

            List<String> report = new ArrayList<>();
            report.add("1) Прочитано строк: " + total + "; разобрано: " + accepted
                    + "; пропущено: " + rejected);
            report.addAll(result.errors());
            report.addAll(WarehouseDb.run(result.deliveries()));
            Files.write(file.resolveSibling("report.txt"), report, StandardCharsets.UTF_8);
            report.forEach(System.out::println);
        } catch (java.sql.SQLException e) {
            System.err.println("Ошибка PostgreSQL: " + e.getMessage());
            System.exit(1);
        } catch (IOException e) {
            System.err.println("Ошибка работы с файлом: " + e.getMessage());
            System.exit(1);
        }
    }
}

