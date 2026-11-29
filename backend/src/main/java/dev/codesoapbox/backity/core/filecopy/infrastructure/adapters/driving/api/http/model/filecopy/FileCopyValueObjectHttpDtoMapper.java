package dev.codesoapbox.backity.core.filecopy.infrastructure.adapters.driving.api.http.model.filecopy;

import dev.codesoapbox.backity.core.filecopy.domain.FileCopyFailureReason;
import dev.codesoapbox.backity.core.filecopy.domain.FileCopyId;
import dev.codesoapbox.backity.core.storageconnection.domain.FilePath;

public class FileCopyValueObjectHttpDtoMapper {

    public String getValue(FileCopyId id) {
        return id.value().toString();
    }

    public String getValue(FilePath filePath) {
        return filePath.toString();
    }

    public String getValue(FileCopyFailureReason reason) {
        return reason.value();
    }
}
