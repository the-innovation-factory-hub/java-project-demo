package com.example.timesheet.infrastructure.adapter.in.rest;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TimesheetEntryResponseDto(
        Long id,
        Long employeeId,
        String projectId,
        LocalDate date,
        BigDecimal hours,
        String description,
        String status
) {}
