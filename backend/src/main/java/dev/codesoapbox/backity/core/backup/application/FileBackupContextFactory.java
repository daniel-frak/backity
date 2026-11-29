package dev.codesoapbox.backity.core.backup.application;

import dev.codesoapbox.backity.core.backuptarget.domain.BackupTarget;
import dev.codesoapbox.backity.core.backuptarget.domain.BackupTargetRepository;
import dev.codesoapbox.backity.core.filecopy.domain.FileCopy;
import dev.codesoapbox.backity.core.sourcefile.domain.SourceFile;
import dev.codesoapbox.backity.core.sourcefile.domain.SourceFileRepository;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnection;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnectionRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class FileBackupContextFactory {

    private final SourceFileRepository sourceFileRepository;
    private final BackupTargetRepository backupTargetRepository;
    private final StorageConnectionRepository storageConnectionRepository;

    public FileBackupContext create(FileCopy fileCopy) {
        SourceFile sourceFile = sourceFileRepository.getById(fileCopy.getNaturalId().sourceFileId());
        BackupTarget backupTarget = backupTargetRepository.getById(fileCopy.getNaturalId().backupTargetId());
        StorageConnection storageConnection =
                storageConnectionRepository.getById(backupTarget.getStorageConnectionId());

        return new FileBackupContext(fileCopy, sourceFile, backupTarget, storageConnection);
    }
}
