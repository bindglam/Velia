package io.github.bindglam.velia.runtime;

import io.github.bindglam.velia.geometry.Rgba;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public record BackdropConfig(
        boolean enabled,
        float blurRadius,
        float vignetteStrength,
        @NotNull Rgba tint,
        int fadeTicks
) {
    public static final BackdropConfig NONE = new BackdropConfig(false, 0f, 0f, Rgba.TRANSPARENT, 0);
    public static final BackdropConfig DEFAULT = builder().build();

    public BackdropConfig {
        if (!Float.isFinite(blurRadius) || blurRadius < 0f) {
            throw new IllegalArgumentException("blurRadius must be finite and >= 0: " + blurRadius);
        }
        if (!Float.isFinite(vignetteStrength) || vignetteStrength < 0f || vignetteStrength > 1f) {
            throw new IllegalArgumentException("vignetteStrength must be within [0, 1]: " + vignetteStrength);
        }
        Objects.requireNonNull(tint, "tint");
        if (fadeTicks < 0) {
            throw new IllegalArgumentException("fadeTicks must be >= 0: " + fadeTicks);
        }
    }

    public static @NotNull Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private boolean enabled = true;
        private float blurRadius = 6f;
        private float vignetteStrength = 0.6f;
        private Rgba tint = Rgba.hex(0x060A14, 0.35f);
        private int fadeTicks = 4;

        private Builder() {}

        public @NotNull Builder enabled(boolean enabled) { this.enabled = enabled; return this; }
        public @NotNull Builder blurRadius(float blurRadius) { this.blurRadius = blurRadius; return this; }
        public @NotNull Builder vignetteStrength(float vignetteStrength) { this.vignetteStrength = vignetteStrength; return this; }
        public @NotNull Builder tint(@NotNull Rgba tint) { this.tint = tint; return this; }
        public @NotNull Builder fadeTicks(int fadeTicks) { this.fadeTicks = fadeTicks; return this; }

        public @NotNull BackdropConfig build() {
            return new BackdropConfig(enabled, blurRadius, vignetteStrength, tint, fadeTicks);
        }
    }
}
