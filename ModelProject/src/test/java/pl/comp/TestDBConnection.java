package pl.comp;

import java.sql.Connection;
import java.sql.DriverManager;

public class TestDBConnection {
    public static void main(String[] args) {
        try {
            // 1. Перевірка драйвера
            Class.forName("org.postgresql.Driver");
            System.out.println("PostgreSQL driver loaded");

            // 2. Спробуємо підключитися
            String url = "jdbc:postgresql://localhost:5432/sudoku_db";
            String user = "postgres";
            String password = "nazar2007";

            Connection conn = DriverManager.getConnection(url, user, password);
            System.out.println("Connected to database successfully!");

            // 3. Перевіримо таблиці
            var stmt = conn.createStatement();
            var rs = stmt.executeQuery("SELECT COUNT(*) FROM sudoku_boards");
            if (rs.next()) {
                System.out.println("Tables exist! sudoku_boards has " + rs.getInt(1) + " records");
            }

            conn.close();
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}