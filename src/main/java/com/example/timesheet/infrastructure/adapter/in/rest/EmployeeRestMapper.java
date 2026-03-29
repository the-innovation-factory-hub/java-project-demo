package com.example.timesheet.infrastructure.adapter.in.rest;

import com.example.timesheet.domain.model.Employee;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface EmployeeRestMapper {

    EmployeeResponseDto toResponseDto(Employee domain);

    List<EmployeeResponseDto> toResponseDtoList(List<Employee> domains);
}
