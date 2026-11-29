package dev.codesoapbox.backity.core.backup.infrastructure.config;

import dev.codesoapbox.backity.core.backup.application.FileBackupContextFactory;
import dev.codesoapbox.backity.core.backup.application.FileBackupService;
import dev.codesoapbox.backity.core.backup.application.usecases.ProcessFileCopyQueueUseCase;
import dev.codesoapbox.backity.core.backup.application.usecases.RecoverInterruptedFileBackupUseCase;
import dev.codesoapbox.backity.core.backup.domain.FileCopyReplicationProcess;
import dev.codesoapbox.backity.core.backuptarget.domain.BackupTargetRepository;
import dev.codesoapbox.backity.core.filecopy.domain.FileCopyRepository;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnectionRepository;
import dev.codesoapbox.backity.shared.domain.DomainEventPublisher;
import dev.codesoapbox.backity.shared.infrastructure.config.slices.UseCaseSliceConfiguration;
import org.springframework.context.annotation.Bean;

@UseCaseSliceConfiguration
public class FileBackupUseCaseBeanConfig {

    @Bean
    ProcessFileCopyQueueUseCase processFileCopyQueueUseCase(FileCopyReplicationProcess fileCopyReplicationProcess,
                                                            FileCopyRepository fileCopyRepository,
                                                            FileBackupContextFactory fileBackupContextFactory,
                                                            FileBackupService fileBackupService) {
        return new ProcessFileCopyQueueUseCase(fileCopyReplicationProcess, fileCopyRepository, fileBackupContextFactory,
                fileBackupService);
    }

    @Bean
    RecoverInterruptedFileBackupUseCase recoverInterruptedFileBackupUseCase(
            FileCopyRepository fileCopyRepository, BackupTargetRepository backupTargetRepository,
            StorageConnectionRepository storageConnectionRepository, DomainEventPublisher domainEventPublisher) {
        return new RecoverInterruptedFileBackupUseCase(fileCopyRepository, backupTargetRepository,
                storageConnectionRepository, domainEventPublisher);
    }
}
