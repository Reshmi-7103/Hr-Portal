
package com.hrportal.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.hrportal.dto.CompanyHolidayRequest;
import com.hrportal.dto.CompanyHolidayResponse;
import com.hrportal.service.CompanyHolidayService;

import jakarta.validation.Valid;

/**
 * Provides HR endpoints for managing company holidays.
 *
 * HR users can create, view, update and deactivate
 * company holidays.
 */
@RestController
@RequestMapping("/api/hr/company-holidays")
public class HrCompanyHolidayController {

    private final CompanyHolidayService companyHolidayService;

    /**
     * Constructor-based dependency injection.
     */
    public HrCompanyHolidayController(
            CompanyHolidayService companyHolidayService) {

        this.companyHolidayService = companyHolidayService;
    }

    /**
     * Creates a new company holiday.
     */
    @PostMapping
    public ResponseEntity<CompanyHolidayResponse> createHoliday(
            @Valid @RequestBody CompanyHolidayRequest request) {

        CompanyHolidayResponse response =
                companyHolidayService.createHoliday(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    /**
     * Retrieves all company holidays.
     */
    @GetMapping
    public ResponseEntity<List<CompanyHolidayResponse>> getAllHolidays() {

        return ResponseEntity.ok(
                companyHolidayService.getAllHolidays()
        );
    }

    /**
     * Updates an existing company holiday.
     */
    @PutMapping("/{holidayId}")
    public ResponseEntity<CompanyHolidayResponse> updateHoliday(
            @PathVariable Long holidayId,
            @Valid @RequestBody CompanyHolidayRequest request) {

        return ResponseEntity.ok(
                companyHolidayService.updateHoliday(
                        holidayId,
                        request
                )
        );
    }

    /**
     * Deactivates a company holiday without permanently deleting it.
     */
    @PatchMapping("/{holidayId}/deactivate")
    public ResponseEntity<Void> deactivateHoliday(
            @PathVariable Long holidayId) {

        companyHolidayService.deactivateHoliday(holidayId);

        return ResponseEntity.noContent().build();
    }
}
