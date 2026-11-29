package dev.codesoapbox.backity.core.storageconnection.infrastructure.config;

import dev.codesoapbox.backity.core.storageconnection.application.GetStorageConnectionStatusesUseCase;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnectionRepository;
import dev.codesoapbox.backity.shared.infrastructure.config.slices.UseCaseSliceConfiguration;
import org.springframework.context.annotation.Bean;

@UseCaseSliceConfiguration
public class StorageConnectionUseCaseBeanConfig {

    @Bean
    GetStorageConnectionStatusesUseCase getStorageConnectionStatusesUseCase(
            StorageConnectionRepository storageConnectionRepository) {
        return new GetStorageConnectionStatusesUseCase(storageConnectionRepository);
    }
}
