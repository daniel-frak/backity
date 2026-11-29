package dev.codesoapbox.backity.core.backup.application.exceptions;

import dev.codesoapbox.backity.core.storageconnection.domain.FakeUnixStorageConnection;
import dev.codesoapbox.backity.core.storageconnection.domain.FilePath;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class FileWriteWasCanceledExceptionTest {

    @Test
    void shouldGetMessage() {
        var storageConnection = new FakeUnixStorageConnection();
        var filePath = new FilePath("test");
        var exception = new FileWriteWasCanceledException(filePath, storageConnection);

        String result = exception.getMessage();

        assertThat(result).isEqualTo("File write into FakeUnixStorageConnection was canceled for 'test'");
    }
}
