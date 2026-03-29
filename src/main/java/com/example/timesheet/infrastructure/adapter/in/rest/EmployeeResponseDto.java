package com.example.timesheet.infrastructure.adapter.in.rest;

public record EmployeeResponseDto(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phoneNumber
) {}
