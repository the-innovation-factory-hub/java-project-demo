package com.example.timesheet.application.service;

import com.example.timesheet.domain.model.DailyHoursExceededException;
import com.example.timesheet.domain.model.EmployeeNotFoundException;
import com.example.timesheet.domain.model.TimesheetEntry;
import com.example.timesheet.domain.model.TimesheetEntryAlreadySubmittedException;
import com.example.timesheet.domain.model.TimesheetEntryNotFoundException;
import com.example.timesheet.domain.model.TimesheetEntryStatus;
import com.example.timesheet.domain.port.in.ManageTimesheetEntry;
import com.example.timesheet.domain.port.out.EmployeeRepository;
import com.example.timesheet.domain.port.out.TimesheetEntryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class ManageTimesheetEntryService implements ManageTimesheetEntry {

    private static final Logger log = LoggerFactory.getLogger(ManageTimesheetEntryService.class);
    private static final BigDecimal MAX_DAILY_HOURS = new BigDecimal("24");

    private final TimesheetEntryRepository repository;
    private final EmployeeRepository employeeRepository;

    public ManageTimesheetEntryService(TimesheetEntryRepository repository,
                                       EmployeeRepository employeeRepository) {
        this.repository = repository;
        this.employeeRepository = employeeRepository;
    }

    @Override
    public TimesheetEntry create(Long employeeId, String projectId, LocalDate date,
                                 BigDecimal hours, String description) {
        log.debug("Creating timesheet entry for employee {} on {}", employeeId, date);

        verifyEmployeeExists(employeeId);
        final var entry = new TimesheetEntry(employeeId, projectId, date, hours, description);
        checkDailyHoursLimit(employeeId, date, hours);

        final var saved = repository.save(entry);
        log.debug("Created timesheet entry with id {}", saved.getId());
        return saved;
    }

    @Override
    public TimesheetEntry update(Long id, BigDecimal hours, String description) {
        log.debug("Updating timesheet entry {}", id);

        final var entry = findEntryOrThrow(id);
        entry.update(hours, description);

        return repository.save(entry);
    }

    @Override
    public void submit(Long id) {
        log.debug("Submitting timesheet entry {}", id);

        final var entry = findEntryOrThrow(id);
        entry.submit();

        repository.save(entry);
    }

    @Override
    public void delete(Long id) {
        log.debug("Deleting timesheet entry {}", id);

        final var entry = findEntryOrThrow(id);
        if (entry.getStatus() == TimesheetEntryStatus.SUBMITTED) {
            log.warn("Attempted to delete submitted entry {}", id);
            throw new TimesheetEntryAlreadySubmittedException(id);
        }

        repository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public TimesheetEntry findById(Long id) {
        log.debug("Finding timesheet entry {}", id);
        return findEntryOrThrow(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TimesheetEntry> findByEmployeeId(Long employeeId) {
        log.debug("Finding timesheet entries for employee {}", employeeId);
        return repository.findByEmployeeId(employeeId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TimesheetEntry> findByEmployeeIdAndDateBetween(Long employeeId, LocalDate from, LocalDate to) {
        log.debug("Finding timesheet entries for employee {} between {} and {}", employeeId, from, to);
        return repository.findByEmployeeIdAndDateBetween(employeeId, from, to);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmployeeId(Long employeeId) {
        return repository.existsByEmployeeId(employeeId);
    }

    private TimesheetEntry findEntryOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Timesheet entry not found: {}", id);
                    return new TimesheetEntryNotFoundException(id);
                });
    }

    private void verifyEmployeeExists(Long employeeId) {
        employeeRepository.findById(employeeId)
                .orElseThrow(() -> {
                    log.warn("Employee not found for timesheet creation: {}", employeeId);
                    return new EmployeeNotFoundException(employeeId);
                });
    }

    /** Verifies that adding the given hours won't exceed the 24h daily limit. */
    private void checkDailyHoursLimit(Long employeeId, LocalDate date, BigDecimal newHours) {
        final var existingHours = repository.sumHoursByEmployeeIdAndDate(employeeId, date);
        final var totalHours = existingHours.add(newHours);
        if (totalHours.compareTo(MAX_DAILY_HOURS) > 0) {
            log.warn("Daily hours limit exceeded for employee {} on {}: {} + {} = {}",
                    employeeId, date, existingHours, newHours, totalHours);
            throw new DailyHoursExceededException(employeeId, date);
        }
    }
}
