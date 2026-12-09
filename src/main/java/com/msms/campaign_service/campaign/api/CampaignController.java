package com.msms.campaign_service.campaign.api;

import com.msms.campaign_service.account.CreditReservationResponse;
import com.msms.campaign_service.campaign.api.dto.CampaignResponse;
import com.msms.campaign_service.campaign.api.dto.CreateCampaignRequest;
import com.msms.campaign_service.campaign.api.dto.CreateCampaignResponse;
import com.msms.campaign_service.campaign.application.CampaignService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/campaign")
@RequiredArgsConstructor
// TODO: Handle idempotence for all requests
public class CampaignController {
    private final CampaignService campaignService;

    @PostMapping
    public ResponseEntity<CreateCampaignResponse> createCampaign(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateCampaignRequest request
    ){

        CreateCampaignResponse response = campaignService.createCampaign(
                jwt.getSubject(),
                request
        );

        URI location =URI.create(
                "/api/v1/campaign/" +response.campaign().campaignKey()
        );

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{campaign_key}")
    @ResponseStatus(HttpStatus.OK)
    public CampaignResponse getCampaign(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("campaign_key") String campaignKey
    ){

        return campaignService.getCampaign(
                jwt.getSubject(),
                campaignKey
        );
    }

    @PostMapping("/{campaign_key}/upload-confirmation")
    public CampaignResponse confirmUpload(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("campaign_key") String campaignKey
    ){

        return campaignService.confirmUpload(
                campaignKey,
                jwt.getSubject()
        );

    }

    @PostMapping("/{campaign_key}/process")
    public ResponseEntity<CampaignResponse> process(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("campaign_key") String campaignKey
    ){

        CampaignResponse response =campaignService.process(
                jwt.getSubject(),
                campaignKey
        );
        return ResponseEntity.accepted().body(response);
    }

    @PostMapping("/{campaign_key}/start")
    public ResponseEntity<CreditReservationResponse> start(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("campaign_key") String campaignKey
    ){
        CreditReservationResponse response =campaignService.start(
                campaignKey,
                jwt.getSubject()
        );
        return ResponseEntity.accepted().body(response);
    }
}
