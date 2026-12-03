package com.hrportal.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Request DTO for creating or updating office GPS location.
 * Used by Super Admin to configure the attendance geofence.
 */
public class OfficeLocationRequest {

    @NotBlank(message = "Office name is required.")
    private String officeName;

    @NotNull(message = "Latitude is required.")
    @DecimalMin(value = "-90.0", message = "Latitude must be at least -90.")
    @DecimalMax(value = "90.0", message = "Latitude must not exceed 90.")
    private Double latitude;

    @NotNull(message = "Longitude is required.")
    @DecimalMin(value = "-180.0", message = "Longitude must be at least -180.")
    @DecimalMax(value = "180.0", message = "Longitude must not exceed 180.")
    private Double longitude;

    @NotNull(message = "Allowed radius is required.")
    @Positive(message = "Allowed radius must be greater than zero.")
    private Double allowedRadiusInMeters = 100.0;

    public OfficeLocationRequest() {
    }

    public String getOfficeName() {
        return officeName;
    }

    public void setOfficeName(String officeName) {
        this.officeName = officeName;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public Double getAllowedRadiusInMeters() {
        return allowedRadiusInMeters;
    }

    public void setAllowedRadiusInMeters(Double allowedRadiusInMeters) {
        this.allowedRadiusInMeters = allowedRadiusInMeters;
    }
}