import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Statement;

public class TransactionDemo {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/studentdb";
        String user = "root";
        String password = "Aayush";

        try (Connection conn = DriverManager.getConnection(url, user, password)) {

            // ==========================================================
            // PART 1: Manual Transaction Control (All-or-Nothing)
            // ==========================================================
            System.out.println("--- Part 1: Full Transaction Commit ---");
            conn.setAutoCommit(false); // Start transaction

            try (PreparedStatement pstmt1 = conn.prepareStatement(
                     "UPDATE accounts SET balance = balance - 5000 WHERE id = 1");
                 PreparedStatement pstmt2 = conn.prepareStatement(
                     "UPDATE accounts SET balance = balance + 5000 WHERE id = 2")) {

                pstmt1.executeUpdate(); // Debit 5000 from ID 1
                pstmt2.executeUpdate(); // Credit 5000 to ID 2

                conn.commit(); // Both succeed -> permanently save changes
                System.out.println("Transaction committed: 5000 transferred from ID 1 to ID 2.");

            } catch (SQLException e) {
                conn.rollback(); // Undo everything if either query fails
                System.out.println("Transaction rolled back!");
                e.printStackTrace();
            } finally {
                conn.setAutoCommit(true);
            }

            printBalances(conn);

            // ==========================================================
            // PART 2: Savepoints (Partial Rollback)
            // ==========================================================
            System.out.println("\n--- Part 2: Savepoint Partial Rollback ---");
            conn.setAutoCommit(false);
            Savepoint sp1 = null;

            try (Statement stmt = conn.createStatement()) {
                // Operation 1: Debit 2000 from ID 1 (This will be kept)
                stmt.executeUpdate("UPDATE accounts SET balance = balance - 2000 WHERE id = 1");
                System.out.println("Debited 2000 from ID 1...");

                // Create Savepoint right after the valid debit
                sp1 = conn.setSavepoint("AfterDebit");
                System.out.println("Savepoint 'AfterDebit' created.");

                // Operation 2: Intentional error (table 'bonus_logs' does not exist)
                stmt.executeUpdate("INSERT INTO bonus_logs VALUES (1, 2000)");

                conn.commit();

            } catch (SQLException e) {
                System.out.println("Error after savepoint: " + e.getMessage());
                if (sp1 != null) {
                    conn.rollback(sp1); // Undo ONLY operations after 'AfterDebit'
                    conn.commit();      // Commit the debit done BEFORE the savepoint
                    System.out.println("Rolled back to savepoint 'AfterDebit' and committed valid debit.");
                } else {
                    conn.rollback();
                }
            } finally {
                conn.setAutoCommit(true);
            }

            printBalances(conn);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Helper method to display current balances
    private static void printBalances(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM accounts")) {
            System.out.println("Current Account Balances:");
            while (rs.next()) {
                System.out.println("  ID " + rs.getInt("id") + " (" +
                    rs.getString("holder_name") + "): " + rs.getBigDecimal("balance"));
            }
        }
    }
}