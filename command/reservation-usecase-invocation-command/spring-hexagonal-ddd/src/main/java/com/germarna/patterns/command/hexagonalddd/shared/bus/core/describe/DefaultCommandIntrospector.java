package com.germarna.patterns.command.hexagonalddd.shared.bus.core.describe;

import java.lang.reflect.Method;
import java.util.Objects;
import java.util.UUID;

public final class DefaultCommandIntrospector implements CommandIntrospector {

    private static final String[] ID_METHODS = { "getId", "id", "getCommandId", "commandId" };

    @Override
    public CommandDescription describe(Object command) {
        Objects.requireNonNull(command, "command");
        String name = command.getClass().getSimpleName();
        String id = tryExtractId(command);
        String content = safeContent(command);
        return new CommandDescription(name, id, content);
    }

    private String safeContent(Object command) {
        try {
            return String.valueOf(command);
        } catch (Throwable t) {
            return command.getClass().getSimpleName() + "{toString-error}";
        }
    }

    private String tryExtractId(Object command) {
        Class<?> cls = command.getClass();
        for (String mname : ID_METHODS) {
            try {
                Method m = cls.getMethod(mname);
                if (m.getParameterCount() == 0) {
                    Object val = m.invoke(command);
                    if (val != null) return toStringId(val);
                }
            } catch (NoSuchMethodException ignored) {
                // método no existe, seguimos probando
            } catch (Throwable ignored) {
                // si falla la invocación, ignoramos y seguimos
            }
        }
        return null; // sin id conocida → mantenemos comportamiento anterior
    }

    private String toStringId(Object v) {
        if (v instanceof CharSequence cs) return cs.toString();
        if (v instanceof UUID uuid) return uuid.toString();
        if (v instanceof Number n) return String.valueOf(n);
        return v.toString();
    }
}
