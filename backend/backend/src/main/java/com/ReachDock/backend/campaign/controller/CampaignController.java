
package com.ReachDock.backend.campaign.controller;

import com.ReachDock.backend.campaign.dto.CampaignResponse;
import com.ReachDock.backend.campaign.dto.CreateCampaignRequest;
import com.ReachDock.backend.campaign.service.CampaignService;
import com.ReachDock.backend.campaign.service.CsvRecipientService;

import com.ReachDock.backend.user.entity.User;
import com.ReachDock.backend.user.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/campaigns")
public class CampaignController {

    private final CampaignService campaignService;
    private final CsvRecipientService csvRecipientService;
    private final UserService userService;

    public CampaignController(
            CampaignService campaignService,
            CsvRecipientService csvRecipientService,
            UserService userService
    ) {
        this.campaignService = campaignService;
        this.csvRecipientService = csvRecipientService;
        this.userService = userService;
    }

    // CREATE CAMPAIGN
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CampaignResponse> createCampaign(

            @AuthenticationPrincipal OidcUser oidcUser,

            @Valid @RequestPart("request")
            CreateCampaignRequest request,

            @RequestPart("file")
            MultipartFile file
    ) {

        UUID userId = getAuthenticatedUserId(oidcUser);

        List<String> recipients =
                csvRecipientService.parseAndValidate(file);

        CampaignResponse response =
                campaignService.createCampaign(
                        userId,
                        request,
                        recipients
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // GET ALL CAMPAIGNS
    @GetMapping
    public ResponseEntity<List<CampaignResponse>> getAllCampaigns(
            @AuthenticationPrincipal OidcUser oidcUser
    ) {

        UUID userId = getAuthenticatedUserId(oidcUser);

        return ResponseEntity.ok(
                campaignService.getAllCampaigns(userId)
        );
    }

    // GET ONE CAMPAIGN
    @GetMapping("/{campaignId}")
    public ResponseEntity<CampaignResponse> getCampaign(
            @AuthenticationPrincipal OidcUser oidcUser,
            @PathVariable UUID campaignId
    ) {

        UUID userId = getAuthenticatedUserId(oidcUser);

        return ResponseEntity.ok(
                campaignService.getCampaign(userId, campaignId)
        );
    }

    // CANCEL CAMPAIGN
    @PostMapping("/{campaignId}/cancel")
    public ResponseEntity<CampaignResponse> cancelCampaign(
            @AuthenticationPrincipal OidcUser oidcUser,
            @PathVariable UUID campaignId
    ) {

        UUID userId = getAuthenticatedUserId(oidcUser);

        return ResponseEntity.ok(
                campaignService.cancelCampaign(userId, campaignId)
        );
    }

    // DELETE CAMPAIGN
    @DeleteMapping("/{campaignId}")
    public ResponseEntity<Void> deleteCampaign(
            @AuthenticationPrincipal OidcUser oidcUser,
            @PathVariable UUID campaignId
    ) {

        UUID userId = getAuthenticatedUserId(oidcUser);

        campaignService.deleteCampaign(userId, campaignId);

        return ResponseEntity.noContent().build();
    }

    private UUID getAuthenticatedUserId(OidcUser oidcUser) {

        if (oidcUser == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required"
            );
        }

        User user = userService.findByGoogleSub(
                oidcUser.getSubject()
        );

        if (user == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authenticated user not found"
            );
        }

        return user.getId();
    }
}
