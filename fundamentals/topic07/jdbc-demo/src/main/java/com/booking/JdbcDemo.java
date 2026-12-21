package com.booking;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

// Topic 7, part 1: Java talking to Postgres with plain JDBC.
// Uses the event_booking database and tables from Topic 5 (03_booking_schema.sql).
//
// Run from the repo root, in a terminal where DB_PASSWORD is set:
//   ./mvnw -q -f fundamentals/topic07/jdbc-demo/pom.xml compile exec:java -Dexec.mainClass=com.booking.JdbcDemo
//   add -Dexec.args=unsafe   or   -Dexec.args=safe   for the SQL injection demos
public class JdbcDemo {

    static final String URL = "jdbc:postgresql://localhost:5432/event_booking";

    // What an attacker types into our "search by city" box
    static final String EVIL_INPUT = "nowhere' OR '1'='1";

    public static void main(String[] args) throws SQLException {
        String password = System.getenv("DB_PASSWORD");
        if (password == null) {
            System.out.println("DB_PASSWORD is not set in this terminal. Set it first (see Topic 10).");
            return;
        }
        String user = System.getenv().getOrDefault("DB_USERNAME", "postgres");
        String mode = args.length > 0 ? args[0] : "list";

        // 1. Open a connection: a real network connection (TCP) to Postgres on port 5432, plus a login.
        //    try-with-resources closes it at the end, even if an exception happens.
        try (Connection connection = DriverManager.getConnection(URL, user, password)) {
            System.out.println("Connected to " + connection.getMetaData().getDatabaseProductName()
                    + " " + connection.getMetaData().getDatabaseProductVersion() + "\n");

            switch (mode) {
                case "list" -> listEvents(connection);
                case "unsafe" -> {
                    searchUnsafe(connection, "Pune");
                    searchUnsafe(connection, EVIL_INPUT);
                }
                case "safe" -> {
                    searchSafe(connection, "Pune");
                    searchSafe(connection, EVIL_INPUT);
                }
                default -> System.out.println("Unknown mode: " + mode);
            }
        }
    }

    // ---------------------------------------------------------------
    // 1. Read rows: Statement + ResultSet
    // ---------------------------------------------------------------
    static void listEvents(Connection connection) throws SQLException {
        String sql = """
                SELECT e.id, e.name, v.name AS venue, v.city, e.price
                FROM events e
                JOIN venues v ON v.id = e.venue_id
                ORDER BY e.id
                """;

        try (Statement statement = connection.createStatement();          // 2. a "vehicle" to send SQL
             ResultSet rows = statement.executeQuery(sql)) {               // 3. send it, get a cursor back

            System.out.println("=== All events ===");
            while (rows.next()) {                                          // 4. move to the next row (false = no more)
                long id = rows.getLong("id");                              // 5. read columns by name...
                String name = rows.getString("name");
                String venue = rows.getString("venue");
                String city = rows.getString("city");
                java.math.BigDecimal price = rows.getBigDecimal("price"); // ...converting SQL types to Java types
                System.out.printf("  %d | %-20s | %-16s | %-6s | %8s%n", id, name, venue, city, price);
            }
        }
    }

    // ---------------------------------------------------------------
    // 2. WRONG: gluing user input into SQL text
    // ---------------------------------------------------------------
    static void searchUnsafe(Connection connection, String city) throws SQLException {
        String sql = "SELECT e.name, v.city FROM events e JOIN venues v ON v.id = e.venue_id "
                + "WHERE v.city = '" + city + "'";                         // 💥 user input becomes part of the SQL!

        System.out.println("=== UNSAFE search, input: " + city);
        System.out.println("    SQL sent: " + sql);
        try (Statement statement = connection.createStatement();
             ResultSet rows = statement.executeQuery(sql)) {
            printRows(rows);
        }
    }

    // ---------------------------------------------------------------
    // 3. RIGHT: PreparedStatement with a ? placeholder
    // ---------------------------------------------------------------
    static void searchSafe(Connection connection, String city) throws SQLException {
        String sql = "SELECT e.name, v.city FROM events e JOIN venues v ON v.id = e.venue_id "
                + "WHERE v.city = ?";                                      // the SQL shape is fixed

        System.out.println("=== SAFE search, input: " + city);
        System.out.println("    SQL sent: " + sql + "   with ? = [" + city + "]");
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, city);                                  // input travels SEPARATELY, as pure data
            try (ResultSet rows = statement.executeQuery()) {
                printRows(rows);
            }
        }
    }

    static void printRows(ResultSet rows) throws SQLException {
        int count = 0;
        while (rows.next()) {
            System.out.println("    -> " + rows.getString("name") + " (" + rows.getString("city") + ")");
            count++;
        }
        System.out.println("    " + count + " row(s)\n");
    }
}
