package com.placementpro.service;

import com.placementpro.dto.DashboardResponse;
import com.placementpro.entity.TestResult;
import com.placementpro.repository.ResultRepository;
import com.placementpro.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DashboardService {

    private final CompanyService companyService;
    private final EligibilityService eligibilityService;
    private final ApplicationService applicationService;
    private final ResultRepository resultRepository;
    private final StudentRepository studentRepository;

    public DashboardService(
            CompanyService companyService,
            EligibilityService eligibilityService,
            ApplicationService applicationService,
            ResultRepository resultRepository,
            StudentRepository studentRepository) {

        this.companyService = companyService;
        this.eligibilityService = eligibilityService;
        this.applicationService = applicationService;
        this.resultRepository = resultRepository;
        this.studentRepository = studentRepository;
    }

    public DashboardResponse getDashboard(String username) {

        long totalCompanies =
                companyService.countCompanies();

        long eligibleCompanies =
                studentRepository.existsById(username)
                        ? eligibilityService.countEligibleCompanies(username)
                        : 0;

        long totalApplications =
                applicationService.countApplications(username);

        long shortlistedApplications =
                applicationService.countByStatus(
                        username, "Shortlisted");

        long selectedApplications =
                applicationService.countByStatus(
                        username, "Selected");

        List<TestResult> results =
                resultRepository.findByUsername(username);

        long completedTests = results.size();

        double averageScore = results.stream()
                .filter(result ->
                        result.getTotalQuestions() > 0)
                .mapToDouble(result ->
                        result.getScore() * 100.0
                                / result.getTotalQuestions())
                .average()
                .orElse(0.0);

        averageScore =
                Math.round(averageScore * 100.0) / 100.0;

        return new DashboardResponse(
                totalCompanies,
                eligibleCompanies,
                totalApplications,
                shortlistedApplications,
                selectedApplications,
                completedTests,
                averageScore);
    }
}