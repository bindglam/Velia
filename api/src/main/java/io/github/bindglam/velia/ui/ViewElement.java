package io.github.bindglam.velia.ui;

import io.github.bindglam.velia.style.Modifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public record ViewElement(
        @Nullable String key,
        @NotNull Modifier modifier,
        @NotNull View view
) implements Element {
    public ViewElement {
        Objects.requireNonNull(modifier, "modifier");
        Objects.requireNonNull(view, "view");
    }

    public @NotNull ViewElement key(@Nullable String key) {
        return new ViewElement(key, modifier, view);
    }

    public @NotNull ViewElement modifier(@NotNull Modifier modifier) {
        return new ViewElement(key, modifier, view);
    }
}
