package com.example.timesheet.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EmployeeTest {

    private static final String FIRST_NAME = "John";
    private static final String LAST_NAME = "Doe";
    private static final String EMAIL = "john.doe@example.com";

    @Nested
    @DisplayName("Creation")
    class Creation {

        @Test
        void should_createEmployee_when_allFieldsValid() {
            final var employee = new Employee(FIRST_NAME, LAST_NAME, EMAIL);

            assertThat(employee.getId()).isNull();
            assertThat(employee.getFirstName()).isEqualTo(FIRST_NAME);
            assertThat(employee.getLastName()).isEqualTo(LAST_NAME);
            assertThat(employee.getEmail()).isEqualTo("john.doe@example.com");
        }

        @Test
        void should_normalizeEmailToLowercase() {
            final var employee = new Employee(FIRST_NAME, LAST_NAME, "John.Doe@EXAMPLE.com");

            assertThat(employee.getEmail()).isEqualTo("john.doe@example.com");
        }

        @Test
        void should_throwInvalidEmployeeException_when_firstNameBlank() {
            assertThatThrownBy(() -> new Employee("", LAST_NAME, EMAIL))
                    .isInstanceOf(InvalidEmployeeException.class)
                    .hasMessageContaining("First name");
        }

        @Test
        void should_throwInvalidEmployeeException_when_lastNameBlank() {
            assertThatThrownBy(() -> new Employee(FIRST_NAME, "", EMAIL))
                    .isInstanceOf(InvalidEmployeeException.class)
                    .hasMessageContaining("Last name");
        }

        @Test
        void should_throwInvalidEmployeeException_when_emailBlank() {
            assertThatThrownBy(() -> new Employee(FIRST_NAME, LAST_NAME, ""))
                    .isInstanceOf(InvalidEmployeeException.class)
                    .hasMessageContaining("Email");
        }

        @Test
        void should_throwInvalidEmployeeException_when_emailInvalidFormat() {
            assertThatThrownBy(() -> new Employee(FIRST_NAME, LAST_NAME, "not-an-email"))
                    .isInstanceOf(InvalidEmployeeException.class)
                    .hasMessageContaining("Email format");
        }

        @Test
        void should_setId_when_assigned() {
            final var employee = new Employee(FIRST_NAME, LAST_NAME, EMAIL);
            employee.setId(42L);

            assertThat(employee.getId()).isEqualTo(42L);
        }
    }

    @Nested
    @DisplayName("Update")
    class Update {

        @Test
        void should_updateEmployee_when_validFields() {
            final var employee = new Employee(1L, FIRST_NAME, LAST_NAME, EMAIL);

            employee.update("Jane", "Smith", "jane.smith@example.com");

            assertThat(employee.getFirstName()).isEqualTo("Jane");
            assertThat(employee.getLastName()).isEqualTo("Smith");
            assertThat(employee.getEmail()).isEqualTo("jane.smith@example.com");
        }

        @Test
        void should_throwException_when_updateWithInvalidEmail() {
            final var employee = new Employee(1L, FIRST_NAME, LAST_NAME, EMAIL);

            assertThatThrownBy(() -> employee.update("Jane", "Smith", "invalid"))
                    .isInstanceOf(InvalidEmployeeException.class);
        }
    }
}
