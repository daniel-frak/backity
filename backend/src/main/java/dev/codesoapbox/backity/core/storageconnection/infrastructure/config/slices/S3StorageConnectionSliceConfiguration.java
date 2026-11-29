package dev.codesoapbox.backity.core.storageconnection.infrastructure.config.slices;

import org.springframework.context.annotation.Configuration;

import java.lang.annotation.*;

/// Configuration for an S3 storage connection.
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Configuration(proxyBeanMethods = false)
public @interface S3StorageConnectionSliceConfiguration {
}
