package com.germarna.patterns.command.hexagonalddd.shared.bus.audit.adapter.noop;

import com.germarna.patterns.command.hexagonalddd.shared.bus.audit.spi.CommandAuditRepositoryPort;
import com.germarna.patterns.command.hexagonalddd.shared.bus.audit.model.CommandRecord;

public class CommandAuditRepositoryNoOpAdapter implements CommandAuditRepositoryPort {
    @Override public void append(CommandRecord commandRecord) {  }
}
