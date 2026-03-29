package com.example.timesheet.infrastructure.adapter.out.persistence;

import com.example.timesheet.domain.model.TimesheetEntry;
import com.example.timesheet.domain.port.out.TimesheetEntryRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class TimesheetEntryRepositoryAdapter implements TimesheetEntryRepository {

    private final SpringDataTimesheetEntryRepository springDataRepository;
    private final TimesheetEntryPersistenceMapper mapper;

    public TimesheetEntryRepositoryAdapter(SpringDataTimesheetEntryRepository springDataRepository,
                                           TimesheetEntryPersistenceMapper mapper) {
        this.springDataRepository = springDataRepository;
        this.mapper = mapper;
    }

    @Override
    public TimesheetEntry save(TimesheetEntry entry) {
        final var entity = mapper.toEntity(entry);
        final var savedEntity = springDataRepository.save(entity);
        return mapper.toDomain(savedEntity);
    }

    @Override
    public Optional<TimesheetEntry> findById(Long id) {
        return springDataRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<TimesheetEntry> findByEmployeeId(Long employeeId) {
        return mapper.toDomainList(springDataRepository.findByEmployeeId(employeeId));
    }

    @Override
    public List<TimesheetEntry> findByEmployeeIdAndDateBetween(Long employeeId, LocalDate from, LocalDate to) {
        return mapper.toDomainList(springDataRepository.findByEmployeeIdAndDateBetween(employeeId, from, to));
    }

    @Override
    public void deleteById(Long id) {
        springDataRepository.deleteById(id);
    }

    @Override
    public BigDecimal sumHoursByEmployeeIdAndDate(Long employeeId, LocalDate date) {
        return springDataRepository.sumHoursByEmployeeIdAndDate(employeeId, date);
    }

    @Override
    public boolean existsByEmployeeId(Long employeeId) {
        return springDataRepository.existsByEmployeeId(employeeId);
    }
}
