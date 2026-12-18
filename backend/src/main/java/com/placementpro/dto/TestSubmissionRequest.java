package com.placementpro.dto;

import jakarta.validation.constraints.*;
import java.util.Map;

public record TestSubmissionRequest(

        @NotBlank
        String topic,

        @NotEmpty
        Map<@Positive Long,
                @NotBlank @Pattern(regexp = "[ABCD]") String> answers

) {
}