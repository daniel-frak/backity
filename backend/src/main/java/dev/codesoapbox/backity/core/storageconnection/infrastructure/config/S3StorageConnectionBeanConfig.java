package dev.codesoapbox.backity.core.storageconnection.infrastructure.config;

import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnection;
import dev.codesoapbox.backity.core.storageconnection.infrastructure.adapters.driven.filesystem.S3StorageConnection;
import dev.codesoapbox.backity.core.storageconnection.infrastructure.config.slices.S3StorageConnectionSliceConfiguration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import software.amazon.awssdk.services.s3.S3Client;

@ConditionalOnProperty(value = "backity.filesystem.s3.enabled", havingValue = "true")
@S3StorageConnectionSliceConfiguration
public class S3StorageConnectionBeanConfig {

    @Bean
    StorageConnection s3StorageConnection(S3Client s3Client, S3Properties s3Properties) {
        return new S3StorageConnection(s3Client, s3Properties.bucket(), s3Properties.bufferSizeInBytes());
    }

    @ConfigurationProperties("backity.filesystem.s3")
    public record S3Properties(
            String enabled,
            String bucket,
            @Value("${buffer-size-in-bytes}") int bufferSizeInBytes
    ) {
    }
}
