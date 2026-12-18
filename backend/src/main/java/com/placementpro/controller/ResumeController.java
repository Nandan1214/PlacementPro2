package com.placementpro.controller;

import com.placementpro.service.ResumeService;

import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api/resume")
public class ResumeController {

    private final ResumeService resumeService;

    public ResumeController(ResumeService resumeService) {

        this.resumeService = resumeService;
    }

    @GetMapping
    public Map<String, Object> getResumeData(
            Principal principal) {

        return resumeService.getResumeData(
                principal.getName());
    }
}