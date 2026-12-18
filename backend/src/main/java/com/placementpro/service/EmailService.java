
package com.placementpro.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.http.client.SimpleClientHttpRequestFactory;

import java.util.List;
import java.util.Map;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final RestClient restClient;

    @Value("${spring.mail.username:}")
    private String senderEmail;

    @Value("${app.mail.provider:gmail}")
    private String mailProvider;

    @Value("${MAILJET_API_KEY:}")
    private String mailjetApiKey;

    @Value("${MAILJET_SECRET_KEY:}")
    private String mailjetSecretKey;

    @Value("${MAILJET_SENDER_EMAIL:}")
    private String mailjetSenderEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;

        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(10000);
        factory.setReadTimeout(10000);

        this.restClient = RestClient.builder()
                .requestFactory(factory)
                .build();
    }

    public void sendEmail(String to,
                          String subject,
                          String message) {

        if ("mailjet".equalsIgnoreCase(mailProvider)) {
            sendWithMailjet(to, subject, message);
        } else {
            sendWithGmail(to, subject, message);
        }
    }

    private void sendWithGmail(String to,
                               String subject,
                               String message) {

        SimpleMailMessage mail = new SimpleMailMessage();

        mail.setFrom(senderEmail);
        mail.setTo(to);
        mail.setSubject(subject);
        mail.setText(message);

        mailSender.send(mail);
    }

    private void sendWithMailjet(String to,
                                 String subject,
                                 String message) {

        if (mailjetApiKey.isBlank()
                || mailjetSecretKey.isBlank()
                || mailjetSenderEmail.isBlank()) {

            throw new IllegalStateException(
                    "Mailjet configuration is missing"
            );
        }

        Map<String, Object> email = Map.of(
                "From", Map.of(
                        "Email", mailjetSenderEmail,
                        "Name", "PlacementPro2"
                ),
                "To", List.of(
                        Map.of("Email", to)
                ),
                "Subject", subject,
                "TextPart", message
        );

        Map<String, Object> requestBody = Map.of(
                "Messages", List.of(email)
        );

        try {
            Map<?, ?> response = restClient.post()
                    .uri("https://api.mailjet.com/v3.1/send")
                    .headers(headers ->
                            headers.setBasicAuth(
                                    mailjetApiKey,
                                    mailjetSecretKey
                            )
                    )
                    .contentType(
                            org.springframework.http.MediaType.APPLICATION_JSON
                    )
                    .body(requestBody)
                    .retrieve()
                    .body(Map.class);

            if (response == null
                    || !(response.get("Messages")
                    instanceof List<?> messages)
                    || messages.isEmpty()
                    || !(messages.get(0)
                    instanceof Map<?, ?> result)
                    || !"success".equals(result.get("Status"))) {

                throw new IllegalStateException(
                        "Mailjet rejected the email"
                );
            }

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Unable to send email through Mailjet"
            );
        }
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
