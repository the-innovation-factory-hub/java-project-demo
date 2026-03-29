package com.example.timesheet.domain.model;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Domain entity representing an employee.
 * Validates its own invariants: non-blank names, valid unique email.
 */
public class Employee {

    private static final int MAX_NAME_LENGTH = 100;
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+[1-9]\\d{6,14}$");

    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;

    public Employee(Long id, String firstName, String lastName, String email, String phoneNumber) {
        validateFirstName(firstName);
        validateLastName(lastName);
        validateEmail(email);
        validatePhoneNumber(phoneNumber);

        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = normalizeEmail(email);
        this.phoneNumber = phoneNumber;
    }

    public Employee(Long id, String firstName, String lastName, String email) {
        this(id, firstName, lastName, email, null);
    }

    public Employee(String firstName, String lastName, String email, String phoneNumber) {
        this(null, firstName, lastName, email, phoneNumber);
    }

    public Employee(String firstName, String lastName, String email) {
        this(null, firstName, lastName, email, null);
    }

    public void update(String newFirstName, String newLastName, String newEmail, String newPhoneNumber) {
        validateFirstName(newFirstName);
        validateLastName(newLastName);
        validateEmail(newEmail);
        validatePhoneNumber(phoneNumber);

        this.firstName = newFirstName;
        this.lastName = newLastName;
        this.email = normalizeEmail(newEmail);
        this.phoneNumber = newPhoneNumber;
    }

    public void update(String newFirstName, String newLastName, String newEmail) {
        update(newFirstName, newLastName, newEmail, this.phoneNumber);
    }

    // --- Validation ---

    private static void validateFirstName(String firstName) {
        if (firstName == null || firstName.isBlank()) {
            throw new InvalidEmployeeException("First name must not be blank");
        }
        if (firstName.length() > MAX_NAME_LENGTH) {
            throw new InvalidEmployeeException("First name must not exceed " + MAX_NAME_LENGTH + " characters");
        }
    }

    private static void validateLastName(String lastName) {
        if (lastName == null || lastName.isBlank()) {
            throw new InvalidEmployeeException("Last name must not be blank");
        }
        if (lastName.length() > MAX_NAME_LENGTH) {
            throw new InvalidEmployeeException("Last name must not exceed " + MAX_NAME_LENGTH + " characters");
        }
    }

    private static void validateEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new InvalidEmployeeException("Email must not be blank");
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new InvalidEmployeeException("Email format is invalid");
        }
    }

    private static void validatePhoneNumber(String phoneNumber) {
        if (phoneNumber == null) {
            return;
        }
        if (!PHONE_PATTERN.matcher(phoneNumber.trim()).matches()) {
            throw new InvalidEmployeeException("Phone number must be in E.164 international format (e.g. +32470123456)");
        }
    }

    private static String normalizeEmail(String email) {
        return email.toLowerCase();
    }

    // --- Getters ---

    public Long getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
    public String getPhoneNumber() { return phoneNumber; }

    public void setId(Long id) { this.id = id; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Employee employee = (Employee) o;
        return id != null && Objects.equals(id, employee.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Employee{id=" + id + ", firstName='" + firstName + "', lastName='" + lastName + "'}";
    }
}
