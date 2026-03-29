package com.example.timesheet.domain.port.out;

import com.example.timesheet.domain.model.TimesheetEntry;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Output port for timesheet entry persistence.
 */
public interface TimesheetEntryRepository {

    TimesheetEntry save(TimesheetEntry entry);

    Optional<TimesheetEntry> findById(Long id);

    List<TimesheetEntry> findByEmployeeId(Long employeeId);

    List<TimesheetEntry> findByEmployeeIdAndDateBetween(Long employeeId, LocalDate from, LocalDate to);

    void deleteById(Long id);

    BigDecimal sumHoursByEmployeeIdAndDate(Long employeeId, LocalDate date);

    boolean existsByEmployeeId(Long employeeId);
}
