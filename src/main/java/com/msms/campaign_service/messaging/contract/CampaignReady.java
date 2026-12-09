package com.msms.campaign_service.messaging.contract;

import java.math.BigDecimal;

public record CampaignReady(
        String campaignKey,
        long totalRecords,
        long validRecords,
        long invalidRecords,
        BigDecimal estimatedCost,
        String currency
)implements EventPayload {
    public static final String EVENT_TYPE= "CampaignReady";

    @Override
    public String getCampaignKey() {
        return this.campaignKey;
    }

    @Override
    public String getEventType() {
        return EVENT_TYPE;
    }
}
