import java.sql.*;
import java.util.Scanner;

public class StudentDB {

    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        int choice = 0;

        while (choice != 7) {
            printMenu();
            try {
                choice = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a number between 1 and 7.");
                continue;
            }

            switch (choice) {
                case 1:
                    addStudent();
                    break;
                case 2:
                    viewAllStudents();
                    break;
                case 3:
                    searchStudent();
                    break;
                case 4:
                    updateStudent();
                    break;
                case 5:
                    deleteStudent();
                    break;
                case 6:
                    displayTableMetadata();
                    break;
                case 7:
                    System.out.println("Exiting Student Management System. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice! Please select 1 to 7.");
            }
        }
        sc.close();
    }

    private static void printMenu() {
        System.out.println("\n==========================================");
        System.out.println("     STUDENT MANAGEMENT SYSTEM (JDBC)     ");
        System.out.println("==========================================");
        System.out.println("1. Add New Student");
        System.out.println("2. View All Students");
        System.out.println("3. Search Student by ID or Name");
        System.out.println("4. Update Student Details");
        System.out.println("5. Delete Student");
        System.out.println("6. Display Table Metadata");
        System.out.println("7. Exit");
        System.out.print("Enter your choice: ");
    }

    // 1. ADD NEW STUDENT
    private static void addStudent() {
        System.out.println("\n--- Add New Student ---");
        System.out.print("Enter Name: ");
        String name = sc.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Error: Name cannot be empty.");
            return;
        }

        System.out.print("Enter Email: ");
        String email = sc.nextLine().trim();
        if (!isValidEmail(email)) {
            System.out.println("Error: Invalid email format (must contain '@' and '.').");
            return;
        }

        int age;
        double marks;
        try {
            System.out.print("Enter Age: ");
            age = Integer.parseInt(sc.nextLine().trim());
            if (age <= 0) {
                System.out.println("Error: Age must be greater than 0.");
                return;
            }

            System.out.print("Enter Course: ");
            String course = sc.nextLine().trim();
            if (course.isEmpty()) {
                System.out.println("Error: Course cannot be empty.");
                return;
            }

            System.out.print("Enter Marks (0 - 100): ");
            marks = Double.parseDouble(sc.nextLine().trim());
            if (marks < 0 || marks > 100) {
                System.out.println("Error: Marks must be between 0 and 100.");
                return;
            }

            String sql = "INSERT INTO students (name, email, age, course, marks) VALUES (?, ?, ?, ?, ?)";

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setString(1, name);
                pstmt.setString(2, email);
                pstmt.setInt(3, age);
                pstmt.setString(4, course);
                pstmt.setDouble(5, marks);

                int rows = pstmt.executeUpdate();
                if (rows > 0) {
                    System.out.println("Success: Student record added successfully!");
                }
            } catch (SQLIntegrityConstraintViolationException e) {
                System.out.println("Error: A student with this email already exists.");
            } catch (SQLException e) {
                System.out.println("Database Error: " + e.getMessage());
            }

        } catch (NumberFormatException e) {
            System.out.println("Error: Please enter valid numeric values for Age and Marks.");
        }
    }

    // 2. VIEW ALL STUDENTS (Dynamic Column Headers using ResultSetMetaData)
    private static void viewAllStudents() {
        System.out.println("\n--- All Student Records ---");
        String sql = "SELECT * FROM students";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            printFormattedTable(rs);

        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }

    // 3. SEARCH STUDENT BY ID OR NAME
    private static void searchStudent() {
        System.out.println("\n--- Search Student ---");
        System.out.println("1. Search by ID");
        System.out.println("2. Search by Name");
        System.out.print("Choose search option: ");
        String opt = sc.nextLine().trim();

        if (opt.equals("1")) {
            try {
                System.out.print("Enter Student ID: ");
                int id = Integer.parseInt(sc.nextLine().trim());
                String sql = "SELECT * FROM students WHERE id = ?";

                try (Connection conn = DBConnection.getConnection();
                     PreparedStatement pstmt = conn.prepareStatement(sql)) {

                    pstmt.setInt(1, id);
                    try (ResultSet rs = pstmt.executeQuery()) {
                        printFormattedTable(rs);
                    }
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: ID must be a valid integer.");
            } catch (SQLException e) {
                System.out.println("Database Error: " + e.getMessage());
            }

        } else if (opt.equals("2")) {
            System.out.print("Enter Name (or partial name): ");
            String name = sc.nextLine().trim();
            String sql = "SELECT * FROM students WHERE name LIKE ?";

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setString(1, "%" + name + "%");
                try (ResultSet rs = pstmt.executeQuery()) {
                    printFormattedTable(rs);
                }
            } catch (SQLException e) {
                System.out.println("Database Error: " + e.getMessage());
            }
        } else {
            System.out.println("Invalid search option.");
        }
    }

    // 4. UPDATE STUDENT DETAILS
    private static void updateStudent() {
        System.out.println("\n--- Update Student Details ---");
        try {
            System.out.print("Enter Student ID to update: ");
            int id = Integer.parseInt(sc.nextLine().trim());

            System.out.println("What would you like to update?");
            System.out.println("1. Course");
            System.out.println("2. Marks");
            System.out.println("3. Age");
            System.out.print("Enter choice: ");
            String opt = sc.nextLine().trim();

            String sql = "";
            if (opt.equals("1")) {
                System.out.print("Enter new Course: ");
                String course = sc.nextLine().trim();
                if (course.isEmpty()) {
                    System.out.println("Error: Course cannot be empty.");
                    return;
                }
                sql = "UPDATE students SET course = ? WHERE id = ?";
                executeSingleUpdate(sql, course, id);

            } else if (opt.equals("2")) {
                System.out.print("Enter new Marks (0 - 100): ");
                double marks = Double.parseDouble(sc.nextLine().trim());
                if (marks < 0 || marks > 100) {
                    System.out.println("Error: Marks must be between 0 and 100.");
                    return;
                }
                sql = "UPDATE students SET marks = ? WHERE id = ?";
                executeSingleUpdate(sql, marks, id);

            } else if (opt.equals("3")) {
                System.out.print("Enter new Age: ");
                int age = Integer.parseInt(sc.nextLine().trim());
                if (age <= 0) {
                    System.out.println("Error: Age must be greater than 0.");
                    return;
                }
                sql = "UPDATE students SET age = ? WHERE id = ?";
                executeSingleUpdate(sql, age, id);

            } else {
                System.out.println("Invalid update option.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input.");
        }
    }

    // Helper for Update
    private static void executeSingleUpdate(String sql, Object newValue, int id) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            if (newValue instanceof String) {
                pstmt.setString(1, (String) newValue);
            } else if (newValue instanceof Double) {
                pstmt.setDouble(1, (Double) newValue);
            } else if (newValue instanceof Integer) {
                pstmt.setInt(1, (Integer) newValue);
            }
            pstmt.setInt(2, id);

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                System.out.println("Success: Student record updated!");
            } else {
                System.out.println("Notice: No student found with ID " + id);
            }
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }

    // 5. DELETE STUDENT
    private static void deleteStudent() {
        System.out.println("\n--- Delete Student ---");
        try {
            System.out.print("Enter Student ID to delete: ");
            int id = Integer.parseInt(sc.nextLine().trim());

            String sql = "DELETE FROM students WHERE id = ?";

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setInt(1, id);
                int rows = pstmt.executeUpdate();
                if (rows > 0) {
                    System.out.println("Success: Student with ID " + id + " deleted.");
                } else {
                    System.out.println("Notice: No student found with ID " + id);
                }
            } catch (SQLException e) {
                System.out.println("Database Error: " + e.getMessage());
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: ID must be a valid integer.");
        }
    }

    // 6. DISPLAY TABLE METADATA (ResultSetMetaData)
    private static void displayTableMetadata() {
        System.out.println("\n--- Table Metadata (students) ---");
        String sql = "SELECT * FROM students LIMIT 1";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            ResultSetMetaData meta = rs.getMetaData();
            int columnCount = meta.getColumnCount();

            System.out.println("Table Name    : " + meta.getTableName(1));
            System.out.println("Total Columns : " + columnCount);
            System.out.println("-------------------------------------------------------------");
            System.out.printf("%-8s %-18s %-18s %-12s%n", "Col No", "Column Name", "Data Type", "Nullable");
            System.out.println("-------------------------------------------------------------");

            for (int i = 1; i <= columnCount; i++) {
                String colName = meta.getColumnName(i);
                String colType = meta.getColumnTypeName(i) + "(" + meta.getColumnDisplaySize(i) + ")";
                String nullable = (meta.isNullable(i) == ResultSetMetaData.columnNoNulls) ? "NO" : "YES";

                System.out.printf("%-8d %-18s %-18s %-12s%n", i, colName, colType, nullable);
            }
            System.out.println("-------------------------------------------------------------");

        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }

    // Helper: Prints ResultSet dynamically using ResultSetMetaData
    private static void printFormattedTable(ResultSet rs) throws SQLException {
        ResultSetMetaData meta = rs.getMetaData();
        int colCount = meta.getColumnCount();

        // Dynamic column headers from MetaData
        System.out.println("------------------------------------------------------------------------------------------");
        System.out.printf("%-6s %-20s %-25s %-6s %-22s %-8s%n",
                meta.getColumnName(1).toUpperCase(),
                meta.getColumnName(2).toUpperCase(),
                meta.getColumnName(3).toUpperCase(),
                meta.getColumnName(4).toUpperCase(),
                meta.getColumnName(5).toUpperCase(),
                meta.getColumnName(6).toUpperCase());
        System.out.println("------------------------------------------------------------------------------------------");

        boolean hasRows = false;
        while (rs.next()) {
            hasRows = true;
            System.out.printf("%-6d %-20s %-25s %-6d %-22s %-8.2f%n",
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getInt("age"),
                    rs.getString("course"),
                    rs.getDouble("marks"));
        }

        if (!hasRows) {
            System.out.println("No matching student records found.");
        }
        System.out.println("------------------------------------------------------------------------------------------");
    }

    // Helper: Basic Email Validation
    private static boolean isValidEmail(String email) {
        int atIndex = email.indexOf('@');
        int dotIndex = email.lastIndexOf('.');
        return atIndex > 0 && dotIndex > atIndex + 1 && dotIndex < email.length() - 1;
    }
}