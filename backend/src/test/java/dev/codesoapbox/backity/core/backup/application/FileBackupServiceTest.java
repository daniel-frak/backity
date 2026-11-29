package dev.codesoapbox.backity.core.backup.application;

import dev.codesoapbox.backity.core.backup.application.exceptions.FileWriteWasCanceledException;
import dev.codesoapbox.backity.core.backup.domain.exceptions.FileBackupFailedException;
import dev.codesoapbox.backity.core.filecopy.domain.FileCopy;
import dev.codesoapbox.backity.core.filecopy.domain.FileCopyFailureReason;
import dev.codesoapbox.backity.core.filecopy.domain.FileCopyRepository;
import dev.codesoapbox.backity.core.filecopy.domain.FileCopyStatus;
import dev.codesoapbox.backity.core.sourcefile.domain.SourceFile;
import dev.codesoapbox.backity.core.storageconnection.domain.*;
import dev.codesoapbox.backity.testing.TestException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FileBackupServiceTest {

    private FileBackupService fileBackupService;

    @Mock
    private UniqueFilePathResolver uniqueFilePathResolver;

    @Mock
    private FileCopyRepository fileCopyRepository;

    @Mock
    private FileCopyReplicator fileCopyReplicator;

    @BeforeEach
    void setUp() {
        fileBackupService = new FileBackupService(uniqueFilePathResolver, fileCopyRepository, fileCopyReplicator);
    }

    @Nested
    class BackUpFile {

        private void gameProviderIsConnectedFor(SourceFile sourceFile) {
            when(fileCopyReplicator.gameProviderIsConnected(sourceFile))
                    .thenReturn(true);
        }

        private FilePath aUniqueFilePathIsResolvedFor(FileBackupContext fileBackupContext) {
            var filePath = new FilePath("someFileDir/someFile");
            when(uniqueFilePathResolver.resolve(
                    fileBackupContext.backupTarget().getPathTemplate(),
                    fileBackupContext.sourceFile(),
                    fileBackupContext.storageConnection()))
                    .thenReturn(TestFilePathReservation.of(filePath));

            return filePath;
        }

        private void assertOnlyPersistedStatusChangesWere(PersistedChangesToFileCopy persistedChangesToFileCopy,
                                                          List<FileCopyStatus> statusChanges) {
            assertThat(persistedChangesToFileCopy.savedFileCopyStatuses())
                    .isEqualTo(statusChanges);
        }

        @SuppressWarnings("SameParameterValue")
        private void assertLastPersistedChangeWas(PersistedChangesToFileCopy persistedChangesToFileCopy,
                                                  FileCopyStatus expectedStatus) {
            assertThat(persistedChangesToFileCopy.savedFileCopyStatuses().getLast())
                    .isEqualTo(expectedStatus);
        }

        private PersistedChangesToFileCopy trackPersistedChangesToFileCopy() {
            var persistedChanges = new PersistedChangesToFileCopy();
            doAnswer(a -> {
                FileCopy fileCopy = a.getArgument(0, FileCopy.class);
                persistedChanges.addFor(fileCopy);

                return fileCopy;
            }).when(fileCopyRepository).save(any());

            return persistedChanges;
        }

        private record PersistedChangesToFileCopy(
                List<FileCopyStatus> savedFileCopyStatuses,
                List<FilePath> savedFilePaths
        ) {

            private PersistedChangesToFileCopy() {
                this(new ArrayList<>(), new ArrayList<>());
            }

            public void addFor(FileCopy fileCopy) {
                savedFileCopyStatuses.add(fileCopy.getStatus());
                savedFilePaths.add(fileCopy.getFilePath());
            }
        }

        @Nested
        class DoNothing {

            @Test
            void shouldDoNothingGivenGameProviderNotConnected() {
                FileBackupContext fileBackupContext = TestFileBackupContext.trackedLocalGog();
                gameProviderIsNotConnected(fileBackupContext.sourceFile());

                fileBackupService.backUpFile(fileBackupContext);

                verifyNoMoreInteractions(uniqueFilePathResolver, fileCopyRepository, fileCopyReplicator);
            }

            private void gameProviderIsNotConnected(SourceFile sourceFile) {
                when(fileCopyReplicator.gameProviderIsConnected(sourceFile))
                        .thenReturn(false);
            }
        }

        @Nested
        class Successful {

            @Test
            void shouldBackupFile() {
                FileBackupContext fileBackupContext = TestFileBackupContext.enqueuedLocalGog();
                gameProviderIsConnectedFor(fileBackupContext.sourceFile());
                PersistedChangesToFileCopy persistedChangesToFileCopy = trackPersistedChangesToFileCopy();
                FilePath expectedFilePath = aUniqueFilePathIsResolvedFor(fileBackupContext);

                fileBackupService.backUpFile(fileBackupContext);

                assertOnlyPersistedStatusChangesWere(persistedChangesToFileCopy,
                        List.of(FileCopyStatus.IN_PROGRESS, FileCopyStatus.STORED_INTEGRITY_UNKNOWN));
                assertFilePathWasPersisted(persistedChangesToFileCopy, expectedFilePath);
                verify(fileCopyReplicator).replicate(
                        fileBackupContext.storageConnection(),
                        fileBackupContext.sourceFile(),
                        fileBackupContext.fileCopy());
            }

            private void assertFilePathWasPersisted(
                    PersistedChangesToFileCopy persistedChangesToFileCopy, FilePath expectedFilePath) {
                assertThat(persistedChangesToFileCopy.savedFilePaths())
                        .isEqualTo(Arrays.asList(
                                expectedFilePath, // Mark 'in progress'
                                expectedFilePath // Mark 'stored'
                        ));
            }
        }

        @Nested
        class ReservingFilePaths {

            private FilePathReservation aMockFilePathReservation() {
                var filePathReservation = mock(FilePathReservation.class);
                var filePath = new FilePath("someFileDir/someFile");
                when(filePathReservation.get()).thenReturn(filePath);
                return filePathReservation;
            }

            @Test
            void shouldNotCloseReservationBeforeReplicating() {
                FileBackupContext fileBackupContext = TestFileBackupContext.enqueuedLocalGog();
                gameProviderIsConnectedFor(fileBackupContext.sourceFile());
                FilePathReservation filePathReservation = aMockFilePathReservation();
                aUniqueFilePathIsResolved(fileBackupContext, filePathReservation);

                fileBackupService.backUpFile(fileBackupContext);

                InOrder inOrder = inOrder(fileCopyReplicator, filePathReservation);
                inOrder.verify(fileCopyReplicator).replicate(any(), any(), any());
                inOrder.verify(filePathReservation).close();
            }

            /*
             * It's safe to release the reservation immediately after replication, as the file already
             * exists in the storage behind the connection.
             */
            @Test
            void shouldCloseReservationAfterStoringFileCopy() {
                FileBackupContext fileBackupContext = TestFileBackupContext.enqueuedLocalGog();
                gameProviderIsConnectedFor(fileBackupContext.sourceFile());
                FilePathReservation filePathReservation = aMockFilePathReservation();
                aUniqueFilePathIsResolved(fileBackupContext, filePathReservation);

                fileBackupService.backUpFile(fileBackupContext);

                InOrder inOrder = inOrder(fileCopyRepository, filePathReservation);
                inOrder.verify(fileCopyRepository).save(argThat(fileCopy ->
                        fileCopy.getStatus() == FileCopyStatus.STORED_INTEGRITY_UNKNOWN));
                inOrder.verify(filePathReservation).close();
            }

            private void aUniqueFilePathIsResolved(
                    FileBackupContext fileBackupContext, FilePathReservation filePathReservation) {
                when(uniqueFilePathResolver.resolve(
                        fileBackupContext.backupTarget().getPathTemplate(),
                        fileBackupContext.sourceFile(),
                        fileBackupContext.storageConnection()
                )).thenReturn(filePathReservation);
            }
        }

        @Nested
        class Canceling {

            @Test
            void shouldMarkFileCopyAsTracked() {
                var storageConnection = new FakeUnixStorageConnection();
                var aFilePath = new FilePath("someFilePath");
                FileBackupContext fileBackupContext = TestFileBackupContext.enqueuedLocalGogBuilder()
                        .storageConnection(storageConnection)
                        .build();
                gameProviderIsConnectedFor(fileBackupContext.sourceFile());
                PersistedChangesToFileCopy persistedChangesToFileCopy = trackPersistedChangesToFileCopy();
                aUniqueFilePathIsResolvedFor(fileBackupContext);
                backupIsCanceledDuringReplication(aFilePath, storageConnection, fileBackupContext);

                fileBackupService.backUpFile(fileBackupContext);

                assertLastPersistedChangeWas(persistedChangesToFileCopy, FileCopyStatus.TRACKED);
            }

            @Test
            void shouldDeleteFile() {
                var storageConnection = new FakeUnixStorageConnection();
                FileBackupContext fileBackupContext = TestFileBackupContext.enqueuedLocalGogBuilder()
                        .storageConnection(storageConnection)
                        .build();
                FilePath filePath = aUniqueFilePathIsResolvedFor(fileBackupContext);
                storageConnection.createFile(filePath);
                gameProviderIsConnectedFor(fileBackupContext.sourceFile());
                backupIsCanceledDuringReplication(filePath, storageConnection, fileBackupContext);

                fileBackupService.backUpFile(fileBackupContext);

                assertThat(storageConnection.fileExists(filePath)).isFalse();
            }

            private void backupIsCanceledDuringReplication(
                    FilePath filePath,
                    FakeUnixStorageConnection storageConnection,
                    FileBackupContext fileBackupContext
            ) {
                doThrow(new FileWriteWasCanceledException(filePath, storageConnection))
                        .when(fileCopyReplicator).replicate(storageConnection, fileBackupContext.sourceFile(),
                                fileBackupContext.fileCopy());
            }

            @Test
            void shouldUnsetFileCopyFilePath() {
                var storageConnection = new FakeUnixStorageConnection();
                FileBackupContext fileBackupContext = TestFileBackupContext.enqueuedLocalGogBuilder()
                        .storageConnection(storageConnection)
                        .build();
                FilePath filePath = aUniqueFilePathIsResolvedFor(fileBackupContext);
                gameProviderIsConnectedFor(fileBackupContext.sourceFile());
                backupIsCanceledDuringReplication(filePath, storageConnection, fileBackupContext);

                fileBackupService.backUpFile(fileBackupContext);

                assertThat(fileBackupContext.fileCopy().getFilePath()).isNull();
            }
        }

        @Nested
        class Throwing {

            private void assertIsFailedWithReason(FileCopy fileCopy, Throwable coreException) {
                assertThat(fileCopy)
                        .satisfies(it -> assertSoftly(softly -> {
                            softly.assertThat(it.getStatus()).isEqualTo(FileCopyStatus.FAILED);
                            softly.assertThat(it.getFailedReason().value()).isEqualTo(coreException.getMessage());
                        }));
            }

            private RuntimeException fileCopyReplicatorThrowsAfterCreatingFile(
                    FakeUnixStorageConnection storageConnection, FilePath filePath) {
                var coreException = new RuntimeException("someMessage");
                doAnswer(_ -> {
                    storageConnection.createFile(filePath);
                    throw coreException;
                }).when(fileCopyReplicator).replicate(any(), any(), any());

                return coreException;
            }

            @Nested
            class WhenFileCopyReplicatorThrows {

                @Test
                void shouldRethrowWrapped() {
                    var storageConnection = new FakeUnixStorageConnection();
                    FileBackupContext fileBackupContext = TestFileBackupContext.enqueuedLocalGogBuilder()
                            .storageConnection(storageConnection)
                            .build();
                    gameProviderIsConnectedFor(fileBackupContext.sourceFile());
                    FilePath filePath = aUniqueFilePathIsResolvedFor(fileBackupContext);
                    RuntimeException coreException = fileCopyReplicatorThrowsAfterCreatingFile(
                            storageConnection, filePath);

                    assertThatThrownBy(() ->
                            fileBackupService.backUpFile(fileBackupContext))
                            .isInstanceOf(FileBackupFailedException.class)
                            .hasCause(coreException);
                }

                @Test
                void shouldMarkFileCopyAsFailedWithReason() {
                    var storageConnection = new FakeUnixStorageConnection();
                    FileBackupContext fileBackupContext = TestFileBackupContext.enqueuedLocalGogBuilder()
                            .storageConnection(storageConnection)
                            .build();
                    gameProviderIsConnectedFor(fileBackupContext.sourceFile());
                    FilePath filePath = aUniqueFilePathIsResolvedFor(fileBackupContext);
                    RuntimeException coreException = fileCopyReplicatorThrowsAfterCreatingFile(
                            storageConnection, filePath);

                    assertThatThrownBy(() -> fileBackupService.backUpFile(fileBackupContext))
                            .isInstanceOf(Throwable.class);

                    assertIsFailedWithReason(fileBackupContext.fileCopy(), coreException);
                    verify(fileCopyRepository, times(2)).save(fileBackupContext.fileCopy());
                }

                @SuppressWarnings("ThrowableNotThrown")
                @Test
                void shouldRemoveFile() {
                    var storageConnection = new FakeUnixStorageConnection();
                    FileBackupContext fileBackupContext = TestFileBackupContext.enqueuedLocalGogBuilder()
                            .storageConnection(storageConnection)
                            .build();
                    gameProviderIsConnectedFor(fileBackupContext.sourceFile());
                    FilePath filePath = aUniqueFilePathIsResolvedFor(fileBackupContext);
                    fileCopyReplicatorThrowsAfterCreatingFile(storageConnection, filePath);

                    assertThatThrownBy(() -> fileBackupService.backUpFile(fileBackupContext))
                            .isInstanceOf(Throwable.class);
                    assertThat(storageConnection.fileExists(filePath)).isFalse();
                }
            }

            @Nested
            class WhenPathResolverThrows {

                @Test
                void shouldWrapException() {
                    var storageConnection = new FakeUnixStorageConnection();
                    FileBackupContext fileBackupContext = TestFileBackupContext.trackedLocalGogBuilder()
                            .storageConnection(storageConnection)
                            .build();
                    gameProviderIsConnectedFor(fileBackupContext.sourceFile());
                    RuntimeException coreException = pathResolverAlwaysThrows();

                    assertThatThrownBy(() ->
                            fileBackupService.backUpFile(fileBackupContext))
                            .isInstanceOf(FileBackupFailedException.class)
                            .hasCause(coreException);
                }

                private RuntimeException pathResolverAlwaysThrows() {
                    var coreException = new TestException();
                    when(uniqueFilePathResolver.resolve(any(), any(), any()))
                            .thenThrow(coreException);

                    return coreException;
                }

                @Test
                void shouldMarkAsFailedWithReason() {
                    var storageConnection = new FakeUnixStorageConnection();
                    FileBackupContext fileBackupContext = TestFileBackupContext.trackedLocalGogBuilder()
                            .storageConnection(storageConnection)
                            .build();
                    gameProviderIsConnectedFor(fileBackupContext.sourceFile());
                    RuntimeException coreException = pathResolverAlwaysThrows();

                    assertThatThrownBy(() -> fileBackupService.backUpFile(fileBackupContext))
                            .isInstanceOf(Throwable.class);

                    assertIsFailedWithReason(fileBackupContext.fileCopy(), coreException);
                    verify(fileCopyRepository, times(1)).save(fileBackupContext.fileCopy());
                    assertThat(fileBackupContext.fileCopy().getFilePath()).isNull();
                }

                @Test
                void shouldMarkFileCopyAsFailedWithUnknownErrorMessageGivenExceptionMessageIsNull() {
                    FileBackupContext fileBackupContext = TestFileBackupContext.trackedLocalGog();
                    gameProviderIsConnectedFor(fileBackupContext.sourceFile());
                    RuntimeException coreException = pathResolverThrowsWithNullMessage();

                    assertThatThrownBy(() ->
                            fileBackupService.backUpFile(fileBackupContext))
                            .isInstanceOf(FileBackupFailedException.class)
                            .hasCause(coreException);
                    assertThat(fileBackupContext.fileCopy().getFailedReason())
                            .isEqualTo(new FileCopyFailureReason("Unknown error"));
                }

                private RuntimeException pathResolverThrowsWithNullMessage() {
                    var coreException = mock(RuntimeException.class); // getMessage() will return null
                    when(uniqueFilePathResolver.resolve(any(), any(), any()))
                            .thenThrow(coreException);
                    return coreException;
                }

                @SuppressWarnings("ThrowableNotThrown")
                @Test
                void shouldNotTryToDeleteFileGivenFileCopyDoesNotHaveFilePath() {
                    StorageConnection storageConnection = mock();
                    FileBackupContext fileBackupContext = TestFileBackupContext.trackedLocalGogBuilder()
                            .storageConnection(storageConnection)
                            .build();
                    gameProviderIsConnectedFor(fileBackupContext.sourceFile());
                    pathResolverAlwaysThrows();

                    assertThatThrownBy(() -> fileBackupService.backUpFile(fileBackupContext))
                            .isInstanceOf(Throwable.class);

                    verify(storageConnection, never()).deleteIfExists(any());
                }
            }

            @Nested
            class WhenFileDeleteThrows {

                @Test
                void shouldWrapException() {
                    FakeUnixStorageConnection storageConnection = storageConnectionFailingOnFileDeletion();
                    var aFilePath = new FilePath("filePath");
                    FileBackupContext fileBackupContext = TestFileBackupContext.enqueuedLocalGogBuilder()
                            .storageConnection(storageConnection)
                            .build();
                    gameProviderIsConnectedFor(fileBackupContext.sourceFile());
                    aUniqueFilePathIsResolvedFor(fileBackupContext);
                    RuntimeException coreException =
                            fileCopyReplicatorThrowsAfterCreatingFile(storageConnection, aFilePath);

                    assertThatThrownBy(() ->
                            fileBackupService.backUpFile(fileBackupContext))
                            .isInstanceOf(FileBackupFailedException.class)
                            .hasCause(coreException);
                }

                private FakeUnixStorageConnection storageConnectionFailingOnFileDeletion() {
                    var storageConnection = new FakeUnixStorageConnection();
                    var fileDeletionException = new RuntimeException("File deletion exception");
                    storageConnection.setShouldThrowOnFileDeletion(fileDeletionException);
                    return storageConnection;
                }

                @Test
                void shouldMarkFileCopyAsFailedWithReason() {
                    FakeUnixStorageConnection storageConnection = storageConnectionFailingOnFileDeletion();
                    var aFilePath = new FilePath("filePath");
                    FileBackupContext fileBackupContext = TestFileBackupContext.enqueuedLocalGogBuilder()
                            .storageConnection(storageConnection)
                            .build();
                    gameProviderIsConnectedFor(fileBackupContext.sourceFile());
                    aUniqueFilePathIsResolvedFor(fileBackupContext);
                    RuntimeException coreException =
                            fileCopyReplicatorThrowsAfterCreatingFile(storageConnection, aFilePath);

                    assertThatThrownBy(() -> fileBackupService.backUpFile(fileBackupContext))
                            .isInstanceOf(Throwable.class);

                    assertIsFailedWithReason(fileBackupContext.fileCopy(), coreException);
                    verify(fileCopyRepository, times(2)).save(fileBackupContext.fileCopy());
                }

                @SuppressWarnings("ThrowableNotThrown")
                @Test
                void shouldNotUnsetFileCopyFilePath() {
                    FakeUnixStorageConnection storageConnection = storageConnectionFailingOnFileDeletion();
                    var aFilePath = new FilePath("filePath");
                    FileBackupContext fileBackupContext = TestFileBackupContext.enqueuedLocalGogBuilder()
                            .storageConnection(storageConnection)
                            .build();
                    gameProviderIsConnectedFor(fileBackupContext.sourceFile());
                    aUniqueFilePathIsResolvedFor(fileBackupContext);
                    fileCopyReplicatorThrowsAfterCreatingFile(storageConnection, aFilePath);

                    assertThatThrownBy(() -> fileBackupService.backUpFile(fileBackupContext))
                            .isInstanceOf(Throwable.class);

                    assertThat(fileBackupContext.fileCopy().getFilePath()).isNotNull();
                    verify(fileCopyRepository, times(2)).save(fileBackupContext.fileCopy());
                }
            }
        }
    }
}
