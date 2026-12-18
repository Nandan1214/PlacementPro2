package com.placementpro.controller;

import com.placementpro.dto.QuestionResponse;
import com.placementpro.dto.TestSubmissionRequest;
import com.placementpro.dto.TestResultResponse;
import com.placementpro.service.CodingService;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/coding")
public class CodingController {

    private final CodingService codingService;

    public CodingController(CodingService codingService) {
        this.codingService = codingService;
    }

    @GetMapping("/java")
    public List<QuestionResponse> getJavaQuestions() {

        return codingService.getJavaQuestions();
    }

    @GetMapping("/sql")
    public List<QuestionResponse> getSqlQuestions() {

        return codingService.getSqlQuestions();
    }

    @PostMapping("/submit")
    public TestResultResponse submitTest(
            Principal principal,
            @Valid @RequestBody TestSubmissionRequest request) {

        return codingService.submitCodingTest(
                principal.getName(), request);
    }

    @GetMapping("/results")
    public List<TestResultResponse> getResults(
            Principal principal) {

        return codingService.getCodingResults(
                principal.getName());
    }
}