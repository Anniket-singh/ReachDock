package com.ReachDock.backend.sender.service;

import com.ReachDock.backend.sender.entity.Sender;
import jakarta.mail.MessagingException;
import jakarta.mail.Transport;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Service;

import java.util.Properties;

@Service
public class SmtpVerificationService {

    private final SmtpCredentialEncryptionService encryptionService;

    public SmtpVerificationService(
            SmtpCredentialEncryptionService encryptionService
    ) {
        this.encryptionService = encryptionService;
    }

    public void verifyConnection(Sender sender) throws MessagingException {

        // MVP safety restriction: initially verify Gmail SMTP only.
        // We can add other providers through an explicit allowlist later.
        if (!"smtp.gmail.com".equalsIgnoreCase(sender.getSmtpHost())) {
            throw new IllegalArgumentException(
                    "Currently only Gmail SMTP verification is supported"
            );
        }

        boolean startTls = sender.isSmtpStarttlsEnabled();
        boolean ssl = sender.isSmtpSslEnabled();

        if (startTls == ssl) {
            throw new IllegalArgumentException(
                    "Enable exactly one SMTP security mode"
            );
        }

        if (startTls && sender.getSmtpPort() != 587) {
            throw new IllegalArgumentException(
                    "Gmail STARTTLS must use port 587"
            );
        }

        if (ssl && sender.getSmtpPort() != 465) {
            throw new IllegalArgumentException(
                    "Gmail SSL must use port 465"
            );
        }

        String password = encryptionService.decrypt(
                sender.getEncryptedSmtpPassword()
        );

        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();

        mailSender.setHost(sender.getSmtpHost());
        mailSender.setPort(sender.getSmtpPort());
        mailSender.setUsername(sender.getSmtpUsername());
        mailSender.setPassword(password);
        mailSender.setProtocol("smtp");

        Properties properties = mailSender.getJavaMailProperties();

        properties.put("mail.smtp.auth", "true");

        properties.put("mail.smtp.starttls.enable",
                String.valueOf(startTls));

        properties.put("mail.smtp.starttls.required",
                String.valueOf(startTls));

        properties.put("mail.smtp.ssl.enable",
                String.valueOf(ssl));

        properties.put("mail.smtp.ssl.checkserveridentity", "true");

        properties.put("mail.smtp.connectiontimeout", "10000");
        properties.put("mail.smtp.timeout", "10000");
        properties.put("mail.smtp.writetimeout", "10000");

        properties.put("mail.smtp.quitwait", "false");

        Transport transport = null;

        try {
            transport = mailSender.getSession().getTransport("smtp");

            transport.connect(
                    sender.getSmtpHost(),
                    sender.getSmtpPort(),
                    sender.getSmtpUsername(),
                    password
            );

        } finally {
            if (transport != null && transport.isConnected()) {
                try {
                    transport.close();
                } catch (MessagingException ignored) {
                    // Connection was already verified.
                }
            }
        }
    }
}
