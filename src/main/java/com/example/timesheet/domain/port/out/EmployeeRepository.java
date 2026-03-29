package com.example.timesheet.domain.port.out;

import com.example.timesheet.domain.model.Employee;

import java.util.List;
import java.util.Optional;

/**
 * Output port for employee persistence.
 */
public interface EmployeeRepository {

    Employee save(Employee employee);

    Optional<Employee> findById(Long id);

    Optional<Employee> findByEmail(String email);

    List<Employee> findAll();

    void deleteById(Long id);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);
}
