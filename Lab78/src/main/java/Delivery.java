import java.time.LocalDate;

public record Delivery(LocalDate date, String supplier, String category,
                       String product, int quantity) {
}
