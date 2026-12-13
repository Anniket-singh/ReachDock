package com.ReachDock.backend.email.outbox.repository;

import com.ReachDock.backend.email.outbox.entity.OutboxEvent;
import com.ReachDock.backend.email.outbox.entity.OutboxStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface OutboxEventRepository
        extends JpaRepository<OutboxEvent, UUID> {

    List<OutboxEvent> findTop100ByStatusOrderByCreatedAtAsc(
            OutboxStatus status
    );

    @Modifying
    @Query("""
        UPDATE OutboxEvent o
        SET o.status = :processing,
            o.lockedAt = :now,
            o.attempts = o.attempts + 1
        WHERE o.id = :id
          AND o.status = :pending
    """)
    int claim(
            @Param("id") UUID id,
            @Param("pending") OutboxStatus pending,
            @Param("processing") OutboxStatus processing,
            @Param("now") Instant now
    );

    @Modifying
    @Query("""
        UPDATE OutboxEvent o
        SET o.status = :pending,
            o.lockedAt = null
        WHERE o.status = :processing
          AND o.lockedAt < :cutoff
    """)
    int releaseStaleEvents(
            @Param("processing") OutboxStatus processing,
            @Param("pending") OutboxStatus pending,
            @Param("cutoff") Instant cutoff
    );
}