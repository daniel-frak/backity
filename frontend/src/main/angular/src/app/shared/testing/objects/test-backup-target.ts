import {BackupTarget} from "@backend";

export namespace TestBackupTarget {

  export function localFolder(): BackupTarget {
    return {
      id: "localFolderBackupTargetId",
      storageConnectionId: "someStorageConnectionId",
      name: "Local folder backup target",
      pathTemplate: "somePathTemplate"
    };
  }

  export function s3(): BackupTarget {
    return {
      id: "s3BackupTargetId",
      storageConnectionId: "someStorageConnectionId",
      name: "Local folder backup target",
      pathTemplate: "somePathTemplate"
    };
  }
}
