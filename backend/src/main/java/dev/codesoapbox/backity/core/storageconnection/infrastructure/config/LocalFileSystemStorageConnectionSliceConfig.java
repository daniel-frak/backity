package dev.codesoapbox.backity.core.storageconnection.infrastructure.config;

import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnection;
import dev.codesoapbox.backity.core.storageconnection.infrastructure.adapters.driven.filesystem.LocalFileSystemStorageConnection;
import dev.codesoapbox.backity.core.storageconnection.infrastructure.config.slices.LocalFileSystemStorageConnectionSliceConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;

@ConditionalOnProperty(value = "backity.filesystem.local.enabled", havingValue = "true")
@LocalFileSystemStorageConnectionSliceConfiguration
public class LocalFileSystemStorageConnectionSliceConfig {

    @Bean
    StorageConnection localFileSystemStorageConnection() {
        return new LocalFileSystemStorageConnection();
    }
}
