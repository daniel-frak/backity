package dev.codesoapbox.backity.core.storageconnection.infrastructure.adapters.driving.api.http.model;

import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnectionId;

public class StorageConnectionValueObjectHttpDtoMapper {

    public String getValue(StorageConnectionId id) {
        return id.value();
    }
}
