import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;

public class BatchProcessingDemo {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/studentdb";
        String user = "root";
        String password = "Aayush";

        String sql = "INSERT INTO students (name, email, age) VALUES (?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            // Best practice: combine batching with manual commit for maximum speed & atomicity
            conn.setAutoCommit(false);

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

                // Record 1
                pstmt.setString(1, "Alice");
                pstmt.setString(2, "alice@mail.com");
                pstmt.setInt(3, 20);
                pstmt.addBatch();

                // Record 2
                pstmt.setString(1, "Bob");
                pstmt.setString(2, "bob@mail.com");
                pstmt.setInt(3, 22);
                pstmt.addBatch();

                // Record 3
                pstmt.setString(1, "Charlie");
                pstmt.setString(2, "charlie@mail.com");
                pstmt.setInt(3, 21);
                pstmt.addBatch();

                // Execute all 3 inserts together in one batch
                int[] results = pstmt.executeBatch();
                conn.commit();

                System.out.println("Inserted " + results.length + " records.");
                System.out.println("Update counts per query: " + Arrays.toString(results));

            } catch (SQLException e) {
                conn.rollback();
                System.out.println("Batch failed, rolled back!");
                e.printStackTrace();
            } finally {
                conn.setAutoCommit(true);
            }

            // Display updated students table
            System.out.println("\n--- Updated Students Table ---");
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT id, name, email, age FROM students")) {
                while (rs.next()) {
                    System.out.println(
                        rs.getInt("id") + " | " +
                        rs.getString("name") + " | " +
                        rs.getString("email") + " | Age: " +
                        rs.getInt("age")
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}