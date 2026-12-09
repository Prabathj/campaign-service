package com.msms.campaign_service.account;

public interface AccountClient {
    CreditReservationResponse reserveCredit(
            String accountId,
            String idempotencyKey,
            ReserveCreditRequest request
    );
}
