package dev.codesoapbox.backity.core.backup.application.exceptions;

public class StorageConnectionWriteFailedException extends RuntimeException {

    public StorageConnectionWriteFailedException(String message) {
        super(message);
    }

    public StorageConnectionWriteFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}
