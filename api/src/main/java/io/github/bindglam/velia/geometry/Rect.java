package io.github.bindglam.velia.geometry;

import org.jetbrains.annotations.NotNull;

public record Rect(float x, float y, float width, float height) {
    public static final Rect ZERO = new Rect(0f, 0f, 0f, 0f);

    public Rect {
        if (!Float.isFinite(x) || !Float.isFinite(y) || !Float.isFinite(width) || !Float.isFinite(height)) {
            throw new IllegalArgumentException("Rect components must be finite");
        }
        if (width < 0f || height < 0f) {
            throw new IllegalArgumentException("Rect width and height must be non-negative: (" + width + ", " + height + ")");
        }
    }

    public static @NotNull Rect of(float x, float y, float width, float height) {
        return new Rect(x, y, width, height);
    }

    public static @NotNull Rect fromBounds(float left, float top, float right, float bottom) {
        return new Rect(left, top, Math.max(0f, right - left), Math.max(0f, bottom - top));
    }

    public float right() {
        return x + width;
    }

    public float bottom() {
        return y + height;
    }

    public @NotNull Vec2 center() {
        return new Vec2(x + width * 0.5f, y + height * 0.5f);
    }

    public @NotNull Size2D size() {
        return new Size2D(width, height);
    }

    public @NotNull Vec2 position() {
        return new Vec2(x, y);
    }

    public boolean contains(float px, float py) {
        return px >= x && px <= right() && py >= y && py <= bottom();
    }

    public boolean contains(@NotNull Vec2 point) {
        return contains(point.x(), point.y());
    }

    public @NotNull Rect intersect(@NotNull Rect other) {
        float left = Math.max(x, other.x);
        float top = Math.max(y, other.y);
        float right = Math.min(right(), other.right());
        float bottom = Math.min(bottom(), other.bottom());
        if (right <= left || bottom <= top) {
            return ZERO;
        }
        return new Rect(left, top, right - left, bottom - top);
    }

    public @NotNull Rect inset(@NotNull Insets insets) {
        float nx = x + insets.left();
        float ny = y + insets.top();
        float nw = Math.max(0f, width - insets.horizontal());
        float nh = Math.max(0f, height - insets.vertical());
        return new Rect(nx, ny, nw, nh);
    }

    public @NotNull Rect translate(float dx, float dy) {
        return new Rect(x + dx, y + dy, width, height);
    }

    public @NotNull Rect lerp(@NotNull Rect target, float t) {
        return new Rect(
                x + (target.x - x) * t,
                y + (target.y - y) * t,
                Math.max(0f, width + (target.width - width) * t),
                Math.max(0f, height + (target.height - height) * t)
        );
    }
}
