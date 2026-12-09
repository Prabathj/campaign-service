package com.msms.campaign_service.account;

import java.math.BigDecimal;
import java.util.UUID;

public record CreditReservationResponse(
        UUID reservationId,
        String campaignKey,
        String accountId,
        BigDecimal amount,
        String currency
) {
}
