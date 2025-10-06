package com.germarna.patterns.command.hexagonalddd.shared.bus.audit.spi;

import com.germarna.patterns.command.hexagonalddd.shared.bus.audit.model.CommandRecord;

public interface CommandAuditRepositoryPort {
    void append(CommandRecord commandRecord);
}
