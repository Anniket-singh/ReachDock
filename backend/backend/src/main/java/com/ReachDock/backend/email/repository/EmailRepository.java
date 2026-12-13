package com.ReachDock.backend.email.repository;

import com.ReachDock.backend.email.entity.Email;
import com.ReachDock.backend.email.entity.EmailStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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
              AND e.scheduledAt <= :now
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
                e.lockedAt = null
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
            SET e.status = :failed,
                e.lockedAt = null
            WHERE e.id = :emailId
              AND e.status = :sending
            """)
    int markEmailAsFailed(
            @Param("emailId") UUID emailId,
            @Param("sending") EmailStatus sending,
            @Param("failed") EmailStatus failed
    );
}