package com.msms.campaign_service.outbox;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "outbox_message")
@NoArgsConstructor
@Getter
@Setter
public class OutboxMessage {

    @Id
    @Column(name = "event_id",nullable = false)
    private UUID eventId;

    @Version
    @Column(nullable = false)
    private Long version;

    @Column(name = "campaign_key",nullable = false,length = 100)
    private String campaignKey;

    @Column(name = "event_type",nullable = false,length = 100)
    private String eventType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OutboxDestination destination;

    // Kafka topic name or an SQS queue identifier
    @Column(name="destination_name",nullable = false,length = 512)
    private String destinationName;

    @Column(nullable = false,columnDefinition = "text")
    private String payload;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false,length = 20)
    private OutboxStatus status;

    @Column(nullable = false)
    private Integer attempts=0;

    @Column(name="next_attempt_at", nullable = false)
    private Instant nextAttemptAt;

    @Column(name = "last_error",length = 100)
    private String lastError;

    @Column(name = "created_at",nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "published_at")
    private Instant publishedAt;

    public static OutboxMessage pending(
            UUID eventId,
            String campaignKey,
            String eventType,
            OutboxDestination destination,
            String destinationName,
            String payload) {

        Instant now = Instant.now();

        OutboxMessage message = new OutboxMessage();
        message.eventId = eventId;
        message.campaignKey = campaignKey;
        message.eventType = eventType;
        message.destination = destination;
        message.destinationName = destinationName;
        message.payload = payload;
        message.status = OutboxStatus.PENDING;
        message.attempts = 0;
        message.nextAttemptAt = now;
        message.createdAt = now;

        return message;
    }

    public void markPublished(){
        status = OutboxStatus.PUBLISHED;
        publishedAt = Instant.now();
        lastError =null;
    }

    public void recordFailure( String error, Instant retryAt, int maxAttempts){
        attempts++;

        lastError = (error == null)
                ? "Unknown publishing failure"
                : error.substring(0, Math.max(error.length(),1000));

        if(attempts >= maxAttempts){
            status = OutboxStatus.FAILED;
        }else {
            nextAttemptAt = retryAt;
        }
    }

}
