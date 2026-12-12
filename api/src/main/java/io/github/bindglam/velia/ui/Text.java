package io.github.bindglam.velia.ui;

import io.github.bindglam.velia.geometry.Rgba;
import io.github.bindglam.velia.style.Modifier;
import io.github.bindglam.velia.style.TextAlign;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public record Text(
        @Nullable String key,
        @NotNull Modifier modifier,
        @NotNull Component content,
        boolean wrap,
        int maxLines,
        @Nullable Float fontSize,
        @Nullable Float lineHeight,
        @Nullable Rgba color,
        @NotNull TextAlign align
) implements Element {
    public Text {
        Objects.requireNonNull(modifier, "modifier");
        Objects.requireNonNull(content, "content");
        if (maxLines < 0) {
            throw new IllegalArgumentException("maxLines must be >= 0 (0 = unlimited): " + maxLines);
        }
        if (fontSize != null && (!Float.isFinite(fontSize) || fontSize <= 0f)) {
            throw new IllegalArgumentException("fontSize must be finite and > 0: " + fontSize);
        }
        if (lineHeight != null && (!Float.isFinite(lineHeight) || lineHeight <= 0f)) {
            throw new IllegalArgumentException("lineHeight must be finite and > 0: " + lineHeight);
        }
        Objects.requireNonNull(align, "align");
    }

    public static @NotNull Text of(@NotNull Component content) {
        return new Text(null, Modifier.empty(), content, true, 0, null, null, null, TextAlign.LEFT);
    }

    public static @NotNull Text of(@NotNull String plainText) {
        return of(Component.text(plainText));
    }

    public static @NotNull Builder builder(@NotNull Component content) {
        return new Builder(content);
    }

    public @NotNull Text key(@Nullable String key) {
        return new Text(key, modifier, content, wrap, maxLines, fontSize, lineHeight, color, align);
    }

    public @NotNull Text modifier(@NotNull Modifier modifier) {
        return new Text(key, modifier, content, wrap, maxLines, fontSize, lineHeight, color, align);
    }

    public @NotNull Text wrap(boolean wrap) {
        return new Text(key, modifier, content, wrap, maxLines, fontSize, lineHeight, color, align);
    }

    public @NotNull Text maxLines(int maxLines) {
        return new Text(key, modifier, content, wrap, maxLines, fontSize, lineHeight, color, align);
    }

    public @NotNull Text fontSize(float fontSize) {
        return new Text(key, modifier, content, wrap, maxLines, fontSize, lineHeight, color, align);
    }

    public @NotNull Text lineHeight(float lineHeight) {
        return new Text(key, modifier, content, wrap, maxLines, fontSize, lineHeight, color, align);
    }

    public @NotNull Text color(@Nullable Rgba color) {
        return new Text(key, modifier, content, wrap, maxLines, fontSize, lineHeight, color, align);
    }

    public @NotNull Text align(@NotNull TextAlign align) {
        return new Text(key, modifier, content, wrap, maxLines, fontSize, lineHeight, color, align);
    }

    public static final class Builder {
        private @Nullable String key;
        private Modifier modifier = Modifier.empty();
        private Component content;
        private boolean wrap = true;
        private int maxLines = 0;
        private @Nullable Float fontSize;
        private @Nullable Float lineHeight;
        private @Nullable Rgba color;
        private TextAlign align = TextAlign.LEFT;

        private Builder(@NotNull Component content) {
            this.content = Objects.requireNonNull(content, "content");
        }

        public @NotNull Builder key(@Nullable String key) { this.key = key; return this; }
        public @NotNull Builder modifier(@NotNull Modifier modifier) { this.modifier = modifier; return this; }
        public @NotNull Builder content(@NotNull Component content) { this.content = Objects.requireNonNull(content, "content"); return this; }
        public @NotNull Builder wrap(boolean wrap) { this.wrap = wrap; return this; }
        public @NotNull Builder maxLines(int maxLines) { this.maxLines = maxLines; return this; }
        public @NotNull Builder fontSize(@Nullable Float fontSize) { this.fontSize = fontSize; return this; }
        public @NotNull Builder lineHeight(@Nullable Float lineHeight) { this.lineHeight = lineHeight; return this; }
        public @NotNull Builder color(@Nullable Rgba color) { this.color = color; return this; }
        public @NotNull Builder align(@NotNull TextAlign align) { this.align = Objects.requireNonNull(align, "align"); return this; }

        public @NotNull Text build() {
            return new Text(key, modifier, content, wrap, maxLines, fontSize, lineHeight, color, align);
        }
    }
}
