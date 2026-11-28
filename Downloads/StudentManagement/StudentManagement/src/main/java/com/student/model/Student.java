
package com.student.model;

import com.student.exception.InvalidInputException;

public class Student extends Person {

    private int id;
    private String course;

    // Default constructor for Spring Boot
    public Student() {
        super();
    }

    // Constructor with ID
    public Student(int id, String name, String email,
                   String phone, String course) {

        super(name, email, phone);
        this.id = id;
        setCourse(course);
    }

    // Constructor without ID
    public Student(String name, String email,
                   String phone, String course) {

        this(0, name, email, phone, course);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        if (course == null || course.trim().isEmpty())
            throw new InvalidInputException(
                "Course cannot be empty.");

        this.course = course.trim();
    }

    public String getRole() {
        return "Student";
    }

    @Override
    public String toString() {
        return String.format("%-4d %-20s %-28s %-12s %-15s",
                id, getName(), getEmail(), getPhone(), course);
    }
}
