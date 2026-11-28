
package com.student.model;

import com.student.exception.InvalidInputException;

/** Abstract base class (abstraction + encapsulation). */
public abstract class Person {

    private String name;
    private String email;
    private String phone;

    // Default constructor
    protected Person() {
    }

    // Parameterized constructor
    protected Person(String name, String email, String phone) {
        setName(name);
        setEmail(email);
        setPhone(phone);
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty())
            throw new InvalidInputException("Name cannot be empty.");

        this.name = name.trim();
    }

    public void setEmail(String email) {
        if (email == null ||
            !email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$"))
            throw new InvalidInputException("Invalid email address.");

        this.email = email.trim();
    }

    public void setPhone(String phone) {
        if (phone == null || !phone.matches("\\d{10}"))
            throw new InvalidInputException(
                "Phone must be exactly 10 digits.");

        this.phone = phone;
    }

    /** Each subclass defines its own role (polymorphism). */
    public abstract String getRole();
}
