package com.college.dao;

import com.college.model.Registration;
import com.college.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RegistrationDAO {

    /**
     * Registers a student for a course atomically using a JDBC transaction.
     * Returns a status message: "SUCCESS", "ALREADY_REGISTERED", or "NO_SEATS".
     */
    public String registerCourse(int studentId, int courseId) throws SQLException {
        String checkDupSql = "SELECT COUNT(*) FROM registrations WHERE student_id = ? AND course_id = ?";
        String lockSeatSql = "SELECT available_seats FROM courses WHERE id = ? FOR UPDATE";
        String insertRegSql = "INSERT INTO registrations (student_id, course_id) VALUES (?, ?)";
        String updateSeatSql = "UPDATE courses SET available_seats = available_seats - 1 WHERE id = ?";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); // Start Transaction

            // 1. Check duplicate registration
            try (PreparedStatement psDup = conn.prepareStatement(checkDupSql)) {
                psDup.setInt(1, studentId);
                psDup.setInt(2, courseId);
                try (ResultSet rs = psDup.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        conn.rollback();
                        return "ALREADY_REGISTERED";
                    }
                }
            }

            // 2. Lock row & verify seat availability
            int availableSeats = 0;
            try (PreparedStatement psLock = conn.prepareStatement(lockSeatSql)) {
                psLock.setInt(1, courseId);
                try (ResultSet rs = psLock.executeQuery()) {
                    if (rs.next()) {
                        availableSeats = rs.getInt("available_seats");
                    } else {
                        conn.rollback();
                        return "COURSE_NOT_FOUND";
                    }
                }
            }

            if (availableSeats <= 0) {
                conn.rollback();
                return "NO_SEATS";
            }

            // 3. Insert registration record
            try (PreparedStatement psInsert = conn.prepareStatement(insertRegSql)) {
                psInsert.setInt(1, studentId);
                psInsert.setInt(2, courseId);
                psInsert.executeUpdate();
            }

            // 4. Decrement available seats
            try (PreparedStatement psUpdate = conn.prepareStatement(updateSeatSql)) {
                psUpdate.setInt(1, courseId);
                psUpdate.executeUpdate();
            }

            conn.commit(); // Commit both operations together
            return "SUCCESS";

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public List<Registration> getCoursesByStudentId(int studentId) throws SQLException {
        List<Registration> list = new ArrayList<>();
        String sql = "SELECT r.id, r.student_id, r.course_id, r.registration_date, " +
                     "c.name AS course_name, c.instructor, c.duration " +
                     "FROM registrations r " +
                     "JOIN courses c ON r.course_id = c.id " +
                     "WHERE r.student_id = ? " +
                     "ORDER BY r.registration_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Registration reg = new Registration();
                    reg.setId(rs.getInt("id"));
                    reg.setStudentId(rs.getInt("student_id"));
                    reg.setCourseId(rs.getInt("course_id"));
                    reg.setCourseName(rs.getString("course_name"));
                    reg.setInstructor(rs.getString("instructor"));
                    reg.setDuration(rs.getString("duration"));
                    reg.setRegistrationDate(rs.getTimestamp("registration_date"));
                    list.add(reg);
                }
            }
        }
        return list;
    }

    public List<Registration> getAllRegistrations() throws SQLException {
        List<Registration> list = new ArrayList<>();
        String sql = "SELECT r.id, r.student_id, r.course_id, r.registration_date, " +
                     "s.name AS student_name, s.email AS student_email, " +
                     "c.name AS course_name, c.instructor, c.duration " +
                     "FROM registrations r " +
                     "JOIN students s ON r.student_id = s.id " +
                     "JOIN courses c ON r.course_id = c.id " +
                     "ORDER BY r.registration_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Registration reg = new Registration();
                reg.setId(rs.getInt("id"));
                reg.setStudentId(rs.getInt("student_id"));
                reg.setCourseId(rs.getInt("course_id"));
                reg.setStudentName(rs.getString("student_name"));
                reg.setStudentEmail(rs.getString("student_email"));
                reg.setCourseName(rs.getString("course_name"));
                reg.setInstructor(rs.getString("instructor"));
                reg.setDuration(rs.getString("duration"));
                reg.setRegistrationDate(rs.getTimestamp("registration_date"));
                list.add(reg);
            }
        }
        return list;
    }
}