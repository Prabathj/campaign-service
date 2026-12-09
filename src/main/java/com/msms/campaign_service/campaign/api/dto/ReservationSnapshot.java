package com.msms.campaign_service.campaign.api.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record ReservationSnapshot(
        String campaignKey,
        String customerId,
        String accountId,
        BigDecimal estimatedCost,
        String currency,
        UUID reservationRequestId
) {
}
