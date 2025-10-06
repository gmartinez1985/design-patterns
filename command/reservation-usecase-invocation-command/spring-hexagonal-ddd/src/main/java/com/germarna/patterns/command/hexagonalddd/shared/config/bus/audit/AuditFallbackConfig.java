package com.germarna.patterns.command.hexagonalddd.shared.config.bus.audit;

import com.germarna.patterns.command.hexagonalddd.shared.bus.audit.adapter.noop.CommandAuditRepositoryNoOpAdapter;
import com.germarna.patterns.command.hexagonalddd.shared.bus.audit.spi.CommandAuditRepositoryPort;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(SharedAuditProperties.class)
public class AuditFallbackConfig {

    @Bean
    @ConditionalOnProperty(prefix = "shared.audit", name = "enabled", havingValue = "false", matchIfMissing = true)
    @ConditionalOnMissingBean(CommandAuditRepositoryPort.class)
    public CommandAuditRepositoryPort commandAuditRepositoryNoOp() {
        return new CommandAuditRepositoryNoOpAdapter();
    }
}
