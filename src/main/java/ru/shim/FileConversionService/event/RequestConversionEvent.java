package ru.shim.FileConversionService.event;

import java.util.UUID;

public record RequestConversionEvent(
        UUID eventId,
        UUID sagaId,
        StorageLocationDto source
) {
}
