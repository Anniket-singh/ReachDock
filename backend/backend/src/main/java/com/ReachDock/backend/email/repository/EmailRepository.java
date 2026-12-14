package com.ReachDock.backend.email.repository;

import com.ReachDock.backend.email.entity.Email;
import com.ReachDock.backend.email.entity.EmailStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.data.domain.Pageable;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmailRepository extends JpaRepository<Email, UUID> {

    List<Email> findAllByUserIdOrderByCreatedAtDesc(UUID userId);

    Optional<Email> findByIdAndUserId(UUID id, UUID userId);

    List<Email> findAllByCampaignIdAndUserId(
            UUID campaignId,
            UUID userId
    );

    List<Email> findTop50ByStatusAndScheduledAtLessThanEqualOrderByScheduledAtAsc(
            EmailStatus status,
            Instant now
    );

    @Modifying
    @Query("""
    UPDATE Email e
    SET e.status = :sending,
        e.lockedAt = :now,
        e.attempts = e.attempts + 1
    WHERE e.id = :emailId
      AND e.status = :scheduled
      AND COALESCE(e.nextAttemptAt, e.scheduledAt) <= :now
""")
    int claimEmail(
            @Param("emailId") UUID emailId,
            @Param("scheduled") EmailStatus scheduled,
            @Param("sending") EmailStatus sending,
            @Param("now") Instant now
    );

    @Modifying
    @Query("""
    UPDATE Email e
    SET e.status = :sent,
        e.sentAt = :now,
        e.lockedAt = null,
        e.nextAttemptAt = null,
        e.lastError = null
    WHERE e.id = :emailId
      AND e.status = :sending
""")
    int markEmailAsSent(
            @Param("emailId") UUID emailId,
            @Param("sending") EmailStatus sending,
            @Param("sent") EmailStatus sent,
            @Param("now") Instant now
    );

    @Modifying
    @Query("""
    UPDATE Email e
    SET e.status = :scheduled,
        e.nextAttemptAt = :nextAttempt,
        e.lastError = :error,
        e.lockedAt = null
    WHERE e.id = :emailId
      AND e.status = :sending
      AND e.attempts < :maxAttempts
""")
    int scheduleRetry(
            @Param("emailId") UUID emailId,
            @Param("sending") EmailStatus sending,
            @Param("scheduled") EmailStatus scheduled,
            @Param("nextAttempt") Instant nextAttempt,
            @Param("error") String error,
            @Param("maxAttempts") int maxAttempts
    );

    @Modifying
    @Query("""
    UPDATE Email e
    SET e.status = :failed,
        e.failedAt = :now,
        e.lastError = :error,
        e.lockedAt = null
    WHERE e.id = :emailId
      AND e.status = :sending
""")
    int markEmailAsFailed(
            @Param("emailId") UUID emailId,
            @Param("sending") EmailStatus sending,
            @Param("failed") EmailStatus failed,
            @Param("now") Instant now,
            @Param("error") String error
    );

    @Modifying
    @Query("""
    UPDATE Email e
    SET e.status = :scheduled,
        e.nextAttemptAt = :nextAttempt,
        e.attempts = CASE
            WHEN e.attempts > 0 THEN e.attempts - 1
            ELSE 0
        END,
        e.lockedAt = null
    WHERE e.id = :emailId
      AND e.status = :sending
""")
    int deferForRateLimit(
            @Param("emailId") UUID emailId,
            @Param("sending") EmailStatus sending,
            @Param("scheduled") EmailStatus scheduled,
            @Param("nextAttempt") Instant nextAttempt
    );

    @Modifying
    @Query("""
    UPDATE Email e
    SET e.status = :scheduled,
        e.nextAttemptAt = :now,
        e.lockedAt = null,
        e.lastError = 'Worker lease expired; delivery requires recovery'
    WHERE e.status = :sending
      AND e.lockedAt < :cutoff
""")
    int recoverStaleSending(
            @Param("sending") EmailStatus sending,
            @Param("scheduled") EmailStatus scheduled,
            @Param("cutoff") Instant cutoff,
            @Param("now") Instant now
    );

    @Query("""
    SELECT e FROM Email e
    WHERE e.status = :scheduled
      AND COALESCE(e.nextAttemptAt, e.scheduledAt) <= :now
    ORDER BY COALESCE(e.nextAttemptAt, e.scheduledAt)
""")
    List<Email> findDueForRecovery(
            @Param("scheduled") EmailStatus scheduled,
            @Param("now") Instant now,
            Pageable pageable
    );
}