package dev.codesoapbox.backity.core.backup.application;

import dev.codesoapbox.backity.core.backup.application.writeprogress.OutputStreamProgressTracker;
import dev.codesoapbox.backity.core.backup.application.writeprogress.OutputStreamProgressTrackerFactory;
import dev.codesoapbox.backity.core.backup.domain.GameProviderId;
import dev.codesoapbox.backity.core.filecopy.domain.FileCopy;
import dev.codesoapbox.backity.core.filecopy.domain.FileCopyStatus;
import dev.codesoapbox.backity.core.sourcefile.domain.SourceFile;
import dev.codesoapbox.backity.core.storageconnection.domain.FilePath;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnection;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
public class FileCopyReplicator {

    private final Map<GameProviderId, GameProviderFileBackupService> gameProviderFileBackupServices;
    private final OutputStreamProgressTrackerFactory outputStreamProgressTrackerFactory;
    private final StorageConnectionWriteService storageConnectionWriteService;

    public FileCopyReplicator(List<GameProviderFileBackupService> gameProviderFileBackupServices,
                              OutputStreamProgressTrackerFactory outputStreamProgressTrackerFactory,
                              StorageConnectionWriteService storageConnectionWriteService) {
        this.gameProviderFileBackupServices = gameProviderFileBackupServices.stream()
                .collect(Collectors.toMap(GameProviderFileBackupService::getGameProviderId,
                        d -> d));
        this.outputStreamProgressTrackerFactory = outputStreamProgressTrackerFactory;
        this.storageConnectionWriteService = storageConnectionWriteService;
    }

    public void replicate(StorageConnection storageConnection, SourceFile sourceFile, FileCopy fileCopy) {
        if (fileCopy.getStatus() != FileCopyStatus.IN_PROGRESS) {
            throw new IllegalArgumentException(
                    "Cannot replicate file copy that is not in progress (id=" + fileCopy.getId() + ")");
        }

        GameProviderId gameProviderId = sourceFile.getGameProviderId();
        GameProviderFileBackupService gameProviderFileBackupService = getGameProviderFileBackupService(gameProviderId);
        OutputStreamProgressTracker outputStreamProgressTracker = outputStreamProgressTrackerFactory.create(fileCopy);
        TrackableFileStream fileStream = gameProviderFileBackupService.acquireTrackableFileStream(
                sourceFile, outputStreamProgressTracker);
        FilePath filePath = fileCopy.getFilePath();
        storageConnectionWriteService.writeFileToStorage(fileStream, storageConnection, filePath);
        log.info("Replicated file {} to {}", sourceFile, filePath);
    }

    private GameProviderFileBackupService getGameProviderFileBackupService(GameProviderId gameProviderId) {
        if (!gameProviderFileBackupServices.containsKey(gameProviderId)) {
            throw new IllegalArgumentException("File backup service for gameProviderId not found: " + gameProviderId);
        }

        return gameProviderFileBackupServices.get(gameProviderId);
    }

    public boolean gameProviderIsConnected(SourceFile sourceFile) {
        return getGameProviderFileBackupService(sourceFile.getGameProviderId()).isConnected();
    }
}
