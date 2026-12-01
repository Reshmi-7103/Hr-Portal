
package com.hrportal.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class JobResponse {

    private Long id;
    private String jobTitle;
    private String department;
    private String description;
    private String location;
    private BigDecimal minSalary;
    private BigDecimal maxSalary;
    private String employmentType;
    private Integer vacancies;
    private LocalDate applicationDeadline;
    private String experienceRequired;

    // Skills required by the HR for this job.
    private List<String> requiredSkills = new ArrayList<>();

    private String status;
    private LocalDateTime createdAt;

    public JobResponse() {
    }

    public JobResponse(
            Long id,
            String jobTitle,
            String department,
            String description,
            String location,
            BigDecimal minSalary,
            BigDecimal maxSalary,
            String employmentType,
            Integer vacancies,
            LocalDate applicationDeadline,
            String experienceRequired,
            List<String> requiredSkills,
            String status,
            LocalDateTime createdAt) {

        this.id = id;
        this.jobTitle = jobTitle;
        this.department = department;
        this.description = description;
        this.location = location;
        this.minSalary = minSalary;
        this.maxSalary = maxSalary;
        this.employmentType = employmentType;
        this.vacancies = vacancies;
        this.applicationDeadline = applicationDeadline;
        this.experienceRequired = experienceRequired;
        this.requiredSkills = requiredSkills != null
                ? new ArrayList<>(requiredSkills)
                : new ArrayList<>();
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public String getDepartment() {
        return department;
    }

    public String getDescription() {
        return description;
    }

    public String getLocation() {
        return location;
    }

    public BigDecimal getMinSalary() {
        return minSalary;
    }

    public BigDecimal getMaxSalary() {
        return maxSalary;
    }

    public String getEmploymentType() {
        return employmentType;
    }

    public Integer getVacancies() {
        return vacancies;
    }

    public LocalDate getApplicationDeadline() {
        return applicationDeadline;
    }

    public String getExperienceRequired() {
        return experienceRequired;
    }

    public List<String> getRequiredSkills() {
        return requiredSkills;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
