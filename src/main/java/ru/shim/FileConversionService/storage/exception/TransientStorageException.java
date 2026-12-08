package ru.shim.FileConversionService.storage.exception;

public class TransientStorageException extends StorageException {
    public TransientStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
