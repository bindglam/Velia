package io.github.bindglam.velia.geometry;

import org.jetbrains.annotations.NotNull;

public record Rgba(float r, float g, float b, float a) {
    public static final Rgba TRANSPARENT = new Rgba(0f, 0f, 0f, 0f);
    public static final Rgba WHITE = new Rgba(1f, 1f, 1f, 1f);
    public static final Rgba BLACK = new Rgba(0f, 0f, 0f, 1f);

    public Rgba {
        validateChannel("r", r);
        validateChannel("g", g);
        validateChannel("b", b);
        validateChannel("a", a);
    }

    private static void validateChannel(String name, float value) {
        if (!Float.isFinite(value) || value < 0f || value > 1f) {
            throw new IllegalArgumentException("Rgba channel '" + name + "' must be within [0, 1]: " + value);
        }
    }

    public static @NotNull Rgba of(float r, float g, float b, float a) {
        return new Rgba(r, g, b, a);
    }

    public static @NotNull Rgba rgb(int r, int g, int b) {
        return rgba(r, g, b, 255);
    }

    public static @NotNull Rgba rgba(int r, int g, int b, int a) {
        return new Rgba(clampByte(r) / 255f, clampByte(g) / 255f, clampByte(b) / 255f, clampByte(a) / 255f);
    }

    public static @NotNull Rgba hex(int rgb) {
        return hex(rgb, 1f);
    }

    public static @NotNull Rgba hex(int rgb, float alpha) {
        float r = ((rgb >>> 16) & 0xFF) / 255f;
        float g = ((rgb >>> 8) & 0xFF) / 255f;
        float b = (rgb & 0xFF) / 255f;
        return new Rgba(r, g, b, alpha);
    }

    public static @NotNull Rgba argb(int argb) {
        float a = ((argb >>> 24) & 0xFF) / 255f;
        float r = ((argb >>> 16) & 0xFF) / 255f;
        float g = ((argb >>> 8) & 0xFF) / 255f;
        float b = (argb & 0xFF) / 255f;
        return new Rgba(r, g, b, a);
    }

    public @NotNull Rgba withAlpha(float alpha) {
        return new Rgba(r, g, b, alpha);
    }

    public int toArgb() {
        int ia = Math.round(a * 255f) & 0xFF;
        int ir = Math.round(r * 255f) & 0xFF;
        int ig = Math.round(g * 255f) & 0xFF;
        int ib = Math.round(b * 255f) & 0xFF;
        return (ia << 24) | (ir << 16) | (ig << 8) | ib;
    }

    public int toRgb24() {
        int ir = Math.round(r * 255f) & 0xFF;
        int ig = Math.round(g * 255f) & 0xFF;
        int ib = Math.round(b * 255f) & 0xFF;
        return (ir << 16) | (ig << 8) | ib;
    }

    public @NotNull Rgba lerp(@NotNull Rgba target, float t) {
        return new Rgba(
                clamp01(r + (target.r - r) * t),
                clamp01(g + (target.g - g) * t),
                clamp01(b + (target.b - b) * t),
                clamp01(a + (target.a - a) * t)
        );
    }

    private static int clampByte(int v) {
        return Math.max(0, Math.min(255, v));
    }

    private static float clamp01(float v) {
        return Math.max(0f, Math.min(1f, v));
    }
}
