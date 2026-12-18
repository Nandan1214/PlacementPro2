package com.placementpro.service;

import com.placementpro.dto.QuestionResponse;
import com.placementpro.dto.TestSubmissionRequest;
import com.placementpro.dto.TestResultResponse;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InterviewService {

    private final AptitudeService aptitudeService;

    public InterviewService(
            AptitudeService aptitudeService) {

        this.aptitudeService = aptitudeService;
    }

    public List<QuestionResponse> getTechnicalQuestions() {

        return aptitudeService
                .getQuestions("TECHNICAL");
    }

    public List<QuestionResponse> getHrQuestions() {

        return aptitudeService
                .getQuestions("HR");
    }

    public TestResultResponse submitInterviewTest(
            String username,
            TestSubmissionRequest request) {

        if (!request.topic().equalsIgnoreCase("TECHNICAL")
                && !request.topic().equalsIgnoreCase("HR")) {

            throw new IllegalArgumentException(
                    "Invalid interview topic");
        }

        return aptitudeService.submitTest(username, request);
    }

    public List<TestResultResponse> getInterviewResults(
            String username) {

        return aptitudeService.getResults(username)
                .stream()
                .filter(result ->
                        result.topic().equalsIgnoreCase("TECHNICAL")
                                || result.topic().equalsIgnoreCase("HR"))
                .toList();
    }
}