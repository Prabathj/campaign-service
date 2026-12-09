package com.msms.campaign_service.messaging.contract;

public interface EventPayload {
    String getCampaignKey();
    String getEventType();
}
