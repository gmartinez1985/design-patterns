package com.germarna.patterns.command.hexagonalddd.shared.bus.audit.adapter.jpa;

import org.springframework.data.repository.CrudRepository;


public interface AuditCommandRepository extends CrudRepository<AuditCommandEntity, Long> { }
