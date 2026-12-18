package com.placementpro.controller;

import com.placementpro.dto.CompanyRequest;
import com.placementpro.dto.QuestionRequest;

import com.placementpro.entity.Application;
import com.placementpro.entity.Company;
import com.placementpro.entity.Question;
import com.placementpro.entity.Student;

import com.placementpro.service.ApplicationService;
import com.placementpro.service.AptitudeService;
import com.placementpro.service.CompanyService;
import com.placementpro.service.StudentService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final CompanyService companyService;
    private final StudentService studentService;
    private final AptitudeService aptitudeService;
    private final ApplicationService applicationService;

    public AdminController(
            CompanyService companyService,
            StudentService studentService,
            AptitudeService aptitudeService,
            ApplicationService applicationService) {

        this.companyService = companyService;
        this.studentService = studentService;
        this.aptitudeService = aptitudeService;
        this.applicationService = applicationService;
    }

    // Admin dashboard

    @GetMapping("/dashboard")
    public Map<String, Long> getDashboard() {

        return Map.of(
                "totalStudents",
                studentService.countStudents(),

                "totalCompanies",
                companyService.countCompanies(),

                "totalApplications",
                (long) applicationService
                        .getAllApplications().size()
        );
    }

    // Student management

    @GetMapping("/students")
    public List<Student> getStudents() {

        return studentService.getAllStudents();
    }

    // Company management

    @GetMapping("/companies")
    public List<Company> getCompanies() {

        return companyService.getAllCompanies();
    }

    @PostMapping("/companies")
    public Company addCompany(
            @Valid @RequestBody CompanyRequest request) {

        return companyService.addCompany(request);
    }

    @PutMapping("/companies/{id}")
    public Company updateCompany(
            @PathVariable Long id,
            @Valid @RequestBody CompanyRequest request) {

        return companyService.updateCompany(id, request);
    }

    @DeleteMapping("/companies/{id}")
    public Map<String, String> deleteCompany(
            @PathVariable Long id) {

        companyService.deleteCompany(id);

        return Map.of(
                "message", "Company deleted successfully");
    }

    // Question management

    @PostMapping("/questions")
    public Question addQuestion(
            @Valid @RequestBody QuestionRequest request) {

        return aptitudeService.addQuestion(request);
    }

    @PutMapping("/questions/{id}")
    public Question updateQuestion(
            @PathVariable Long id,
            @Valid @RequestBody QuestionRequest request) {

        return aptitudeService.updateQuestion(id, request);
    }

    @DeleteMapping("/questions/{id}")
    public Map<String, String> deleteQuestion(
            @PathVariable Long id) {

        aptitudeService.deleteQuestion(id);

        return Map.of(
                "message", "Question deleted successfully");
    }

    // Application management

    @GetMapping("/applications")
    public List<Application> getApplications() {

        return applicationService.getAllApplications();
    }

    @GetMapping("/applications/company/{companyId}")
    public List<Application> getCompanyApplications(
            @PathVariable Long companyId) {

        return applicationService
                .getCompanyApplications(companyId);
    }

    @PutMapping("/applications/{username}/{companyId}")
    public Application updateApplicationStatus(
            @PathVariable String username,
            @PathVariable Long companyId,
            @RequestBody Map<String, String> request) {

        String status = request.get("status");

        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException(
                    "Application status is required");
        }

        return applicationService.updateStatus(
                username, companyId, status);
    }
}