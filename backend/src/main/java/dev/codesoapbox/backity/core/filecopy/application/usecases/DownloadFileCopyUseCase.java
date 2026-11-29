package dev.codesoapbox.backity.core.filecopy.application.usecases;

import dev.codesoapbox.backity.core.backuptarget.domain.BackupTarget;
import dev.codesoapbox.backity.core.backuptarget.domain.BackupTargetRepository;
import dev.codesoapbox.backity.core.filecopy.domain.FileCopy;
import dev.codesoapbox.backity.core.filecopy.domain.FileCopyId;
import dev.codesoapbox.backity.core.filecopy.domain.FileCopyRepository;
import dev.codesoapbox.backity.core.storageconnection.domain.FilePath;
import dev.codesoapbox.backity.core.storageconnection.domain.FileResource;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnection;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnectionRepository;
import lombok.RequiredArgsConstructor;

import java.io.FileNotFoundException;

@RequiredArgsConstructor
public class DownloadFileCopyUseCase {

    private final FileCopyRepository fileCopyRepository;
    private final BackupTargetRepository backupTargetRepository;
    private final StorageConnectionRepository storageConnectionRepository;

    public FileResource execute(FileCopyId fileCopyId) throws FileNotFoundException {
        FileCopy fileCopy = fileCopyRepository.getById(fileCopyId);
        FilePath filePath = fileCopy.getFilePath();
        StorageConnection storageConnection = getStorageConnection(fileCopy);

        return storageConnection.getFileResource(filePath);
    }

    private StorageConnection getStorageConnection(FileCopy fileCopy) {
        BackupTarget backupTarget = backupTargetRepository.getById(fileCopy.getNaturalId().backupTargetId());
        return storageConnectionRepository.getById(backupTarget.getStorageConnectionId());
    }
}
