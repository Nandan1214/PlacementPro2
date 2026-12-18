package com.placementpro.service;

import com.placementpro.dto.AuthResponse;
import com.placementpro.dto.LoginRequest;
import com.placementpro.dto.RegisterRequest;
import com.placementpro.entity.User;
import com.placementpro.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final OtpService otpService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            OtpService otpService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.otpService = otpService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {

        String username = request.getUsername().trim();

        String email = request.getEmail()
                .trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByUsernameIgnoreCase(username)) {

            throw new IllegalArgumentException(
                    "Username already exists");
        }

        if (userRepository.existsByEmailIgnoreCase(email)) {

            throw new IllegalArgumentException(
                    "Email already registered");
        }

        User user = new User();

        user.setUsername(username);
        user.setEmail(email);

        user.setPassword(passwordEncoder.encode(
                request.getPassword()));

        user.setRole("STUDENT");
        user.setEmailVerified(false);

        userRepository.save(user);

        otpService.generateOtp(email, "REGISTER");

        return new AuthResponse(
                true,
                "Verification OTP sent to your email",
                username,
                "STUDENT");
    }

    public AuthResponse verifyEmail(
            String email, String otp) {

        User user = userRepository
                .findByEmailIgnoreCase(email.trim())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Unable to verify email"));

        if (!otpService.verifyOtp(
                email, otp, "REGISTER")) {

            throw new IllegalArgumentException(
                    "Invalid or expired OTP");
        }

        user.setEmailVerified(true);

        userRepository.save(user);

        return new AuthResponse(
                true,
                "Email verified successfully",
                user.getUsername(),
                user.getRole());
    }

    public AuthResponse login(LoginRequest request) {

        User user = userRepository
                .findById(request.getUsername().trim())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid username or password"));

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword())) {

            throw new IllegalArgumentException(
                    "Invalid username or password");
        }

        if (!user.isEmailVerified()) {

            throw new IllegalArgumentException(
                    "Please verify your email");
        }

        return new AuthResponse(
                true,
                "Credentials verified successfully",
                user.getUsername(),
                user.getRole());
    }

    public void resendVerificationOtp(String email) {

        userRepository.findByEmailIgnoreCase(email.trim())
                .filter(user -> !user.isEmailVerified())
                .ifPresent(user ->
                        otpService.generateOtp(
                                user.getEmail(), "REGISTER"));
    }
}