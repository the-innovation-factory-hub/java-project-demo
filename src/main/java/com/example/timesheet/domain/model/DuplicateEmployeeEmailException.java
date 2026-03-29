package com.example.timesheet.domain.model;

public class DuplicateEmployeeEmailException extends RuntimeException {

    public DuplicateEmployeeEmailException(String email) {
        super("An employee with email '" + email + "' already exists");
    }
}
