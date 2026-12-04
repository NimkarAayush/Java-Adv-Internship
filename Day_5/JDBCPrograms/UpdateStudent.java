import java.sql.*;

class UpdateStudent {
    public static void main(String args[]) {
        try {
            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/studentdb",
                "root", "Aayush");

            String sql = "UPDATE students SET age=? WHERE id=?";
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, 23); // Sets the first '?' (new age = 23)
            ps.setInt(2, 1);  // Sets the second '?' (target id = 1, Rahul)

            ps.executeUpdate();

            System.out.println("Record Updated Successfully!");

            con.close();
        }
        catch(Exception e) {
            System.out.println(e);
        }
    }
}