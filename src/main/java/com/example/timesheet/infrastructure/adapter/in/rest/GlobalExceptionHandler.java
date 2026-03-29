package com.example.timesheet.infrastructure.adapter.in.rest;

import com.example.timesheet.domain.model.DailyHoursExceededException;
import com.example.timesheet.domain.model.DuplicateEmployeeEmailException;
import com.example.timesheet.domain.model.EmployeeNotFoundException;
import com.example.timesheet.domain.model.InvalidEmployeeException;
import com.example.timesheet.domain.model.InvalidTimesheetEntryException;
import com.example.timesheet.domain.model.TimesheetEntryAlreadySubmittedException;
import com.example.timesheet.domain.model.TimesheetEntryNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(TimesheetEntryNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleNotFound(TimesheetEntryNotFoundException ex) {
        log.warn("Not found: {}", ex.getMessage());
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(EmployeeNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleEmployeeNotFound(EmployeeNotFoundException ex) {
        log.warn("Employee not found: {}", ex.getMessage());
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(InvalidEmployeeException.class)
    public ResponseEntity<ErrorResponseDto> handleInvalidEmployee(InvalidEmployeeException ex) {
        log.warn("Invalid employee: {}", ex.getMessage());
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(DuplicateEmployeeEmailException.class)
    public ResponseEntity<ErrorResponseDto> handleDuplicateEmail(DuplicateEmployeeEmailException ex) {
        log.warn("Duplicate email: {}", ex.getMessage());
        return buildResponse(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponseDto> handleIllegalState(IllegalStateException ex) {
        log.warn("Illegal state: {}", ex.getMessage());
        return buildResponse(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(InvalidTimesheetEntryException.class)
    public ResponseEntity<ErrorResponseDto> handleInvalid(InvalidTimesheetEntryException ex) {
        log.warn("Invalid entry: {}", ex.getMessage());
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(TimesheetEntryAlreadySubmittedException.class)
    public ResponseEntity<ErrorResponseDto> handleAlreadySubmitted(TimesheetEntryAlreadySubmittedException ex) {
        log.warn("Already submitted: {}", ex.getMessage());
        return buildResponse(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(DailyHoursExceededException.class)
    public ResponseEntity<ErrorResponseDto> handleDailyHoursExceeded(DailyHoursExceededException ex) {
        log.warn("Daily hours exceeded: {}", ex.getMessage());
        return buildResponse(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDto> handleValidation(MethodArgumentNotValidException ex) {
        final var message = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return buildResponse(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDto> handleGeneric(Exception ex) {
        log.error("Unexpected error", ex);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred");
    }

    private static ResponseEntity<ErrorResponseDto> buildResponse(HttpStatus status, String message) {
        final var body = new ErrorResponseDto(status.value(), message, LocalDateTime.now());
        return ResponseEntity.status(status).body(body);
    }
}
