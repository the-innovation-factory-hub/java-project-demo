package com.example.timesheet.domain.port.in;

import com.example.timesheet.domain.model.Employee;

import java.util.List;

/**
 * Input port for managing employees.
 */
public interface ManageEmployee {

    Employee create(String firstName, String lastName, String email, String phoneNumber);

    Employee update(Long id, String firstName, String lastName, String email, String phoneNumber);

    void delete(Long id);

    Employee findById(Long id);

    List<Employee> findAll();
}
