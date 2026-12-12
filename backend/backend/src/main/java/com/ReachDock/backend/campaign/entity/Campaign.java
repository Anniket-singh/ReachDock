
package com.ReachDock.backend.campaign.entity;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "campaigns")
public class Campaign {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "sender_id", nullable = false)
    private UUID senderId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, length = 998)
    private String subject;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String body;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CampaignStatus status;

    @Column(name = "scheduled_at")
    private Instant scheduledAt;

    @Column(name = "recipient_count", nullable = false)
    private int recipientCount;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Campaign() {
    }

    public Campaign(
            UUID userId,
            UUID senderId,
            String name,
            String subject,
            String body,
            Instant scheduledAt,
            int recipientCount
    ) {
        this.userId = userId;
        this.senderId = senderId;
        this.name = name;
        this.subject = subject;
        this.body = body;
        this.scheduledAt = scheduledAt;
        this.recipientCount = recipientCount;

        this.status = scheduledAt == null
                ? CampaignStatus.DRAFT
                : CampaignStatus.SCHEDULED;
    }

    public void cancel() {
        if (status != CampaignStatus.SCHEDULED) {
            throw new IllegalStateException(
                    "Only scheduled campaigns can be cancelled"
            );
        }

        this.status = CampaignStatus.CANCELLED;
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

    public String getName() {
        return name;
    }

    public String getSubject() {
        return subject;
    }

    public String getBody() {
        return body;
    }

    public CampaignStatus getStatus() {
        return status;
    }

    public Instant getScheduledAt() {
        return scheduledAt;
    }

    public int getRecipientCount() {
        return recipientCount;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
