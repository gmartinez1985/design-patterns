package com.germarna.patterns.command.hexagonalddd.shared.bus.audit.adapter.jpa;

import com.germarna.patterns.command.hexagonalddd.shared.bus.audit.model.CommandRecord;
import com.germarna.patterns.command.hexagonalddd.shared.bus.audit.spi.CommandAuditRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(prefix = "shared.audit", name = "enabled", havingValue = "true")
@RequiredArgsConstructor
public class CommandAuditRepositoryAdapter implements CommandAuditRepositoryPort {
    private final AuditCommandRepository repository;
    private final AuditCommandRecordMapper mapper;

    @Async
    @Override
    public void append(CommandRecord commandRecord) {
        AuditCommandEntity entity = mapper.toEntity(commandRecord);
        repository.save(entity);
    }
}
