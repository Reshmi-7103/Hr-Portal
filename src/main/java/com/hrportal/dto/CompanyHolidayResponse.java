
package com.hrportal.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Represents company holiday details returned by the API.
 */
public class CompanyHolidayResponse {

    private Long id;
    private String holidayName;
    private LocalDate holidayDate;
    private String description;
    private Boolean active;
    private LocalDateTime createdAt;

    public CompanyHolidayResponse() {
    }

    public CompanyHolidayResponse(
            Long id,
            String holidayName,
            LocalDate holidayDate,
            String description,
            Boolean active,
            LocalDateTime createdAt) {

        this.id = id;
        this.holidayName = holidayName;
        this.holidayDate = holidayDate;
        this.description = description;
        this.active = active;
        this.createdAt = createdAt;
    }

    // Getters and setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getHolidayName() {
        return holidayName;
    }

    public void setHolidayName(String holidayName) {
        this.holidayName = holidayName;
    }

    public LocalDate getHolidayDate() {
        return holidayDate;
    }

    public void setHolidayDate(LocalDate holidayDate) {
        this.holidayDate = holidayDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
