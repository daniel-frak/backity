package dev.codesoapbox.backity.core.backup.application;

import dev.codesoapbox.backity.core.backuptarget.domain.BackupTarget;
import dev.codesoapbox.backity.core.filecopy.domain.FileCopy;
import dev.codesoapbox.backity.core.sourcefile.domain.SourceFile;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnection;
import lombok.NonNull;

public record FileBackupContext(
        @NonNull FileCopy fileCopy,
        @NonNull SourceFile sourceFile,
        @NonNull BackupTarget backupTarget,
        @NonNull StorageConnection storageConnection
) {
}
