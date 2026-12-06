package com.college.dao;

import com.college.model.Student;
import com.college.util.DBConnection;
import java.sql.*;

public class StudentDAO {

    public boolean registerStudent(Student student) throws SQLException {
        String sql = "INSERT INTO students (name, email, password, mobile, role) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, student.getName());
            ps.setString(2, student.getEmail());
            ps.setString(3, student.getPassword());
            ps.setString(4, student.getMobile());
            ps.setString(5, student.getRole() != null ? student.getRole() : "STUDENT");
            return ps.executeUpdate() > 0;
        }
    }

    public Student login(String email, String hashedPassword) throws SQLException {
        String sql = "SELECT id, name, email, mobile, role FROM students WHERE email = ? AND password = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, hashedPassword);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Student s = new Student();
                    s.setId(rs.getInt("id"));
                    s.setName(rs.getString("name"));
                    s.setEmail(rs.getString("email"));
                    s.setMobile(rs.getString("mobile"));
                    s.setRole(rs.getString("role"));
                    return s;
                }
            }
        }
        return null;
    }

    public boolean emailExists(String email) throws SQLException {
        String sql = "SELECT 1 FROM students WHERE email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}