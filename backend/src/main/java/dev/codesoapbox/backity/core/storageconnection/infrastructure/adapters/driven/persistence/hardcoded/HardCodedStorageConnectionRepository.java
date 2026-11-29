package dev.codesoapbox.backity.core.storageconnection.infrastructure.adapters.driven.persistence.hardcoded;

import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnection;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnectionId;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnectionRepository;
import dev.codesoapbox.backity.core.storageconnection.domain.exceptions.StorageConnectionNotFoundException;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class HardCodedStorageConnectionRepository implements StorageConnectionRepository {

    private final Map<StorageConnectionId, StorageConnection> storageConnections;

    public HardCodedStorageConnectionRepository(List<StorageConnection> storageConnections) {
        this.storageConnections = storageConnections.stream()
                .collect(Collectors.toMap(StorageConnection::getId, Function.identity()));
    }

    @Override
    public StorageConnection getById(StorageConnectionId id) {
        StorageConnection storageConnection = storageConnections.get(id);
        if (storageConnection == null) {
            throw new StorageConnectionNotFoundException(id);
        }

        return storageConnection;
    }

    @Override
    public List<StorageConnection> findAll() {
        return storageConnections.values().stream().toList();
    }
}
