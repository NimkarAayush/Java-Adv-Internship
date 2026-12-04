import java.sql.Connection;
import java.sql.DriverManager;
import java.util.List;

public class DAODemo {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/studentdb";
        String user = "root";
        String password = "Aayush";

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            StudentDAO dao = new StudentDAO(conn);

            // 1. Add a new student via DAO
            Student newStudent = new Student("Karan", "karan@tcet.edu", 20, "Computer Engineering", 91.5);
            dao.addStudent(newStudent);
            System.out.println("Added student via DAO!");

            // 2. Find a specific student by ID
            Student found = dao.findById(1);
            System.out.println("\nFound ID 1: " + found);

            // 3. Update marks via DAO
            dao.updateMarks(1, 89.0);
            System.out.println("Updated ID 1 marks to 89.0");

            // 4. Display all students
            System.out.println("\n--- All Students via DAO ---");
            List<Student> students = dao.getAllStudents();
            for (Student s : students) {
                System.out.println(s);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}