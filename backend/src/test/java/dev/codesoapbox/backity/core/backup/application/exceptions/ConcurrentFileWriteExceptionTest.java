package dev.codesoapbox.backity.core.backup.application.exceptions;

import dev.codesoapbox.backity.core.backup.application.WriteDestination;
import dev.codesoapbox.backity.core.storageconnection.domain.FilePath;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnectionId;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ConcurrentFileWriteExceptionTest {

    @Test
    void shouldGetMessage() {
        var writeDestination = new WriteDestination(new StorageConnectionId("STORAGE_CONNECTION_ID"),
                new FilePath("testPath"));
        var exception = new ConcurrentFileWriteException(writeDestination);

        assertThat(exception)
                .hasMessage("File 'testPath' in storage connection STORAGE_CONNECTION_ID "
                        + "is currently being written to by another thread");
    }
}
