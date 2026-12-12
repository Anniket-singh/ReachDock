
package com.ReachDock.backend.email.repository;

import com.ReachDock.backend.email.entity.Email;
import org.springframework.data.jpa.repository.JpaRepository;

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
}
