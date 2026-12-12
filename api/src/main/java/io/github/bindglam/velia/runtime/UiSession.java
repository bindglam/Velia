package io.github.bindglam.velia.runtime;

import io.github.bindglam.velia.event.CloseReason;
import io.github.bindglam.velia.event.EventTarget;
import io.github.bindglam.velia.geometry.Rect;
import io.github.bindglam.velia.geometry.Vec2;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public interface UiSession {
    @NotNull UUID sessionId();

    @NotNull Player player();

    @NotNull UiApp app();

    boolean isOpen();

    @NotNull Vec2 cursorPosition();

    boolean isDragging();

    @Nullable EventTarget hoveredTarget();

    @Nullable EventTarget capturedTarget();

    @Nullable Rect boundsOf(@NotNull String elementKey);

    void setPointerCapture(@NotNull EventTarget target);

    void releasePointerCapture();

    void requestRebuild();

    void runSync(@NotNull Runnable action);

    void close();

    void close(@NotNull CloseReason reason);
}
