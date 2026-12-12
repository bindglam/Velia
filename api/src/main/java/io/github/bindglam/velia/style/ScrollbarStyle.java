package io.github.bindglam.velia.style;

import io.github.bindglam.velia.geometry.Rgba;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public record ScrollbarStyle(
        boolean visible,
        float width,
        float minThumbLength,
        @NotNull CornerRadius thumbRadius,
        @NotNull Rgba trackColor,
        @NotNull Rgba thumbColor,
        @NotNull Rgba thumbHoverColor,
        @NotNull Rgba thumbDragColor
) {
    public static final ScrollbarStyle DEFAULT = builder().build();

    public ScrollbarStyle {
        if (!Float.isFinite(width) || width < 0f) {
            throw new IllegalArgumentException("width must be finite and >= 0: " + width);
        }
        if (!Float.isFinite(minThumbLength) || minThumbLength < 0f) {
            throw new IllegalArgumentException("minThumbLength must be finite and >= 0: " + minThumbLength);
        }
        Objects.requireNonNull(thumbRadius, "thumbRadius");
        Objects.requireNonNull(trackColor, "trackColor");
        Objects.requireNonNull(thumbColor, "thumbColor");
        Objects.requireNonNull(thumbHoverColor, "thumbHoverColor");
        Objects.requireNonNull(thumbDragColor, "thumbDragColor");
    }

    public static @NotNull Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private boolean visible = true;
        private float width = 6f;
        private float minThumbLength = 24f;
        private CornerRadius thumbRadius = CornerRadius.all(3f);
        private Rgba trackColor = Rgba.hex(0x0D1321, 0.45f);
        private Rgba thumbColor = Rgba.hex(0x7F8EA3, 0.7f);
        private Rgba thumbHoverColor = Rgba.hex(0xA6B5C9, 0.9f);
        private Rgba thumbDragColor = Rgba.hex(0xFFB84D, 1f);

        private Builder() {
        }

        public @NotNull Builder visible(boolean visible) {
            this.visible = visible;
            return this;
        }

        public @NotNull Builder width(float width) {
            this.width = width;
            return this;
        }

        public @NotNull Builder minThumbLength(float minThumbLength) {
            this.minThumbLength = minThumbLength;
            return this;
        }

        public @NotNull Builder thumbRadius(@NotNull CornerRadius thumbRadius) {
            this.thumbRadius = thumbRadius;
            return this;
        }

        public @NotNull Builder trackColor(@NotNull Rgba trackColor) {
            this.trackColor = trackColor;
            return this;
        }

        public @NotNull Builder thumbColor(@NotNull Rgba thumbColor) {
            this.thumbColor = thumbColor;
            return this;
        }

        public @NotNull Builder thumbHoverColor(@NotNull Rgba thumbHoverColor) {
            this.thumbHoverColor = thumbHoverColor;
            return this;
        }

        public @NotNull Builder thumbDragColor(@NotNull Rgba thumbDragColor) {
            this.thumbDragColor = thumbDragColor;
            return this;
        }

        public @NotNull ScrollbarStyle build() {
            return new ScrollbarStyle(
                    visible,
                    width,
                    minThumbLength,
                    thumbRadius,
                    trackColor,
                    thumbColor,
                    thumbHoverColor,
                    thumbDragColor
            );
        }
    }
}
