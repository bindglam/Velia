package io.github.bindglam.velia.geometry;

import org.jetbrains.annotations.NotNull;

public record Insets(float top, float right, float bottom, float left) {
    public static final Insets ZERO = new Insets(0f, 0f, 0f, 0f);

    public Insets {
        if (!Float.isFinite(top) || !Float.isFinite(right) || !Float.isFinite(bottom) || !Float.isFinite(left)) {
            throw new IllegalArgumentException("Insets components must be finite");
        }
    }

    public static @NotNull Insets all(float value) {
        return new Insets(value, value, value, value);
    }

    public static @NotNull Insets symmetric(float vertical, float horizontal) {
        return new Insets(vertical, horizontal, vertical, horizontal);
    }

    public static @NotNull Insets of(float top, float right, float bottom, float left) {
        return new Insets(top, right, bottom, left);
    }

    public float horizontal() {
        return left + right;
    }

    public float vertical() {
        return top + bottom;
    }
}
