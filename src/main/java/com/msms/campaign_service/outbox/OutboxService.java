package com.msms.campaign_service.outbox;

import com.msms.campaign_service.messaging.contract.EventEnvelope;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OutboxService{
    private final OutBoxRepository outBoxRepository;
    private final JsonMapper jsonMapper;

    @Transactional(propagation = Propagation.MANDATORY)
    public <T> UUID enqueue(
            String campaignKey,
            String eventType,
            OutboxDestination destination,
            String destinationName,
            String correlationId,
            T data
    ){
        UUID eventId=UUID.randomUUID();
        EventEnvelope<T> envelope=new EventEnvelope<>(
                eventId,
                eventType,
                1,
                Instant.now(),
                campaignKey,
                correlationId,
                data
        );

        String payload =jsonMapper.writeValueAsString(envelope);

        OutboxMessage message =OutboxMessage.pending(
                eventId,
                campaignKey,
                eventType,
                destination,
                destinationName,
                payload
        );

        outBoxRepository.save(message);

        return eventId;
    }
}
