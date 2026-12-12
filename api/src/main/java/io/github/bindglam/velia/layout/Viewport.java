package io.github.bindglam.velia.layout;

import io.github.bindglam.velia.geometry.Size2D;

public record Viewport(
        float logicalWidth,
        float logicalHeight,
        float safeMargin
) {
    public static final Viewport FULL_HD = new Viewport(1920f, 1080f, 0f);

    public Viewport {
        if (!Float.isFinite(logicalWidth) || logicalWidth <= 0f) {
            throw new IllegalArgumentException("logicalWidth must be finite and > 0: " + logicalWidth);
        }
        if (!Float.isFinite(logicalHeight) || logicalHeight <= 0f) {
            throw new IllegalArgumentException("logicalHeight must be finite and > 0: " + logicalHeight);
        }
        if (!Float.isFinite(safeMargin) || safeMargin < 0f) {
            throw new IllegalArgumentException("safeMargin must be finite and >= 0: " + safeMargin);
        }
    }

    public Size2D size() {
        return new Size2D(logicalWidth, logicalHeight);
    }
}
