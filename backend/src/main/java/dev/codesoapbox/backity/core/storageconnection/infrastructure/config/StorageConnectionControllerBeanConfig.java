package dev.codesoapbox.backity.core.storageconnection.infrastructure.config;

import dev.codesoapbox.backity.core.storageconnection.infrastructure.adapters.driving.api.http.model.StorageConnectionStatusesResponseHttpDtoMapper;
import dev.codesoapbox.backity.shared.infrastructure.config.slices.ControllerSliceConfiguration;
import org.mapstruct.factory.Mappers;
import org.springframework.context.annotation.Bean;

@ControllerSliceConfiguration
public class StorageConnectionControllerBeanConfig {

    @Bean
    StorageConnectionStatusesResponseHttpDtoMapper storageConnectionStatusesResponseHttpDtoMapper() {
        return Mappers.getMapper(StorageConnectionStatusesResponseHttpDtoMapper.class);
    }
}
