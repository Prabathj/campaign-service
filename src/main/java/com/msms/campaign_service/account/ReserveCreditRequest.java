package com.msms.campaign_service.account;

import java.math.BigDecimal;

public record ReserveCreditRequest(
        String campaignKey,
        String customerId,
        BigDecimal amount,
        String currency
) {
}
