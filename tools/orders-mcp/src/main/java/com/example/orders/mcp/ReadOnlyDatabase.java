package com.example.orders.mcp;

import io.modelcontextprotocol.json.McpJsonDefaults;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.SQLTimeoutException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The shop database, behind five guards:
 * <ol>
 *   <li>The connection is read-only, and its user has no right except SELECT.</li>
 *   <li>A statement that is not a SELECT is refused before it reaches the database.</li>
 *   <li>At most MAX_ROWS rows come back.</li>
 *   <li>A query that runs too long is stopped.</li>
 *   <li>The e-mail and phone of a customer are masked. The database does that: see TestData.</li>
 * </ol>
 */
final class ReadOnlyDatabase {

    static final int MAX_ROWS = 200;
    private static final int TIMEOUT_SECONDS = 2;

    private final String url;

    ReadOnlyDatabase(Path file) {
        Path path = file.toAbsolutePath();
        if (!Files.exists(Path.of(path + ".mv.db"))) {
            System.err.println("There is no database " + file + ". Make it first, with: create " + file);
            System.exit(1);
        }
        url = "jdbc:h2:file:" + path + ";IFEXISTS=TRUE;ACCESS_MODE_DATA=r";          // guard 1
    }

    /** One SELECT, answered as JSON: a list of rows. */
    String select(String sql) throws SQLException, IOException {
        String firstWord = sql.strip().split("\\s+")[0].toUpperCase();
        if (!firstWord.equals("SELECT") && !firstWord.equals("WITH")) {               // guard 2
            throw new SQLException("only SELECT is allowed, and this statement starts with " + firstWord + ".");
        }
        try (Connection connection = connect(); Statement statement = connection.createStatement()) {
            statement.setMaxRows(MAX_ROWS + 1);                                       // guard 3
            statement.setQueryTimeout(TIMEOUT_SECONDS);                               // guard 4
            return toJson(statement.executeQuery(sql));
        } catch (SQLTimeoutException tooSlow) {
            throw new SQLException("the query ran longer than " + TIMEOUT_SECONDS + " seconds and was stopped.");
        }
    }

    /** The tables, and the names of their columns. */
    String tables() throws SQLException, IOException {
        Map<String, List<String>> tables = new LinkedHashMap<>();
        try (Connection connection = connect();
                ResultSet columns = connection.getMetaData().getColumns(null, "PUBLIC", null, null)) {
            while (columns.next()) {
                tables.computeIfAbsent(columns.getString("TABLE_NAME"), name -> new ArrayList<>())
                        .add(columns.getString("COLUMN_NAME") + " " + columns.getString("TYPE_NAME"));
            }
        }
        return McpJsonDefaults.getMapper().writeValueAsString(tables);
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url, TestData.READER, "");
    }

    private static String toJson(ResultSet result) throws SQLException, IOException {
        ResultSetMetaData columns = result.getMetaData();
        List<Map<String, Object>> rows = new ArrayList<>();
        while (rows.size() < MAX_ROWS && result.next()) {
            Map<String, Object> row = new LinkedHashMap<>();
            for (int i = 1; i <= columns.getColumnCount(); i++) {
                row.put(columns.getColumnLabel(i), result.getString(i));
            }
            rows.add(row);
        }
        String note = result.next() ? "\nOnly the first " + MAX_ROWS + " rows are shown. There are more." : "";
        return McpJsonDefaults.getMapper().writeValueAsString(rows) + note;
    }
}
