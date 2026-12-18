package com.placementpro.dto;

import jakarta.validation.constraints.*;

public record QuestionRequest(

        @NotBlank
        String topic,

        @NotBlank
        @Size(max = 2000)
        String question,

        @NotBlank
        @Size(max = 255)
        String optionA,

        @NotBlank
        @Size(max = 255)
        String optionB,

        @NotBlank
        @Size(max = 255)
        String optionC,

        @NotBlank
        @Size(max = 255)
        String optionD,

        @NotBlank
        @Pattern(regexp = "[ABCD]")
        String correctAnswer

) {
}