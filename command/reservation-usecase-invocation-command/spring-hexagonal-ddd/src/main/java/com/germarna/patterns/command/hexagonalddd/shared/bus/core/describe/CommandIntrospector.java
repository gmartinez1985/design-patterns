package com.germarna.patterns.command.hexagonalddd.shared.bus.core.describe;

public interface CommandIntrospector {
    CommandDescription describe(Object command);
}
