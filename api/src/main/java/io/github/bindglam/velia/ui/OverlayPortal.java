package io.github.bindglam.velia.ui;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public record OverlayPortal(
        @Nullable String key,
        int layer,
        @NotNull Element child
) implements Element {
    public OverlayPortal {
        Objects.requireNonNull(child, "child");
    }

    public static @NotNull OverlayPortal of(@NotNull Element child) {
        return new OverlayPortal(null, 0, child);
    }

    public static @NotNull OverlayPortal of(int layer, @NotNull Element child) {
        return new OverlayPortal(null, layer, child);
    }

    public @NotNull OverlayPortal key(@Nullable String key) {
        return new OverlayPortal(key, layer, child);
    }
}
