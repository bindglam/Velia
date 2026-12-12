package io.github.bindglam.velia.runtime;

import io.github.bindglam.velia.geometry.Vec2;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public record CursorConfig(
        @Nullable Key modelKey,
        float size,
        float sensitivity,
        @NotNull Vec2 hotspot,
        @NotNull Vec2 initialPosition
) {
    public static final CursorConfig DEFAULT = builder().build();

    public CursorConfig {
        if (!Float.isFinite(size) || size <= 0f) {
            throw new IllegalArgumentException("size must be finite and > 0: " + size);
        }
        if (!Float.isFinite(sensitivity) || sensitivity <= 0f) {
            throw new IllegalArgumentException("sensitivity must be finite and > 0: " + sensitivity);
        }
        Objects.requireNonNull(hotspot, "hotspot");
        Objects.requireNonNull(initialPosition, "initialPosition");
    }

    public static @NotNull Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private @Nullable Key modelKey = Key.key("velia", "cursor/default");
        private float size = 24f;
        private float sensitivity = 1f;
        private Vec2 hotspot = Vec2.ZERO;
        private Vec2 initialPosition = new Vec2(960f, 540f);

        private Builder() {}

        public @NotNull Builder modelKey(@Nullable Key modelKey) { this.modelKey = modelKey; return this; }
        public @NotNull Builder size(float size) { this.size = size; return this; }
        public @NotNull Builder sensitivity(float sensitivity) { this.sensitivity = sensitivity; return this; }
        public @NotNull Builder hotspot(@NotNull Vec2 hotspot) { this.hotspot = hotspot; return this; }
        public @NotNull Builder initialPosition(@NotNull Vec2 initialPosition) { this.initialPosition = initialPosition; return this; }

        public @NotNull CursorConfig build() {
            return new CursorConfig(modelKey, size, sensitivity, hotspot, initialPosition);
        }
    }
}
