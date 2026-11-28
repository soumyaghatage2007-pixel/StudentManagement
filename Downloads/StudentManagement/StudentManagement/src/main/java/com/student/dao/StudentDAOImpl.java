package com.student.dao;

import com.student.exception.InvalidInputException;
import com.student.exception.StudentNotFoundException;
import com.student.model.Student;
import com.student.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAOImpl implements StudentDAO {

    public StudentDAOImpl() throws SQLException {
        // Creates the table automatically the first time
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS students ("
                    + "id SERIAL PRIMARY KEY, "
                    + "name VARCHAR(100) NOT NULL, "
                    + "email VARCHAR(120) NOT NULL UNIQUE, "
                    + "phone VARCHAR(15) NOT NULL, "
                    + "course VARCHAR(100) NOT NULL)");
        }
    }

    private Student map(ResultSet rs) throws SQLException {
        return new Student(rs.getInt("id"), rs.getString("name"), rs.getString("email"),
                rs.getString("phone"), rs.getString("course"));
    }

    // saves the ID that the user typed
    @Override
    public void addStudent(Student s) throws SQLException {
        String sql = "INSERT INTO students (id, name, email, phone, course) VALUES (?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, s.getId());
            ps.setString(2, s.getName());
            ps.setString(3, s.getEmail());
            ps.setString(4, s.getPhone());
            ps.setString(5, s.getCourse());
            ps.executeUpdate();
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState()))
                throw new InvalidInputException("This ID or email already exists.");
            throw e;
        }
    }

    @Override
    public List<Student> getAllStudents() throws SQLException {
        List<Student> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM students ORDER BY id")) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    @Override
    public Student getStudentById(int id) throws SQLException, StudentNotFoundException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM students WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        throw new StudentNotFoundException(id);
    }

    @Override
    public void updateStudent(Student s) throws SQLException, StudentNotFoundException {
        String sql = "UPDATE students SET name=?, email=?, phone=?, course=? WHERE id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, s.getName());
            ps.setString(2, s.getEmail());
            ps.setString(3, s.getPhone());
            ps.setString(4, s.getCourse());
            ps.setInt(5, s.getId());
            if (ps.executeUpdate() == 0) throw new StudentNotFoundException(s.getId());
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState()))
                throw new InvalidInputException("Another student already uses this email.");
            throw e;
        }
    }

    @Override
    public void deleteStudent(int id) throws SQLException, StudentNotFoundException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM students WHERE id = ?")) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) throw new StudentNotFoundException(id);
        }
    }

    @Override
    public List<Student> searchByName(String keyword) throws SQLException {
        List<Student> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT * FROM students WHERE LOWER(name) LIKE ? ORDER BY name")) {
            ps.setString(1, "%" + keyword.toLowerCase() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }
}