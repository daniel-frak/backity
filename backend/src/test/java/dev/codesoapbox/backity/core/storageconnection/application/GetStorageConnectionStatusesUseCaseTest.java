package dev.codesoapbox.backity.core.storageconnection.application;

import dev.codesoapbox.backity.core.storageconnection.domain.FakeUnixStorageConnection;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnectionId;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnectionRepository;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnectionStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetStorageConnectionStatusesUseCaseTest {

    private GetStorageConnectionStatusesUseCase useCase;

    @Mock
    private StorageConnectionRepository storageConnectionRepository;

    @BeforeEach
    void setUp() {
        useCase = new GetStorageConnectionStatusesUseCase(storageConnectionRepository);
    }

    @Test
    void shouldGetStorageConnectionStatuses() {
        storageConnectionRepositoryContainsFakeUnixConnection();

        Map<StorageConnectionId, StorageConnectionStatus> result = useCase.execute();

        Map<StorageConnectionId, StorageConnectionStatus> expectedResult = Map.of(
                FakeUnixStorageConnection.DEFAULT_ID, StorageConnectionStatus.CONNECTED
        );
        assertThat(result).isEqualTo(expectedResult);
    }

    private void storageConnectionRepositoryContainsFakeUnixConnection() {
        when(storageConnectionRepository.findAll())
                .thenReturn(List.of(new FakeUnixStorageConnection()));
    }
}
