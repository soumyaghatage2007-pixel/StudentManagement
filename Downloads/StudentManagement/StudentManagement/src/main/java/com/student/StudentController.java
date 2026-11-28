
package com.student;

import com.student.dao.StudentDAO;
import com.student.dao.StudentDAOImpl;
import com.student.model.Student;

import org.springframework.web.bind.annotation.*;
import java.sql.SQLException;
import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private StudentDAO studentDAO;

    public StudentController() throws SQLException {
        studentDAO = new StudentDAOImpl();
    }

    // Display all students
    @GetMapping
    public List<Student> getAllStudents() throws SQLException {
        return studentDAO.getAllStudents();
    }

    // Add a student
    @PostMapping
    public String addStudent(@RequestBody Student student)
            throws SQLException {
        studentDAO.addStudent(student);
        return "Student added successfully!";
    }

    // Search student by ID
    @GetMapping("/{id}")
    public Student getStudent(@PathVariable int id)
            throws Exception {
        return studentDAO.getStudentById(id);
    }

    // Update student
    @PutMapping("/{id}")
    public String updateStudent(
            @PathVariable int id,
            @RequestBody Student student) throws Exception {

        student.setId(id);
        studentDAO.updateStudent(student);

        return "Student updated successfully!";
    }

    // Delete student
    @DeleteMapping("/{id}")
    public String deleteStudent(@PathVariable int id)
            throws Exception {
        studentDAO.deleteStudent(id);
        return "Student deleted successfully!";
    }
}

