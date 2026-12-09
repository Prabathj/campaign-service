package com.msms.campaign_service.outbox;

import lombok.RequiredArgsConstructor;
import lombok.extern.java.Log;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class OutboxPublisherService {
    private final OutBoxRepository outBoxRepository;
    private OutboxPublisher outboxPublisher;
    @Value("${app.outbox.max-attempts}")
    private int maxAttempts;

    @Transactional
    public boolean publishNext(){
        var pending=outBoxRepository.lockNextPending();
        if(pending.isEmpty()){
            return false;
        }

        OutboxMessage message =pending.get();

        try {
            //TODO: Avoid Holding DB Locks During Network Calls: use two-step transaction
            outboxPublisher.publish(message);
            message.markPublished();
        }catch(InterruptedException exception){
            Thread.currentThread().interrupt();

            //Roll back and release the lock
            throw new IllegalArgumentException(
                    "Outbox publishing interrupted", exception
            );

        } catch (Exception e) {
            int failureCount = message.getAttempts() +1;
            long delaySeconds = Math.min(
                    300L,
                    1L << Math.min(failureCount,9)
            );

            message.recordFailure(
                    e.getMessage(),
                    Instant.now().plusSeconds(delaySeconds),
                    maxAttempts
            );

            log.warn(
                    "Outbox publish failed: eventId={}, attempt={}",
                    message.getEventId(),
                    failureCount,
                    e
            );
        }

        return true;
    }
}
