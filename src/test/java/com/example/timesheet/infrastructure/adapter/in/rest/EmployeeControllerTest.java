package com.example.timesheet.infrastructure.adapter.in.rest;

import com.example.timesheet.domain.model.Employee;
import com.example.timesheet.domain.model.EmployeeNotFoundException;
import com.example.timesheet.domain.port.in.ManageEmployee;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EmployeeController.class)
@Import(EmployeeRestMapperImpl.class)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ManageEmployee manageEmployee;

    private static final String BASE_URL = "/api/employees";

    @Test
    @DisplayName("should_createEmployee_when_validInput -> 201")
    void should_createEmployee_when_validInput() throws Exception {
        final var employee = new Employee(1L, "John", "Doe", "john@example.com");
        when(manageEmployee.create(any(), any(), any(), any())).thenReturn(employee);

        final var dto = new CreateEmployeeDto("John", "Doe", "john@example.com", null);

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.email").value("john@example.com"));
    }

    @Test
    @DisplayName("should_createEmployee_when_validInputWithPhoneNumber -> 201")
    void should_createEmployee_when_validInputWithPhoneNumber() throws Exception {
        final var employee = new Employee(1L, "John", "Doe", "john@example.com", "+32470123456");
        when(manageEmployee.create(any(), any(), any(), any())).thenReturn(employee);

        final var dto = new CreateEmployeeDto("John", "Doe", "john@example.com", "+32470123456");

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.phoneNumber").value("+32470123456"));
    }

    @Test
    @DisplayName("should_createEmployee_when_phoneNumberOmitted -> 201")
    void should_createEmployee_when_phoneNumberOmitted() throws Exception {
        final var employee = new Employee(1L, "John", "Doe", "john@example.com");
        when(manageEmployee.create(any(), any(), any(), any())).thenReturn(employee);

        final var json = "{\"firstName\":\"John\",\"lastName\":\"Doe\",\"email\":\"john@example.com\"}";

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.phoneNumber").doesNotExist());
    }

    @Test
    @DisplayName("should_returnBadRequest_when_phoneNumberInvalidFormat -> 400")
    void should_returnBadRequest_when_phoneNumberInvalidFormat() throws Exception {
        final var dto = new CreateEmployeeDto("John", "Doe", "john@example.com", "not-a-phone");

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("should_returnBadRequest_when_invalidInput -> 400")
    void should_returnBadRequest_when_invalidInput() throws Exception {
        final var dto = new CreateEmployeeDto("", "", "not-an-email", null);

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("should_updateEmployee_when_validInput -> 200")
    void should_updateEmployee_when_validInput() throws Exception {
        final var employee = new Employee(1L, "Jane", "Smith", "jane@example.com");
        when(manageEmployee.update(eq(1L), any(), any(), any(), any())).thenReturn(employee);

        final var dto = new UpdateEmployeeDto("Jane", "Smith", "jane@example.com", null);

        mockMvc.perform(put(BASE_URL + "/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Jane"));
    }

    @Test
    @DisplayName("should_returnPhoneNumber_when_getEmployee -> 200")
    void should_returnPhoneNumber_when_getEmployee() throws Exception {
        final var employee = new Employee(1L, "John", "Doe", "john@example.com", "+32470123456");
        when(manageEmployee.findById(1L)).thenReturn(employee);

        mockMvc.perform(get(BASE_URL + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.phoneNumber").value("+32470123456"));
    }

    @Test
    @DisplayName("should_deleteEmployee_when_exists -> 204")
    void should_deleteEmployee_when_exists() throws Exception {
        doNothing().when(manageEmployee).delete(1L);

        mockMvc.perform(delete(BASE_URL + "/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("should_findEmployeeById_when_exists -> 200")
    void should_findEmployeeById_when_exists() throws Exception {
        final var employee = new Employee(1L, "John", "Doe", "john@example.com");
        when(manageEmployee.findById(1L)).thenReturn(employee);

        mockMvc.perform(get(BASE_URL + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("john@example.com"));
    }

    @Test
    @DisplayName("should_returnNotFound_when_employeeNotFound -> 404")
    void should_returnNotFound_when_employeeNotFound() throws Exception {
        when(manageEmployee.findById(99L)).thenThrow(new EmployeeNotFoundException(99L));

        mockMvc.perform(get(BASE_URL + "/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("should_findAllEmployees -> 200")
    void should_findAllEmployees() throws Exception {
        final var emp1 = new Employee(1L, "John", "Doe", "john@example.com");
        final var emp2 = new Employee(2L, "Jane", "Smith", "jane@example.com");
        when(manageEmployee.findAll()).thenReturn(List.of(emp1, emp2));

        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }
}
