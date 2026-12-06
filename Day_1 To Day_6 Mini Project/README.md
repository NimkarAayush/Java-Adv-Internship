# Online Student Course Registration & Management System

## Tech Stack
- **Backend:** Java (Collections, Streams, Generics, Comparator), Jakarta Servlets, Session & Filter
- **Database:** MySQL + JDBC (DAO Pattern, PreparedStatement, Manual Transactions)
- **Frontend:** JSP, JSTL, EL, jQuery (Form Validation & AJAX Seat Check)
- **Server:** Apache Tomcat 11

## How to Run
1. **Database Setup:** Execute \database.sql\ in MySQL Workbench to create \course_registration_db\, sample courses, and the default Admin user.
2. **Configure DB Credentials:** Update \PASSWORD\ in \src/com/college/util/DBConnection.java\ with your MySQL root password.
3. **Compile & Deploy:** Compile Java sources into \uild/WEB-INF/classes\, copy \WebContent/*\ to \uild/\, and deploy \uild/\ into Tomcat's \webapps/CourseRegistration/\ directory.
4. **Access Application:** Open \http://localhost:8080/CourseRegistration/\
   - **Default Admin Login:** \dmin@college.edu\ / \dmin123\
   - **Student Access:** Register a new account via \egister.jsp\.
