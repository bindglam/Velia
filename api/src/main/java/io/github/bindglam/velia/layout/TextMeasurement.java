package io.github.bindglam.velia.layout;

import io.github.bindglam.velia.geometry.Size2D;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public record TextMeasurement(@NotNull Size2D size, int lineCount) {
    public TextMeasurement {
        Objects.requireNonNull(size, "size");
        if (lineCount < 0) {
            throw new IllegalArgumentException("lineCount must be >= 0: " + lineCount);
        }
    }
}
