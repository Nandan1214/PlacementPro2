package com.placementpro.controller;

import com.placementpro.dto.QuestionResponse;
import com.placementpro.dto.TestSubmissionRequest;
import com.placementpro.dto.TestResultResponse;
import com.placementpro.service.AptitudeService;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/aptitude")
public class AptitudeController {

    private final AptitudeService aptitudeService;

    public AptitudeController(AptitudeService aptitudeService) {
        this.aptitudeService = aptitudeService;
    }

    @GetMapping("/questions")
    public List<QuestionResponse> getQuestions(
            @RequestParam String topic) {

        return aptitudeService.getQuestions(topic);
    }

    @PostMapping("/submit")
    public TestResultResponse submitTest(
            Principal principal,
            @Valid @RequestBody TestSubmissionRequest request) {

        return aptitudeService.submitTest(
                principal.getName(), request);
    }

    @GetMapping("/results")
    public List<TestResultResponse> getResults(
            Principal principal) {

        return aptitudeService.getResults(
                principal.getName());
    }
}