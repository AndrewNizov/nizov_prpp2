import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class WarehouseDb {
    private static final String URL = "jdbc:postgresql://localhost:5433/store";

    public static List<String> run(List<Delivery> deliveries) throws SQLException {
        List<String> report = new ArrayList<>();
        try (Connection db = DriverManager.getConnection(URL, "student", "student")) {
            db.setAutoCommit(false);
            int loaded = load(db, deliveries);
            report.add("2) Загружено в базу: " + loaded);
            addStatistics(db, report);
            report.add(checkRollback(db));
        }
        return report;
    }

    private static int load(Connection db, List<Delivery> deliveries) throws SQLException {
        String create = """
                CREATE TABLE lab78_deliveries (
                    id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                    delivered_on DATE NOT NULL,
                    supplier TEXT NOT NULL,
                    category TEXT NOT NULL,
                    product TEXT NOT NULL,
                    quantity INTEGER NOT NULL CHECK (quantity > 0)
                )
                """;
        String insert = """
                INSERT INTO lab78_deliveries (delivered_on, supplier, category, product, quantity)
                VALUES (?, ?, ?, ?, ?)
                """;
        try {
            try (Statement st = db.createStatement()) {
                st.executeUpdate("DROP TABLE IF EXISTS lab78_deliveries");
                st.executeUpdate(create);
            }
            try (PreparedStatement ps = db.prepareStatement(insert)) {
                for (Delivery item : deliveries) {
                    ps.setObject(1, item.date());
                    ps.setString(2, item.supplier());
                    ps.setString(3, item.category());
                    ps.setString(4, item.product());
                    ps.setInt(5, item.quantity());
                    ps.addBatch();
                }
                int loaded = ps.executeBatch().length;
                db.commit();
                return loaded;
            }
        } catch (SQLException e) {
            db.rollback();
            throw e;
        }
    }

    private static void addStatistics(Connection db, List<String> report) throws SQLException {
        String summary = "SELECT COUNT(*), MIN(delivered_on), MAX(delivered_on) FROM lab78_deliveries";
        String categories = """
                SELECT category, COUNT(*) AS amount FROM lab78_deliveries
                GROUP BY category ORDER BY amount DESC, category ASC LIMIT 3
                """;
        String large = """
                SELECT supplier, product, quantity FROM lab78_deliveries
                WHERE quantity > ? ORDER BY quantity DESC, supplier, product, id
                """;
        String averages = """
                SELECT supplier, COUNT(*), ROUND(AVG(quantity)) FROM lab78_deliveries
                GROUP BY supplier ORDER BY supplier
                """;
        try (Statement st = db.createStatement()) {
            try (ResultSet rs = st.executeQuery(summary)) {
                rs.next();
                report.add("3) Сводка: поставок " + rs.getInt(1)
                        + (rs.getInt(1) == 0 ? "" : ", с " + rs.getString(2) + " по " + rs.getString(3)));
            }
            report.add("4) Три категории с наибольшим числом поставок:");
            try (ResultSet rs = st.executeQuery(categories)) {
                while (rs.next()) {
                    report.add(rs.getString(1) + " — " + rs.getInt(2));
                }
            }
            report.add("5) Поставки больше 40 штук:");
            try (PreparedStatement ps = db.prepareStatement(large)) {
                ps.setInt(1, 40);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        report.add(rs.getString(1) + " · " + rs.getString(2)
                                + " · " + rs.getInt(3) + " шт.");
                    }
                }
            }
            report.add("6) Среднее количество по поставщикам:");
            try (ResultSet rs = st.executeQuery(averages)) {
                while (rs.next()) {
                    report.add(rs.getString(1) + ": поставок " + rs.getInt(2)
                            + ", в среднем " + rs.getInt(3) + " шт.");
                }
            }
        }
        db.commit();
    }

    private static int total(Connection db, String supplier) throws SQLException {
        String sql = "SELECT COALESCE(SUM(quantity), 0) FROM lab78_deliveries WHERE supplier = ?";
        try (PreparedStatement ps = db.prepareStatement(sql)) {
            ps.setString(1, supplier);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private static String checkRollback(Connection db) throws SQLException {
        String supplier = "Logitech";
        String sql = "UPDATE lab78_deliveries SET quantity = quantity + ? WHERE supplier = ?";
        int before = total(db, supplier);
        int changed;
        int inside;
        try (PreparedStatement ps = db.prepareStatement(sql)) {
            ps.setInt(1, 5);
            ps.setString(2, supplier);
            changed = ps.executeUpdate();
            inside = total(db, supplier);
        } finally {
            db.rollback();
        }
        int after = total(db, supplier);
        db.commit();
        if (after != before || inside != before + 5 * changed) {
            throw new SQLException("Проверка транзакции не пройдена");
        }
        return "7) Увеличение и откат: строк затронуто " + changed + "; штук было "
                + before + ", внутри транзакции " + inside + ", после отката " + after;
    }
}
