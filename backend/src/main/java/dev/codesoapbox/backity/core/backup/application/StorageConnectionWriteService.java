package dev.codesoapbox.backity.core.backup.application;

import dev.codesoapbox.backity.core.backup.application.exceptions.ConcurrentFileWriteException;
import dev.codesoapbox.backity.core.backup.application.exceptions.StorageConnectionWriteFailedException;
import dev.codesoapbox.backity.core.backup.application.writeprogress.OutputStreamProgressTracker;
import dev.codesoapbox.backity.core.storageconnection.domain.FilePath;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnection;
import dev.codesoapbox.backity.core.storageconnection.domain.UniqueFilePathResolver;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@RequiredArgsConstructor
public class StorageConnectionWriteService {

    /// [UniqueFilePathResolver] should already guarantee active backups are unique among themselves.
    /// This acts as a second layer of protection.
    ///
    /// Warning! This alone is not enough to protect against overwriting existing files
    /// if multiple instances of this application are running.
    /// If multiple instances may be running, it is likely best to only allow one of them to perform backups at a time
    /// (e.g., by using a distributed lock).
    private final ConcurrentHashMap<WriteDestination, ActiveWrite> activeWritesByDestination =
            new ConcurrentHashMap<>();

    public void writeFileToStorage(
            TrackableFileStream trackableFileStream, StorageConnection storageConnection, FilePath filePath) {
        var writeDestination = new WriteDestination(storageConnection.getId(), filePath);
        initializeCancellationTracker(writeDestination);
        try {
            Flux<Boolean> cancelTrigger = getCancelTrigger(writeDestination);
            trackableFileStream.writeToStorageConnection(storageConnection, filePath, cancelTrigger);

            OutputStreamProgressTracker outputStreamProgressTracker = trackableFileStream.outputStreamProgressTracker();
            validateWrittenFileSize(storageConnection, filePath, outputStreamProgressTracker.getContentLengthBytes());
        } finally {
            activeWritesByDestination.remove(writeDestination);
        }
    }

    private void initializeCancellationTracker(WriteDestination writeDestination) {
        ActiveWrite existingActiveWrite =
                activeWritesByDestination.putIfAbsent(writeDestination, new ActiveWrite());
        if (existingActiveWrite != null) {
            throw new ConcurrentFileWriteException(writeDestination);
        }
    }

    private Flux<Boolean> getCancelTrigger(WriteDestination writeDestination) {
        return activeWritesByDestination.get(writeDestination).getCancelSignal().asFlux();
    }

    private void validateWrittenFileSize(
            StorageConnection storageConnection, FilePath filePath, long expectedSizeInBytes) {
        long sizeInBytesOnDisk = storageConnection.getSizeInBytes(filePath);
        if (sizeInBytesOnDisk != expectedSizeInBytes) {
            throw new StorageConnectionWriteFailedException(
                    "The written size of " + filePath + " is not what was expected (was "
                            + sizeInBytesOnDisk + ", expected " + expectedSizeInBytes + ")");
        } else {
            log.info("Filesize check for {} passed successfully", filePath);
        }
    }

    public void cancelWrite(@NonNull WriteDestination writeDestination) {
        ActiveWrite activeWrite = activeWritesByDestination.get(writeDestination);
        if (activeWrite != null) {
            activeWrite.triggerCancellation();
        }
    }

    @Getter
    private static final class ActiveWrite {

        private final Sinks.Many<Boolean> cancelSignal = Sinks.many().replay().latest();

        public void triggerCancellation() {
            cancelSignal.tryEmitNext(true);
        }
    }
}
