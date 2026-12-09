package com.msms.campaign_service.account;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.client.OAuth2AuthorizeRequest;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class RestAccountClient implements  AccountClient{

    private final RestClient restClient;
    private final OAuth2AuthorizedClientManager authorizedClientManager;

    public RestAccountClient(
            @Qualifier("accountRestClient")
            RestClient restClient,
            @Qualifier("accountAuthorizedClientManager")
            OAuth2AuthorizedClientManager authorizedClientManager
    ) {
        this.restClient = restClient;
        this.authorizedClientManager = authorizedClientManager;
    }

    @Override
    public CreditReservationResponse reserveCredit(
            String accountId,
            String idempotencyKey,
            ReserveCreditRequest request
    ) {

        // The interceptor set in RestClient automatically fetches the token, supplies the principal,
        // caches it, and maps the 'Authorization: Bearer' header automatically!
        CreditReservationResponse response=
            restClient.post()
                    .uri("/api/v1/accounts/{accountId}/reservations",accountId)
                    .header("Idempotency-Key", idempotencyKey)
                    .body(request)
                    .retrieve()
                    .body(CreditReservationResponse.class);

        if(response ==null){
            throw new IllegalStateException("Account service returned an empty reservation response");
        }

        return response;
    }
}
