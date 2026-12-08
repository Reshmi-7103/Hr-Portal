
package com.hrportal.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.hrportal.repository.CompanyHolidayRepository;

/**
 * Calculates the number of working leave days by excluding weekends
 * and active company holidays.
 */
@Service
public class LeaveDayCalculator {

    private final CompanyHolidayRepository companyHolidayRepository;

    public LeaveDayCalculator(
            CompanyHolidayRepository companyHolidayRepository) {
        this.companyHolidayRepository = companyHolidayRepository;
    }

    /**
     * Calculates working days between two dates, including both dates.
     */
    public int calculateLeaveDays(LocalDate startDate, LocalDate endDate) {

        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException(
                    "Start date and end date are required.");
        }

        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date.");
        }

        Set<LocalDate> holidays = companyHolidayRepository
                .findByActiveTrueAndHolidayDateBetween(startDate, endDate)
                .stream()
                .map(holiday -> holiday.getHolidayDate())
                .collect(Collectors.toSet());

        int workingDays = 0;

        LocalDate currentDate = startDate;

        while (!currentDate.isAfter(endDate)) {

            DayOfWeek day = currentDate.getDayOfWeek();

            boolean isWeekend = day == DayOfWeek.SATURDAY
                    || day == DayOfWeek.SUNDAY;

            boolean isHoliday = holidays.contains(currentDate);

            if (!isWeekend && !isHoliday) {
                workingDays++;
            }

            currentDate = currentDate.plusDays(1);
        }

        return workingDays;
    }
}
