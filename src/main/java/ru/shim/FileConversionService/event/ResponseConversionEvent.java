package ru.shim.FileConversionService.event;

import java.util.UUID;

public record ResponseConversionEvent(
        UUID resultEventId,
        UUID requestEventId,
        UUID sagaId,
        StorageLocationDto result,
        ConversionError error,
        ConversionStatus status
) {
}
