package com.msms.campaign_service.campaign.application;

import com.msms.campaign_service.account.CreditReservationResponse;
import com.msms.campaign_service.campaign.api.dto.ReservationSnapshot;
import com.msms.campaign_service.campaign.domain.Campaign;
import com.msms.campaign_service.campaign.repository.CampaignRepository;
import com.msms.campaign_service.config.MessagingProperties;
import com.msms.campaign_service.error.CampaignNotFoundException;
import com.msms.campaign_service.messaging.contract.CampaignExecutionRequested;
import com.msms.campaign_service.outbox.OutboxDestination;
import com.msms.campaign_service.outbox.OutboxService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CampaignCreditReservationService {
    private final CampaignRepository campaignRepository;
    private final MessagingProperties messagingProperties;
    private final OutboxService outboxService;

    @Transactional
    public ReservationSnapshot prepareCreditReservation(String campaignKey, String customerId) {

        var campaign= campaignRepository.findCampaignByCampaignKeyAndCustomerId(campaignKey,customerId)
                .orElseThrow(() ->
                        new CampaignNotFoundException(campaignKey));

        UUID reservationId =campaign.beginCreditReservation();
        // Explicit flush resurface any error much sooner other than that not for any specific usage
        campaignRepository.flush();

        return new ReservationSnapshot(
                campaign.getCampaignKey(),
                campaign.getCustomerId(),
                campaign.getAccountId(),
                campaign.getEstimatedCost(),
                campaign.getCurrency(),
                reservationId
        );
    }

    @Transactional
    public void completeReservation(
            ReservationSnapshot snapshot,
            CreditReservationResponse response
    ){
        Campaign campaign = campaignRepository.findCampaignByCampaignKeyAndCustomerId(
                snapshot.campaignKey(),
                snapshot.customerId()
        ).orElseThrow(()->
                new CampaignNotFoundException(snapshot.campaignKey())
        );

        validateCreditReservationResponse( campaign , response);

        var applied=campaign.completeCreditReservation(
                snapshot.reservationRequestId(),
                response.reservationId()
        );

        // Retry Reservation request response
        if(!applied){
            return;
        }

        // Checks the existing @Version before creating the outbox row.
        campaignRepository.flush();

        saveCampaignExecutionCommand(campaign);

    }

    // TODO: Insufficient credit or Uncertain reservation outcome
    private void validateCreditReservationResponse(
            Campaign campaign,
            CreditReservationResponse response
    ){

        if(response ==null ||
            !response.accountId().equals(campaign.getAccountId()) ||
                !response.campaignKey().equals(campaign.getCampaignKey()) ||
                    response.reservationId() == null ||
                        response.amount() == null ||
                            response.amount().compareTo(campaign.getEstimatedCost()) !=0 ||
                                response.currency() == null ||
                                    response.currency().equals(campaign.getCurrency())
        ){
            throw new IllegalStateException(
                    "Account service returned mismatched reservation details"
            );
        }

    }

    private void saveCampaignExecutionCommand(Campaign campaign){
        CampaignExecutionRequested event=
                new CampaignExecutionRequested(
                        campaign.getCampaignKey(),
                        campaign.getAccountId(),
                        campaign.getReservationId(),
                        campaign.getSenderId(),
                        campaign.getMessageText(),
                        campaign.getValidRecords()
                );
        //TODO: Get this from filter
        String correlationId =UUID.randomUUID().toString();

        outboxService.enqueue(
                campaign.getCampaignKey(),
                CampaignExecutionRequested.EVENT_TYPE,
                OutboxDestination.SQS,
                messagingProperties.executionRequestedQueue(),
                correlationId,
                event
        );
    }

}
