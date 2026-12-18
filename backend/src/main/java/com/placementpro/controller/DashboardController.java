package com.placementpro.controller;

import com.placementpro.dto.DashboardResponse;
import com.placementpro.service.DashboardService;

import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(
            DashboardService dashboardService) {

        this.dashboardService = dashboardService;
    }

    @GetMapping
    public DashboardResponse getDashboard(
            Principal principal) {

        return dashboardService.getDashboard(
                principal.getName());
    }
}