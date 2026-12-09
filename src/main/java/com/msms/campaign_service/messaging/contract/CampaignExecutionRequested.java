package com.msms.campaign_service.messaging.contract;

import java.util.UUID;
//Events added to SQS
public record CampaignExecutionRequested(
        String campaignKey,
        String accountId,
        UUID reservationId, // 	Identify the reserved credit
        String senderId,
        String messageText,
        long validRecords   // 	Expected recipient count for reconciliation
)implements  EventPayload {

    public static final String EVENT_TYPE = "CampaignExecutionRequested";

    @Override
    public String getCampaignKey() {
        return this.campaignKey;
    }

    @Override
    public String getEventType() {
        return EVENT_TYPE;
    }
}
