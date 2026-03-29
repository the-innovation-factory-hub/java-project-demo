package com.example.timesheet.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Core domain entity representing a timesheet entry.
 * Enforces its own business invariants.
 */
public class TimesheetEntry {

    private static final BigDecimal MIN_HOURS = new BigDecimal("0.25");
    private static final BigDecimal MAX_HOURS = new BigDecimal("24");

    private Long id;
    private final Long employeeId;
    private final String projectId;
    private final LocalDate date;
    private BigDecimal hours;
    private String description;
    private TimesheetEntryStatus status;

    public TimesheetEntry(Long id, Long employeeId, String projectId, LocalDate date,
                          BigDecimal hours, String description, TimesheetEntryStatus status) {
        validateEmployeeId(employeeId);
        validateProjectId(projectId);
        validateDate(date);
        validateHours(hours);
        validateDescription(description);
        Objects.requireNonNull(status, "Status must not be null");

        this.id = id;
        this.employeeId = employeeId;
        this.projectId = projectId;
        this.date = date;
        this.hours = hours;
        this.description = description;
        this.status = status;
    }

    public TimesheetEntry(Long employeeId, String projectId, LocalDate date,
                          BigDecimal hours, String description) {
        this(null, employeeId, projectId, date, hours, description, TimesheetEntryStatus.DRAFT);
    }

    /** Transitions entry from DRAFT to SUBMITTED. */
    public void submit() {
        if (status == TimesheetEntryStatus.SUBMITTED) {
            throw new TimesheetEntryAlreadySubmittedException(id);
        }
        this.status = TimesheetEntryStatus.SUBMITTED;
    }

    /** Updates editable fields. Only allowed on DRAFT entries. */
    public void update(BigDecimal newHours, String newDescription) {
        if (status == TimesheetEntryStatus.SUBMITTED) {
            throw new TimesheetEntryAlreadySubmittedException(id);
        }
        validateHours(newHours);
        validateDescription(newDescription);
        this.hours = newHours;
        this.description = newDescription;
    }

    // --- Validation methods ---

    private static void validateEmployeeId(Long employeeId) {
        if (employeeId == null) {
            throw new InvalidTimesheetEntryException("Employee ID must not be null");
        }
        if (employeeId <= 0) {
            throw new InvalidTimesheetEntryException("Employee ID must be positive");
        }
    }

    private static void validateProjectId(String projectId) {
        if (projectId == null || projectId.isBlank()) {
            throw new InvalidTimesheetEntryException("Project ID must not be blank");
        }
    }

    private static void validateDate(LocalDate date) {
        if (date == null) {
            throw new InvalidTimesheetEntryException("Date must not be null");
        }
    }

    private static void validateHours(BigDecimal hours) {
        if (hours == null) {
            throw new InvalidTimesheetEntryException("Hours must not be null");
        }
        if (hours.compareTo(MIN_HOURS) < 0) {
            throw new InvalidTimesheetEntryException("Hours must be at least " + MIN_HOURS);
        }
        if (hours.compareTo(MAX_HOURS) > 0) {
            throw new InvalidTimesheetEntryException("Hours must not exceed " + MAX_HOURS);
        }
    }

    private static void validateDescription(String description) {
        if (description == null || description.isBlank()) {
            throw new InvalidTimesheetEntryException("Description must not be blank");
        }
        if (description.length() > 500) {
            throw new InvalidTimesheetEntryException("Description must not exceed 500 characters");
        }
    }

    // --- Getters ---

    public Long getId() { return id; }
    public Long getEmployeeId() { return employeeId; }
    public String getProjectId() { return projectId; }
    public LocalDate getDate() { return date; }
    public BigDecimal getHours() { return hours; }
    public String getDescription() { return description; }
    public TimesheetEntryStatus getStatus() { return status; }

    public void setId(Long id) { this.id = id; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TimesheetEntry that = (TimesheetEntry) o;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "TimesheetEntry{id=" + id + ", employeeId='" + employeeId + "', date=" + date + ", status=" + status + "}";
    }
}
