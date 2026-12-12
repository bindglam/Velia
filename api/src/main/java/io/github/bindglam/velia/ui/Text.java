package io.github.bindglam.velia.ui;

import io.github.bindglam.velia.style.Modifier;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public record Text(
        @Nullable String key,
        @NotNull Modifier modifier,
        @NotNull Component content,
        boolean wrap,
        int maxLines
) implements Element {
    public Text {
        Objects.requireNonNull(modifier, "modifier");
        Objects.requireNonNull(content, "content");
        if (maxLines < 0) {
            throw new IllegalArgumentException("maxLines must be >= 0 (0 = unlimited): " + maxLines);
        }
    }

    public static @NotNull Text of(@NotNull Component content) {
        return new Text(null, Modifier.empty(), content, true, 0);
    }

    public static @NotNull Text of(@NotNull String plainText) {
        return of(Component.text(plainText));
    }

    public static @NotNull Builder builder(@NotNull Component content) {
        return new Builder(content);
    }

    public @NotNull Text key(@Nullable String key) {
        return new Text(key, modifier, content, wrap, maxLines);
    }

    public @NotNull Text modifier(@NotNull Modifier modifier) {
        return new Text(key, modifier, content, wrap, maxLines);
    }

    public static final class Builder {
        private @Nullable String key;
        private Modifier modifier = Modifier.empty();
        private Component content;
        private boolean wrap = true;
        private int maxLines = 0;

        private Builder(@NotNull Component content) {
            this.content = Objects.requireNonNull(content, "content");
        }

        public @NotNull Builder key(@Nullable String key) { this.key = key; return this; }
        public @NotNull Builder modifier(@NotNull Modifier modifier) { this.modifier = modifier; return this; }
        public @NotNull Builder content(@NotNull Component content) { this.content = Objects.requireNonNull(content, "content"); return this; }
        public @NotNull Builder wrap(boolean wrap) { this.wrap = wrap; return this; }
        public @NotNull Builder maxLines(int maxLines) { this.maxLines = maxLines; return this; }

        public @NotNull Text build() {
            return new Text(key, modifier, content, wrap, maxLines);
        }
    }
}
