package com.example.timesheet.infrastructure.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface SpringDataTimesheetEntryRepository extends JpaRepository<TimesheetEntryEntity, Long> {

    List<TimesheetEntryEntity> findByEmployeeId(Long employeeId);

    List<TimesheetEntryEntity> findByEmployeeIdAndDateBetween(Long employeeId, LocalDate from, LocalDate to);

    @Query("SELECT COALESCE(SUM(e.hours), 0) FROM TimesheetEntryEntity e WHERE e.employeeId = :employeeId AND e.date = :date")
    BigDecimal sumHoursByEmployeeIdAndDate(@Param("employeeId") Long employeeId, @Param("date") LocalDate date);

    boolean existsByEmployeeId(Long employeeId);
}
