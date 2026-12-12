package io.github.bindglam.velia.ui;

import io.github.bindglam.velia.style.Modifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public record OverlayPortal(
        @Nullable String key,
        @NotNull Modifier modifier,
        int layer,
        @NotNull Element child
) implements Element {
    public OverlayPortal {
        Objects.requireNonNull(modifier, "modifier");
        Objects.requireNonNull(child, "child");
    }

    public static @NotNull OverlayPortal of(@NotNull Element child) {
        return new OverlayPortal(null, Modifier.empty(), 0, child);
    }

    public static @NotNull OverlayPortal of(int layer, @NotNull Element child) {
        return new OverlayPortal(null, Modifier.empty(), layer, child);
    }

    public @NotNull OverlayPortal key(@Nullable String key) {
        return new OverlayPortal(key, modifier, layer, child);
    }

    public @NotNull OverlayPortal modifier(@NotNull Modifier modifier) {
        return new OverlayPortal(key, modifier, layer, child);
    }
}
