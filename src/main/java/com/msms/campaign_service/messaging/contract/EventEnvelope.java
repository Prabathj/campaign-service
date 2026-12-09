package com.msms.campaign_service.messaging.contract;


import java.time.Instant;
import java.util.UUID;

public record EventEnvelope<T>(
        UUID eventId,
        String eventType,
        int schemaVersion,
        Instant occurredAt,
        String campaignKey,
        String correlationId,
        T data
) {
}
