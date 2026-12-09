--liquibase formatted sql
--changeset student:outbox_events

CREATE TABLE outbox_events
(
    id               UUID PRIMARY KEY,
    request_event_id UUID         NOT NULL UNIQUE,
    payload          JSONB        NOT NULL,
    status           VARCHAR(100) NOT NULL
        CHECK (status IN ('PENDING', 'SENT'))
                                           DEFAULT 'PENDING',
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT now(),
    sent_at          TIMESTAMPTZ,
    CONSTRAINT uq_outbox_request UNIQUE (request_event_id)
);