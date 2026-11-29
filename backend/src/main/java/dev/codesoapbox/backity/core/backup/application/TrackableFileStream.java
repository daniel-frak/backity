package dev.codesoapbox.backity.core.backup.application;

import dev.codesoapbox.backity.core.backup.application.writeprogress.OutputStreamProgressTracker;
import dev.codesoapbox.backity.core.storageconnection.domain.FilePath;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnection;
import reactor.core.publisher.Flux;

public interface TrackableFileStream {

    void writeToStorageConnection(StorageConnection storageConnection, FilePath filePath, Flux<Boolean> cancelTrigger);

    OutputStreamProgressTracker outputStreamProgressTracker();
}
