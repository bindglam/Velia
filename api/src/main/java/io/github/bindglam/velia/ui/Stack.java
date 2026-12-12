package io.github.bindglam.velia.ui;

import io.github.bindglam.velia.style.AlignItems;
import io.github.bindglam.velia.style.JustifyContent;
import io.github.bindglam.velia.style.Modifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public record Stack(
        @Nullable String key,
        @NotNull Modifier modifier,
        @NotNull JustifyContent justify,
        @NotNull AlignItems align,
        @NotNull List<Element> children
) implements Element {
    public Stack {
        Objects.requireNonNull(modifier, "modifier");
        Objects.requireNonNull(justify, "justify");
        Objects.requireNonNull(align, "align");
        children = List.copyOf(children);
    }

    public static @NotNull Builder builder() {
        return new Builder();
    }

    public static @NotNull Stack of(@NotNull Element... children) {
        return builder().children(children).build();
    }

    public @NotNull Stack key(@Nullable String key) {
        return new Stack(key, modifier, justify, align, children);
    }

    public @NotNull Stack modifier(@NotNull Modifier modifier) {
        return new Stack(key, modifier, justify, align, children);
    }

    public @NotNull Stack justify(@NotNull JustifyContent justify) {
        return new Stack(key, modifier, justify, align, children);
    }

    public @NotNull Stack align(@NotNull AlignItems align) {
        return new Stack(key, modifier, justify, align, children);
    }

    public static final class Builder {
        private @Nullable String key;
        private Modifier modifier = Modifier.empty();
        private JustifyContent justify = JustifyContent.START;
        private AlignItems align = AlignItems.START;
        private final List<Element> children = new ArrayList<>();

        private Builder() {}

        public @NotNull Builder key(@Nullable String key) { this.key = key; return this; }
        public @NotNull Builder modifier(@NotNull Modifier modifier) { this.modifier = modifier; return this; }
        public @NotNull Builder justify(@NotNull JustifyContent justify) { this.justify = Objects.requireNonNull(justify, "justify"); return this; }
        public @NotNull Builder align(@NotNull AlignItems align) { this.align = Objects.requireNonNull(align, "align"); return this; }
        public @NotNull Builder child(@NotNull Element child) { this.children.add(Objects.requireNonNull(child, "child")); return this; }
        public @NotNull Builder children(@NotNull Element... children) { Collections.addAll(this.children, children); return this; }
        public @NotNull Builder children(@NotNull List<? extends Element> children) { this.children.addAll(children); return this; }

        public @NotNull Stack build() {
            return new Stack(key, modifier, justify, align, children);
        }
    }
}
