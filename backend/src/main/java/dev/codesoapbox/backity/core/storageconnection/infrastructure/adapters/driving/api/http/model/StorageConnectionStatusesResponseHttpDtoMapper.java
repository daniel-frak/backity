package dev.codesoapbox.backity.core.storageconnection.infrastructure.adapters.driving.api.http.model;

import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnectionId;
import dev.codesoapbox.backity.core.storageconnection.domain.StorageConnectionStatus;
import dev.codesoapbox.backity.shared.infrastructure.adapters.driving.api.http.SharedHttpDtoMapperConfig;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.Map;

@Mapper(config = SharedHttpDtoMapperConfig.class,
        uses = StorageConnectionValueObjectHttpDtoMapper.class)
public interface StorageConnectionStatusesResponseHttpDtoMapper {

    @Mapping(target = "statuses", source = "statusesById")
    StorageConnectionStatusesResponseHttpDto toDto(Map<StorageConnectionId, StorageConnectionStatus> statusesById);
}
