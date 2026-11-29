package dev.codesoapbox.backity.core.storageconnection.infrastructure.adapters.driving.api.http.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.Map;

@Schema(name = "StorageConnectionStatusesResponse")
public record StorageConnectionStatusesResponseHttpDto(
        @NotNull Map<String, @Valid StorageConnectionStatusHttpDto> statuses
) {
}
