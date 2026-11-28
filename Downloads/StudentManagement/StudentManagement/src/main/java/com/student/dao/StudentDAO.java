package com.student.dao;

import com.student.exception.StudentNotFoundException;
import com.student.model.Student;
import java.sql.SQLException;
import java.util.List;

/** Interface: defines WHAT operations exist (abstraction). */
public interface StudentDAO {
    void addStudent(Student s) throws SQLException;
    List<Student> getAllStudents() throws SQLException;
    Student getStudentById(int id) throws SQLException, StudentNotFoundException;
    void updateStudent(Student s) throws SQLException, StudentNotFoundException;
    void deleteStudent(int id) throws SQLException, StudentNotFoundException;
    List<Student> searchByName(String keyword) throws SQLException;
}
