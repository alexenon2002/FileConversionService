package ru.shim.FileConversionService.event;

public record ConversionError(ErrorCode code, String message) {
}
