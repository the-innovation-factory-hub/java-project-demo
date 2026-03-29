package com.example.timesheet.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TimesheetEntryTest {

    private static final String EMPLOYEE_ID = "EMP-001";
    private static final String PROJECT_ID = "PRJ-001";
    private static final LocalDate DATE = LocalDate.of(2026, 3, 15);
    private static final BigDecimal HOURS = new BigDecimal("8.00");
    private static final String DESCRIPTION = "Worked on feature X";

    @Nested
    @DisplayName("Creation")
    class Creation {

        @Test
        void should_createEntry_when_validInput() {
            final var entry = new TimesheetEntry(EMPLOYEE_ID, PROJECT_ID, DATE, HOURS, DESCRIPTION);

            assertThat(entry.getId()).isNull();
            assertThat(entry.getEmployeeId()).isEqualTo(EMPLOYEE_ID);
            assertThat(entry.getProjectId()).isEqualTo(PROJECT_ID);
            assertThat(entry.getDate()).isEqualTo(DATE);
            assertThat(entry.getHours()).isEqualByComparingTo(HOURS);
            assertThat(entry.getDescription()).isEqualTo(DESCRIPTION);
            assertThat(entry.getStatus()).isEqualTo(TimesheetEntryStatus.DRAFT);
        }

        @Test
        void should_throwException_when_hoursLessThanMinimum() {
            assertThatThrownBy(() -> new TimesheetEntry(EMPLOYEE_ID, PROJECT_ID, DATE, new BigDecimal("0.10"), DESCRIPTION))
                    .isInstanceOf(InvalidTimesheetEntryException.class)
                    .hasMessageContaining("at least 0.25");
        }

        @Test
        void should_throwException_when_hoursGreaterThanMaximum() {
            assertThatThrownBy(() -> new TimesheetEntry(EMPLOYEE_ID, PROJECT_ID, DATE, new BigDecimal("25"), DESCRIPTION))
                    .isInstanceOf(InvalidTimesheetEntryException.class)
                    .hasMessageContaining("must not exceed 24");
        }

        @Test
        void should_throwException_when_employeeIdBlank() {
            assertThatThrownBy(() -> new TimesheetEntry("", PROJECT_ID, DATE, HOURS, DESCRIPTION))
                    .isInstanceOf(InvalidTimesheetEntryException.class)
                    .hasMessageContaining("Employee ID");
        }

        @Test
        void should_throwException_when_descriptionBlank() {
            assertThatThrownBy(() -> new TimesheetEntry(EMPLOYEE_ID, PROJECT_ID, DATE, HOURS, ""))
                    .isInstanceOf(InvalidTimesheetEntryException.class)
                    .hasMessageContaining("Description");
        }
    }

    @Nested
    @DisplayName("Submit")
    class Submit {

        @Test
        void should_submitEntry_when_statusIsDraft() {
            final var entry = new TimesheetEntry(EMPLOYEE_ID, PROJECT_ID, DATE, HOURS, DESCRIPTION);

            entry.submit();

            assertThat(entry.getStatus()).isEqualTo(TimesheetEntryStatus.SUBMITTED);
        }

        @Test
        void should_throwException_when_submittingAlreadySubmittedEntry() {
            final var entry = new TimesheetEntry(EMPLOYEE_ID, PROJECT_ID, DATE, HOURS, DESCRIPTION);
            entry.submit();

            assertThatThrownBy(entry::submit)
                    .isInstanceOf(TimesheetEntryAlreadySubmittedException.class);
        }
    }

    @Nested
    @DisplayName("Update")
    class Update {

        @Test
        void should_updateEntry_when_statusIsDraft() {
            final var entry = new TimesheetEntry(EMPLOYEE_ID, PROJECT_ID, DATE, HOURS, DESCRIPTION);
            final var newHours = new BigDecimal("4.00");
            final var newDescription = "Updated description";

            entry.update(newHours, newDescription);

            assertThat(entry.getHours()).isEqualByComparingTo(newHours);
            assertThat(entry.getDescription()).isEqualTo(newDescription);
        }

        @Test
        void should_throwException_when_updatingSubmittedEntry() {
            final var entry = new TimesheetEntry(EMPLOYEE_ID, PROJECT_ID, DATE, HOURS, DESCRIPTION);
            entry.submit();

            assertThatThrownBy(() -> entry.update(new BigDecimal("4.00"), "New desc"))
                    .isInstanceOf(TimesheetEntryAlreadySubmittedException.class);
        }
    }
}
