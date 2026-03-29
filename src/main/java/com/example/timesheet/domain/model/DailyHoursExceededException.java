package com.example.timesheet.domain.model;

public class DailyHoursExceededException extends RuntimeException {

    public DailyHoursExceededException(Long employeeId, java.time.LocalDate date) {
        super("Daily hours limit (24h) exceeded for employee " + employeeId + " on " + date);
    }
}
