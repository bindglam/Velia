package io.github.bindglam.velia.style;

import io.github.bindglam.velia.geometry.Rgba;
import io.github.bindglam.velia.reactive.ContextKey;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public record Theme(
        @NotNull Key defaultFont,
        float defaultFontSize,
        @NotNull Rgba surfaceColor,
        @NotNull Rgba surfaceHoverColor,
        @NotNull Rgba accentColor,
        @NotNull Rgba textPrimary,
        @NotNull Rgba textSecondary,
        @NotNull Rgba borderColor,
        @NotNull CornerRadius cornerRadius,
        @NotNull ScrollbarStyle scrollbarStyle
) {
    public static final Theme DEFAULT = builder().build();
    public static final ContextKey<Theme> CONTEXT_KEY = ContextKey.of("velia:theme", DEFAULT);

    public Theme {
        Objects.requireNonNull(defaultFont, "defaultFont");
        if (!Float.isFinite(defaultFontSize) || defaultFontSize <= 0f) {
            throw new IllegalArgumentException("defaultFontSize must be finite and > 0: " + defaultFontSize);
        }
        Objects.requireNonNull(surfaceColor, "surfaceColor");
        Objects.requireNonNull(surfaceHoverColor, "surfaceHoverColor");
        Objects.requireNonNull(accentColor, "accentColor");
        Objects.requireNonNull(textPrimary, "textPrimary");
        Objects.requireNonNull(textSecondary, "textSecondary");
        Objects.requireNonNull(borderColor, "borderColor");
        Objects.requireNonNull(cornerRadius, "cornerRadius");
        Objects.requireNonNull(scrollbarStyle, "scrollbarStyle");
    }

    public static @NotNull Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private Key defaultFont = Key.key("minecraft", "default");
        private float defaultFontSize = 14f;
        private Rgba surfaceColor = Rgba.hex(0x16213E, 0.85f);
        private Rgba surfaceHoverColor = Rgba.hex(0x23355E, 0.92f);
        private Rgba accentColor = Rgba.hex(0xFFB84D);
        private Rgba textPrimary = Rgba.WHITE;
        private Rgba textSecondary = Rgba.hex(0x9BA9C2);
        private Rgba borderColor = Rgba.hex(0x304570, 0.8f);
        private CornerRadius cornerRadius = CornerRadius.all(10f);
        private ScrollbarStyle scrollbarStyle = ScrollbarStyle.DEFAULT;

        private Builder() {}

        public @NotNull Builder defaultFont(@NotNull Key defaultFont) { this.defaultFont = defaultFont; return this; }
        public @NotNull Builder defaultFontSize(float defaultFontSize) { this.defaultFontSize = defaultFontSize; return this; }
        public @NotNull Builder surfaceColor(@NotNull Rgba surfaceColor) { this.surfaceColor = surfaceColor; return this; }
        public @NotNull Builder surfaceHoverColor(@NotNull Rgba surfaceHoverColor) { this.surfaceHoverColor = surfaceHoverColor; return this; }
        public @NotNull Builder accentColor(@NotNull Rgba accentColor) { this.accentColor = accentColor; return this; }
        public @NotNull Builder textPrimary(@NotNull Rgba textPrimary) { this.textPrimary = textPrimary; return this; }
        public @NotNull Builder textSecondary(@NotNull Rgba textSecondary) { this.textSecondary = textSecondary; return this; }
        public @NotNull Builder borderColor(@NotNull Rgba borderColor) { this.borderColor = borderColor; return this; }
        public @NotNull Builder cornerRadius(@NotNull CornerRadius cornerRadius) { this.cornerRadius = cornerRadius; return this; }
        public @NotNull Builder scrollbarStyle(@NotNull ScrollbarStyle scrollbarStyle) { this.scrollbarStyle = scrollbarStyle; return this; }

        public @NotNull Theme build() {
            return new Theme(
                    defaultFont,
                    defaultFontSize,
                    surfaceColor,
                    surfaceHoverColor,
                    accentColor,
                    textPrimary,
                    textSecondary,
                    borderColor,
                    cornerRadius,
                    scrollbarStyle
            );
        }
    }
}
