package dev.codesoapbox.backity.core.backuptarget.domain;

import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnectionId;

import java.time.LocalDateTime;

@lombok.Builder(
        builderClassName = "Builder", builderMethodName = "", buildMethodName = "internalBuild", setterPrefix = "with")
public class TestBackupTarget {

    @lombok.Builder.Default
    private BackupTargetId id = new BackupTargetId("eda52c13-ddf7-406f-97d9-d3ce2cab5a76");

    @lombok.Builder.Default
    private LocalDateTime dateCreated = LocalDateTime.parse("2022-04-29T14:15:53");

    @lombok.Builder.Default
    private LocalDateTime dateModified = LocalDateTime.parse("2023-04-29T14:15:53");

    private BackupTargetName name;

    private StorageConnectionId storageConnectionId;

    @lombok.Builder.Default
    private PathTemplate pathTemplate = new PathTemplate("games/{GAME_PROVIDER_ID}/{GAME_TITLE}/{FILENAME}");

    public static BackupTarget localFolder() {
        return localFolderBuilder().build();
    }

    public static Builder localFolderBuilder() {
        return new Builder()
                .withId(new BackupTargetId("eda52c13-ddf7-406f-97d9-d3ce2cab5a76"))
                .withName(new BackupTargetName("Local folder"))
                .withStorageConnectionId(new StorageConnectionId("LOCAL_FOLDER_STORAGE_CONNECTION"));
    }

    public static BackupTarget s3Bucket() {
        return s3BucketBuilder()
                .build();
    }

    public static Builder s3BucketBuilder() {
        return localFolderBuilder()
                .withId(new BackupTargetId("ac74de14-ee63-446d-b97d-d152ab846cad"))
                .withName(new BackupTargetName("S3 bucket"))
                .withStorageConnectionId(new StorageConnectionId("S3_STORAGE_CONNECTION"));
    }

    public static class Builder {

        public BackupTarget build() {
            TestBackupTarget temp = internalBuild();
            return new BackupTarget(temp.id, temp.dateCreated, temp.dateModified, temp.storageConnectionId, temp.name,
                    temp.pathTemplate);
        }
    }
}
