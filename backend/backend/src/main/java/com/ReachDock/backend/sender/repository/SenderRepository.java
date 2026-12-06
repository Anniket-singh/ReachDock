package com.ReachDock.backend.sender.repository;

import com.ReachDock.backend.sender.entity.Sender;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SenderRepository extends JpaRepository<Sender, UUID> {

    List<Sender> findAllByUserIdOrderByCreatedAtDesc(UUID userId);

    Optional<Sender> findByIdAndUserId(UUID id, UUID userId);

    boolean existsByUserIdAndEmailIgnoreCase(
            UUID userId,
            String email
    );
}
