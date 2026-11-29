package dev.codesoapbox.backity.core.filecopy.application.usecases;

import dev.codesoapbox.backity.core.backuptarget.domain.BackupTarget;
import dev.codesoapbox.backity.core.backuptarget.domain.BackupTargetRepository;
import dev.codesoapbox.backity.core.backuptarget.domain.TestBackupTarget;
import dev.codesoapbox.backity.core.filecopy.domain.*;
import dev.codesoapbox.backity.core.filecopy.domain.exceptions.FileCopyNotBackedUpException;
import dev.codesoapbox.backity.core.storageconnection.domain.FakeUnixStorageConnection;
import dev.codesoapbox.backity.core.storageconnection.domain.FilePath;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnectionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeleteFileCopyUseCaseTest {

    private DeleteFileCopyUseCase useCase;

    @Mock
    private FileCopyRepository fileCopyRepository;

    @Mock
    private BackupTargetRepository backupTargetRepository;

    @Mock
    private StorageConnectionRepository storageConnectionRepository;

    @BeforeEach
    void setUp() {
        useCase = new DeleteFileCopyUseCase(fileCopyRepository, backupTargetRepository, storageConnectionRepository);
    }

    @Test
    void shouldDeleteFileCopyGivenSourceFileStatusIsStoredIntegrityUnknown() {
        FileCopy fileCopy = storedUnverifiedFileCopyExists();
        FilePath filePath = fileCopy.getFilePath();
        FakeUnixStorageConnection storageConnection = storageConnectionExists(fileCopy);
        storageConnection.createFile(filePath);

        useCase.execute(fileCopy.getId());

        assertThat(storageConnection.fileExists(filePath)).isFalse();
    }

    private FileCopy storedUnverifiedFileCopyExists() {
        FileCopy fileCopy = TestFileCopy.storedIntegrityUnknown();
        when(fileCopyRepository.getById(fileCopy.getId()))
                .thenReturn(fileCopy);
        return fileCopy;
    }

    private FakeUnixStorageConnection storageConnectionExists(FileCopy fileCopy) {
        BackupTarget backupTarget = backupTargetExists(fileCopy);
        return storageConnectionExists(backupTarget);
    }

    private FakeUnixStorageConnection storageConnectionExists(BackupTarget backupTarget) {
        var storageConnection = new FakeUnixStorageConnection();
        lenient().when(storageConnectionRepository.getById(backupTarget.getStorageConnectionId()))
                .thenReturn(storageConnection);
        return storageConnection;
    }

    private BackupTarget backupTargetExists(FileCopy fileCopy) {
        BackupTarget backupTarget = TestBackupTarget.localFolder();
        lenient().when(backupTargetRepository.getById(fileCopy.getNaturalId().backupTargetId()))
                .thenReturn(backupTarget);
        return backupTarget;
    }

    @Test
    void shouldChangeStatusOfFileCopyGivenDeletingFile() {
        FileCopy fileCopy = storedUnverifiedFileCopyExists();
        storageConnectionExists(fileCopy);

        useCase.execute(fileCopy.getId());

        assertThat(fileCopy.getStatus()).isEqualTo(FileCopyStatus.TRACKED);
        verify(fileCopyRepository).save(fileCopy);
    }

    @Test
    void shouldNotChangeStatusOfSourceFileGivenFileDeletionFailed() {
        FileCopy fileCopy = storedUnverifiedFileCopyExists();
        FakeUnixStorageConnection storageConnection = storageConnectionExists(fileCopy);
        var exception = new RuntimeException("test");
        storageConnection.setShouldThrowOnFileDeletion(exception);

        assertThatThrownBy(() -> useCase.execute(fileCopy.getId()))
                .isSameAs(exception);

        assertThat(fileCopy.getStatus()).isNotEqualTo(FileCopyStatus.TRACKED);
        verify(fileCopyRepository, never()).save(any());
    }

    @Test
    void shouldThrowGivenSourceFileStatusIsNotStored() {
        FileCopy fileCopy = enqueuedFileCopyExists();
        FileCopyId fileCopyId = fileCopy.getId();

        assertThatThrownBy(() -> useCase.execute(fileCopyId))
                .isInstanceOf(FileCopyNotBackedUpException.class)
                .hasMessageContaining(fileCopyId.toString());
    }

    private FileCopy enqueuedFileCopyExists() {
        FileCopy fileCopy = TestFileCopy.enqueued();
        when(fileCopyRepository.getById(fileCopy.getId()))
                .thenReturn(fileCopy);

        return fileCopy;
    }
}
