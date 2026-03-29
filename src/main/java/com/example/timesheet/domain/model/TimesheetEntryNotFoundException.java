package com.example.timesheet.domain.model;

public class TimesheetEntryNotFoundException extends RuntimeException {

    public TimesheetEntryNotFoundException(Long id) {
        super("Timesheet entry not found with id: " + id);
    }
}
