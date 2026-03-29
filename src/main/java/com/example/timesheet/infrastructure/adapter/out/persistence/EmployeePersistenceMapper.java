package com.example.timesheet.infrastructure.adapter.out.persistence;

import com.example.timesheet.domain.model.Employee;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public abstract class EmployeePersistenceMapper {

    public abstract EmployeeEntity toEntity(Employee domain);

    public Employee toDomain(EmployeeEntity entity) {
        if (entity == null) {
            return null;
        }
        return new Employee(
                entity.getId(),
                entity.getFirstName(),
                entity.getLastName(),
                entity.getEmail(),
                entity.getPhoneNumber()
        );
    }

    public abstract List<Employee> toDomainList(List<EmployeeEntity> entities);
}
