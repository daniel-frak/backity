package dev.codesoapbox.backity.core.storageconnection.infrastructure.config.slices;

import org.springframework.context.annotation.Configuration;

import java.lang.annotation.*;

/// Configuration for a local file system StorageConnection.
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Configuration(proxyBeanMethods = false)
public @interface LocalFileSystemStorageConnectionSliceConfiguration {
}
