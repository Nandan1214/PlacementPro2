package com.placementpro.dto;

public record DashboardResponse(

        long totalCompanies,
        long eligibleCompanies,
        long totalApplications,
        long shortlistedApplications,
        long selectedApplications,
        long completedTests,
        double averageScore

) {
}