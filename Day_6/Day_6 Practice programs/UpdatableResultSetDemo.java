import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class UpdatableResultSetDemo {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/studentdb";
        String user = "root";
        String password = "Aayush";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement stmt = conn.createStatement(
                 ResultSet.TYPE_SCROLL_INSENSITIVE,
                 ResultSet.CONCUR_UPDATABLE
             )) {

            // Primary key (id) MUST be included for CONCUR_UPDATABLE to work
            ResultSet rs = stmt.executeQuery("SELECT id, name, marks FROM students");

            // 1. Updating a row
            while (rs.next()) {
                if (rs.getInt("id") == 101) {
                    rs.updateDouble("marks", 95.5);
                    rs.updateRow(); // Commits the change to MySQL
                    System.out.println("Updated ID 101 marks to 95.5");
                }
            }

            // 2. Inserting a new row via ResultSet
            rs.moveToInsertRow();
            rs.updateInt("id", 102); // Required since id is not AUTO_INCREMENT
            rs.updateString("name", "New Student");
            rs.updateDouble("marks", 88.0);
            rs.insertRow();
            rs.moveToCurrentRow();
            System.out.println("Inserted New Student (ID 102)");

            // 3. Deleting a row (moves cursor directly to row 3)
            if (rs.absolute(3)) {
                System.out.println("Deleting 3rd row: " + rs.getString("name"));
                rs.deleteRow();
            }

            // Display final table state by scrolling back to the start
            System.out.println("\n--- Final Students List ---");
            rs.beforeFirst();
            while (rs.next()) {
                System.out.println(
                    rs.getInt("id") + " | " +
                    rs.getString("name") + " | Marks: " +
                    rs.getDouble("marks")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}