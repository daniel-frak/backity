package dev.codesoapbox.backity.core.backuptarget.domain;

import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnectionId;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class BackupTargetTest {

    @Nested
    class Create {

        @Test
        void shouldReturnBackupTarget() {
            var expectedName = new BackupTargetName("Local folder");
            var expectedStorageConnection = new StorageConnectionId("storageConnection1");
            var expectedPathTemplate = new PathTemplate("games/{GAME_PROVIDER_ID}/{GAME_TITLE}/{FILENAME}");

            BackupTarget result = BackupTarget.create(
                    expectedName,
                    expectedStorageConnection,
                    expectedPathTemplate
            );

            assertThat(result.getName()).isEqualTo(expectedName);
            assertThat(result.getStorageConnectionId()).isEqualTo(expectedStorageConnection);
            assertThat(result.getPathTemplate()).isEqualTo(expectedPathTemplate);
        }
    }
}
