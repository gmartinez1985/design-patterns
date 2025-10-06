package com.germarna.patterns.command.hexagonalddd.shared.bus.core.unwrap;

import com.germarna.patterns.command.hexagonalddd.shared.kernel.decorator.BaseUseCaseDecorator;
import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.UseCase;

import java.util.*;

public final class DefaultUseCaseUnwrapper implements UseCaseUnwrapper {

    @Override
    public UseCase<?, ?> unwrap(UseCase<?, ?> useCase) {
        UseCase<?, ?> current = useCase;
        while (current instanceof BaseUseCaseDecorator<?, ?> deco) {
            UseCase<?, ?> next = deco.getDelegate();
            if (next == null) break;
            current = next;
        }
        return current;
    }

    @Override
    public List<UseCase<?, ?>> retainOutermost(List<UseCase<?, ?>> all) {
        Objects.requireNonNull(all, "all");
        // Reunimos TODOS los delegates (transitivamente) para excluirlos después
        Map<UseCase<?, ?>, Boolean> delegates = new IdentityHashMap<>();
        for (UseCase<?, ?> uc : all) {
            addDelegatesRecursively(uc, delegates);
        }
        // Nos quedamos con los que NO son delegate de nadie => outermost
        List<UseCase<?, ?>> out = new ArrayList<>(all.size());
        for (UseCase<?, ?> uc : all) {
            if (!delegates.containsKey(uc)) out.add(uc);
        }
        return List.copyOf(out);
    }

    private void addDelegatesRecursively(UseCase<?, ?> uc, Map<UseCase<?, ?>, Boolean> dst) {
        UseCase<?, ?> current = uc;
        while (current instanceof BaseUseCaseDecorator<?, ?> deco) {
            UseCase<?, ?> next = deco.getDelegate();
            if (next == null) break;
            dst.put(next, Boolean.TRUE);   // marca a este como “es delegado de otro”
            current = next;
        }
    }
}
