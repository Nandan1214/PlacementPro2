package com.placementpro.dto;

import jakarta.validation.constraints.*;

public record ApplicationRequest(

        @NotNull
        @Positive
        Long companyId

) {
}