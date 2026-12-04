
package com.hrportal.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.hrportal.dto.OfficeLocationRequest;
import com.hrportal.dto.OfficeLocationResponse;
import com.hrportal.service.OfficeLocationService;

import jakarta.validation.Valid;

/**
 * Provides APIs for configuring and viewing the company's office location.
 * SecurityConfig protects /api/admin/** for SUPER_ADMIN only.
 */
@RestController
@RequestMapping("/api/admin/office-location")
public class OfficeLocationController {

    private final OfficeLocationService officeLocationService;

    public OfficeLocationController(
            OfficeLocationService officeLocationService) {
        this.officeLocationService = officeLocationService;
    }

    /**
     * Creates or updates the active office GPS location.
     */
    @PostMapping
    public ResponseEntity<OfficeLocationResponse> saveOfficeLocation(
            @Valid @RequestBody OfficeLocationRequest request) {

        OfficeLocationResponse response =
                officeLocationService.saveOfficeLocation(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Returns the currently configured office location.
     */
    @GetMapping
    public ResponseEntity<OfficeLocationResponse> getOfficeLocation() {

        return ResponseEntity.ok(
                officeLocationService.getActiveOfficeLocation());
    }
}
