import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class ExecuteMethodsDemo {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/studentdb";
        String user = "root";
        String password = "Aayush";

        try (Connection conn = DriverManager.getConnection(url, user, password)) {

            // 1. executeQuery() -> Used ONLY for SELECT queries
            System.out.println("--- 1. executeQuery() ---");
            String selectSql = "SELECT id, name, age FROM students WHERE age >= ?";
            try (PreparedStatement pstmt = conn.prepareStatement(selectSql)) {
                pstmt.setInt(1, 21);
                ResultSet rs = pstmt.executeQuery();

                while (rs.next()) {
                    System.out.println(
                        rs.getInt("id") + " | " +
                        rs.getString("name") + " | Age: " +
                        rs.getInt("age")
                    );
                }
            }

            // 2. executeUpdate() -> Used for INSERT, UPDATE, DELETE
            System.out.println("\n--- 2. executeUpdate() ---");
            String updateSql = "UPDATE students SET age = ? WHERE id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(updateSql)) {
                pstmt.setInt(1, 22);
                pstmt.setInt(2, 1);
                int rows = pstmt.executeUpdate();
                System.out.println(rows + " row(s) affected");
            }

            // 3. execute() -> Generic method when SQL type isn't known in advance
            System.out.println("\n--- 3. Generic execute() ---");
            try (Statement stmt = conn.createStatement()) {
                boolean isResultSet = stmt.execute("SELECT * FROM students");

                if (isResultSet) {
                    ResultSet rs = stmt.getResultSet();
                    System.out.println("Query returned a ResultSet:");
                    while (rs.next()) {
                        System.out.println("Student: " + rs.getString("name"));
                    }
                } else {
                    int count = stmt.getUpdateCount();
                    System.out.println("Query updated " + count + " row(s).");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}