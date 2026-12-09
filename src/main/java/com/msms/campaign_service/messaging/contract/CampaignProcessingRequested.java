package com.msms.campaign_service.messaging.contract;

public record CampaignProcessingRequested(
        String campaignKey,
        String customerId,
        String accountId,
        String bucket,
        String objectKey,
        String versionId
)implements EventPayload {
    public static final String EVENT_TYPE = "CampaignProcessingRequested";

    @Override
    public String getCampaignKey() {
        return this.campaignKey;
    }

    @Override
    public String getEventType() {
        return EVENT_TYPE;
    }
}
