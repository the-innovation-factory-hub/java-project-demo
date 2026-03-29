package com.example.timesheet.infrastructure.adapter.in.rest;

import java.time.LocalDateTime;

public record ErrorResponseDto(
        int status,
        String message,
        LocalDateTime timestamp
) {}
