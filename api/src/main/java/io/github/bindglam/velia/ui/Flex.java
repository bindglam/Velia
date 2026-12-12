package io.github.bindglam.velia.ui;

import io.github.bindglam.velia.style.FlexDirection;
import io.github.bindglam.velia.style.Modifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public record Flex(
        @Nullable String key,
        @NotNull Modifier modifier,
        @NotNull FlexDirection direction,
        @NotNull List<Element> children
) implements Element {
    public Flex {
        Objects.requireNonNull(modifier, "modifier");
        Objects.requireNonNull(direction, "direction");
        children = List.copyOf(children);
    }

    public static @NotNull Builder rowBuilder() {
        return new Builder(FlexDirection.ROW);
    }

    public static @NotNull Builder columnBuilder() {
        return new Builder(FlexDirection.COLUMN);
    }

    public static @NotNull Flex row(@NotNull Element... children) {
        return rowBuilder().children(children).build();
    }

    public static @NotNull Flex column(@NotNull Element... children) {
        return columnBuilder().children(children).build();
    }

    public static @NotNull Flex row(@NotNull List<? extends Element> children) {
        return rowBuilder().children(children).build();
    }

    public static @NotNull Flex column(@NotNull List<? extends Element> children) {
        return columnBuilder().children(children).build();
    }

    public @NotNull Flex key(@Nullable String key) {
        return new Flex(key, modifier, direction, children);
    }

    public @NotNull Flex modifier(@NotNull Modifier modifier) {
        return new Flex(key, modifier, direction, children);
    }

    public static final class Builder {
        private @Nullable String key;
        private Modifier modifier = Modifier.empty();
        private final FlexDirection direction;
        private final List<Element> children = new ArrayList<>();

        private Builder(@NotNull FlexDirection direction) {
            this.direction = direction;
        }

        public @NotNull Builder key(@Nullable String key) { this.key = key; return this; }
        public @NotNull Builder modifier(@NotNull Modifier modifier) { this.modifier = modifier; return this; }
        public @NotNull Builder child(@NotNull Element child) { this.children.add(Objects.requireNonNull(child, "child")); return this; }
        public @NotNull Builder children(@NotNull Element... children) { Collections.addAll(this.children, children); return this; }
        public @NotNull Builder children(@NotNull List<? extends Element> children) { this.children.addAll(children); return this; }

        public @NotNull Flex build() {
            return new Flex(key, modifier, direction, children);
        }
    }
}
