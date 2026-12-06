package com.ReachDock.backend.sender.entity;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "senders")
public class Sender {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "display_name", nullable = false, length = 100)
    private String displayName;

    @Column(nullable = false, length = 320)
    private String email;

    @Column(name = "smtp_host", nullable = false)
    private String smtpHost;

    @Column(name = "smtp_port", nullable = false)
    private Integer smtpPort;

    @Column(name = "smtp_username", nullable = false, length = 320)
    private String smtpUsername;

    @Column(
            name = "encrypted_smtp_password",
            nullable = false,
            columnDefinition = "TEXT"
    )
    private String encryptedSmtpPassword;

    @Column(name = "smtp_starttls_enabled", nullable = false)
    private boolean smtpStarttlsEnabled;

    @Column(name = "smtp_ssl_enabled", nullable = false)
    private boolean smtpSslEnabled;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SenderStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Sender() {
    }

    public Sender(
            UUID userId,
            String displayName,
            String email,
            String smtpHost,
            Integer smtpPort,
            String smtpUsername,
            String encryptedSmtpPassword,
            boolean smtpStarttlsEnabled,
            boolean smtpSslEnabled
    ) {
        this.userId = userId;
        this.displayName = displayName;
        this.email = email;
        this.smtpHost = smtpHost;
        this.smtpPort = smtpPort;
        this.smtpUsername = smtpUsername;
        this.encryptedSmtpPassword = encryptedSmtpPassword;
        this.smtpStarttlsEnabled = smtpStarttlsEnabled;
        this.smtpSslEnabled = smtpSslEnabled;
        this.status = SenderStatus.PENDING;
    }

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getEmail() {
        return email;
    }

    public String getSmtpHost() {
        return smtpHost;
    }

    public Integer getSmtpPort() {
        return smtpPort;
    }

    public String getSmtpUsername() {
        return smtpUsername;
    }

    public String getEncryptedSmtpPassword() {
        return encryptedSmtpPassword;
    }

    public boolean isSmtpStarttlsEnabled() {
        return smtpStarttlsEnabled;
    }

    public boolean isSmtpSslEnabled() {
        return smtpSslEnabled;
    }

    public SenderStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void updateStatus(SenderStatus status) {
        this.status = status;
    }
}
