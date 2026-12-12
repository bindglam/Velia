package io.github.bindglam.velia.ui;

import io.github.bindglam.velia.geometry.Rgba;
import io.github.bindglam.velia.geometry.Vec2;
import io.github.bindglam.velia.style.Modifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public record Callout(
        @Nullable String key,
        @NotNull Modifier modifier,
        @NotNull ProjectedAnchor anchor,
        @NotNull Vec2 offset,
        @NotNull Rgba dotColor,
        float dotRadius,
        @NotNull Rgba lineColor,
        float lineWidth,
        @NotNull Element content
) implements Element {
    public Callout {
        Objects.requireNonNull(modifier, "modifier");
        Objects.requireNonNull(anchor, "anchor");
        Objects.requireNonNull(offset, "offset");
        Objects.requireNonNull(dotColor, "dotColor");
        if (!Float.isFinite(dotRadius) || dotRadius < 0f) {
            throw new IllegalArgumentException("dotRadius must be finite and >= 0: " + dotRadius);
        }
        Objects.requireNonNull(lineColor, "lineColor");
        if (!Float.isFinite(lineWidth) || lineWidth < 0f) {
            throw new IllegalArgumentException("lineWidth must be finite and >= 0: " + lineWidth);
        }
        Objects.requireNonNull(content, "content");
    }

    public static @NotNull Builder builder(@NotNull ProjectedAnchor anchor, @NotNull Element content) {
        return new Builder(anchor, content);
    }

    public @NotNull Callout key(@Nullable String key) {
        return new Callout(key, modifier, anchor, offset, dotColor, dotRadius, lineColor, lineWidth, content);
    }

    public @NotNull Callout modifier(@NotNull Modifier modifier) {
        return new Callout(key, modifier, anchor, offset, dotColor, dotRadius, lineColor, lineWidth, content);
    }

    public static final class Builder {
        private @Nullable String key;
        private Modifier modifier = Modifier.empty();
        private final ProjectedAnchor anchor;
        private Vec2 offset = new Vec2(72f, -12f);
        private Rgba dotColor = Rgba.hex(0xFFB84D);
        private float dotRadius = 3.5f;
        private Rgba lineColor = Rgba.hex(0xFFB84D, 0.9f);
        private float lineWidth = 1.5f;
        private Element content;

        private Builder(@NotNull ProjectedAnchor anchor, @NotNull Element content) {
            this.anchor = Objects.requireNonNull(anchor, "anchor");
            this.content = Objects.requireNonNull(content, "content");
        }

        public @NotNull Builder key(@Nullable String key) { this.key = key; return this; }
        public @NotNull Builder modifier(@NotNull Modifier modifier) { this.modifier = modifier; return this; }
        public @NotNull Builder offset(@NotNull Vec2 offset) { this.offset = offset; return this; }
        public @NotNull Builder dot(@NotNull Rgba color, float radius) { this.dotColor = color; this.dotRadius = radius; return this; }
        public @NotNull Builder line(@NotNull Rgba color, float width) { this.lineColor = color; this.lineWidth = width; return this; }
        public @NotNull Builder content(@NotNull Element content) { this.content = Objects.requireNonNull(content, "content"); return this; }

        public @NotNull Callout build() {
            return new Callout(key, modifier, anchor, offset, dotColor, dotRadius, lineColor, lineWidth, content);
        }
    }
}
