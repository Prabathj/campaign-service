CREATE TABLE campaign (
                          campaign_key VARCHAR(30) PRIMARY KEY,
                          version BIGINT NOT NULL DEFAULT 0,

                          customer_id VARCHAR(255) NOT NULL,
                          account_id VARCHAR(30) NOT NULL,

                          name VARCHAR(150) NOT NULL,
                          sender_id VARCHAR(50) NOT NULL,
                          message_text TEXT NOT NULL,

                          status VARCHAR(40) NOT NULL,
                          s3_object_key VARCHAR(1024) NOT NULL,
                          s3_version_id VARCHAR(1024),

                          total_records BIGINT NOT NULL DEFAULT 0,
                          valid_records BIGINT NOT NULL DEFAULT 0,
                          invalid_records BIGINT NOT NULL DEFAULT 0,
                          executed_records BIGINT NOT NULL DEFAULT 0,

                          estimated_cost NUMERIC(19, 4),
                          actual_cost NUMERIC(19, 4),
                          currency VARCHAR(3) NOT NULL,

                          reservation_id UUID,
                          reservation_request_id UUID,
                          execution_attempt_id UUID,
                          failure_reason VARCHAR(1000),

                          created_at TIMESTAMPTZ NOT NULL,
                          updated_at TIMESTAMPTZ NOT NULL,

                          CONSTRAINT campaign_status_check CHECK (
                              status IN (
                                         'CREATED',
                                         'UPLOADED',
                                         'PROCESSING',
                                         'PROCESSING_FAILED',
                                         'PROCESSED',
                                         'READY',
                                         'RESERVATION_PENDING',
                                         'DISPATCH_PENDING',
                                         'EXECUTING',
                                         'SETTLEMENT_PENDING',
                                         'COMPLETED',
                                         'FAILED'
                                  )
                              ),

                          CONSTRAINT campaign_counts_check CHECK (
                              total_records >= 0
                                  AND valid_records >= 0
                                  AND invalid_records >= 0
                                  AND executed_records >= 0
                              ),

                          CONSTRAINT campaign_costs_check CHECK (
                              (estimated_cost IS NULL OR estimated_cost >= 0)
                                  AND (actual_cost IS NULL OR actual_cost >= 0)
                              )
);

CREATE INDEX idx_campaign_customer_created
    ON campaign (customer_id, created_at DESC);

CREATE INDEX idx_campaign_status
    ON campaign (status);