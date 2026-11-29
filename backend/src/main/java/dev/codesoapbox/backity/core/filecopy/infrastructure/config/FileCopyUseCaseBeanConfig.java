package dev.codesoapbox.backity.core.filecopy.infrastructure.config;

import dev.codesoapbox.backity.core.backup.application.FileCopyFactory;
import dev.codesoapbox.backity.core.backup.application.StorageConnectionWriteService;
import dev.codesoapbox.backity.core.backuptarget.domain.BackupTargetRepository;
import dev.codesoapbox.backity.core.filecopy.application.FileCopyWithContextFactory;
import dev.codesoapbox.backity.core.filecopy.application.usecases.*;
import dev.codesoapbox.backity.core.filecopy.domain.FileCopyRepository;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnectionRepository;
import dev.codesoapbox.backity.shared.infrastructure.config.slices.UseCaseSliceConfiguration;
import org.springframework.context.annotation.Bean;

@UseCaseSliceConfiguration
public class FileCopyUseCaseBeanConfig {

    @Bean
    EnqueueFileCopyUseCase enqueueFileUseCase(FileCopyRepository fileCopyRepository,
                                              FileCopyFactory fileCopyFactory) {
        return new EnqueueFileCopyUseCase(fileCopyRepository, fileCopyFactory);
    }

    @Bean
    CancelFileCopyUseCase cancelFileCopyUseCase(
            FileCopyRepository fileCopyRepository,
            BackupTargetRepository backupTargetRepository,
            StorageConnectionWriteService storageConnectionWriteService) {
        return new CancelFileCopyUseCase(fileCopyRepository, backupTargetRepository, storageConnectionWriteService);
    }

    @Bean
    GetFileCopyQueueUseCase getEnqueuedFileListUseCase(
            FileCopyRepository fileCopyRepository, FileCopyWithContextFactory fileCopyWithContextFactory) {
        return new GetFileCopyQueueUseCase(fileCopyRepository, fileCopyWithContextFactory);
    }

    @Bean
    DeleteFileCopyUseCase deleteFileCopyUseCase(
            FileCopyRepository fileCopyRepository,
            BackupTargetRepository backupTargetRepository,
            StorageConnectionRepository storageConnectionRepository) {
        return new DeleteFileCopyUseCase(fileCopyRepository, backupTargetRepository, storageConnectionRepository);
    }

    @Bean
    DownloadFileCopyUseCase downloadFileCopyUseCase(
            FileCopyRepository fileCopyRepository,
            BackupTargetRepository backupTargetRepository,
            StorageConnectionRepository storageConnectionRepository) {
        return new DownloadFileCopyUseCase(fileCopyRepository, backupTargetRepository, storageConnectionRepository);
    }
}
