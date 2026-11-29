package dev.codesoapbox.backity.core.backup.application.exceptions;

import dev.codesoapbox.backity.core.storageconnection.domain.FilePath;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnection;

public class FileWriteWasCanceledException extends RuntimeException {

    public FileWriteWasCanceledException(FilePath filePath, StorageConnection storageConnection) {
        super(String.format("File write into %s was canceled for '%s'",
                storageConnection.getId(), filePath));
    }
}
