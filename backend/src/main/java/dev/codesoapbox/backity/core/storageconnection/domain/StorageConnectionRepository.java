package dev.codesoapbox.backity.core.storageconnection.domain;

import java.util.List;

public interface StorageConnectionRepository {

    StorageConnection getById(StorageConnectionId id);

    List<StorageConnection> findAll();
}
