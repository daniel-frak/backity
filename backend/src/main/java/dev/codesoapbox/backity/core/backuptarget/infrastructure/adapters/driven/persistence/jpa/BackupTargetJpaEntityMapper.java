package dev.codesoapbox.backity.core.backuptarget.infrastructure.adapters.driven.persistence.jpa;

import dev.codesoapbox.backity.core.backuptarget.domain.BackupTarget;
import dev.codesoapbox.backity.core.filecopy.infrastructure.adapters.driven.persistence.jpa.filecopy.FileCopyValueObjectJpaDtoMapper;
import dev.codesoapbox.backity.core.sourcefile.infrastructure.adapters.driven.persistence.jpa.SourceFileValueObjectJpaDtoMapper;
import dev.codesoapbox.backity.core.storageconnection.infrastructure.adapters.driven.persistence.jpa.StorageConnectionValueObjectJpaDtoMapper;
import dev.codesoapbox.backity.shared.infrastructure.adapters.driven.persistence.jpa.SharedJpaDtoMapperConfig;
import org.mapstruct.Mapper;

@Mapper(config = SharedJpaDtoMapperConfig.class,
        uses = {
                FileCopyValueObjectJpaDtoMapper.class,
                BackupTargetValueObjectJpaDtoMapper.class,
                SourceFileValueObjectJpaDtoMapper.class,
                StorageConnectionValueObjectJpaDtoMapper.class
        })
public interface BackupTargetJpaEntityMapper {

    BackupTargetJpaEntity toEntity(BackupTarget model);

    BackupTarget toDomain(BackupTargetJpaEntity entity);
}
