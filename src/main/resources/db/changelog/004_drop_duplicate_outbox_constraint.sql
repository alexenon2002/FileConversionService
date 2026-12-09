--liquibase formatted sql
--changeset student:004-drop-duplicate-outbox-constraint

ALTER TABLE outbox_events
DROP
CONSTRAINT IF EXISTS outbox_events_request_event_id_key;
