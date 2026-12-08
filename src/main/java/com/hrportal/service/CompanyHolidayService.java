package com.hrportal.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hrportal.dto.CompanyHolidayRequest;
import com.hrportal.dto.CompanyHolidayResponse;
import com.hrportal.entity.CompanyHoliday;
import com.hrportal.repository.CompanyHolidayRepository;

/**
 * Handles company holiday management.
 *
 * Responsibilities:
 * 1. Add company holidays.
 * 2. Retrieve company holidays.
 * 3. Update holiday details.
 * 4. Deactivate holidays.
 * 5. Prevent duplicate holiday dates, including inactive records.
 */
@Service
public class CompanyHolidayService {

    private final CompanyHolidayRepository companyHolidayRepository;

    /**
     * Constructor-based dependency injection.
     */
    public CompanyHolidayService(
            CompanyHolidayRepository companyHolidayRepository) {

        this.companyHolidayRepository = companyHolidayRepository;
    }

    /**
     * Creates a new company holiday.
     */
    @Transactional
    public CompanyHolidayResponse createHoliday(
            CompanyHolidayRequest request) {

        if (request == null || request.getHolidayDate() == null) {
            throw new IllegalArgumentException(
                    "Holiday details and date are required."
            );
        }

        /*
         * The database has a unique constraint on holiday_date.
         * Therefore, even an inactive holiday date cannot be reused.
         */
        if (companyHolidayRepository.existsByHolidayDate(
                request.getHolidayDate())) {

            throw new IllegalArgumentException(
                    "A holiday record already exists on this date. "
                    + "Update the existing holiday record instead."
            );
        }

        CompanyHoliday holiday = new CompanyHoliday();

        holiday.setHolidayName(request.getHolidayName().trim());
        holiday.setHolidayDate(request.getHolidayDate());
        holiday.setDescription(request.getDescription());
        holiday.setActive(true);

        CompanyHoliday savedHoliday =
                companyHolidayRepository.save(holiday);

        return mapToResponse(savedHoliday);
    }

    /**
     * Retrieves all company holidays, including inactive records.
     */
    @Transactional(readOnly = true)
    public List<CompanyHolidayResponse> getAllHolidays() {

        return companyHolidayRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Updates an existing company holiday.
     */
    @Transactional
    public CompanyHolidayResponse updateHoliday(
            Long holidayId,
            CompanyHolidayRequest request) {

        if (request == null || request.getHolidayDate() == null) {
            throw new IllegalArgumentException(
                    "Holiday details and date are required."
            );
        }

        CompanyHoliday holiday = companyHolidayRepository
                .findById(holidayId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Company holiday not found."
                ));

        /*
         * Prevents a date conflict with every other holiday record,
         * whether that record is active or inactive.
         */
        if (companyHolidayRepository.existsByHolidayDateAndIdNot(
                request.getHolidayDate(),
                holidayId)) {

            throw new IllegalArgumentException(
                    "Another holiday record already exists on this date."
            );
        }

        holiday.setHolidayName(request.getHolidayName().trim());
        holiday.setHolidayDate(request.getHolidayDate());
        holiday.setDescription(request.getDescription());

        CompanyHoliday updatedHoliday =
                companyHolidayRepository.save(holiday);

        return mapToResponse(updatedHoliday);
    }

    /**
     * Deactivates a company holiday without deleting its record.
     */
    @Transactional
    public void deactivateHoliday(Long holidayId) {

        CompanyHoliday holiday = companyHolidayRepository
                .findById(holidayId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Company holiday not found."
                ));

        if (!Boolean.TRUE.equals(holiday.getActive())) {
            throw new IllegalArgumentException(
                    "Company holiday is already inactive."
            );
        }

        holiday.setActive(false);

        companyHolidayRepository.save(holiday);
    }

    /**
     * Converts a CompanyHoliday entity into its response DTO.
     */
    private CompanyHolidayResponse mapToResponse(
            CompanyHoliday holiday) {

        return new CompanyHolidayResponse(
                holiday.getId(),
                holiday.getHolidayName(),
                holiday.getHolidayDate(),
                holiday.getDescription(),
                holiday.getActive(),
                holiday.getCreatedAt()
        );
    }
}