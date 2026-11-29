package dev.codesoapbox.backity.core.storageconnection.application;

import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnection;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnectionId;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnectionRepository;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnectionStatus;
import lombok.RequiredArgsConstructor;

import java.util.Map;

import static java.util.stream.Collectors.toMap;

@RequiredArgsConstructor
public class GetStorageConnectionStatusesUseCase {

    private final StorageConnectionRepository storageConnectionRepository;

    public Map<StorageConnectionId, StorageConnectionStatus> execute() {
        return storageConnectionRepository.findAll().stream()
                .collect(toMap(StorageConnection::getId, StorageConnection::getStatus));
    }
}
