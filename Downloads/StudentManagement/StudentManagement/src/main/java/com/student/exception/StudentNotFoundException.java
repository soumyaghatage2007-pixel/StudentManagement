package com.student.exception;

/** Checked custom exception: thrown when no student exists with the given ID. */
public class StudentNotFoundException extends Exception {
    public StudentNotFoundException(int id) {
        super("No student found with ID " + id);
    }
}
