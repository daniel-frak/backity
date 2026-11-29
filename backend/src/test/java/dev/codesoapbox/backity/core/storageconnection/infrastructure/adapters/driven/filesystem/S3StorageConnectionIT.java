package dev.codesoapbox.backity.core.storageconnection.infrastructure.adapters.driven.filesystem;

import dev.codesoapbox.backity.core.storageconnection.domain.FilePath;
import dev.codesoapbox.backity.core.storageconnection.domain.FileResource;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnectionId;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnectionStatus;
import dev.codesoapbox.backity.core.storageconnection.domain.exceptions.FileCouldNotBeDeletedException;
import dev.codesoapbox.backity.testing.TestException;
import dev.codesoapbox.backity.testing.s3.annotations.S3RepositoryTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.services.s3.S3Client;

import java.io.*;
import java.nio.file.FileAlreadyExistsException;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@S3RepositoryTest(buckets = S3StorageConnectionIT.BUCKET_NAME,
        filesToUpload = {
                @S3RepositoryTest.FileToUpload(
                        bucket = S3StorageConnectionIT.BUCKET_NAME,
                        key = S3StorageConnectionIT.S3_FILE_1_KEY,
                        fileContent = S3StorageConnectionIT.S3_FILE_1_CONTENT
                ),
                @S3RepositoryTest.FileToUpload(
                        bucket = S3StorageConnectionIT.BUCKET_NAME,
                        key = S3StorageConnectionIT.S3_FILE_2_KEY,
                        fileContent = S3StorageConnectionIT.S3_FILE_2_CONTENT
                ),
                @S3RepositoryTest.FileToUpload(
                        bucket = S3StorageConnectionIT.BUCKET_NAME,
                        key = S3StorageConnectionIT.S3_FILE_WITHOUT_EXTENSION_KEY,
                        fileContent = S3StorageConnectionIT.S3_FILE_WITHOUT_EXTENSION_CONTENT
                )
        })
class S3StorageConnectionIT {

    protected static final String BUCKET_NAME = "backity";
    protected static final String S3_FILE_PATH = "path/to/game/";

    protected static final String S3_FILE_1_NAME = "existing_source_file_1.txt";
    protected static final String S3_FILE_1_KEY = S3_FILE_PATH + S3_FILE_1_NAME;
    protected static final String S3_FILE_1_CONTENT = "This is a mock source file (1).";

    protected static final String S3_FILE_2_NAME_BASE = "existing_source_file_2";
    protected static final String S3_FILE_2_NAME_EXTENSION = ".txt";
    protected static final String S3_FILE_2_NAME = S3_FILE_2_NAME_BASE + S3_FILE_2_NAME_EXTENSION;
    protected static final String S3_FILE_2_KEY = S3_FILE_PATH + S3_FILE_2_NAME;
    protected static final String S3_FILE_2_CONTENT = "This is a mock source file (2).";

    protected static final String S3_FILE_WITHOUT_EXTENSION_NAME = "existing_source_file_without_extension";
    protected static final String S3_FILE_WITHOUT_EXTENSION_KEY = S3_FILE_PATH + S3_FILE_WITHOUT_EXTENSION_NAME;
    protected static final String S3_FILE_WITHOUT_EXTENSION_CONTENT = "This is a mock source file (3).";

    private static final int BUFFER_SIZE_IN_BYTES = 5_000;

    private S3StorageConnection s3StorageConnection;

    @BeforeEach
    void setUp(S3Client s3Client) {
        s3StorageConnection = new S3StorageConnection(s3Client, BUCKET_NAME, BUFFER_SIZE_IN_BYTES);
    }

    private String readContent(FileResource fileResource) {
        return new BufferedReader(new InputStreamReader(fileResource.inputStream()))
                .lines().collect(Collectors.joining("\n"));
    }

    @Nested
    class GetId {

        @Test
        void shouldGetId() {
            StorageConnectionId result = s3StorageConnection.getId();

            StorageConnectionId expectedResult = new StorageConnectionId("S3");
            assertThat(result).isEqualTo(expectedResult);
        }
    }

    @Nested
    class GetSeparator {

        @Test
        void shouldGetSeparator() {
            String result = s3StorageConnection.getSeparator();

            assertThat(result).isEqualTo("/");
        }
    }

    @Nested
    class GetOutputStream {

        @Test
        void shouldReturnValidOutputStream() throws IOException {
            var filePath = new FilePath(S3_FILE_PATH + "someFile");
            var fileContent = "Test Data";

            try (OutputStream outputStream = s3StorageConnection.getOutputStream(filePath)) {
                outputStream.write(fileContent.getBytes());
            }

            assertThatDataWasWrittenToS3(filePath, fileContent);
        }

        private void assertThatDataWasWrittenToS3(FilePath filePath, String fileContent) throws IOException {
            try (var fileResource = s3StorageConnection.getFileResource(filePath)) {
                String readData = readContent(fileResource);
                assertThat(readData).isEqualTo(fileContent);
            }
        }

        @Test
        void shouldFailGivenFileAlreadyExists() {
            var filePath = new FilePath(S3_FILE_1_KEY);

            assertThatThrownBy(() -> s3StorageConnection.getOutputStream(filePath))
                    .isInstanceOf(FileAlreadyExistsException.class);
        }
    }

