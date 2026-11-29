package dev.codesoapbox.backity.core.backuptarget.application;

import dev.codesoapbox.backity.core.backuptarget.domain.BackupTargetName;
import dev.codesoapbox.backity.core.backuptarget.domain.PathTemplate;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnectionId;

public record AddBackupTargetCommand(
        BackupTargetName name,
        StorageConnectionId storageConnectionId,
        PathTemplate pathTemplate
) {
}
