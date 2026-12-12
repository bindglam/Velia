package io.github.bindglam.velia.geometry;

import org.jetbrains.annotations.NotNull;

public record Vec2(float x, float y) {
    public static final Vec2 ZERO = new Vec2(0f, 0f);
    public static final Vec2 ONE = new Vec2(1f, 1f);

    public Vec2 {
        if (!Float.isFinite(x) || !Float.isFinite(y)) {
            throw new IllegalArgumentException("Vec2 components must be finite: (" + x + ", " + y + ")");
        }
    }

    public static @NotNull Vec2 of(float x, float y) {
        return new Vec2(x, y);
    }

    public @NotNull Vec2 add(@NotNull Vec2 other) {
        return new Vec2(x + other.x, y + other.y);
    }

    public @NotNull Vec2 add(float dx, float dy) {
        return new Vec2(x + dx, y + dy);
    }

    public @NotNull Vec2 sub(@NotNull Vec2 other) {
        return new Vec2(x - other.x, y - other.y);
    }

    public @NotNull Vec2 scale(float factor) {
        return new Vec2(x * factor, y * factor);
    }

    public @NotNull Vec2 lerp(@NotNull Vec2 target, float t) {
        return new Vec2(x + (target.x - x) * t, y + (target.y - y) * t);
    }

    public float length() {
        return (float) Math.hypot(x, y);
    }

    public float distanceTo(@NotNull Vec2 other) {
        return (float) Math.hypot(other.x - x, other.y - y);
    }
}
