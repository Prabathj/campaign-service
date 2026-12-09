package com.msms.campaign_service.campaign.domain;

public enum CampaignStatus {
    CREATED,
    UPLOADED,
    PROCESSING,
    PROCESSING_FAILED,
    READY,
    RESERVATION_PENDING,
    QUEUED,
    DISPATCH_PENDING,
    EXECUTING,
    SETTLEMENT_PENDING,
    COMPLETED,
    FAILED
}
