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

    TimesheetEntry create(Long employeeId, String projectId, LocalDate date,
                          BigDecimal hours, String description);

    TimesheetEntry update(Long id, BigDecimal hours, String description);

    void submit(Long id);

    void delete(Long id);

    TimesheetEntry findById(Long id);

    List<TimesheetEntry> findByEmployeeId(Long employeeId);

    List<TimesheetEntry> findByEmployeeIdAndDateBetween(Long employeeId, LocalDate from, LocalDate to);

    boolean existsByEmployeeId(Long employeeId);
}
