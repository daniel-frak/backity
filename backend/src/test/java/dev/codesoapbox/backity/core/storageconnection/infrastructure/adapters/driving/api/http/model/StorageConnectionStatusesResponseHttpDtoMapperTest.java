package dev.codesoapbox.backity.core.storageconnection.infrastructure.adapters.driving.api.http.model;

import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnectionId;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnectionStatus;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class StorageConnectionStatusesResponseHttpDtoMapperTest {

    private static final StorageConnectionStatusesResponseHttpDtoMapper MAPPER =
            Mappers.getMapper(StorageConnectionStatusesResponseHttpDtoMapper.class);

    @Test
    void shouldMapToDto() {
        Map<StorageConnectionId, StorageConnectionStatus> domain = domain();

        StorageConnectionStatusesResponseHttpDto result = MAPPER.toDto(domain);

        StorageConnectionStatusesResponseHttpDto expectedResult = dto();
        assertThat(result).usingRecursiveComparison()
                .isEqualTo(expectedResult);
    }

    private Map<StorageConnectionId, StorageConnectionStatus> domain() {
        return Map.of(new StorageConnectionId("S3"), StorageConnectionStatus.NOT_CONNECTED);
    }

    private StorageConnectionStatusesResponseHttpDto dto() {
        return new StorageConnectionStatusesResponseHttpDto(Map.of("S3", StorageConnectionStatusHttpDto.NOT_CONNECTED));
    }
}
