package dev.codesoapbox.backity.core.storageconnection.infrastructure.config;

import dev.codesoapbox.backity.core.storageconnection.domain.UniqueFilePathResolver;
import dev.codesoapbox.backity.shared.infrastructure.config.slices.InternalApplicationServiceSliceConfiguration;
import org.springframework.context.annotation.Bean;

@InternalApplicationServiceSliceConfiguration
public class SharedFileManagementInternalServiceBeanConfig {

    @Bean
    UniqueFilePathResolver uniqueFilePathResolver() {
        return new UniqueFilePathResolver();
    }
}
