package com.example.timesheet.infrastructure.adapter.in.rest;

import com.example.timesheet.domain.model.TimesheetEntry;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TimesheetEntryRestMapper {

    @Mapping(target = "status", expression = "java(domain.getStatus().name())")
    TimesheetEntryResponseDto toResponseDto(TimesheetEntry domain);

    List<TimesheetEntryResponseDto> toResponseDtoList(List<TimesheetEntry> domains);
}
