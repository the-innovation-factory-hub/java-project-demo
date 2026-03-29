package com.example.timesheet.domain.model;

public class TimesheetEntryAlreadySubmittedException extends RuntimeException {

    public TimesheetEntryAlreadySubmittedException(Long id) {
        super("Timesheet entry already submitted with id: " + id);
    }
}
