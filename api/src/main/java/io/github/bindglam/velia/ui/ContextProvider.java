package io.github.bindglam.velia.ui;

import io.github.bindglam.velia.reactive.ContextKey;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public record ContextProvider<T>(
        @Nullable String key,
        @NotNull ContextKey<T> contextKey,
        T value,
        @NotNull Element child
) implements Element {
    public ContextProvider {
        Objects.requireNonNull(contextKey, "contextKey");
        Objects.requireNonNull(child, "child");
    }

    public static <T> @NotNull ContextProvider<T> of(
            @NotNull ContextKey<T> contextKey,
            T value,
            @NotNull Element child
    ) {
        return new ContextProvider<>(null, contextKey, value, child);
    }
}
