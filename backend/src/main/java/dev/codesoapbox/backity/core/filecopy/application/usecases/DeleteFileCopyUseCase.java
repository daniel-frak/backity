package dev.codesoapbox.backity.core.filecopy.application.usecases;

import dev.codesoapbox.backity.core.backuptarget.domain.BackupTarget;
import dev.codesoapbox.backity.core.backuptarget.domain.BackupTargetRepository;
import dev.codesoapbox.backity.core.filecopy.domain.FileCopy;
import dev.codesoapbox.backity.core.filecopy.domain.FileCopyId;
import dev.codesoapbox.backity.core.filecopy.domain.FileCopyRepository;
import dev.codesoapbox.backity.core.filecopy.domain.exceptions.FileCopyNotBackedUpException;
import dev.codesoapbox.backity.core.storageconnection.domain.FilePath;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnection;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnectionRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class DeleteFileCopyUseCase {

    private final FileCopyRepository fileCopyRepository;
    private final BackupTargetRepository backupTargetRepository;
    private final StorageConnectionRepository storageConnectionRepository;

    public void execute(FileCopyId fileCopyId) {
        FileCopy fileCopy = fileCopyRepository.getById(fileCopyId);
        if (!fileCopy.isStored()) {
            throw new FileCopyNotBackedUpException(fileCopyId);
        }

        deleteFileCopy(fileCopy);
        fileCopy.toTracked();
        fileCopyRepository.save(fileCopy);
    }

    private void deleteFileCopy(FileCopy fileCopy) {
        FilePath filePath = fileCopy.getFilePath();
        StorageConnection storageConnection = getStorageConnection(fileCopy);
        storageConnection.deleteIfExists(filePath);
    }

    private StorageConnection getStorageConnection(FileCopy fileCopy) {
        BackupTarget backupTarget = backupTargetRepository.getById(fileCopy.getNaturalId().backupTargetId());
        return storageConnectionRepository.getById(backupTarget.getStorageConnectionId());
    }
}
