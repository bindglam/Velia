package io.github.bindglam.velia.style;

import io.github.bindglam.velia.geometry.Rgba;
import io.github.bindglam.velia.geometry.Vec2;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public record Shadow(
        @NotNull Rgba color,
        @NotNull Vec2 offset,
        float blurRadius,
        float spread
) {
    public static final Shadow NONE = new Shadow(Rgba.TRANSPARENT, Vec2.ZERO, 0f, 0f);

    public Shadow {
        Objects.requireNonNull(color, "color");
        Objects.requireNonNull(offset, "offset");
        if (!Float.isFinite(blurRadius) || blurRadius < 0f) {
            throw new IllegalArgumentException("blurRadius must be finite and >= 0: " + blurRadius);
        }
        if (!Float.isFinite(spread)) {
            throw new IllegalArgumentException("spread must be finite: " + spread);
        }
    }

    public static @NotNull Shadow of(@NotNull Rgba color, float blurRadius) {
        return new Shadow(color, Vec2.ZERO, blurRadius, 0f);
    }

    public static @NotNull Shadow of(@NotNull Rgba color, @NotNull Vec2 offset, float blurRadius, float spread) {
        return new Shadow(color, offset, blurRadius, spread);
    }
}
