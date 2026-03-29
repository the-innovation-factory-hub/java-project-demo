package com.example.timesheet.infrastructure.adapter.out.persistence;

import com.example.timesheet.domain.model.Employee;
import com.example.timesheet.domain.port.out.EmployeeRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class EmployeeRepositoryAdapter implements EmployeeRepository {

    private final SpringDataEmployeeRepository springDataRepository;
    private final EmployeePersistenceMapper mapper;

    public EmployeeRepositoryAdapter(SpringDataEmployeeRepository springDataRepository,
                                     EmployeePersistenceMapper mapper) {
        this.springDataRepository = springDataRepository;
        this.mapper = mapper;
    }

    @Override
    public Employee save(Employee employee) {
        final var entity = mapper.toEntity(employee);
        final var savedEntity = springDataRepository.save(entity);
        return mapper.toDomain(savedEntity);
    }

    @Override
    public Optional<Employee> findById(Long id) {
        return springDataRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Employee> findByEmail(String email) {
        return springDataRepository.findByEmail(email).map(mapper::toDomain);
    }

    @Override
    public List<Employee> findAll() {
        return mapper.toDomainList(springDataRepository.findAll());
    }

    @Override
    public void deleteById(Long id) {
        springDataRepository.deleteById(id);
    }

    @Override
    public boolean existsByEmail(String email) {
        return springDataRepository.existsByEmail(email);
    }

    @Override
    public boolean existsByEmailAndIdNot(String email, Long id) {
        return springDataRepository.existsByEmailAndIdNot(email, id);
    }
}
