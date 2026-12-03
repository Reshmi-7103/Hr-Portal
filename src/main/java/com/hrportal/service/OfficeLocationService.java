package com.hrportal.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hrportal.dto.OfficeLocationRequest;
import com.hrportal.dto.OfficeLocationResponse;
import com.hrportal.entity.OfficeLocation;
import com.hrportal.repository.OfficeLocationRepository;

/**
 * Service for managing the company's office GPS location.
 * Super Admin uses this configuration for attendance geofencing.
 */
@Service
public class OfficeLocationService {

    private final OfficeLocationRepository officeLocationRepository;

    public OfficeLocationService(OfficeLocationRepository officeLocationRepository) {
        this.officeLocationRepository = officeLocationRepository;
    }

    /**
     * Creates or updates the active office location.
     */
    @Transactional
    public OfficeLocationResponse saveOfficeLocation(OfficeLocationRequest request) {

        OfficeLocation officeLocation = officeLocationRepository
                .findFirstByActiveTrue()
                .orElseGet(OfficeLocation::new);

        officeLocation.setOfficeName(request.getOfficeName().trim());
        officeLocation.setLatitude(request.getLatitude());
        officeLocation.setLongitude(request.getLongitude());
        officeLocation.setAllowedRadiusInMeters(request.getAllowedRadiusInMeters());
        officeLocation.setActive(true);

        OfficeLocation savedLocation = officeLocationRepository.save(officeLocation);

        return mapToResponse(savedLocation);
    }

    /**
     * Retrieves the currently active office location.
     */
    @Transactional(readOnly = true)
    public OfficeLocationResponse getActiveOfficeLocation() {

        OfficeLocation officeLocation = officeLocationRepository
                .findFirstByActiveTrue()
                .orElseThrow(() -> new IllegalStateException(
                        "Office location has not been configured yet."));

        return mapToResponse(officeLocation);
    }

    /**
     * Converts the OfficeLocation entity into a response DTO.
     */
    private OfficeLocationResponse mapToResponse(OfficeLocation officeLocation) {

        return new OfficeLocationResponse(
                officeLocation.getId(),
                officeLocation.getOfficeName(),
                officeLocation.getLatitude(),
                officeLocation.getLongitude(),
                officeLocation.getAllowedRadiusInMeters(),
                officeLocation.getActive()
        );
    }
}