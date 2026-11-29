package dev.codesoapbox.backity.core.backup.application;

import dev.codesoapbox.backity.core.backup.application.exceptions.ConcurrentFileWriteException;
import dev.codesoapbox.backity.core.backup.application.exceptions.FileWriteWasCanceledException;
import dev.codesoapbox.backity.core.backup.application.exceptions.StorageConnectionWriteFailedException;
import dev.codesoapbox.backity.core.storageconnection.domain.FakeUnixStorageConnection;
import dev.codesoapbox.backity.core.storageconnection.domain.FilePath;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnectionId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class StorageConnectionWriteServiceTest {

    private StorageConnectionWriteService storageConnectionWriteService;
    private FakeUnixStorageConnection storageConnection;

    @BeforeEach
    void setUp() {
        storageConnection = new FakeUnixStorageConnection();
        storageConnectionWriteService = new StorageConnectionWriteService();
    }

    private long smallerThanExpectedSizeInBytes(FakeTrackableFileStream fileStream) {
        return fileStream.data().length() - 1L;
    }

    @Nested
    class WriteFile {

        @Nested
        class Successful {

            @Test
            void shouldWriteFileToStorageConnection() {
                var filePath = new FilePath("testFilePath");
                var fileStream = new FakeTrackableFileStream();

                storageConnectionWriteService.writeFileToStorage(fileStream, storageConnection, filePath);

                assertThat(storageConnection.fileExists(filePath)).isTrue();
            }
        }

        @Nested
        class Throwing {

            @Test
            void shouldThrowGivenFileSizeDoesNotMatch() {
                var filePath = new FilePath("someFilePath");
                var fileStream = new FakeTrackableFileStream();
                long writtenSizeInBytes = smallerThanExpectedSizeInBytes(fileStream);
                storageConnection.overrideWrittenSizeFor(filePath, writtenSizeInBytes);

                assertThatThrownBy(() -> storageConnectionWriteService.writeFileToStorage(
                        fileStream, storageConnection, filePath))
                        .isInstanceOf(StorageConnectionWriteFailedException.class)
                        .message()
                        .isEqualTo(String.format(
                                "The written size of someFilePath is not what was expected (was %s, expected %s)",
                                writtenSizeInBytes, fileStream.data().length()));
            }

            @Test
            void shouldThrowGivenAlreadyWritingToSameFile() {
                var filePath = new FilePath("testFilePath");
                var fileStream = new FakeTrackableFileStream();
                fileStream.triggerOnWrite(
                        () -> storageConnectionWriteService.writeFileToStorage(
                                fileStream, storageConnection, filePath));

                assertThatThrownBy(() -> storageConnectionWriteService.writeFileToStorage(
                        fileStream, storageConnection, filePath))
                        .isInstanceOf(ConcurrentFileWriteException.class);
            }

            @Test
            void shouldNotThrowGivenWritingToSameFilePathButDifferentStorageConnection() {
                var differentStorageConnection = new FakeUnixStorageConnection();
                differentStorageConnection.setId(new StorageConnectionId("DifferentStorageConnectionId"));
                var filePath = new FilePath("testFilePath");
                var firstFileStream = new FakeTrackableFileStream();
                var secondFileStream = new FakeTrackableFileStream();
                firstFileStream.triggerOnWrite(
                        () -> storageConnectionWriteService.writeFileToStorage(
                                secondFileStream, differentStorageConnection, filePath));

                assertThatCode(() -> storageConnectionWriteService.writeFileToStorage(
                        firstFileStream, storageConnection, filePath))
                        .doesNotThrowAnyException();
            }
        }
    }

    @Nested
    class CancelWrite {

        @Test
        void shouldThrow() {
            var filePath = new FilePath("testFilePath");
            var writeDestination = new WriteDestination(storageConnection.getId(), filePath);
            var fileStream = new FakeTrackableFileStream();
            fileStream.triggerOnWrite(() -> storageConnectionWriteService.cancelWrite(writeDestination));

            assertThatThrownBy(() -> storageConnectionWriteService.writeFileToStorage(
                    fileStream, storageConnection, filePath))
                    .isInstanceOf(FileWriteWasCanceledException.class);
        }

        @Test
        void shouldNotValidateSizeGivenWriteWasCanceled() {
            var filePath = new FilePath("testFilePath");
            var writeDestination = new WriteDestination(storageConnection.getId(), filePath);
            var fileStream = new FakeTrackableFileStream();
            fileStream.triggerOnWrite(() -> storageConnectionWriteService.cancelWrite(writeDestination));

            storageConnection.overrideWrittenSizeFor(filePath, smallerThanExpectedSizeInBytes(fileStream));

            assertThatThrownBy(() -> storageConnectionWriteService.writeFileToStorage(
                    fileStream, storageConnection, filePath))
                    .isInstanceOf(FileWriteWasCanceledException.class);
        }

        @Test
        void shouldNotThrowGivenFileIsNotCurrentlyBeingWritten() {
            var nonExistentFilePath = new FilePath("nonExistentFilePath");
            var writeDestination = new WriteDestination(storageConnection.getId(), nonExistentFilePath);
            assertThatCode(() -> storageConnectionWriteService.cancelWrite(writeDestination))
                    .doesNotThrowAnyException();
        }

        @SuppressWarnings("DataFlowIssue")
        @Test
        void shouldThrowGivenNullWriteDestination() {
            assertThatThrownBy(() -> storageConnectionWriteService.cancelWrite(null))
                    .isInstanceOf(NullPointerException.class)
                    .hasMessageContaining("writeDestination");
        }
    }
}
