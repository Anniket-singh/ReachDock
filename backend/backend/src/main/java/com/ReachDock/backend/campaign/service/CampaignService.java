
package com.ReachDock.backend.campaign.service;

import com.ReachDock.backend.campaign.dto.CampaignResponse;
import com.ReachDock.backend.campaign.dto.CreateCampaignRequest;
import com.ReachDock.backend.campaign.entity.Campaign;
import com.ReachDock.backend.campaign.entity.CampaignStatus;
import com.ReachDock.backend.campaign.repository.CampaignRepository;

import com.ReachDock.backend.email.entity.Email;
import com.ReachDock.backend.email.entity.EmailStatus;
import com.ReachDock.backend.email.outbox.service.OutboxEventService;
import com.ReachDock.backend.email.repository.EmailRepository;

import com.ReachDock.backend.sender.entity.Sender;
import com.ReachDock.backend.sender.entity.SenderStatus;
import com.ReachDock.backend.sender.repository.SenderRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class CampaignService {

    private final CampaignRepository campaignRepository;
    private final EmailRepository emailRepository;
    private final SenderRepository senderRepository;
    private final CsvRecipientService csvRecipientService;
    private final OutboxEventService outboxEventService;

    public CampaignService(
            CampaignRepository campaignRepository,
            EmailRepository emailRepository,
            SenderRepository senderRepository,
            CsvRecipientService csvRecipientService,
            OutboxEventService outboxEventService
    ) {
        this.campaignRepository = campaignRepository;
        this.emailRepository = emailRepository;
        this.senderRepository = senderRepository;
        this.csvRecipientService = csvRecipientService;
        this.outboxEventService = outboxEventService;
    }

    // CREATE CAMPAIGN + GENERATE EMAILS
    @Transactional
    public CampaignResponse createCampaign(
            UUID userId,
            CreateCampaignRequest request,
            List<String> recipients
    ) {

        Sender sender = findActiveSender(userId, request.senderId());

        Instant scheduledAt = request.scheduledAt();

        if (scheduledAt != null && !scheduledAt.isAfter(Instant.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Campaign schedule must be in the future"
            );
        }

        Campaign campaign = new Campaign(
                userId,
                sender.getId(),
                request.name().trim(),
                request.subject().trim(),
                request.body(),
                scheduledAt,
                recipients.size()
        );

        Campaign savedCampaign = campaignRepository.save(campaign);

        List<Email> emails = recipients.stream()
                .map(recipient -> {

                    Email email = new Email(
                            userId,
                            sender.getId(),
                            savedCampaign.getId(),
                            recipient,
                            request.subject().trim(),
                            request.body()
                    );

                    if (scheduledAt != null) {
                        email.schedule(scheduledAt);
                    }

                    return email;
                })
                .toList();

        List<Email> savedEmails = emailRepository.saveAll(emails);

        if (scheduledAt != null) {
            savedEmails.forEach(
                    outboxEventService::recordScheduledEmail
            );
        }

        return CampaignResponse.from(savedCampaign);
    }

    // GET ALL CAMPAIGNS
    @Transactional(readOnly = true)
    public List<CampaignResponse> getAllCampaigns(UUID userId) {

        return campaignRepository
                .findAllByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(CampaignResponse::from)
                .toList();
    }

    // GET ONE CAMPAIGN
    @Transactional(readOnly = true)
    public CampaignResponse getCampaign(
            UUID userId,
            UUID campaignId
    ) {

        Campaign campaign = findOwnedCampaign(userId, campaignId);

        return CampaignResponse.from(campaign);
    }

    // CANCEL CAMPAIGN
    @Transactional
    public CampaignResponse cancelCampaign(
            UUID userId,
            UUID campaignId
    ) {

        Campaign campaign = findOwnedCampaign(userId, campaignId);

        try {
            campaign.cancel();
        } catch (IllegalStateException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    exception.getMessage()
            );
        }

        List<Email> emails =
                emailRepository.findAllByCampaignIdAndUserId(
                        campaignId,
                        userId
                );

        for (Email email : emails) {
            if (email.getStatus() == EmailStatus.SCHEDULED) {
                email.cancel();
            }
        }

        emailRepository.saveAll(emails);
        campaignRepository.save(campaign);

        return CampaignResponse.from(campaign);
    }

    // DELETE DRAFT OR CANCELLED CAMPAIGN
    @Transactional
    public void deleteCampaign(
            UUID userId,
            UUID campaignId
    ) {

        Campaign campaign = findOwnedCampaign(userId, campaignId);

        if (campaign.getStatus() != CampaignStatus.DRAFT
                && campaign.getStatus() != CampaignStatus.CANCELLED) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only draft or cancelled campaigns can be deleted"
            );
        }

        List<Email> emails =
                emailRepository.findAllByCampaignIdAndUserId(
                        campaignId,
                        userId
                );

        emailRepository.deleteAll(emails);

        campaignRepository.delete(campaign);
    }

    private Campaign findOwnedCampaign(
            UUID userId,
            UUID campaignId
    ) {

        return campaignRepository
                .findByIdAndUserId(campaignId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Campaign not found"
                ));
    }

    private Sender findActiveSender(
            UUID userId,
            UUID senderId
    ) {

        Sender sender = senderRepository
                .findByIdAndUserId(senderId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Sender account not found"
                ));

        if (sender.getStatus() != SenderStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Sender account must be verified before creating campaigns"
            );
        }

        return sender;
    }
}
