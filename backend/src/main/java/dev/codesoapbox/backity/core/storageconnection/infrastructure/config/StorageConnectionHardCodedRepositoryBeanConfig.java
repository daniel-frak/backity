package dev.codesoapbox.backity.core.storageconnection.infrastructure.config;

import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnection;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnectionRepository;
import dev.codesoapbox.backity.core.storageconnection.infrastructure.adapters.driven.persistence.hardcoded.HardCodedStorageConnectionRepository;
import dev.codesoapbox.backity.shared.infrastructure.config.slices.InMemoryRepositorySliceConfiguration;
import org.springframework.context.annotation.Bean;

import java.util.List;

@InMemoryRepositorySliceConfiguration
public class StorageConnectionHardCodedRepositoryBeanConfig {

    @Bean
    StorageConnectionRepository storageConnectionRepository(List<StorageConnection> storageConnections) {
        return new HardCodedStorageConnectionRepository(storageConnections);
    }
}
