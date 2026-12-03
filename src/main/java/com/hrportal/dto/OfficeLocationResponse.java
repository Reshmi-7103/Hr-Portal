package com.hrportal.dto;

/**
 * Response DTO for displaying configured office location details.
 * Does not expose internal entity information.
 */
public class OfficeLocationResponse {

    private Long id;
    private String officeName;
    private Double latitude;
    private Double longitude;
    private Double allowedRadiusInMeters;
    private Boolean active;

    public OfficeLocationResponse() {
    }

    public OfficeLocationResponse(
            Long id,
            String officeName,
            Double latitude,
            Double longitude,
            Double allowedRadiusInMeters,
            Boolean active) {

        this.id = id;
        this.officeName = officeName;
        this.latitude = latitude;
        this.longitude = longitude;
        this.allowedRadiusInMeters = allowedRadiusInMeters;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}