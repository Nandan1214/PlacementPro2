package com.placementpro.service;

import com.placementpro.dto.QuestionResponse;
import com.placementpro.dto.TestSubmissionRequest;
import com.placementpro.dto.TestResultResponse;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CodingService {

    private final AptitudeService aptitudeService;

    public CodingService(AptitudeService aptitudeService) {
        this.aptitudeService = aptitudeService;
    }

    public List<QuestionResponse> getJavaQuestions() {

        return aptitudeService.getQuestions("JAVA");
    }

    public List<QuestionResponse> getSqlQuestions() {

        return aptitudeService.getQuestions("SQL");
    }

    public TestResultResponse submitCodingTest(
            String username,
            TestSubmissionRequest request) {

        if (!request.topic().equalsIgnoreCase("JAVA")
                && !request.topic().equalsIgnoreCase("SQL")) {

            throw new IllegalArgumentException(
                    "Invalid coding topic");
        }

        return aptitudeService.submitTest(username, request);
    }

    public List<TestResultResponse> getCodingResults(
            String username) {

        return aptitudeService.getResults(username)
                .stream()
                .filter(result ->
                        result.topic().equalsIgnoreCase("JAVA")
                                || result.topic().equalsIgnoreCase("SQL"))
                .toList();
    }
}