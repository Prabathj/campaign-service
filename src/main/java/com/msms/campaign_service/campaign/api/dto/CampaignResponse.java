package com.msms.campaign_service.campaign.api.dto;

import com.msms.campaign_service.campaign.domain.Campaign;
import com.msms.campaign_service.campaign.domain.CampaignStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record CampaignResponse(
        String campaignKey,
        String accountId,
        String name,
        String senderId,
        String messageText,
        CampaignStatus status,
        Long totalRecords,
        Long validRecords,
        Long invalidRecords,
        Long executedRecords,
        String currency,
        BigDecimal actualCost,
        BigDecimal estimatedCost,
        Instant cratedAt,
        Instant updatedAt
){
    public static CampaignResponse from(Campaign campaign){
        return new CampaignResponse(
                campaign.getCampaignKey(),
                campaign.getAccountId(),
                campaign.getName(),
                campaign.getSenderId(),
                campaign.getMessageText(),
                campaign.getStatus(),
                campaign.getTotalRecords(),
                campaign.getValidRecords(),
                campaign.getInvalidRecords(),
                campaign.getExecutedRecords(),
                campaign.getCurrency(),
                campaign.getEstimatedCost(),
                campaign.getActualCost(),
                campaign.getCreatedAt(),
                campaign.getUpdatedAt()
        );
    }

}
