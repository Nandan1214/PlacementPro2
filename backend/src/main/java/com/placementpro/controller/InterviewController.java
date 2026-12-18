package com.placementpro.controller;

import com.placementpro.dto.QuestionResponse;
import com.placementpro.dto.TestSubmissionRequest;
import com.placementpro.dto.TestResultResponse;
import com.placementpro.service.InterviewService;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/interview")
public class InterviewController {

    private final InterviewService interviewService;

    public InterviewController(
            InterviewService interviewService) {

        this.interviewService = interviewService;
    }

    @GetMapping("/technical")
    public List<QuestionResponse> getTechnicalQuestions() {

        return interviewService.getTechnicalQuestions();
    }

    @GetMapping("/hr")
    public List<QuestionResponse> getHrQuestions() {

        return interviewService.getHrQuestions();
    }

    @PostMapping("/submit")
    public TestResultResponse submitTest(
            Principal principal,
            @Valid @RequestBody TestSubmissionRequest request) {

        return interviewService.submitInterviewTest(
                principal.getName(), request);
    }

    @GetMapping("/results")
    public List<TestResultResponse> getResults(
            Principal principal) {

        return interviewService.getInterviewResults(
                principal.getName());
    }
}