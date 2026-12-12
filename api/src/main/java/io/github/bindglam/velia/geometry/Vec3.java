package io.github.bindglam.velia.geometry;

import org.jetbrains.annotations.NotNull;

public record Vec3(float x, float y, float z) {
    public static final Vec3 ZERO = new Vec3(0f, 0f, 0f);
    public static final Vec3 ONE = new Vec3(1f, 1f, 1f);
    public static final Vec3 UNIT_X = new Vec3(1f, 0f, 0f);
    public static final Vec3 UNIT_Y = new Vec3(0f, 1f, 0f);
    public static final Vec3 UNIT_Z = new Vec3(0f, 0f, 1f);

    public Vec3 {
        if (!Float.isFinite(x) || !Float.isFinite(y) || !Float.isFinite(z)) {
            throw new IllegalArgumentException("Vec3 components must be finite: (" + x + ", " + y + ", " + z + ")");
        }
    }

    public static @NotNull Vec3 of(float x, float y, float z) {
        return new Vec3(x, y, z);
    }

    public @NotNull Vec3 add(@NotNull Vec3 other) {
        return new Vec3(x + other.x, y + other.y, z + other.z);
    }

    public @NotNull Vec3 add(float dx, float dy, float dz) {
        return new Vec3(x + dx, y + dy, z + dz);
    }

    public @NotNull Vec3 sub(@NotNull Vec3 other) {
        return new Vec3(x - other.x, y - other.y, z - other.z);
    }

    public @NotNull Vec3 scale(float factor) {
        return new Vec3(x * factor, y * factor, z * factor);
    }

    public @NotNull Vec3 lerp(@NotNull Vec3 target, float t) {
        return new Vec3(
                x + (target.x - x) * t,
                y + (target.y - y) * t,
                z + (target.z - z) * t
        );
    }

    public float length() {
        return (float) Math.sqrt((double) x * x + (double) y * y + (double) z * z);
    }
}
