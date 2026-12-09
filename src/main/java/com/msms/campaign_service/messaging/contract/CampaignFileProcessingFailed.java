package com.msms.campaign_service.messaging.contract;

public record CampaignFileProcessingFailed(
        String campaignKey,
        String reason
)implements EventPayload {
    public static final String EVENT_TYPE = "CampaignFileProcessingFailed";

    @Override
    public String getCampaignKey() {
        return this.campaignKey;
    }

    @Override
    public String getEventType() {
        return EVENT_TYPE;
    }
}
