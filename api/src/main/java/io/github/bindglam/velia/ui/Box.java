package io.github.bindglam.velia.ui;

import io.github.bindglam.velia.layout.LayoutPolicy;
import io.github.bindglam.velia.style.Modifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public record Box(
        @Nullable String key,
        @NotNull Modifier modifier,
        @Nullable LayoutPolicy layoutPolicy,
        @NotNull List<Element> children
) implements Element {
    public Box {
        Objects.requireNonNull(modifier, "modifier");
        children = List.copyOf(children);
    }

    public static @NotNull Builder builder() {
        return new Builder();
    }

    public static @NotNull Box of(@NotNull Element... children) {
        return builder().children(children).build();
    }

    public static @NotNull Box empty() {
        return builder().build();
    }

    public @NotNull Box key(@Nullable String key) {
        return new Box(key, modifier, layoutPolicy, children);
    }

    public @NotNull Box modifier(@NotNull Modifier modifier) {
        return new Box(key, modifier, layoutPolicy, children);
    }

    public static final class Builder {
        private @Nullable String key;
        private Modifier modifier = Modifier.empty();
        private @Nullable LayoutPolicy layoutPolicy;
        private final List<Element> children = new ArrayList<>();

        private Builder() {}

        public @NotNull Builder key(@Nullable String key) { this.key = key; return this; }
        public @NotNull Builder modifier(@NotNull Modifier modifier) { this.modifier = modifier; return this; }
        public @NotNull Builder layoutPolicy(@Nullable LayoutPolicy layoutPolicy) { this.layoutPolicy = layoutPolicy; return this; }
        public @NotNull Builder child(@NotNull Element child) { this.children.add(Objects.requireNonNull(child, "child")); return this; }
        public @NotNull Builder children(@NotNull Element... children) { Collections.addAll(this.children, children); return this; }
        public @NotNull Builder children(@NotNull List<? extends Element> children) { this.children.addAll(children); return this; }

        public @NotNull Box build() {
            return new Box(key, modifier, layoutPolicy, children);
        }
    }
}
