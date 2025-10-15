package com.germarna.patterns.command.hexagonalddd.shared.commandbus.api;

import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.Command;

public interface CommandBus {
    <C extends Command, R> R dispatch(C command);
}
