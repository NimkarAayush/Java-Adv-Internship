import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

public class InsertProduct {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/studentdb";
        String user = "root";
        String password = "Aayush";

        String sql = "INSERT INTO products (name, price, created_date) VALUES (?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "Laptop");
            pstmt.setBigDecimal(2, new BigDecimal("45999.50"));
            pstmt.setDate(3, Date.valueOf("2026-11-25"));

            int rows = pstmt.executeUpdate();
            System.out.println(rows + " product inserted successfully!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}