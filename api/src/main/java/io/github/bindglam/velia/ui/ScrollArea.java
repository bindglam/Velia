package io.github.bindglam.velia.ui;

import io.github.bindglam.velia.reactive.MutableState;
import io.github.bindglam.velia.style.Modifier;
import io.github.bindglam.velia.style.ScrollbarStyle;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public record ScrollArea(
        @Nullable String key,
        @NotNull Modifier modifier,
        boolean vertical,
        boolean horizontal,
        float wheelStep,
        @NotNull ScrollbarStyle scrollbar,
        @Nullable MutableState<Float> scrollOffset,
        @NotNull Element child
) implements Element {
    public ScrollArea {
        Objects.requireNonNull(modifier, "modifier");
        if (!Float.isFinite(wheelStep) || wheelStep < 0f) {
            throw new IllegalArgumentException("wheelStep must be finite and >= 0: " + wheelStep);
        }
        Objects.requireNonNull(scrollbar, "scrollbar");
        Objects.requireNonNull(child, "child");
    }

    public static @NotNull Builder builder(@NotNull Element child) {
        return new Builder(child);
    }

    public @NotNull ScrollArea key(@Nullable String key) {
        return new ScrollArea(key, modifier, vertical, horizontal, wheelStep, scrollbar, scrollOffset, child);
    }

    public @NotNull ScrollArea modifier(@NotNull Modifier modifier) {
        return new ScrollArea(key, modifier, vertical, horizontal, wheelStep, scrollbar, scrollOffset, child);
    }

    public static final class Builder {
        private @Nullable String key;
        private Modifier modifier = Modifier.empty();
        private boolean vertical = true;
        private boolean horizontal = false;
        private float wheelStep = 28f;
        private ScrollbarStyle scrollbar = ScrollbarStyle.DEFAULT;
        private @Nullable MutableState<Float> scrollOffset;
        private Element child;

        private Builder(@NotNull Element child) {
            this.child = Objects.requireNonNull(child, "child");
        }

        public @NotNull Builder key(@Nullable String key) { this.key = key; return this; }
        public @NotNull Builder modifier(@NotNull Modifier modifier) { this.modifier = modifier; return this; }
        public @NotNull Builder vertical(boolean vertical) { this.vertical = vertical; return this; }
        public @NotNull Builder horizontal(boolean horizontal) { this.horizontal = horizontal; return this; }
        public @NotNull Builder wheelStep(float wheelStep) { this.wheelStep = wheelStep; return this; }
        public @NotNull Builder scrollbar(@NotNull ScrollbarStyle scrollbar) { this.scrollbar = scrollbar; return this; }
        public @NotNull Builder scrollOffset(@Nullable MutableState<Float> scrollOffset) { this.scrollOffset = scrollOffset; return this; }
        public @NotNull Builder child(@NotNull Element child) { this.child = Objects.requireNonNull(child, "child"); return this; }

        public @NotNull ScrollArea build() {
            return new ScrollArea(key, modifier, vertical, horizontal, wheelStep, scrollbar, scrollOffset, child);
        }
    }
}
