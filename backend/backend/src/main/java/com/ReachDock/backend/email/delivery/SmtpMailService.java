package com.ReachDock.backend.email.delivery;

import com.ReachDock.backend.sender.entity.Sender;
import com.ReachDock.backend.sender.service.SmtpCredentialEncryptionService;

import jakarta.mail.internet.MimeMessage;

import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;

import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Properties;

@Service
public class SmtpMailService {

    private final SmtpCredentialEncryptionService encryptionService;

    public SmtpMailService(
            SmtpCredentialEncryptionService encryptionService
    ) {
        this.encryptionService = encryptionService;
    }

    public void send(
            Sender sender,
            String recipient,
            String subject,
            String body
    ) throws Exception {

        JavaMailSenderImpl mailSender = createMailSender(sender);

        MimeMessage message = mailSender.createMimeMessage();

        MimeMessageHelper helper = new MimeMessageHelper(
                message,
                false,
                StandardCharsets.UTF_8.name()
        );

        helper.setFrom(
                sender.getEmail(),
                sender.getDisplayName()
        );

        helper.setTo(recipient);
        helper.setSubject(subject);
        helper.setText(body, false);

        mailSender.send(message);
    }

    private JavaMailSenderImpl createMailSender(Sender sender) {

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

        properties.put(
                "mail.smtp.starttls.enable",
                String.valueOf(sender.isSmtpStarttlsEnabled())
        );

        properties.put(
                "mail.smtp.ssl.enable",
                String.valueOf(sender.isSmtpSslEnabled())
        );

        properties.put("mail.smtp.connectiontimeout", "10000");
        properties.put("mail.smtp.timeout", "10000");
        properties.put("mail.smtp.writetimeout", "10000");

        if (sender.isSmtpStarttlsEnabled()) {
            properties.put("mail.smtp.starttls.required", "true");
        }

        return mailSender;
    }
}