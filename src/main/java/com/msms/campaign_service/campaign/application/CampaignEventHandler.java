package com.msms.campaign_service.campaign.application;

import com.msms.campaign_service.campaign.domain.Campaign;
import com.msms.campaign_service.campaign.repository.CampaignRepository;
import com.msms.campaign_service.error.CampaignNotFoundException;
import com.msms.campaign_service.idempotency.ConsumedEventRepository;
import com.msms.campaign_service.messaging.contract.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CampaignEventHandler {
    private final CampaignRepository campaignRepository;
    private final ConsumedEventRepository consumedEventRepository;


    @Transactional
    public void handleCampaignReady(
            EventEnvelope<CampaignReady> envelope
    ){
        validate(envelope);

        int registeredConsumedEvents=consumedEventRepository.register(
                envelope.eventId(),envelope.eventType());

        if(registeredConsumedEvents==0){
            log.debug("Ignoring duplicate eventId={}",envelope.eventId());
            return;
        }

        Campaign campaign =campaignRepository.findById(envelope.campaignKey())
                .orElseThrow(()-> new CampaignNotFoundException(envelope.campaignKey()));

        campaign.markReady(
                envelope.data().totalRecords(),
                envelope.data().validRecords(),
                envelope.data().invalidRecords(),
                envelope.data().estimatedCost(),
                envelope.data().currency()
        );
    }

    @Transactional
    public void handleProcessingFailed(
            EventEnvelope<CampaignFileProcessingFailed> envelope
    ){

        validate(envelope);
        int registeredConsumedEvents=consumedEventRepository
                .register(envelope.eventId(), envelope.eventType());
        if(registeredConsumedEvents==0){
            log.debug("Ignoring duplicate eventId={}",envelope.eventId());
            return;
        }

        Campaign campaign =campaignRepository.findById(envelope.campaignKey())
                .orElseThrow(()-> new CampaignNotFoundException(envelope.campaignKey()));
        campaign.markProcessingFailed(envelope.data().reason());
    }

    private <T extends EventPayload> void validate(
            EventEnvelope<T> envelop
    ){
        if(envelop ==null ||
                envelop.eventId() ==null || envelop.campaignKey() ==null
                || envelop.campaignKey().isBlank() || envelop.data() ==null

        ){
            throw new IllegalArgumentException("Missing required event fields");
        }
        if(!envelop.eventType().equals(envelop.data().getEventType())){
            throw new IllegalArgumentException("Unexpected event type");
        }

        if(envelop.schemaVersion() !=1){
            throw new IllegalArgumentException("Unsupported schema version");
        }

        if(!envelop.campaignKey().equals(envelop.data().getCampaignKey())){
            throw new IllegalArgumentException(
                    "Envelope and payload campaign keys do not match");
        }
    }
}
