package com.example.timesheet.application.service;

import com.example.timesheet.domain.model.DailyHoursExceededException;
import com.example.timesheet.domain.model.Employee;
import com.example.timesheet.domain.model.EmployeeNotFoundException;
import com.example.timesheet.domain.model.TimesheetEntry;
import com.example.timesheet.domain.model.TimesheetEntryAlreadySubmittedException;
import com.example.timesheet.domain.model.TimesheetEntryNotFoundException;
import com.example.timesheet.domain.model.TimesheetEntryStatus;
import com.example.timesheet.domain.port.out.EmployeeRepository;
import com.example.timesheet.domain.port.out.TimesheetEntryRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ManageTimesheetEntryServiceTest {

    private static final Long EMPLOYEE_ID = 1L;
    private static final String PROJECT_ID = "PRJ-001";
    private static final LocalDate DATE = LocalDate.of(2026, 3, 15);
    private static final BigDecimal HOURS = new BigDecimal("8.00");
    private static final String DESCRIPTION = "Worked on feature X";

    @Mock
    private TimesheetEntryRepository repository;

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private ManageTimesheetEntryService service;

    @Nested
    @DisplayName("Create")
    class Create {

        @Test
        void should_createEntry_when_validInputAndDailyLimitNotExceeded() {
            when(employeeRepository.findById(EMPLOYEE_ID))
                    .thenReturn(Optional.of(new Employee(EMPLOYEE_ID, "John", "Doe", "john@example.com")));
            when(repository.sumHoursByEmployeeIdAndDate(EMPLOYEE_ID, DATE)).thenReturn(BigDecimal.ZERO);
            when(repository.save(any(TimesheetEntry.class))).thenAnswer(invocation -> {
                final var entry = invocation.getArgument(0, TimesheetEntry.class);
                entry.setId(1L);
                return entry;
            });

            final var result = service.create(EMPLOYEE_ID, PROJECT_ID, DATE, HOURS, DESCRIPTION);

            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getEmployeeId()).isEqualTo(EMPLOYEE_ID);
            assertThat(result.getStatus()).isEqualTo(TimesheetEntryStatus.DRAFT);
            verify(repository).save(any(TimesheetEntry.class));
        }

        @Test
        void should_throwDailyHoursExceeded_when_totalExceeds24() {
            when(employeeRepository.findById(EMPLOYEE_ID))
                    .thenReturn(Optional.of(new Employee(EMPLOYEE_ID, "John", "Doe", "john@example.com")));
            when(repository.sumHoursByEmployeeIdAndDate(EMPLOYEE_ID, DATE)).thenReturn(new BigDecimal("20"));

            assertThatThrownBy(() -> service.create(EMPLOYEE_ID, PROJECT_ID, DATE, HOURS, DESCRIPTION))
                    .isInstanceOf(DailyHoursExceededException.class);

            verify(repository, never()).save(any());
        }

        @Test
        void should_throwEmployeeNotFoundException_when_creatingEntryForNonExistentEmployee() {
            when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.create(99L, PROJECT_ID, DATE, HOURS, DESCRIPTION))
                    .isInstanceOf(EmployeeNotFoundException.class);

            verify(repository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Update")
    class Update {

        @Test
        void should_updateEntry_when_entryExistsAndIsDraft() {
            final var entry = createDraftEntry(1L);
            when(repository.findById(1L)).thenReturn(Optional.of(entry));
            when(repository.save(any(TimesheetEntry.class))).thenAnswer(i -> i.getArgument(0));

            final var newHours = new BigDecimal("4.00");
            final var result = service.update(1L, newHours, "Updated desc");

            assertThat(result.getHours()).isEqualByComparingTo(newHours);
            assertThat(result.getDescription()).isEqualTo("Updated desc");
        }

        @Test
        void should_throwNotFound_when_updatingNonExistentEntry() {
            when(repository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.update(99L, HOURS, DESCRIPTION))
                    .isInstanceOf(TimesheetEntryNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("Submit")
    class Submit {

        @Test
        void should_submitEntry_when_entryExistsAndIsDraft() {
            final var entry = createDraftEntry(1L);
            when(repository.findById(1L)).thenReturn(Optional.of(entry));
            when(repository.save(any(TimesheetEntry.class))).thenAnswer(i -> i.getArgument(0));

            service.submit(1L);

            assertThat(entry.getStatus()).isEqualTo(TimesheetEntryStatus.SUBMITTED);
            verify(repository).save(entry);
        }
    }

    @Nested
    @DisplayName("Delete")
    class Delete {

        @Test
        void should_deleteEntry_when_entryExistsAndIsDraft() {
            final var entry = createDraftEntry(1L);
            when(repository.findById(1L)).thenReturn(Optional.of(entry));

            service.delete(1L);

            verify(repository).deleteById(1L);
        }

        @Test
        void should_throwException_when_deletingSubmittedEntry() {
            final var entry = createSubmittedEntry(1L);
            when(repository.findById(1L)).thenReturn(Optional.of(entry));

            assertThatThrownBy(() -> service.delete(1L))
                    .isInstanceOf(TimesheetEntryAlreadySubmittedException.class);

            verify(repository, never()).deleteById(any());
        }

        @Test
        void should_throwNotFound_when_deletingNonExistentEntry() {
            when(repository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.delete(99L))
                    .isInstanceOf(TimesheetEntryNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("Find")
    class Find {

        @Test
        void should_findById_when_entryExists() {
            final var entry = createDraftEntry(1L);
            when(repository.findById(1L)).thenReturn(Optional.of(entry));

            final var result = service.findById(1L);

            assertThat(result).isEqualTo(entry);
        }

        @Test
        void should_throwNotFound_when_entryDoesNotExist() {
            when(repository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.findById(99L))
                    .isInstanceOf(TimesheetEntryNotFoundException.class);
        }
    }

    // --- Test helpers ---

    private static TimesheetEntry createDraftEntry(Long id) {
        return new TimesheetEntry(id, EMPLOYEE_ID, PROJECT_ID, DATE, HOURS, DESCRIPTION, TimesheetEntryStatus.DRAFT);
    }

    private static TimesheetEntry createSubmittedEntry(Long id) {
        return new TimesheetEntry(id, EMPLOYEE_ID, PROJECT_ID, DATE, HOURS, DESCRIPTION, TimesheetEntryStatus.SUBMITTED);
    }
}
