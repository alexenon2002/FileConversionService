--liquibase formatted sql
--changeset student:003_fix_inbox_status_check

ALTER TABLE inbox_messages DROP CONSTRAINT IF EXISTS inbox_messages_status_check;

ALTER TABLE inbox_messages ADD CONSTRAINT inbox_messages_status_check
    CHECK (status IN ('RECEIVED','PROCESSING','FAILED','COMPLETED'));