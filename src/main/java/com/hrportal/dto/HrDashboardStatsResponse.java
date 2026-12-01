package com.hrportal.dto;

public class HrDashboardStatsResponse {

    private long totalEmployees;
    private long totalActiveJobs;
    private long totalCandidates;

    public HrDashboardStatsResponse() {
    }

    public HrDashboardStatsResponse(
            long totalEmployees,
            long totalActiveJobs,
            long totalCandidates) {

        this.totalEmployees = totalEmployees;
        this.totalActiveJobs = totalActiveJobs;
        this.totalCandidates = totalCandidates;
    }

    public long getTotalEmployees() {
        return totalEmployees;
    }

    public long getTotalActiveJobs() {
        return totalActiveJobs;
    }

    public long getTotalCandidates() {
        return totalCandidates;
    }
}