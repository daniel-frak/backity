package dev.codesoapbox.backity.core.storageconnection.infrastructure.adapters.driving.api.http.model;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "StorageConnectionStatus")
public enum StorageConnectionStatusHttpDto {

    NOT_CONNECTED, CONNECTED
}
