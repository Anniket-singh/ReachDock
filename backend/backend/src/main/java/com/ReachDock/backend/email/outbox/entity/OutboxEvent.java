package com.ReachDock.backend.email.outbox.entity;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "outbox_events")
public class OutboxEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "email_id", nullable = false)
    private UUID emailId;

    @Column(name = "event_type", nullable = false)
    private String eventType;

    @Column(name = "scheduled_at", nullable = false)
    private Instant scheduledAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OutboxStatus status;

    @Column(nullable = false)
    private int attempts;

    @Column(name = "locked_at")
    private Instant lockedAt;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(name = "last_error")
    private String lastError;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected OutboxEvent() {}

    public OutboxEvent(UUID emailId, Instant scheduledAt) {
        this.emailId = emailId;
        this.scheduledAt = scheduledAt;
        this.eventType = "EMAIL_SCHEDULED";
        this.status = OutboxStatus.PENDING;
        this.attempts = 0;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }

    public void markProcessing() {
        status = OutboxStatus.PROCESSING;
        lockedAt = Instant.now();
        attempts++;
    }

    public void markPublished() {
        status = OutboxStatus.PUBLISHED;
        publishedAt = Instant.now();
        lockedAt = null;
        lastError = null;
    }

    public void markPending(String error) {
        status = OutboxStatus.PENDING;
        lockedAt = null;
        lastError = error;
    }

    public UUID getId() {
        return id;
    }

    public UUID getEmailId() {
        return emailId;
    }

    public Instant getScheduledAt() {
        return scheduledAt;
    }

    public OutboxStatus getStatus() {
        return status;
    }

    public int getAttempts() {
        return attempts;
    }

    public Instant getLockedAt() {
        return lockedAt;
    }
}