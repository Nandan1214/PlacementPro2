package com.placementpro.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String senderEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendEmail(String to,
                          String subject,
                          String message) {

        SimpleMailMessage mail = new SimpleMailMessage();

        mail.setFrom(senderEmail);
        mail.setTo(to);
        mail.setSubject(subject);
        mail.setText(message);

        mailSender.send(mail);
    }

    public void sendOtp(String email,
                        String otp,
                        String purpose) {

        String subject = purpose.equals("REGISTER")
                ? "PlacementPro - Email Verification"
                : "PlacementPro - Password Reset";

        String message = """
                Welcome to PlacementPro!

                Your verification OTP is: %s

                This OTP is valid for 5 minutes.

                Do not share your OTP with anyone.

                If you did not request this code,
                please ignore this email.

                Regards,
                PlacementPro Team
                """.formatted(otp);

        sendEmail(email, subject, message);
    }
}