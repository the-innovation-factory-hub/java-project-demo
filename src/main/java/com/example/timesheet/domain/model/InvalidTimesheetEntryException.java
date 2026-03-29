package com.example.timesheet.domain.model;

public class InvalidTimesheetEntryException extends RuntimeException {

    public InvalidTimesheetEntryException(String message) {
        super(message);
    }
}
