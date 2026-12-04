import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.SQLWarning;
import java.sql.Statement;

public class ExceptionWarningDemo {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/studentdb";
        String user = "root";
        String password = "Aayush";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement stmt = conn.createStatement()) {

            // --- Part 1: Triggering and Reading a Non-Fatal SQLWarning ---
            // Dividing by zero in a SELECT statement in MySQL produces a warning (Error 1365), not an exception
            stmt.executeQuery("SELECT 1 / 0");

            SQLWarning warning = stmt.getWarnings();
            while (warning != null) {
                System.out.println("--- Non-Fatal SQLWarning Caught ---");
                System.out.println("Warning Code: " + warning.getErrorCode());
                System.out.println("SQL State:    " + warning.getSQLState());
                System.out.println("Warning Msg:  " + warning.getMessage());
                warning = warning.getNextWarning();
            }
            stmt.clearWarnings(); // Clears warnings before the next query

            // --- Part 2: Triggering a Fatal SQLException ---
            // Querying a table that does not exist throws a SQLException
            System.out.println("\nAttempting to query a non-existent table...");
            stmt.executeQuery("SELECT * FROM non_existent_table");

        } catch (SQLException e) {
            System.out.println("\n--- Fatal SQLException Caught ---");
            System.out.println("Error Code: " + e.getErrorCode()); // Vendor-specific (MySQL: 1146)
            System.out.println("SQL State:  " + e.getSQLState());  // ANSI SQL standard 5-char code (42S02)
            System.out.println("Message:    " + e.getMessage());

            // Print chained exceptions if multiple errors occurred
            while (e != null) {
                System.out.println("Chained Exception -> " + e.getMessage());
                e = e.getNextException();
            }
        }
    }
}