package com.example.timesheet.infrastructure.adapter.in.rest;

import com.example.timesheet.domain.model.TimesheetEntry;
import com.example.timesheet.domain.model.TimesheetEntryAlreadySubmittedException;
import com.example.timesheet.domain.model.TimesheetEntryNotFoundException;
import com.example.timesheet.domain.model.TimesheetEntryStatus;
import com.example.timesheet.domain.port.in.ManageTimesheetEntry;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TimesheetEntryController.class)
@Import(TimesheetEntryRestMapperImpl.class)
class TimesheetEntryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ManageTimesheetEntry manageTimesheetEntry;

    private static final String BASE_URL = "/api/timesheet-entries";
    private static final String EMPLOYEE_ID = "EMP-001";
    private static final String PROJECT_ID = "PRJ-001";
    private static final LocalDate DATE = LocalDate.of(2026, 3, 15);

    @Test
    @DisplayName("should_createEntry_when_validRequest → 201")
    void should_createEntry_when_validRequest() throws Exception {
        final var entry = new TimesheetEntry(1L, EMPLOYEE_ID, PROJECT_ID, DATE,
                new BigDecimal("8.00"), "Work done", TimesheetEntryStatus.DRAFT);
        when(manageTimesheetEntry.create(any(), any(), any(), any(), any())).thenReturn(entry);

        final var dto = new CreateTimesheetEntryDto(EMPLOYEE_ID, PROJECT_ID, DATE, new BigDecimal("8.00"), "Work done");

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.employeeId").value(EMPLOYEE_ID))
                .andExpect(jsonPath("$.status").value("DRAFT"));
    }

    @Test
    @DisplayName("should_return400_when_invalidRequest")
    void should_return400_when_invalidRequest() throws Exception {
        final var invalidDto = new CreateTimesheetEntryDto("", "", null, null, "");

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("should_findById_when_entryExists → 200")
    void should_findById_when_entryExists() throws Exception {
        final var entry = new TimesheetEntry(1L, EMPLOYEE_ID, PROJECT_ID, DATE,
                new BigDecimal("8.00"), "Work done", TimesheetEntryStatus.DRAFT);
        when(manageTimesheetEntry.findById(1L)).thenReturn(entry);

        mockMvc.perform(get(BASE_URL + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.description").value("Work done"));
    }

    @Test
    @DisplayName("should_return404_when_entryNotFound")
    void should_return404_when_entryNotFound() throws Exception {
        when(manageTimesheetEntry.findById(99L)).thenThrow(new TimesheetEntryNotFoundException(99L));

        mockMvc.perform(get(BASE_URL + "/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("should_submitEntry → 200")
    void should_submitEntry() throws Exception {
        doNothing().when(manageTimesheetEntry).submit(1L);

        mockMvc.perform(post(BASE_URL + "/1/submit"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("should_return409_when_submittingAlreadySubmitted")
    void should_return409_when_submittingAlreadySubmitted() throws Exception {
        doThrow(new TimesheetEntryAlreadySubmittedException(1L)).when(manageTimesheetEntry).submit(1L);

        mockMvc.perform(post(BASE_URL + "/1/submit"))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("should_deleteEntry → 204")
    void should_deleteEntry() throws Exception {
        doNothing().when(manageTimesheetEntry).delete(1L);

        mockMvc.perform(delete(BASE_URL + "/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("should_findByEmployeeId → 200")
    void should_findByEmployeeId() throws Exception {
        final var entry = new TimesheetEntry(1L, EMPLOYEE_ID, PROJECT_ID, DATE,
                new BigDecimal("4.00"), "Task A", TimesheetEntryStatus.DRAFT);
        when(manageTimesheetEntry.findByEmployeeId(EMPLOYEE_ID)).thenReturn(List.of(entry));

        mockMvc.perform(get(BASE_URL).param("employeeId", EMPLOYEE_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].employeeId").value(EMPLOYEE_ID));
    }
}
