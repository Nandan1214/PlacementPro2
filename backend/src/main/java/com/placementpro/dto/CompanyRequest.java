package com.placementpro.dto;

import jakarta.validation.constraints.*;

public record CompanyRequest(

        @NotBlank
        @Size(max = 120)
        String name,

        @NotBlank
        @Size(max = 120)
        String job,

        @DecimalMin("0.0")
        @DecimalMax("10.0")
        double cgpa,

        @NotBlank
        @Size(max = 30)
        String branch,

        @Min(0)
        int backlogs,

        @NotBlank
        @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}")
        String deadline,

        @NotBlank
        @Size(max = 80)
        String packageText

) {
}