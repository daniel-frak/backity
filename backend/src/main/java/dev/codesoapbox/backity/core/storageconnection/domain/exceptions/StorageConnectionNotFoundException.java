package dev.codesoapbox.backity.core.storageconnection.domain.exceptions;

import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnection;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnectionId;
import dev.codesoapbox.backity.shared.domain.exceptions.DomainInvariantViolationException;

public class StorageConnectionNotFoundException extends DomainInvariantViolationException {

    public StorageConnectionNotFoundException(StorageConnectionId id) {
        super("Could not find " + StorageConnection.class.getSimpleName() + " with id=" + id);
    }
}
