package com.hrportal.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hrportal.entity.CompanyHoliday;

/**
 * Repository for managing company holidays.
 */
@Repository
public interface CompanyHolidayRepository
        extends JpaRepository<CompanyHoliday, Long> {

    /**
     * Retrieves active holidays within a date range.
     */
    List<CompanyHoliday> findByActiveTrueAndHolidayDateBetween(
            LocalDate startDate,
            LocalDate endDate);

    /**
     * Checks whether any holiday record exists on a date,
     * including inactive holiday records.
     */
    boolean existsByHolidayDate(LocalDate holidayDate);

    /**
     * Checks whether another holiday record exists on a date,
     * excluding the current holiday record.
     */
    boolean existsByHolidayDateAndIdNot(
            LocalDate holidayDate,
            Long id);
}