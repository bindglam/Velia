package io.github.bindglam.velia.reactive;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public final class ContextKey<T> {
    private final String name;
    private final @Nullable T defaultValue;

    private ContextKey(@NotNull String name, @Nullable T defaultValue) {
        this.name = Objects.requireNonNull(name, "name");
        this.defaultValue = defaultValue;
    }

    public static <T> @NotNull ContextKey<T> of(@NotNull String name) {
        return new ContextKey<>(name, null);
    }

    public static <T> @NotNull ContextKey<T> of(@NotNull String name, @Nullable T defaultValue) {
        return new ContextKey<>(name, defaultValue);
    }

    public @NotNull String name() {
        return name;
    }

    public @Nullable T defaultValue() {
        return defaultValue;
    }

    @Override
    public String toString() {
        return "ContextKey(" + name + ")";
    }
}
