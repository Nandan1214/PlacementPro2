package com.placementpro.service;

import com.placementpro.entity.VerificationToken;
import com.placementpro.repository.VerificationTokenRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Locale;

@Service
public class OtpService {

    private final VerificationTokenRepository tokenRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    private final SecureRandom random = new SecureRandom();

    public OtpService(
            VerificationTokenRepository tokenRepository,
            EmailService emailService,
            PasswordEncoder passwordEncoder) {

        this.tokenRepository = tokenRepository;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void generateOtp(String email, String purpose) {

        email = email.trim().toLowerCase(Locale.ROOT);

        VerificationToken previous = tokenRepository
                .findFirstByEmailAndPurposeAndUsedFalseOrderByIdDesc(
                        email, purpose)
                .orElse(null);

        if (previous != null &&
                previous.getExpiryTime().minusMinutes(4)
                        .isAfter(LocalDateTime.now())) {

            throw new IllegalArgumentException(
                    "Please wait before requesting another OTP");
        }

        tokenRepository.deleteByEmailAndPurpose(email, purpose);

        String otp = String.format(
                "%06d", random.nextInt(1000000));

        VerificationToken token = new VerificationToken();

        token.setEmail(email);
        token.setOtpHash(passwordEncoder.encode(otp));
        token.setPurpose(purpose);
        token.setExpiryTime(
                LocalDateTime.now().plusMinutes(5));

        token.setUsed(false);
        token.setAttempts(0);

        tokenRepository.save(token);

        emailService.sendOtp(email, otp, purpose);
    }

    @Transactional
    public boolean verifyOtp(
            String email, String otp, String purpose) {

        email = email.trim().toLowerCase(Locale.ROOT);

        VerificationToken token = tokenRepository
                .findFirstByEmailAndPurposeAndUsedFalseOrderByIdDesc(
                        email, purpose)
                .orElse(null);

        if (token == null ||
                token.isExpired() ||
                token.getAttempts() >= 5) {

            return false;
        }

        token.setAttempts(token.getAttempts() + 1);

        boolean valid = passwordEncoder.matches(
                otp, token.getOtpHash());

        if (valid || token.getAttempts() >= 5) {
            token.setUsed(true);
        }

        tokenRepository.save(token);

        return valid;
    }
}