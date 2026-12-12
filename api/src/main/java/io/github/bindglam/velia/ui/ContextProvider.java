package io.github.bindglam.velia.ui;

import io.github.bindglam.velia.reactive.ContextKey;
import io.github.bindglam.velia.style.Modifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public record ContextProvider<T>(
        @Nullable String key,
        @NotNull Modifier modifier,
        @NotNull ContextKey<T> contextKey,
        T value,
        @NotNull Element child
) implements Element {
    public ContextProvider {
        Objects.requireNonNull(modifier, "modifier");
        Objects.requireNonNull(contextKey, "contextKey");
        Objects.requireNonNull(child, "child");
    }

    public static <T> @NotNull ContextProvider<T> of(
            @NotNull ContextKey<T> contextKey,
            T value,
            @NotNull Element child
    ) {
        return new ContextProvider<>(null, Modifier.empty(), contextKey, value, child);
    }
}
