package dev.codesoapbox.backity.core.storageconnection.infrastructure.adapters.driven.persistence.jpa;

import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnectionId;

public class StorageConnectionValueObjectJpaDtoMapper {

    public String getValue(StorageConnectionId id) {
        return id.value();
    }

    public StorageConnectionId toStorageConnectionId(String value) {
        return new StorageConnectionId(value);
    }
}
