package io.github.bindglam.velia.render;

import io.github.bindglam.velia.geometry.Rect;
import io.github.bindglam.velia.layout.Viewport;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public record RenderFrame(
        long frameNumber,
        @NotNull Viewport viewport,
        @NotNull List<RenderPrimitive> primitives,
        @NotNull Map<String, Rect> layoutBounds
) {
    public RenderFrame {
        if (frameNumber < 0) {
            throw new IllegalArgumentException("frameNumber must be >= 0: " + frameNumber);
        }
        Objects.requireNonNull(viewport, "viewport");
        primitives = List.copyOf(primitives);
        layoutBounds = Map.copyOf(layoutBounds);
    }
}
