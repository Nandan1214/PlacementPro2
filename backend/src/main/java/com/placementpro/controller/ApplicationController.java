package com.placementpro.controller;

import com.placementpro.dto.ApplicationRequest;
import com.placementpro.entity.Application;
import com.placementpro.service.ApplicationService;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(
            ApplicationService applicationService) {

        this.applicationService = applicationService;
    }

    @PostMapping("/apply")
    public Application apply(
            Principal principal,
            @Valid @RequestBody ApplicationRequest request) {

        return applicationService.apply(
                principal.getName(),
                request.companyId());
    }

    @GetMapping
    public List<Application> getApplications(
            Principal principal) {

        return applicationService.getStudentApplications(
                principal.getName());
    }
}