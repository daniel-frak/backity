package dev.codesoapbox.backity.core.storageconnection.infrastructure.adapters.driving.api.http.controllers;

import dev.codesoapbox.backity.core.storageconnection.application.GetStorageConnectionStatusesUseCase;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnectionId;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnectionStatus;
import dev.codesoapbox.backity.core.storageconnection.infrastructure.adapters.driving.api.http.model.StorageConnectionStatusesResponseHttpDto;
import dev.codesoapbox.backity.core.storageconnection.infrastructure.adapters.driving.api.http.model.StorageConnectionStatusesResponseHttpDtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Map;

@RequiredArgsConstructor
@StorageConnectionStatusesRestResource
public class GetStorageConnectionStatusesController {

    private final GetStorageConnectionStatusesUseCase getStorageConnectionStatusesUseCase;
    private final StorageConnectionStatusesResponseHttpDtoMapper mapper;

    @GetMapping
    public StorageConnectionStatusesResponseHttpDto getStorageConnectionStatuses() {
        Map<StorageConnectionId, StorageConnectionStatus> storageConnectionStatuses =
                getStorageConnectionStatusesUseCase.execute();

        return mapper.toDto(storageConnectionStatuses);
    }
}
