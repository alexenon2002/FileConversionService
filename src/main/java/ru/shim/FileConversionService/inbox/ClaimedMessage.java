package ru.shim.FileConversionService.inbox;

import java.util.UUID;

public interface ClaimedMessage {
    UUID getEventId();

    String getPayload();
}
