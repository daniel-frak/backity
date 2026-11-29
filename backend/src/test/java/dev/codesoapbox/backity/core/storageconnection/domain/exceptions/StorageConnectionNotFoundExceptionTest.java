package dev.codesoapbox.backity.core.storageconnection.domain.exceptions;

import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnectionId;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class StorageConnectionNotFoundExceptionTest {

    @Test
    void shouldGetMessage() {
        var id = new StorageConnectionId("S3");
        var exception = new StorageConnectionNotFoundException(id);

        String result = exception.getMessage();

        var expectedResult = "Could not find StorageConnection with id=S3";
        assertThat(result).isEqualTo(expectedResult);
    }
}
