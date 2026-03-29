package com.example.timesheet.infrastructure.adapter.out.persistence;

import com.example.timesheet.domain.model.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@Import({EmployeeRepositoryAdapter.class, EmployeePersistenceMapperImpl.class})
class EmployeeRepositoryAdapterTest {

    @Autowired
    private EmployeeRepositoryAdapter adapter;

    @Autowired
    private SpringDataEmployeeRepository springDataRepository;

    @BeforeEach
    void setUp() {
        springDataRepository.deleteAll();
    }

    @Test
    @DisplayName("should_saveAndRetrieveEmployee")
    void should_saveAndRetrieveEmployee() {
        final var employee = new Employee("John", "Doe", "john@example.com");

        final var saved = adapter.save(employee);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getFirstName()).isEqualTo("John");

        final var found = adapter.findById(saved.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getEmail()).isEqualTo("john@example.com");
    }

    @Test
    @DisplayName("should_findByEmail")
    void should_findByEmail() {
        adapter.save(new Employee("John", "Doe", "john@example.com"));

        final var found = adapter.findByEmail("john@example.com");

        assertThat(found).isPresent();
        assertThat(found.get().getFirstName()).isEqualTo("John");
    }

    @Test
    @DisplayName("should_returnTrue_when_existsByEmail")
    void should_returnTrue_when_existsByEmail() {
        adapter.save(new Employee("John", "Doe", "john@example.com"));

        assertThat(adapter.existsByEmail("john@example.com")).isTrue();
        assertThat(adapter.existsByEmail("other@example.com")).isFalse();
    }

    @Test
    @DisplayName("should_existsByEmailAndIdNot")
    void should_existsByEmailAndIdNot() {
        final var saved = adapter.save(new Employee("John", "Doe", "john@example.com"));

        assertThat(adapter.existsByEmailAndIdNot("john@example.com", 999L)).isTrue();
        assertThat(adapter.existsByEmailAndIdNot("john@example.com", saved.getId())).isFalse();
    }

    @Test
    @DisplayName("should_deleteEmployee")
    void should_deleteEmployee() {
        final var saved = adapter.save(new Employee("John", "Doe", "john@example.com"));

        adapter.deleteById(saved.getId());

        assertThat(adapter.findById(saved.getId())).isEmpty();
    }

    @Test
    @DisplayName("should_saveAndRetrieveEmployee_when_phoneNumberProvided")
    void should_saveAndRetrieveEmployee_when_phoneNumberProvided() {
        final var employee = new Employee("John", "Doe", "john@example.com", "+32470123456");

        final var saved = adapter.save(employee);
        final var found = adapter.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getPhoneNumber()).isEqualTo("+32470123456");
    }

    @Test
    @DisplayName("should_saveAndRetrieveEmployee_when_phoneNumberNull")
    void should_saveAndRetrieveEmployee_when_phoneNumberNull() {
        final var employee = new Employee("John", "Doe", "john2@example.com", null);

        final var saved = adapter.save(employee);
        final var found = adapter.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getPhoneNumber()).isNull();
    }

    @Test
    @DisplayName("should_findAllEmployees")
    void should_findAllEmployees() {
        adapter.save(new Employee("John", "Doe", "john@example.com"));
        adapter.save(new Employee("Jane", "Smith", "jane@example.com"));

        final var all = adapter.findAll();

        assertThat(all).hasSize(2);
    }
}
