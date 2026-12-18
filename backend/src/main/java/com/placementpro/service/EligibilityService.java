package com.placementpro.service;

import com.placementpro.entity.Student;
import com.placementpro.entity.Company;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Service
public class EligibilityService {

    private final StudentService studentService;
    private final CompanyService companyService;

    public EligibilityService(
            StudentService studentService,
            CompanyService companyService) {

        this.studentService = studentService;
        this.companyService = companyService;
    }

    public boolean isEligible(
            Student student, Company company) {

        boolean cgpaEligible =
                student.getCgpa() >= company.getCgpa();

        boolean backlogsEligible =
                student.getBacklogs() <= company.getBacklogs();

        boolean branchEligible =
                company.getBranch().equalsIgnoreCase("ALL")
                        || company.getBranch().equalsIgnoreCase("Any")
                        || Arrays.stream(company.getBranch().split(","))
                        .anyMatch(branch -> branch.trim()
                                .equalsIgnoreCase(student.getBranch()));

        boolean deadlineEligible =
                !LocalDate.now().isAfter(
                        LocalDate.parse(company.getDeadline()));

        return cgpaEligible
                && backlogsEligible
                && branchEligible
                && deadlineEligible;
    }

    public List<Company> getEligibleCompanies(String username) {

        Student student = studentService.getProfile(username);

        return companyService.getAllCompanies()
                .stream()
                .filter(company -> isEligible(student, company))
                .toList();
    }

    public long countEligibleCompanies(String username) {

        return getEligibleCompanies(username).size();
    }
}