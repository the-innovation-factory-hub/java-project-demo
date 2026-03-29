package com.example.timesheet.infrastructure.adapter.out.persistence;

import com.example.timesheet.domain.model.TimesheetEntry;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public abstract class TimesheetEntryPersistenceMapper {

    public abstract TimesheetEntryEntity toEntity(TimesheetEntry domain);

    public TimesheetEntry toDomain(TimesheetEntryEntity entity) {
        if (entity == null) {
            return null;
        }
        return new TimesheetEntry(
                entity.getId(),
                entity.getEmployeeId(),
                entity.getProjectId(),
                entity.getDate(),
                entity.getHours(),
                entity.getDescription(),
                entity.getStatus()
        );
    }

    public abstract List<TimesheetEntry> toDomainList(List<TimesheetEntryEntity> entities);
}
