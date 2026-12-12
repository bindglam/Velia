package io.github.bindglam.velia.layout;

import io.github.bindglam.velia.geometry.Insets;
import io.github.bindglam.velia.geometry.Size2D;
import org.jetbrains.annotations.NotNull;

public record BoxConstraints(
        float minWidth,
        float maxWidth,
        float minHeight,
        float maxHeight
) {
    public BoxConstraints {
        if (!Float.isFinite(minWidth) || minWidth < 0f) {
            throw new IllegalArgumentException("minWidth must be finite and >= 0: " + minWidth);
        }
        if (Float.isNaN(maxWidth) || maxWidth < minWidth) {
            throw new IllegalArgumentException("maxWidth must be >= minWidth: " + maxWidth + " < " + minWidth);
        }
        if (!Float.isFinite(minHeight) || minHeight < 0f) {
            throw new IllegalArgumentException("minHeight must be finite and >= 0: " + minHeight);
        }
        if (Float.isNaN(maxHeight) || maxHeight < minHeight) {
            throw new IllegalArgumentException("maxHeight must be >= minHeight: " + maxHeight + " < " + minHeight);
        }
    }

    public static @NotNull BoxConstraints tight(float width, float height) {
        return new BoxConstraints(width, width, height, height);
    }

    public static @NotNull BoxConstraints tight(@NotNull Size2D size) {
        return tight(size.width(), size.height());
    }

    public static @NotNull BoxConstraints loose(float maxWidth, float maxHeight) {
        return new BoxConstraints(0f, maxWidth, 0f, maxHeight);
    }

    public static @NotNull BoxConstraints unbounded() {
        return new BoxConstraints(0f, Float.POSITIVE_INFINITY, 0f, Float.POSITIVE_INFINITY);
    }

    public @NotNull Size2D constrain(@NotNull Size2D size) {
        float w = Math.max(minWidth, Math.min(maxWidth, size.width()));
        float h = Math.max(minHeight, Math.min(maxHeight, size.height()));
        return new Size2D(w, h);
    }

    public @NotNull BoxConstraints deflate(@NotNull Insets insets) {
        float horiz = insets.horizontal();
        float vert = insets.vertical();
        float nMinW = Math.max(0f, minWidth - horiz);
        float nMaxW = Float.isInfinite(maxWidth) ? Float.POSITIVE_INFINITY : Math.max(nMinW, maxWidth - horiz);
        float nMinH = Math.max(0f, minHeight - vert);
        float nMaxH = Float.isInfinite(maxHeight) ? Float.POSITIVE_INFINITY : Math.max(nMinH, maxHeight - vert);
        return new BoxConstraints(nMinW, nMaxW, nMinH, nMaxH);
    }

    public boolean isTight() {
        return minWidth == maxWidth && minHeight == maxHeight;
    }

    public boolean hasBoundedWidth() {
        return Float.isFinite(maxWidth);
    }

    public boolean hasBoundedHeight() {
        return Float.isFinite(maxHeight);
    }
}
