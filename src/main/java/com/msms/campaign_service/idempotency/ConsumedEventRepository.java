package com.msms.campaign_service.idempotency;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface ConsumedEventRepository extends JpaRepository<ConsumedEvent, UUID> {

    @Modifying(clearAutomatically = true,flushAutomatically = true)
    @Query(value = """
            INSERT INTO consumed_event(event_id,event_type)
                        VALUES(:eventId,:eventType)
                                    ON CONFLICT(event_id) DO NOTHING
            """, nativeQuery = true
    )
    int register(
           @Param("eventId") UUID eventId,
           @Param("eventType") String eventType
    );

}
