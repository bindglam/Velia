package io.github.bindglam.velia.geometry;

import org.jetbrains.annotations.NotNull;

public record Size2D(float width, float height) {
    public static final Size2D ZERO = new Size2D(0f, 0f);

    public Size2D {
        if (!Float.isFinite(width) || !Float.isFinite(height) || width < 0f || height < 0f) {
            throw new IllegalArgumentException("Size2D must be finite and non-negative: (" + width + ", " + height + ")");
        }
    }

    public static @NotNull Size2D of(float width, float height) {
        return new Size2D(width, height);
    }

    public boolean isEmpty() {
        return width <= 0f || height <= 0f;
    }
}
