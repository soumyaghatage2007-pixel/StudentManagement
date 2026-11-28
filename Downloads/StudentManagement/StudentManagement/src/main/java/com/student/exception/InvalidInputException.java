package com.student.exception;

/** Unchecked custom exception: thrown for invalid or duplicate data. */
public class InvalidInputException extends RuntimeException {
    public InvalidInputException(String message) {
        super(message);
    }
}
