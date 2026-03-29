package com.example.timesheet.infrastructure.adapter.in.rest;

import com.example.timesheet.domain.port.in.ManageTimesheetEntry;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/timesheet-entries")
public class TimesheetEntryController {

    private final ManageTimesheetEntry manageTimesheetEntry;
    private final TimesheetEntryRestMapper mapper;

    public TimesheetEntryController(ManageTimesheetEntry manageTimesheetEntry,
                                    TimesheetEntryRestMapper mapper) {
        this.manageTimesheetEntry = manageTimesheetEntry;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<TimesheetEntryResponseDto> create(@Valid @RequestBody CreateTimesheetEntryDto dto) {
        final var entry = manageTimesheetEntry.create(
                dto.employeeId(), dto.projectId(), dto.date(), dto.hours(), dto.description());
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponseDto(entry));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TimesheetEntryResponseDto> update(@PathVariable Long id,
                                                            @Valid @RequestBody UpdateTimesheetEntryDto dto) {
        final var entry = manageTimesheetEntry.update(id, dto.hours(), dto.description());
        return ResponseEntity.ok(mapper.toResponseDto(entry));
    }

    @PostMapping("/{id}/submit")
    public ResponseEntity<Void> submit(@PathVariable Long id) {
        manageTimesheetEntry.submit(id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        manageTimesheetEntry.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<TimesheetEntryResponseDto> findById(@PathVariable Long id) {
        final var entry = manageTimesheetEntry.findById(id);
        return ResponseEntity.ok(mapper.toResponseDto(entry));
    }

    @GetMapping
    public ResponseEntity<List<TimesheetEntryResponseDto>> find(
            @RequestParam String employeeId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {

        final List<TimesheetEntryResponseDto> results;
        if (from != null && to != null) {
            results = mapper.toResponseDtoList(
                    manageTimesheetEntry.findByEmployeeIdAndDateBetween(employeeId, from, to));
        } else {
            results = mapper.toResponseDtoList(
                    manageTimesheetEntry.findByEmployeeId(employeeId));
        }
        return ResponseEntity.ok(results);
    }
}
