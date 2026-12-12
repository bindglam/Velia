package io.github.bindglam.velia.animation;

import org.jetbrains.annotations.NotNull;

import java.util.EnumSet;
import java.util.Set;

public record Transition(
        @NotNull Set<TransitionProperty> properties,
        @NotNull AnimationSpec spec,
        int delayTicks
) {
    public Transition {
        if (delayTicks < 0) {
            throw new IllegalArgumentException("delayTicks must be >= 0: " + delayTicks);
        }
        properties = Set.copyOf(properties);
    }

    public static @NotNull Transition none() {
        return new Transition(Set.of(), AnimationSpec.instant(), 0);
    }

    public static @NotNull Transition all(@NotNull AnimationSpec spec) {
        return new Transition(EnumSet.of(TransitionProperty.ALL), spec, 0);
    }

    public static @NotNull Transition of(@NotNull AnimationSpec spec, @NotNull TransitionProperty... properties) {
        if (properties.length == 0) {
            return all(spec);
        }
        EnumSet<TransitionProperty> set = EnumSet.noneOf(TransitionProperty.class);
        for (TransitionProperty property : properties) {
            set.add(property);
        }
        return new Transition(set, spec, 0);
    }

    public @NotNull Transition withDelay(int delayTicks) {
        return new Transition(properties, spec, delayTicks);
    }
}
