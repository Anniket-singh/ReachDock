
package com.ReachDock.backend.campaign.repository;

import com.ReachDock.backend.campaign.entity.Campaign;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CampaignRepository
        extends JpaRepository<Campaign, UUID> {

    List<Campaign> findAllByUserIdOrderByCreatedAtDesc(UUID userId);

    Optional<Campaign> findByIdAndUserId(UUID id, UUID userId);
}
