package com.example.timesheet.infrastructure.adapter.in.rest;

import com.example.timesheet.domain.port.in.ManageEmployee;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final ManageEmployee manageEmployee;
    private final EmployeeRestMapper mapper;

    public EmployeeController(ManageEmployee manageEmployee, EmployeeRestMapper mapper) {
        this.manageEmployee = manageEmployee;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<EmployeeResponseDto> create(@Valid @RequestBody CreateEmployeeDto dto) {
        final var employee = manageEmployee.create(dto.firstName(), dto.lastName(), dto.email(), dto.phoneNumber());
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponseDto(employee));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EmployeeResponseDto> update(@PathVariable Long id,
                                                      @Valid @RequestBody UpdateEmployeeDto dto) {
        final var employee = manageEmployee.update(id, dto.firstName(), dto.lastName(), dto.email(), dto.phoneNumber());
        return ResponseEntity.ok(mapper.toResponseDto(employee));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmployeeResponseDto> findById(@PathVariable Long id) {
        final var employee = manageEmployee.findById(id);
        return ResponseEntity.ok(mapper.toResponseDto(employee));
    }

    @GetMapping
    public ResponseEntity<List<EmployeeResponseDto>> findAll() {
        final var employees = manageEmployee.findAll();
        return ResponseEntity.ok(mapper.toResponseDtoList(employees));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        manageEmployee.delete(id);
        return ResponseEntity.noContent().build();
    }
}
