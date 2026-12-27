package com.example.orders.mcp;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;
import java.util.Random;
import java.util.UUID;

/**
 * Makes a shop database with one week of orders. The data is made up, and different every time: the answers of Lab 6
 * are only in your own database.
 */
final class TestData {

    static final String READER = "READER";

    private static final List<String> CATEGORIES = List.of("books", "electronics", "garden", "home", "toys");
    private static final List<String> NAMES = List.of("Ada", "Baran", "Ceren", "Daan", "Emma", "Filiz", "Hugo", "Jale",
            "Kerem", "Lotte", "Mert", "Nil", "Onur", "Sara", "Tim");
    private static final List<String> CITIES = List.of("Amsterdam", "Ankara", "Istanbul", "Izmir", "Rotterdam", "Utrecht");

    /** The real customers are in the schema PERSONAL. Everybody else sees the view, without e-mail and phone. */
    private static final String TABLES = """
            CREATE SCHEMA personal;
            CREATE TABLE personal.customers (id BIGINT PRIMARY KEY, name VARCHAR(50), city VARCHAR(50),
                email VARCHAR(100), phone VARCHAR(30));
            CREATE TABLE orders (id BIGINT PRIMARY KEY, customer_id BIGINT, placed_on DATE, status VARCHAR(20));
            CREATE TABLE order_lines (id BIGINT AUTO_INCREMENT PRIMARY KEY, order_id BIGINT, category VARCHAR(50),
                quantity INT, unit_price DECIMAL(10, 2));
            CREATE VIEW customers AS SELECT id, name, city, '***' AS email, '***' AS phone FROM personal.customers;
            """;

    private static final String RIGHTS = """
            CREATE USER reader PASSWORD '';
            GRANT SELECT ON orders, order_lines, customers TO reader;
            """;

    private TestData() {
    }

    static String create(Path file) throws SQLException, IOException {
        Path path = file.toAbsolutePath();
        Files.createDirectories(path.getParent());
        Files.deleteIfExists(Path.of(path + ".mv.db"));
        Random random = new Random();
        int orders = 2_000 + random.nextInt(1_000);
        String password = UUID.randomUUID().toString();     // nobody keeps it: afterwards, only the reader can log in
        try (Connection connection = DriverManager.getConnection("jdbc:h2:file:" + path, "ADMIN", password);
                Statement statement = connection.createStatement()) {
            statement.execute(TABLES);
            fill(connection, random, orders);
            statement.execute(RIGHTS);
        }
        return "Created " + file + ".mv.db: " + orders + " orders, from 1 to 7 December 2026.";
    }

    private static void fill(Connection connection, Random random, int orders) throws SQLException {
        String oftenCancelled = pick(random, CATEGORIES);
        try (PreparedStatement customer = connection.prepareStatement("INSERT INTO personal.customers VALUES (?, ?, ?, ?, ?)");
                PreparedStatement order = connection.prepareStatement("INSERT INTO orders VALUES (?, ?, ?, ?)");
                PreparedStatement line = connection.prepareStatement(
                        "INSERT INTO order_lines (order_id, category, quantity, unit_price) VALUES (?, ?, ?, ?)")) {
            for (int id = 1; id <= 250; id++) {
                String name = pick(random, NAMES);
                add(customer, id, name, pick(random, CITIES), name.toLowerCase() + id + "@example.com",
                        "+31 6 0000 " + (1000 + random.nextInt(9000)));
            }
            for (int id = 50_001; id <= 50_000 + orders; id++) {
                String category = pick(random, CATEGORIES);
                boolean cancelled = random.nextInt(100) < (category.equals(oftenCancelled) ? 40 : 7);
                add(order, id, 1 + random.nextInt(250), Date.valueOf(LocalDate.of(2026, 12, 1 + random.nextInt(7))),
                        cancelled ? "CANCELLED" : "SHIPPED");
                for (int i = random.nextInt(3); i >= 0; i--) {
                    add(line, id, category, 1 + random.nextInt(4), BigDecimal.valueOf(500 + random.nextInt(15_000), 2));
                }
            }
            customer.executeBatch();
            order.executeBatch();
            line.executeBatch();
        }
    }

    private static void add(PreparedStatement statement, Object... values) throws SQLException {
        for (int i = 0; i < values.length; i++) {
            statement.setObject(i + 1, values[i]);
        }
        statement.addBatch();
    }

    private static String pick(Random random, List<String> list) {
        return list.get(random.nextInt(list.size()));
    }
}
