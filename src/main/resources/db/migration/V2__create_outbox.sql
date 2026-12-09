CREATE TABLE outbox_message (
                                event_id UUID PRIMARY KEY,
                                version BIGINT NOT NULL DEFAULT 0,

                                campaign_key VARCHAR(100) NOT NULL,
                                event_type VARCHAR(100) NOT NULL,

                                destination VARCHAR(20) NOT NULL,
                                destination_name VARCHAR(512) NOT NULL,
                                payload TEXT NOT NULL,

                                status VARCHAR(20) NOT NULL,
                                attempts INTEGER NOT NULL DEFAULT 0,
                                next_attempt_at TIMESTAMPTZ NOT NULL,
                                last_error VARCHAR(1000),

                                created_at TIMESTAMPTZ NOT NULL,
                                published_at TIMESTAMPTZ,

                                CONSTRAINT outbox_destination_check CHECK (
                                    destination IN ('KAFKA', 'SQS')
                                    ),

                                CONSTRAINT outbox_status_check CHECK (
                                    status IN ('PENDING', 'PUBLISHED', 'FAILED')
                                    ),

                                CONSTRAINT outbox_attempts_check CHECK (
                                    attempts >= 0
                                    )
);

CREATE INDEX idx_outbox_pending
    ON outbox_message (next_attempt_at, created_at, event_id)
    WHERE status = 'PENDING';