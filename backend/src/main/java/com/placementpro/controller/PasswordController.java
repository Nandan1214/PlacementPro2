package com.placementpro.controller;

import com.placementpro.dto.ForgotPasswordRequest;
import com.placementpro.dto.VerifyOtpRequest;
import com.placementpro.dto.ResetPasswordRequest;
import com.placementpro.service.PasswordResetService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class PasswordController {

    private final PasswordResetService passwordResetService;

    public PasswordController(
            PasswordResetService passwordResetService) {

        this.passwordResetService = passwordResetService;
    }

    @PostMapping("/forgot-password")
    public Map<String, String> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {

        passwordResetService.forgotPassword(
                request.getEmail());

        return Map.of(
                "message",
                "If the account exists, an OTP will be sent");
    }

    @PostMapping("/verify-reset-otp")
    public Map<String, String> verifyResetOtp(
            @Valid @RequestBody VerifyOtpRequest request) {

        String resetToken =
                passwordResetService.verifyResetOtp(
                        request.getEmail(),
                        request.getOtp());

        return Map.of(
                "message", "OTP verified successfully",
                "resetToken", resetToken
        );
    }

    @PostMapping("/reset-password")
    public Map<String, String> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {

        passwordResetService.resetPassword(request);

        return Map.of(
                "message", "Password reset successfully");
    }
}