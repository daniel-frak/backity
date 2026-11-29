package dev.codesoapbox.backity.core.storageconnection.infrastructure.adapters.driven.persistence.hardcoded;

import dev.codesoapbox.backity.core.storageconnection.domain.FakeUnixStorageConnection;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnection;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnectionId;
import dev.codesoapbox.backity.core.storageconnection.domain.exceptions.StorageConnectionNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HardCodedStorageConnectionRepositoryTest {

    private FakeUnixStorageConnection fakeUnixStorageConnection;
    private HardCodedStorageConnectionRepository repository;

    @BeforeEach
    void setUp() {
        fakeUnixStorageConnection = new FakeUnixStorageConnection();
        repository = new HardCodedStorageConnectionRepository(List.of(fakeUnixStorageConnection));
    }

    @Nested
    class GetById {

        @Test
        void shouldGetById() {
            StorageConnection result = repository.getById(FakeUnixStorageConnection.DEFAULT_ID);

            assertThat(result).isEqualTo(fakeUnixStorageConnection);
        }

        @Test
        void shouldThrowExceptionGivenNotFound() {
            var nonExistentId = new StorageConnectionId("nonExistentId");
            assertThatThrownBy(() -> repository.getById(nonExistentId))
                    .isInstanceOf(StorageConnectionNotFoundException.class)
                    .hasMessageContaining(nonExistentId.toString());
        }
    }

    @Nested
    class FindAll {

        @Test
        void shouldFindAll() {
            List<StorageConnection> result = repository.findAll();

            assertThat(result).containsExactly(fakeUnixStorageConnection);
        }
    }
}
