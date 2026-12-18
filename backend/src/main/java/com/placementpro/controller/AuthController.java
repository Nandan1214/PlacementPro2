package com.placementpro.controller;

import com.placementpro.dto.AuthResponse;
import com.placementpro.dto.RegisterRequest;
import com.placementpro.dto.VerifyOtpRequest;
import com.placementpro.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public AuthResponse register(
            @Valid @RequestBody RegisterRequest request) {

        return authService.register(request);
    }

    @PostMapping("/verify-email")
    public AuthResponse verifyEmail(
            @Valid @RequestBody VerifyOtpRequest request) {

        return authService.verifyEmail(
                request.getEmail(),
                request.getOtp());
    }

    @PostMapping("/resend-otp")
    public Map<String, String> resendOtp(
            @RequestBody Map<String, String> request) {

        String email = request.get("email");

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "Email is required");
        }

        authService.resendVerificationOtp(email);

        return Map.of(
                "message",
                "If verification is pending, an OTP will be sent");
    }

    @GetMapping("/me")
    public Map<String, Object> currentUser(
            Authentication authentication) {

        return Map.of(
                "username", authentication.getName(),
                "roles", authentication.getAuthorities()
                        .stream()
                        .map(authority -> authority.getAuthority())
                        .toList()
        );
    }

    @GetMapping("/csrf")
    public Map<String, String> csrf(CsrfToken token) {

        return Map.of(
                "token", token.getToken(),
                "headerName", token.getHeaderName()
        );
    }
}