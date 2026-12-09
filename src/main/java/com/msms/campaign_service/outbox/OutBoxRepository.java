package com.msms.campaign_service.outbox;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface OutBoxRepository extends JpaRepository<OutboxMessage, UUID> {

    //Bypass rows currently locked by other transactions instead of waiting or throwing an error
    @Query(value = """
            SELECT *
            FROM outbox_message
            WHERE status = 'PENDING'
              AND next_attempt_at <= CURRENT_TIMESTAMP
            ORDER BY created_at, event_id
            LIMIT 1
            FOR UPDATE SKIP LOCKED
            """,nativeQuery = true)
    Optional<OutboxMessage> lockNextPending();
}
