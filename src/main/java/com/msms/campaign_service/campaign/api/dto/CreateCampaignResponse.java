package com.msms.campaign_service.campaign.api.dto;

import com.msms.campaign_service.campaign.domain.Campaign;
import lombok.Builder;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Builder
public record CreateCampaignResponse(
        CampaignResponse campaign,
        String uploadUrl,
        Instant uploadUrlExpiresAt,
        Map<String, List<String>> requiredHeaders
) {
}
