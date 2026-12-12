package io.github.bindglam.velia.runtime;

import io.github.bindglam.velia.event.CloseReason;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;

public interface UiManager {
    @NotNull UiSession open(@NotNull Player player, @NotNull UiApp app);

    default void close(@NotNull Player player) {
        close(player, CloseReason.PLUGIN);
    }

    void close(@NotNull Player player, @NotNull CloseReason reason);

    void closeAll();

    @Nullable UiSession session(@NotNull Player player);

    boolean hasOpenSession(@NotNull Player player);

    @NotNull Collection<? extends UiSession> activeSessions();
}
