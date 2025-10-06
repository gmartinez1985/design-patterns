package com.germarna.patterns.command.hexagonalddd.shared.bus.audit.adapter.jpa;

import com.germarna.patterns.command.hexagonalddd.shared.bus.audit.model.CommandRecord;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AuditCommandRecordMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "occurredAt", source = "startTime")
    @Mapping(target = "durationMs", source = "durationMs")
    @Mapping(target = "outcome", expression = "java(commandRecord.outcome.name())")
    @Mapping(target = "commandName", source = "commandName")
    @Mapping(target = "commandId", source = "commandId")
    @Mapping(target = "content", source = "content")
    @Mapping(target = "errorMessage", source = "error")
    AuditCommandEntity toEntity(CommandRecord commandRecord);
}
