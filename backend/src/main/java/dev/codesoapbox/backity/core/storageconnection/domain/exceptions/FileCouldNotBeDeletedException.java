package dev.codesoapbox.backity.core.storageconnection.domain.exceptions;

import dev.codesoapbox.backity.core.storageconnection.domain.FilePath;

public class FileCouldNotBeDeletedException extends RuntimeException {

    public FileCouldNotBeDeletedException(FilePath filePath, Throwable cause) {
        super("File could not be deleted: " + filePath, cause);
    }
}
