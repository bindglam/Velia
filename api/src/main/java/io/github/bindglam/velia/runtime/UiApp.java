package io.github.bindglam.velia.runtime;

import io.github.bindglam.velia.event.CloseReason;
import io.github.bindglam.velia.layout.Viewport;
import io.github.bindglam.velia.style.Theme;
import io.github.bindglam.velia.ui.View;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public record UiApp(
        @NotNull String id,
        @NotNull View root,
        @NotNull Viewport viewport,
        @NotNull Theme theme,
        @NotNull BackdropConfig backdrop,
        @NotNull CursorConfig cursor,
        @NotNull InputConfig input,
        @NotNull Consumer<UiSession> onOpen,
        @NotNull Consumer<UiSession> onTick,
        @NotNull BiConsumer<UiSession, CloseReason> onClose
) {
    public UiApp {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(root, "root");
        Objects.requireNonNull(viewport, "viewport");
        Objects.requireNonNull(theme, "theme");
        Objects.requireNonNull(backdrop, "backdrop");
        Objects.requireNonNull(cursor, "cursor");
        Objects.requireNonNull(input, "input");
        Objects.requireNonNull(onOpen, "onOpen");
        Objects.requireNonNull(onTick, "onTick");
        Objects.requireNonNull(onClose, "onClose");
    }

    public static @NotNull Builder builder(@NotNull String id, @NotNull View root) {
        return new Builder(id, root);
    }

    public static final class Builder {
        private final String id;
        private final View root;
        private Viewport viewport = Viewport.FULL_HD;
        private Theme theme = Theme.DEFAULT;
        private BackdropConfig backdrop = BackdropConfig.DEFAULT;
        private CursorConfig cursor = CursorConfig.DEFAULT;
        private InputConfig input = InputConfig.DEFAULT;
        private Consumer<UiSession> onOpen = session -> {};
        private Consumer<UiSession> onTick = session -> {};
        private BiConsumer<UiSession, CloseReason> onClose = (session, reason) -> {};

        private Builder(@NotNull String id, @NotNull View root) {
            this.id = Objects.requireNonNull(id, "id");
            this.root = Objects.requireNonNull(root, "root");
        }

        public @NotNull Builder viewport(@NotNull Viewport viewport) { this.viewport = viewport; return this; }
        public @NotNull Builder theme(@NotNull Theme theme) { this.theme = theme; return this; }
        public @NotNull Builder backdrop(@NotNull BackdropConfig backdrop) { this.backdrop = backdrop; return this; }
        public @NotNull Builder cursor(@NotNull CursorConfig cursor) { this.cursor = cursor; return this; }
        public @NotNull Builder input(@NotNull InputConfig input) { this.input = input; return this; }
        public @NotNull Builder onOpen(@NotNull Consumer<UiSession> onOpen) { this.onOpen = onOpen; return this; }
        public @NotNull Builder onTick(@NotNull Consumer<UiSession> onTick) { this.onTick = onTick; return this; }
        public @NotNull Builder onClose(@NotNull BiConsumer<UiSession, CloseReason> onClose) { this.onClose = onClose; return this; }

        public @NotNull UiApp build() {
            return new UiApp(id, root, viewport, theme, backdrop, cursor, input, onOpen, onTick, onClose);
        }
    }
}
