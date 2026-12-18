package com.placementpro.service;

import com.placementpro.entity.Application;
import com.placementpro.entity.Company;
import com.placementpro.entity.Student;
import com.placementpro.repository.ApplicationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final StudentService studentService;
    private final CompanyService companyService;
    private final EligibilityService eligibilityService;

    public ApplicationService(
            ApplicationRepository applicationRepository,
            StudentService studentService,
            CompanyService companyService,
            EligibilityService eligibilityService) {

        this.applicationRepository = applicationRepository;
        this.studentService = studentService;
        this.companyService = companyService;
        this.eligibilityService = eligibilityService;
    }

    @Transactional
    public Application apply(
            String username, Long companyId) {

        Student student = studentService.getProfile(username);

        Company company = companyService.getCompany(companyId);

        if (!eligibilityService.isEligible(student, company)) {

            throw new IllegalArgumentException(
                    "You are not eligible for this company");
        }

        if (applicationRepository
                .existsByUsernameAndCompanyId(
                        username, companyId)) {

            throw new IllegalArgumentException(
                    "You have already applied");
        }

        Application application = new Application();

        application.setUsername(username);
        application.setCompanyId(companyId);
        application.setStatus("Applied");

        return applicationRepository.save(application);
    }

    public List<Application> getStudentApplications(
            String username) {

        return applicationRepository.findByUsername(username);
    }

    public List<Application> getAllApplications() {

        return applicationRepository.findAll();
    }

    public List<Application> getCompanyApplications(
            Long companyId) {

        return applicationRepository.findByCompanyId(companyId);
    }

    @Transactional
    public Application updateStatus(
            String username,
            Long companyId,
            String status) {

        Set<String> allowedStatuses = Set.of(
                "Applied",
                "Shortlisted",
                "Interview Scheduled",
                "Selected",
                "Rejected");

        if (status == null ||
                !allowedStatuses.contains(status)) {

            throw new IllegalArgumentException(
                    "Invalid application status");
        }

        Application.ApplicationId id =
                new Application.ApplicationId(
                        username, companyId);

        Application application =
                applicationRepository.findById(id)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Application not found"));

        application.setStatus(status);

        return applicationRepository.save(application);
    }

    public long countApplications(String username) {

        return applicationRepository.countByUsername(username);
    }

    public long countByStatus(
            String username, String status) {

        return applicationRepository
                .countByUsernameAndStatusIgnoreCase(
                        username, status);
    }
}