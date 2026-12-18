package com.placementpro.dto;

import jakarta.validation.constraints.*;

public class ForgotPasswordRequest {

    @NotBlank
    @Email
    @Size(max = 254)
    private String email;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}