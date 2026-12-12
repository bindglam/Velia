package io.github.bindglam.velia.style;

import org.jetbrains.annotations.NotNull;

public record CornerRadius(float topLeft, float topRight, float bottomRight, float bottomLeft) {
    public static final CornerRadius ZERO = new CornerRadius(0f, 0f, 0f, 0f);

    public CornerRadius {
        validate("topLeft", topLeft);
        validate("topRight", topRight);
        validate("bottomRight", bottomRight);
        validate("bottomLeft", bottomLeft);
    }

    private static void validate(String name, float v) {
        if (!Float.isFinite(v) || v < 0f) {
            throw new IllegalArgumentException("CornerRadius '" + name + "' must be finite and >= 0: " + v);
        }
    }

    public static @NotNull CornerRadius all(float radius) {
        return new CornerRadius(radius, radius, radius, radius);
    }

    public static @NotNull CornerRadius of(float topLeft, float topRight, float bottomRight, float bottomLeft) {
        return new CornerRadius(topLeft, topRight, bottomRight, bottomLeft);
    }
}
