package com.msms.campaign_service.idempotency;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="consumed_event")
@NoArgsConstructor
public class ConsumedEvent {
    @Id
    @Column(name = "event_id",nullable = false)
    private UUID eventId;

    @Column(name = "event_type",nullable = false,length = 100)
    private String eventType;

    @Column(name = "consumed_at",nullable = false,updatable = false)
    private Instant consumedAt;
}
