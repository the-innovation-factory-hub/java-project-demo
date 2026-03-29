package com.example.timesheet.domain.port.in;

import com.example.timesheet.domain.model.TimesheetEntry;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Input port for managing timesheet entries.
 * Groups all CRUD and lifecycle operations for the TimesheetEntry aggregate.
 */
public interface ManageTimesheetEntry {

    TimesheetEntry create(String employeeId, String projectId, LocalDate date,
                          BigDecimal hours, String description);

    TimesheetEntry update(Long id, BigDecimal hours, String description);

    void submit(Long id);

    void delete(Long id);

    TimesheetEntry findById(Long id);

    List<TimesheetEntry> findByEmployeeId(String employeeId);

    List<TimesheetEntry> findByEmployeeIdAndDateBetween(String employeeId, LocalDate from, LocalDate to);
}
