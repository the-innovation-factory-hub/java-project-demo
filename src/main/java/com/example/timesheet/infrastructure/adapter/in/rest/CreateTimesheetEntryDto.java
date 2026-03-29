package com.example.timesheet.infrastructure.adapter.in.rest;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateTimesheetEntryDto(
        @NotBlank String employeeId,
        @NotBlank String projectId,
        @NotNull LocalDate date,
        @NotNull @DecimalMin("0.25") @DecimalMax("24") BigDecimal hours,
        @NotBlank @Size(max = 500) String description
) {}
