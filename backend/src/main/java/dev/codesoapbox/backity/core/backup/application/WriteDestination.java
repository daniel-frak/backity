package dev.codesoapbox.backity.core.backup.application;

import dev.codesoapbox.backity.core.storageconnection.domain.FilePath;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnectionId;
import lombok.NonNull;

public record WriteDestination(
        @NonNull StorageConnectionId storageConnectionId,
        @NonNull FilePath filePath
) implements Comparable<WriteDestination> {

    @Override
    public int compareTo(WriteDestination other) {
        int storageConnectionCompare = this.storageConnectionId.compareTo(other.storageConnectionId);
        if (storageConnectionCompare != 0) {
            return storageConnectionCompare;
        }
        return this.filePath.toString().compareTo(other.filePath.toString());
    }
}
