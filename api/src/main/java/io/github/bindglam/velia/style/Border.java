package io.github.bindglam.velia.style;

import io.github.bindglam.velia.geometry.Rgba;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public record Border(float width, @NotNull Rgba color) {
    public static final Border NONE = new Border(0f, Rgba.TRANSPARENT);

    public Border {
        if (!Float.isFinite(width) || width < 0f) {
            throw new IllegalArgumentException("Border width must be finite and >= 0: " + width);
        }
        Objects.requireNonNull(color, "color");
    }

    public static @NotNull Border of(float width, @NotNull Rgba color) {
        return new Border(width, color);
    }
}
