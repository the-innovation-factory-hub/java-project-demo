package com.example.timesheet.application.service;

import com.example.timesheet.domain.model.DuplicateEmployeeEmailException;
import com.example.timesheet.domain.model.Employee;
import com.example.timesheet.domain.model.EmployeeNotFoundException;
import com.example.timesheet.domain.port.out.EmployeeRepository;
import com.example.timesheet.domain.port.out.TimesheetEntryRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ManageEmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private TimesheetEntryRepository timesheetEntryRepository;

    @InjectMocks
    private ManageEmployeeService service;

    private static final String FIRST_NAME = "John";
    private static final String LAST_NAME = "Doe";
    private static final String EMAIL = "john.doe@example.com";
    private static final String PHONE = "+32470123456";

    @Nested
    @DisplayName("Create")
    class Create {

        @Test
        void should_createEmployee_when_validInputAndUniqueEmail() {
            when(employeeRepository.existsByEmail(EMAIL)).thenReturn(false);
            when(employeeRepository.save(any(Employee.class))).thenAnswer(invocation -> {
                final var emp = invocation.getArgument(0, Employee.class);
                emp.setId(1L);
                return emp;
            });

            final var result = service.create(FIRST_NAME, LAST_NAME, EMAIL, null);

            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getFirstName()).isEqualTo(FIRST_NAME);
            assertThat(result.getEmail()).isEqualTo(EMAIL);
            verify(employeeRepository).save(any(Employee.class));
        }

        @Test
        void should_createEmployee_when_validInputWithPhoneNumber() {
            when(employeeRepository.existsByEmail(EMAIL)).thenReturn(false);
            when(employeeRepository.save(any(Employee.class))).thenAnswer(invocation -> {
                final var emp = invocation.getArgument(0, Employee.class);
                emp.setId(1L);
                return emp;
            });

            final var result = service.create(FIRST_NAME, LAST_NAME, EMAIL, PHONE);

            assertThat(result.getPhoneNumber()).isEqualTo(PHONE);
        }

        @Test
        void should_createEmployee_when_validInputWithoutPhoneNumber() {
            when(employeeRepository.existsByEmail(EMAIL)).thenReturn(false);
            when(employeeRepository.save(any(Employee.class))).thenAnswer(invocation -> {
                final var emp = invocation.getArgument(0, Employee.class);
                emp.setId(1L);
                return emp;
            });

            final var result = service.create(FIRST_NAME, LAST_NAME, EMAIL, null);

            assertThat(result.getPhoneNumber()).isNull();
        }

        @Test
        void should_throwDuplicateEmployeeEmailException_when_emailAlreadyExists() {
            when(employeeRepository.existsByEmail(EMAIL)).thenReturn(true);

            assertThatThrownBy(() -> service.create(FIRST_NAME, LAST_NAME, EMAIL, null))
                    .isInstanceOf(DuplicateEmployeeEmailException.class);

            verify(employeeRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Update")
    class Update {

        @Test
        void should_updateEmployee_when_validInputAndUniqueEmail() {
            final var existing = new Employee(1L, FIRST_NAME, LAST_NAME, EMAIL);
            when(employeeRepository.findById(1L)).thenReturn(Optional.of(existing));
            when(employeeRepository.existsByEmailAndIdNot("jane.doe@example.com", 1L)).thenReturn(false);
            when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArgument(0));

            final var result = service.update(1L, "Jane", "Doe", "jane.doe@example.com", null);

            assertThat(result.getFirstName()).isEqualTo("Jane");
            assertThat(result.getEmail()).isEqualTo("jane.doe@example.com");
        }

        @Test
        void should_updateEmployee_when_validInputWithPhoneNumber() {
            final var existing = new Employee(1L, FIRST_NAME, LAST_NAME, EMAIL);
            when(employeeRepository.findById(1L)).thenReturn(Optional.of(existing));
            when(employeeRepository.existsByEmailAndIdNot(EMAIL, 1L)).thenReturn(false);
            when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArgument(0));

            final var result = service.update(1L, FIRST_NAME, LAST_NAME, EMAIL, PHONE);

            assertThat(result.getPhoneNumber()).isEqualTo(PHONE);
        }

        @Test
        void should_throwEmployeeNotFoundException_when_updateNonExistentEmployee() {
            when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.update(99L, FIRST_NAME, LAST_NAME, EMAIL, null))
                    .isInstanceOf(EmployeeNotFoundException.class);
        }

        @Test
        void should_throwDuplicateEmployeeEmailException_when_updateWithExistingEmail() {
            final var existing = new Employee(1L, FIRST_NAME, LAST_NAME, EMAIL);
            when(employeeRepository.findById(1L)).thenReturn(Optional.of(existing));
            when(employeeRepository.existsByEmailAndIdNot("other@example.com", 1L)).thenReturn(true);

            assertThatThrownBy(() -> service.update(1L, FIRST_NAME, LAST_NAME, "other@example.com", null))
                    .isInstanceOf(DuplicateEmployeeEmailException.class);
        }
    }

    @Nested
    @DisplayName("Delete")
    class Delete {

        @Test
        void should_deleteEmployee_when_exists() {
            final var existing = new Employee(1L, FIRST_NAME, LAST_NAME, EMAIL);
            when(employeeRepository.findById(1L)).thenReturn(Optional.of(existing));
            when(timesheetEntryRepository.existsByEmployeeId(1L)).thenReturn(false);

            service.delete(1L);

            verify(employeeRepository).deleteById(1L);
        }

        @Test
        void should_throwEmployeeNotFoundException_when_deleteNonExistentEmployee() {
            when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.delete(99L))
                    .isInstanceOf(EmployeeNotFoundException.class);
        }

        @Test
        void should_throwException_when_deletingEmployeeWithTimesheetEntries() {
            final var existing = new Employee(1L, FIRST_NAME, LAST_NAME, EMAIL);
            when(employeeRepository.findById(1L)).thenReturn(Optional.of(existing));
            when(timesheetEntryRepository.existsByEmployeeId(1L)).thenReturn(true);

            assertThatThrownBy(() -> service.delete(1L))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("Cannot delete employee");

            verify(employeeRepository, never()).deleteById(any());
        }
    }

    @Nested
    @DisplayName("Find")
    class Find {

        @Test
        void should_findEmployee_when_existsById() {
            final var existing = new Employee(1L, FIRST_NAME, LAST_NAME, EMAIL);
            when(employeeRepository.findById(1L)).thenReturn(Optional.of(existing));

            final var result = service.findById(1L);

            assertThat(result).isEqualTo(existing);
        }

        @Test
        void should_throwEmployeeNotFoundException_when_notFoundById() {
            when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.findById(99L))
                    .isInstanceOf(EmployeeNotFoundException.class);
        }

        @Test
        void should_returnAllEmployees_when_findAll() {
            final var emp1 = new Employee(1L, "John", "Doe", "john@example.com");
            final var emp2 = new Employee(2L, "Jane", "Smith", "jane@example.com");
            when(employeeRepository.findAll()).thenReturn(List.of(emp1, emp2));

            final var result = service.findAll();

            assertThat(result).hasSize(2);
        }
    }
}
