package com.example.timesheet.infrastructure.adapter.out.persistence;

import com.example.timesheet.domain.model.TimesheetEntry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@Import({TimesheetEntryRepositoryAdapter.class, TimesheetEntryPersistenceMapperImpl.class})
class TimesheetEntryRepositoryAdapterTest {

    @Autowired
    private TimesheetEntryRepositoryAdapter adapter;

    @Autowired
    private SpringDataTimesheetEntryRepository springDataRepository;

    private static final Long EMPLOYEE_ID = 1L;
    private static final Long EMPLOYEE_ID_2 = 2L;
    private static final String PROJECT_ID = "PRJ-001";
    private static final LocalDate DATE = LocalDate.of(2026, 3, 15);

    @BeforeEach
    void setUp() {
        springDataRepository.deleteAll();
    }

    @Test
    @DisplayName("should_saveAndRetrieveEntry")
    void should_saveAndRetrieveEntry() {
        final var entry = new TimesheetEntry(EMPLOYEE_ID, PROJECT_ID, DATE, new BigDecimal("8.00"), "Work done");

        final var saved = adapter.save(entry);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getEmployeeId()).isEqualTo(EMPLOYEE_ID);

        final var found = adapter.findById(saved.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getDescription()).isEqualTo("Work done");
    }

    @Test
    @DisplayName("should_findByEmployeeId")
    void should_findByEmployeeId() {
        adapter.save(new TimesheetEntry(EMPLOYEE_ID, PROJECT_ID, DATE, new BigDecimal("4.00"), "Task A"));
        adapter.save(new TimesheetEntry(EMPLOYEE_ID, PROJECT_ID, DATE, new BigDecimal("2.00"), "Task B"));
        adapter.save(new TimesheetEntry(EMPLOYEE_ID_2, PROJECT_ID, DATE, new BigDecimal("3.00"), "Task C"));

        final var results = adapter.findByEmployeeId(EMPLOYEE_ID);

        assertThat(results).hasSize(2);
    }

    @Test
    @DisplayName("should_findByEmployeeIdAndDateBetween")
    void should_findByEmployeeIdAndDateBetween() {
        adapter.save(new TimesheetEntry(EMPLOYEE_ID, PROJECT_ID, DATE, new BigDecimal("4.00"), "Task A"));
        adapter.save(new TimesheetEntry(EMPLOYEE_ID, PROJECT_ID, DATE.plusDays(5), new BigDecimal("3.00"), "Task B"));
        adapter.save(new TimesheetEntry(EMPLOYEE_ID, PROJECT_ID, DATE.plusDays(30), new BigDecimal("2.00"), "Task C"));

        final var results = adapter.findByEmployeeIdAndDateBetween(EMPLOYEE_ID, DATE, DATE.plusDays(10));

        assertThat(results).hasSize(2);
    }

    @Test
    @DisplayName("should_sumHoursByEmployeeIdAndDate")
    void should_sumHoursByEmployeeIdAndDate() {
        adapter.save(new TimesheetEntry(EMPLOYEE_ID, PROJECT_ID, DATE, new BigDecimal("4.00"), "Task A"));
        adapter.save(new TimesheetEntry(EMPLOYEE_ID, "PRJ-002", DATE, new BigDecimal("3.50"), "Task B"));

        final var sum = adapter.sumHoursByEmployeeIdAndDate(EMPLOYEE_ID, DATE);

        assertThat(sum).isEqualByComparingTo(new BigDecimal("7.50"));
    }

    @Test
    @DisplayName("should_deleteById")
    void should_deleteById() {
        final var saved = adapter.save(new TimesheetEntry(EMPLOYEE_ID, PROJECT_ID, DATE, new BigDecimal("4.00"), "Task A"));

        adapter.deleteById(saved.getId());

        assertThat(adapter.findById(saved.getId())).isEmpty();
    }

    @Test
    @DisplayName("should_existsByEmployeeId")
    void should_existsByEmployeeId() {
        adapter.save(new TimesheetEntry(EMPLOYEE_ID, PROJECT_ID, DATE, new BigDecimal("4.00"), "Task A"));

        assertThat(adapter.existsByEmployeeId(EMPLOYEE_ID)).isTrue();
        assertThat(adapter.existsByEmployeeId(999L)).isFalse();
    }
}
