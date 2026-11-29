package dev.codesoapbox.backity.core.backuptarget.domain;

import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnectionId;
import lombok.*;

import java.time.LocalDateTime;

@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@AllArgsConstructor
@Getter
@ToString
public class BackupTarget {

    @EqualsAndHashCode.Include
    @NonNull
    private final BackupTargetId id;

    private final LocalDateTime dateCreated; // Provided by DB
    private final LocalDateTime dateModified; // Provided by DB

    @NonNull
    private final StorageConnectionId storageConnectionId;

    @NonNull
    @Setter
    private BackupTargetName name;

    @NonNull
    private PathTemplate pathTemplate;

    public static BackupTarget create(
            BackupTargetName name, StorageConnectionId storageConnectionId, PathTemplate pathTemplate) {
        return new BackupTarget(
                BackupTargetId.newInstance(),
                null,
                null,
                storageConnectionId,
                name,
                pathTemplate
        );
    }
}
