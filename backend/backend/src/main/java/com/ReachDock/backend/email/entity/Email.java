package com.ReachDock.backend.email.entity;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "emails")
public class Email {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "sender_id", nullable = false)
    private UUID senderId;

    @Column(name = "campaign_id")
    private UUID campaignId;

    @Column(nullable = false, length = 320)
    private String recipient;

    @Column(nullable = false, length = 998)
    private String subject;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String body;

    @Column(name = "scheduled_at")
    private Instant scheduledAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EmailStatus status;

    @Column(nullable = false)
    private int attempts;

    @Column(name = "locked_at")
    private Instant lockedAt;

    @Column(name = "sent_at")
    private Instant sentAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "next_attempt_at")
    private Instant nextAttemptAt;

    @Column(name = "last_error", columnDefinition = "TEXT")
    private String lastError;

    @Column(name = "failed_at")
    private Instant failedAt;

    protected Email() {
    }

    public Email(
            UUID userId,
            UUID senderId,
            String recipient,
            String subject,
            String body
    ) {
        this.userId = userId;
        this.senderId = senderId;
        this.recipient = recipient;
        this.subject = subject;
        this.body = body;
        this.status = EmailStatus.DRAFT;
        this.attempts = 0;
    }

    public Email(
            UUID userId,
            UUID senderId,
            UUID campaignId,
            String recipient,
            String subject,
            String body
    ) {
        this.userId = userId;
        this.senderId = senderId;
        this.campaignId = campaignId;
        this.recipient = recipient;
        this.subject = subject;
        this.body = body;
        this.status = EmailStatus.DRAFT;
        this.attempts = 0;
    }

    public void updateContent(
            UUID senderId,
            String recipient,
            String subject,
            String body
    ) {
        if (status != EmailStatus.DRAFT) {
            throw new IllegalStateException(
                    "Only draft emails can be updated"
            );
        }

        this.senderId = senderId;
        this.recipient = recipient;
        this.subject = subject;
        this.body = body;
    }

    public void schedule(Instant scheduledAt) {
        if (status != EmailStatus.DRAFT) {
            throw new IllegalStateException(
                    "Only draft emails can be scheduled"
            );
        }

        if (!scheduledAt.isAfter(Instant.now())) {
            throw new IllegalArgumentException(
                    "Scheduled time must be in the future"
            );
        }

        this.scheduledAt = scheduledAt;
        this.status = EmailStatus.SCHEDULED;
    }

    public void cancel() {
        if (status != EmailStatus.SCHEDULED) {
            throw new IllegalStateException(
                    "Only scheduled emails can be cancelled"
            );
        }

        this.status = EmailStatus.CANCELLED;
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

    public UUID getSenderId() {
        return senderId;
    }

    public UUID getCampaignId() { return campaignId; }

    public String getRecipient() {
        return recipient;
    }

    public String getSubject() {
        return subject;
    }

    public String getBody() {
        return body;
    }

    public Instant getScheduledAt() {
        return scheduledAt;
    }

    public EmailStatus getStatus() {
        return status;
    }

    public int getAttempts() {
        return attempts;
    }

    public Instant getLockedAt() {
        return lockedAt;
    }

    public Instant getSentAt() {
        return sentAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Instant getNextAttemptAt() {
        return nextAttemptAt;
    }

    public String getLastError() {
        return lastError;
    }

    public Instant getFailedAt() {
        return failedAt;
    }
}
