package com.placementpro.controller;

import com.placementpro.entity.Company;
import com.placementpro.service.CompanyService;
import com.placementpro.service.EligibilityService;

import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/companies")
public class CompanyController {

    private final CompanyService companyService;
    private final EligibilityService eligibilityService;

    public CompanyController(
            CompanyService companyService,
            EligibilityService eligibilityService) {

        this.companyService = companyService;
        this.eligibilityService = eligibilityService;
    }

    @GetMapping
    public List<Company> getAllCompanies() {

        return companyService.getAllCompanies();
    }

    @GetMapping("/{id}")
    public Company getCompany(@PathVariable Long id) {

        return companyService.getCompany(id);
    }

    @GetMapping("/search")
    public List<Company> searchCompanies(
            @RequestParam String name) {

        return companyService.searchCompanies(name);
    }

    @GetMapping("/eligible")
    public List<Company> getEligibleCompanies(
            Principal principal) {

        return eligibilityService.getEligibleCompanies(
                principal.getName());
    }
}