    @Nested
    class DeleteIfExists {

        @Test
        void shouldDeleteGivenFileExists() {
            var filePath = new FilePath(S3_FILE_1_KEY);

            s3StorageConnection.deleteIfExists(filePath);

            assertFileDoesNotExist(filePath);
        }

        private void assertFileDoesNotExist(FilePath filePath) {
            assertThatThrownBy(() -> s3StorageConnection.getFileResource(filePath).close())
                    .isInstanceOf(FileNotFoundException.class);
        }

        @Test
        void shouldThrowGivenException() {
            var expectedCause = new TestException();
            S3Client s3Client = s3ClientThrowingOnDeletion(expectedCause);
            s3StorageConnection = new S3StorageConnection(s3Client, BUCKET_NAME, BUFFER_SIZE_IN_BYTES);
            var filePath = new FilePath(S3_FILE_1_KEY);

            assertThatThrownBy(() -> s3StorageConnection.deleteIfExists(filePath))
                    .isInstanceOf(FileCouldNotBeDeletedException.class)
                    .hasMessageContaining(S3_FILE_1_KEY)
                    .hasCause(expectedCause);
        }

        @SuppressWarnings("unchecked")
        private S3Client s3ClientThrowingOnDeletion(RuntimeException expectedCause) {
            S3Client s3Client = mock(S3Client.class);
            when(s3Client.deleteObject(any(Consumer.class)))
                    .thenThrow(expectedCause);
            return s3Client;
        }

        @Test
        void shouldDoNothingGivenFileDoesNotExist() {
            var filePath = new FilePath("nonexistent_file");
            assertThatCode(() -> s3StorageConnection.deleteIfExists(filePath))
                    .doesNotThrowAnyException();
        }
    }

    @Nested
    class GetSizeInBytes {

        @Test
        void shouldReturnCorrectSize() {
            long expectedSizeInBytes = S3_FILE_1_CONTENT.length();
            var filePath = new FilePath(S3_FILE_1_KEY);

            long result = s3StorageConnection.getSizeInBytes(filePath);

            assertThat(result).isEqualTo(expectedSizeInBytes);
        }

        @Test
        void shouldReturnZeroGivenFileNotFound() {
            var filePath = new FilePath("nonexistentfile.txt");

            long result = s3StorageConnection.getSizeInBytes(filePath);

            assertThat(result).isZero();
        }
    }

    @Nested
    class GetFileResource {

        @Test
        void shouldReturnFileResourceGivenFileExists() throws FileNotFoundException {
            var filePath = new FilePath(S3_FILE_1_KEY);
            FileResource fileResource = s3StorageConnection.getFileResource(filePath);

            assertThat(fileResource).isNotNull();
            assertThat(fileResource.sizeInBytes()).isPositive();
            assertThat(fileResource.fileName()).isEqualTo(S3_FILE_1_NAME);
            assertThat(readContent(fileResource)).isEqualTo(S3_FILE_1_CONTENT);
            assertThatCode(fileResource::close)
                    .doesNotThrowAnyException();
        }

        @Test
        void shouldThrowGivenFileNotFound() {
            var filePath = new FilePath("nonexistentfile.txt");

            assertThatThrownBy(() -> s3StorageConnection.getFileResource(filePath))
                    .isInstanceOf(FileNotFoundException.class)
                    .hasMessage("File not found: " + filePath);
        }

        @Test
        void shouldThrowGivenFileIsDirectory() {
            var filePath = new FilePath(S3_FILE_PATH);
            assertThatThrownBy(() -> s3StorageConnection.getFileResource(filePath))
                    .isInstanceOf(FileNotFoundException.class)
                    .hasMessage("File not found: " + S3_FILE_PATH);
        }
    }

    @Nested
    class FileExists {

        @Test
        void shouldReturnTrueGivenFileExists() {
            var filePath = new FilePath(S3_FILE_1_KEY);
            boolean result = s3StorageConnection.fileExists(filePath);

            assertThat(result).isTrue();
        }

        @Test
        void shouldReturnTrueGivenFileDoesNotExist() {
            var nonExistentFilePath = new FilePath("someFilePath");

            boolean result = s3StorageConnection.fileExists(nonExistentFilePath);

            assertThat(result).isFalse();
        }
    }

    @Nested
    class GetStatus {

        @Test
        void shouldReturnConnectedGivenBucketCanBeAccessed() {
            StorageConnectionStatus result = s3StorageConnection.getStatus();

            assertThat(result).isEqualTo(StorageConnectionStatus.CONNECTED);
        }

        @Test
        void shouldReturnNotConnectedGivenBucketCannotBeAccessed() {
            S3StorageConnection failingStorageConnection = createNotConnectedStorageConnection();

            StorageConnectionStatus result = failingStorageConnection.getStatus();

            assertThat(result).isEqualTo(StorageConnectionStatus.NOT_CONNECTED);
        }

        @SuppressWarnings("unchecked")
        private S3StorageConnection createNotConnectedStorageConnection() {
            S3Client failingClient = mock(S3Client.class);
            when(failingClient.headBucket(any(Consumer.class)))
                    .thenThrow(new RuntimeException("Simulated connectivity failure"));

            return new S3StorageConnection(failingClient, BUCKET_NAME, BUFFER_SIZE_IN_BYTES);
        }
    }
}
