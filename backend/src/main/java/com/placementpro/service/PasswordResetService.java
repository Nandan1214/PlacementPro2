package com.placementpro.service;

import com.placementpro.dto.ResetPasswordRequest;
import com.placementpro.entity.User;
import com.placementpro.entity.VerificationToken;
import com.placementpro.repository.UserRepository;
import com.placementpro.repository.VerificationTokenRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;

@Service
public class PasswordResetService {

    private final UserRepository userRepository;
    private final VerificationTokenRepository tokenRepository;
    private final OtpService otpService;
    private final PasswordEncoder passwordEncoder;

    public PasswordResetService(
            UserRepository userRepository,
            VerificationTokenRepository tokenRepository,
            OtpService otpService,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.otpService = otpService;
        this.passwordEncoder = passwordEncoder;
    }

    public void forgotPassword(String email) {

        userRepository.findByEmailIgnoreCase(email.trim())
                .filter(User::isEmailVerified)
                .ifPresent(user ->
                        otpService.generateOtp(
                                user.getEmail(),
                                "RESET_PASSWORD"));
    }

    public String verifyResetOtp(String email, String otp) {

        email = email.trim().toLowerCase(Locale.ROOT);

        if (!otpService.verifyOtp(
                email, otp, "RESET_PASSWORD")) {

            throw new IllegalArgumentException(
                    "Invalid or expired OTP");
        }

        return createResetToken(email);
    }

    private String createResetToken(String email) {

        String resetToken = UUID.randomUUID().toString();

        VerificationToken token = new VerificationToken();

        token.setEmail(email);
        token.setPurpose("RESET_TOKEN");
        token.setOtpHash(passwordEncoder.encode(resetToken));

        token.setExpiryTime(
                LocalDateTime.now().plusMinutes(10));

        token.setUsed(false);
        token.setAttempts(0);

        tokenRepository.save(token);

        return resetToken;
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {

        String email = request.getEmail()
                .trim().toLowerCase(Locale.ROOT);

        VerificationToken token = tokenRepository
                .findFirstByEmailAndPurposeAndUsedFalseOrderByIdDesc(
                        email, "RESET_TOKEN")
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid reset token"));

        if (token.isExpired() ||
                !passwordEncoder.matches(
                        request.getResetToken(),
                        token.getOtpHash())) {

            throw new IllegalArgumentException(
                    "Invalid or expired reset token");
        }

        User user = userRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Unable to reset password"));

        user.setPassword(passwordEncoder.encode(
                request.getNewPassword()));

        userRepository.save(user);

        tokenRepository.deleteByEmailAndPurpose(
                email, "RESET_TOKEN");

        tokenRepository.deleteByEmailAndPurpose(
                email, "RESET_PASSWORD");
    }
}