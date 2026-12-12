package io.github.bindglam.velia.style;

import io.github.bindglam.velia.geometry.Rgba;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public record OutlineStyle(
        boolean enabled,
        @NotNull Rgba color,
        float thickness,
        boolean useVanillaGlow
) {
    public static final OutlineStyle NONE = new OutlineStyle(false, Rgba.TRANSPARENT, 0f, false);

    public OutlineStyle {
        Objects.requireNonNull(color, "color");
        if (!Float.isFinite(thickness) || thickness < 0f) {
            throw new IllegalArgumentException("thickness must be finite and >= 0: " + thickness);
        }
    }

    public static @NotNull OutlineStyle of(@NotNull Rgba color, float thickness) {
        return new OutlineStyle(true, color, thickness, true);
    }

    public static @NotNull OutlineStyle shader(@NotNull Rgba color, float thickness) {
        return new OutlineStyle(true, color, thickness, false);
    }
}
