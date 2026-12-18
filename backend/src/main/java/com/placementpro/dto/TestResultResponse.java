package com.placementpro.dto;

import java.time.LocalDateTime;

public record TestResultResponse(

        Long id,
        String username,
        String topic,
        int score,
        int totalQuestions,
        double percentage,
        LocalDateTime submittedAt

) {
}