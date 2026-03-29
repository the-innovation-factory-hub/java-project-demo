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
    private static final String PHONE = "+32470123456";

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
            final var employee = new Employee(FIRST_NAME, LAST_NAME, EMAIL, null);
            employee.setId(42L);

            assertThat(employee.getId()).isEqualTo(42L);
        }
    }

    @Nested
    @DisplayName("Phone Number")
    class PhoneNumber {

        @Test
        void should_createEmployee_when_phoneNumberNull() {
            final var employee = new Employee(FIRST_NAME, LAST_NAME, EMAIL, null);

            assertThat(employee.getPhoneNumber()).isNull();
        }

        @Test
        void should_createEmployee_when_phoneNumberValidE164() {
            final var employee = new Employee(FIRST_NAME, LAST_NAME, EMAIL, PHONE);

            assertThat(employee.getPhoneNumber()).isEqualTo(PHONE);
        }

        @Test
        void should_throwInvalidEmployeeException_when_phoneNumberMissingPlus() {
            assertThatThrownBy(() -> new Employee(FIRST_NAME, LAST_NAME, EMAIL, "32470123456"))
                    .isInstanceOf(InvalidEmployeeException.class)
                    .hasMessageContaining("E.164");
        }

        @Test
        void should_throwInvalidEmployeeException_when_phoneNumberTooShort() {
            assertThatThrownBy(() -> new Employee(FIRST_NAME, LAST_NAME, EMAIL, "+12345"))
                    .isInstanceOf(InvalidEmployeeException.class)
                    .hasMessageContaining("E.164");
        }

        @Test
        void should_throwInvalidEmployeeException_when_phoneNumberTooLong() {
            assertThatThrownBy(() -> new Employee(FIRST_NAME, LAST_NAME, EMAIL, "+1234567890123456"))
                    .isInstanceOf(InvalidEmployeeException.class)
                    .hasMessageContaining("E.164");
        }

        @Test
        void should_throwInvalidEmployeeException_when_phoneNumberContainsLetters() {
            assertThatThrownBy(() -> new Employee(FIRST_NAME, LAST_NAME, EMAIL, "+32abc123456"))
                    .isInstanceOf(InvalidEmployeeException.class)
                    .hasMessageContaining("E.164");
        }

        @Test
        void should_throwInvalidEmployeeException_when_phoneNumberBlank() {
            assertThatThrownBy(() -> new Employee(FIRST_NAME, LAST_NAME, EMAIL, "  "))
                    .isInstanceOf(InvalidEmployeeException.class)
                    .hasMessageContaining("E.164");
        }

        @Test
        void should_updateEmployee_when_phoneNumberValid() {
            final var employee = new Employee(1L, FIRST_NAME, LAST_NAME, EMAIL, null);

            employee.update("Jane", "Smith", "jane@example.com", "+33612345678");

            assertThat(employee.getPhoneNumber()).isEqualTo("+33612345678");
        }

        @Test
        void should_updateEmployee_when_phoneNumberSetToNull() {
            final var employee = new Employee(1L, FIRST_NAME, LAST_NAME, EMAIL, PHONE);

            employee.update("Jane", "Smith", "jane@example.com", null);

            assertThat(employee.getPhoneNumber()).isNull();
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
