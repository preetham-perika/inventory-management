package com.inventory.service;

import com.inventory.model.UserAccount;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailNotificationService {

    private static final Logger log = LoggerFactory.getLogger(EmailNotificationService.class);

    private final JavaMailSender mailSender;
    private final boolean mailEnabled;
    private final String fromAddress;
    private final String mailUsername;
    private final String frontendUrl;

    public EmailNotificationService(
            ObjectProvider<JavaMailSender> mailSenderProvider,
            @Value("${app.mail.enabled:false}") boolean mailEnabled,
            @Value("${app.mail.from:no-reply@inventory-platform.local}") String fromAddress,
            @Value("${spring.mail.username:}") String mailUsername,
            @Value("${app.frontend-url:http://localhost:8791}") String frontendUrl
    ) {
        this.mailSender = mailSenderProvider.getIfAvailable();
        this.mailEnabled = mailEnabled;
        this.fromAddress = fromAddress;
        this.mailUsername = mailUsername;
        this.frontendUrl = frontendUrl;
    }

    public String sendRegistrationDetails(UserAccount user) {
        String subject = "Your Inventory Workspace Account Details";
        String body = """
                Hello %s,

                Welcome to the Multi-Vertical Inventory Management Platform.

                Account Summary:
                - Organization: %s
                - Login Email: %s
                - Role: %s
                - Inventory Service: %s
                - Sign In URL: %s/login

                Use the password you chose during registration to sign in.
                """.formatted(
                user.getFullName(),
                user.getOrganizationName(),
                user.getEmail(),
                user.getRole(),
                user.getInventoryType().getDisplayName(),
                frontendUrl
        );

        if (!mailEnabled || mailSender == null || mailUsername == null || mailUsername.isBlank()) {
            log.info("SMTP live email skipped (MAIL_ENABLED={} / username configured={}); prepared registration email for {} ({})",
                    mailEnabled, mailUsername != null && !mailUsername.isBlank(),
                    user.getEmail(), user.getInventoryType());
            return "SMTP_NOT_CONFIGURED";
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromAddress);
            message.setTo(user.getEmail());
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.info("Sent live registration confirmation email to {}", user.getEmail());
            return "SENT";
        } catch (MailException exception) {
            log.warn("Failed to send registration email to {}: {}", user.getEmail(), exception.getMessage());
            return "DELIVERY_FAILED";
        }
    }
}
