package io.github.bindglam.velia.event;

import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public record EventListenerBinding<E extends UiEvent>(
        @NotNull Class<E> eventType,
        @NotNull EventPhase phase,
        @NotNull UiEventHandler<E> handler
) {
    public EventListenerBinding {
        Objects.requireNonNull(eventType, "eventType");
        Objects.requireNonNull(phase, "phase");
        Objects.requireNonNull(handler, "handler");
    }

    public static <E extends UiEvent> @NotNull EventListenerBinding<E> of(
            @NotNull Class<E> eventType,
            @NotNull EventPhase phase,
            @NotNull UiEventHandler<E> handler
    ) {
        return new EventListenerBinding<>(eventType, phase, handler);
    }

    public static <E extends UiEvent> @NotNull EventListenerBinding<E> bubble(
            @NotNull Class<E> eventType,
            @NotNull UiEventHandler<E> handler
    ) {
        return new EventListenerBinding<>(eventType, EventPhase.BUBBLE, handler);
    }
}
