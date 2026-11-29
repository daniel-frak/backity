package dev.codesoapbox.backity.core.backup.infrastructure.config;

import dev.codesoapbox.backity.core.backup.application.*;
import dev.codesoapbox.backity.core.backup.application.writeprogress.OutputStreamProgressTrackerFactory;
import dev.codesoapbox.backity.core.backup.domain.FileCopyReplicationProcess;
import dev.codesoapbox.backity.core.backuptarget.domain.BackupTargetRepository;
import dev.codesoapbox.backity.core.filecopy.domain.FileCopyRepository;
import dev.codesoapbox.backity.core.sourcefile.domain.SourceFileRepository;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnectionRepository;
import dev.codesoapbox.backity.core.storageconnection.domain.UniqueFilePathResolver;
import dev.codesoapbox.backity.shared.domain.DomainEventPublisher;
import dev.codesoapbox.backity.shared.infrastructure.config.slices.InternalApplicationServiceSliceConfiguration;
import org.springframework.context.annotation.Bean;

import java.util.List;

@InternalApplicationServiceSliceConfiguration
public class FileBackupInternalServiceBeanConfig {

    @Bean
    FileBackupService fileBackupService(UniqueFilePathResolver uniqueFilePathResolver,
                                        FileCopyRepository fileCopyRepository,
                                        List<GameProviderFileBackupService> fileBackupServices,
                                        OutputStreamProgressTrackerFactory outputStreamProgressTrackerFactory,
                                        StorageConnectionWriteService storageConnectionWriteService) {
        var fileCopyReplicator = new FileCopyReplicator(
                fileBackupServices, outputStreamProgressTrackerFactory, storageConnectionWriteService);
        return new FileBackupService(uniqueFilePathResolver, fileCopyRepository, fileCopyReplicator);
    }

    @Bean
    OutputStreamProgressTrackerFactory outputStreamProgressTrackerFactory(DomainEventPublisher domainEventPublisher) {
        return new OutputStreamProgressTrackerFactory(domainEventPublisher);
    }

    @Bean
    FileCopyReplicationProcess fileCopyReplicationProcess() {
        return new FileCopyReplicationProcess();
    }

    @Bean
    FileBackupContextFactory fileBackupContextFactory(SourceFileRepository sourceFileRepository,
                                                      BackupTargetRepository backupTargetRepository,
                                                      StorageConnectionRepository storageConnectionRepository) {
        return new FileBackupContextFactory(sourceFileRepository, backupTargetRepository, storageConnectionRepository);
    }

    @Bean
    StorageConnectionWriteService storageConnectionWriteService() {
        return new StorageConnectionWriteService();
    }
}
