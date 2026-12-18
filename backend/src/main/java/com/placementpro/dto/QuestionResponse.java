package com.placementpro.dto;

public record QuestionResponse(

        Long id,
        String topic,
        String question,
        String optionA,
        String optionB,
        String optionC,
        String optionD

) {
}