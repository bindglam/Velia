package io.github.bindglam.velia.event;

import org.jetbrains.annotations.NotNull;

@FunctionalInterface
public interface UiEventHandler<E extends UiEvent> {
    void handle(@NotNull E event);
}
