package com.example.timesheet.application.service;

import com.example.timesheet.domain.model.DuplicateEmployeeEmailException;
import com.example.timesheet.domain.model.Employee;
import com.example.timesheet.domain.model.EmployeeNotFoundException;
import com.example.timesheet.domain.port.in.ManageEmployee;
import com.example.timesheet.domain.port.out.EmployeeRepository;
import com.example.timesheet.domain.port.out.TimesheetEntryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ManageEmployeeService implements ManageEmployee {

    private static final Logger log = LoggerFactory.getLogger(ManageEmployeeService.class);

    private final EmployeeRepository employeeRepository;
    private final TimesheetEntryRepository timesheetEntryRepository;

    public ManageEmployeeService(EmployeeRepository employeeRepository,
                                 TimesheetEntryRepository timesheetEntryRepository) {
        this.employeeRepository = employeeRepository;
        this.timesheetEntryRepository = timesheetEntryRepository;
    }

    @Override
    public Employee create(String firstName, String lastName, String email, String phoneNumber) {
        log.debug("Creating employee with email {}", email);

        final var employee = new Employee(firstName, lastName, email, phoneNumber);
        checkEmailUniqueness(employee.getEmail(), null);

        final var saved = employeeRepository.save(employee);
        log.debug("Created employee with id {}", saved.getId());
        return saved;
    }

    @Override
    public Employee update(Long id, String firstName, String lastName, String email, String phoneNumber) {
        log.debug("Updating employee {}", id);

        final var employee = findEmployeeOrThrow(id);
        employee.update(firstName, lastName, email, phoneNumber);
        checkEmailUniqueness(employee.getEmail(), id);

        return employeeRepository.save(employee);
    }

    @Override
    public void delete(Long id) {
        log.debug("Deleting employee {}", id);

        findEmployeeOrThrow(id);

        if (timesheetEntryRepository.existsByEmployeeId(id)) {
            log.warn("Cannot delete employee {} with existing timesheet entries", id);
            throw new IllegalStateException("Cannot delete employee with existing timesheet entries");
        }

        employeeRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Employee findById(Long id) {
        log.debug("Finding employee {}", id);
        return findEmployeeOrThrow(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Employee> findAll() {
        log.debug("Finding all employees");
        return employeeRepository.findAll();
    }

    private Employee findEmployeeOrThrow(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Employee not found: {}", id);
                    return new EmployeeNotFoundException(id);
                });
    }

    /** Checks email uniqueness, excluding the employee being updated (if any). */
    private void checkEmailUniqueness(String email, Long excludeId) {
        final boolean exists = (excludeId == null)
                ? employeeRepository.existsByEmail(email)
                : employeeRepository.existsByEmailAndIdNot(email, excludeId);
        if (exists) {
            log.warn("Duplicate email: {}", email);
            throw new DuplicateEmployeeEmailException(email);
        }
    }
}
