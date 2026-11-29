package dev.codesoapbox.backity.core.backup.application.usecases;

import dev.codesoapbox.backity.core.backup.domain.events.BackupRecoveryCompletedEvent;
import dev.codesoapbox.backity.core.backuptarget.domain.BackupTarget;
import dev.codesoapbox.backity.core.backuptarget.domain.BackupTargetId;
import dev.codesoapbox.backity.core.backuptarget.domain.BackupTargetRepository;
import dev.codesoapbox.backity.core.filecopy.domain.FileCopy;
import dev.codesoapbox.backity.core.filecopy.domain.FileCopyFailureReason;
import dev.codesoapbox.backity.core.filecopy.domain.FileCopyRepository;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnection;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnectionId;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnectionRepository;
import dev.codesoapbox.backity.shared.domain.DomainEventPublisher;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static java.util.function.UnaryOperator.identity;
import static java.util.stream.Collectors.toMap;
import static java.util.stream.Collectors.toSet;

@RequiredArgsConstructor
public class RecoverInterruptedFileBackupUseCase {

    private final FileCopyRepository fileCopyRepository;
    private final BackupTargetRepository backupTargetRepository;
    private final StorageConnectionRepository storageConnectionRepository;
    private final DomainEventPublisher domainEventPublisher;

    public void execute() {
        List<FileCopy> inProgressFileCopies = fileCopyRepository.findAllInProgress();
        Set<BackupTargetId> backupTargetIds = inProgressFileCopies.stream()
                .map(fileCopy -> fileCopy.getNaturalId().backupTargetId())
                .collect(toSet());
        Map<BackupTargetId, BackupTarget> backupTargets = backupTargetRepository.findAllByIdIn(backupTargetIds).stream()
                .collect(toMap(BackupTarget::getId, identity()));
        Map<StorageConnectionId, StorageConnection> storageConnectionsById =
                storageConnectionRepository.findAll().stream()
                .collect(toMap(StorageConnection::getId, identity()));

        for (FileCopy fileCopy : inProgressFileCopies) {
            BackupTarget backupTarget = backupTargets.get(fileCopy.getNaturalId().backupTargetId());
            StorageConnection storageConnection = storageConnectionsById.get(backupTarget.getStorageConnectionId());
            storageConnection.deleteIfExists(fileCopy.getFilePath());
            var failedReason = new FileCopyFailureReason("Backup was interrupted before completion");
            fileCopy.toFailed(failedReason, null);
            fileCopyRepository.save(fileCopy);
        }

        domainEventPublisher.publish(new BackupRecoveryCompletedEvent());
    }
}
