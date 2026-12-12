package io.github.bindglam.velia.runtime;

import io.github.bindglam.velia.event.CloseReason;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;

/**
 * Entry point for opening, closing, and querying active {@link UiSession} instances for online players.
 *
 * <p>온라인 플레이어의 활성 {@link UiSession}을 열고 닫으며 조회하기 위한 진입점입니다.</p>
 */
public interface UiManager {
    /**
     * Opens the given {@link UiApp} for {@code player}, replacing any existing session if one is currently active.
     *
     * <p>{@code player}에게 지정된 {@link UiApp}을 열어주며, 기존 활성 세션이 있으면 대체합니다.</p>
     *
     * @param player target online player. / 대상 온라인 플레이어.
     * @param app    UI application definition to mount. / 마운트할 UI 애플리케이션 정의.
     * @return newly opened UI session. / 새로 열린 UI 세션.
     */
    @NotNull UiSession open(@NotNull Player player, @NotNull UiApp app);

    /**
     * Closes any active session for {@code player} using {@link CloseReason#PLUGIN}.
     *
     * <p>{@link CloseReason#PLUGIN} 사유로 {@code player}의 활성 세션을 닫습니다.</p>
     *
     * @param player target player. / 대상 플레이어.
     */
    default void close(@NotNull Player player) {
        close(player, CloseReason.PLUGIN);
    }

    /**
     * Closes any active session for {@code player} with the specified {@link CloseReason}.
     *
     * <p>지정된 {@link CloseReason}으로 {@code player}의 활성 세션을 닫습니다.</p>
     *
     * @param player target player. / 대상 플레이어.
     * @param reason reason describing why the session was closed. / 세션 종료 사유.
     */
    void close(@NotNull Player player, @NotNull CloseReason reason);

    /**
     * Closes all currently active UI sessions across all players.
     *
     * <p>모든 플레이어의 현재 활성화된 모든 UI 세션을 닫습니다.</p>
     */
    void closeAll();

    /**
     * Returns the active {@link UiSession} for {@code player}, or {@code null} if none is open.
     *
     * <p>{@code player}의 현재 활성 {@link UiSession}을 반환하며, 열린 세션이 없으면 {@code null}을 반환합니다.</p>
     *
     * @param player target player. / 대상 플레이어.
     * @return active session, or {@code null}. / 활성 세션 또는 {@code null}.
     */
    @Nullable UiSession session(@NotNull Player player);

    /**
     * Returns whether {@code player} currently has an open UI session.
     *
     * <p>{@code player}가 현재 열린 UI 세션을 가지고 있는지 여부를 반환합니다.</p>
     *
     * @param player target player. / 대상 플레이어.
     * @return {@code true} if a session is currently open for {@code player}. / {@code player}에게 열린 세션이 있으면 {@code true}.
     */
    boolean hasOpenSession(@NotNull Player player);

    /**
     * Returns a snapshot or unmodifiable collection of all currently active UI sessions.
     *
     * <p>현재 활성화된 모든 UI 세션의 컬렉션을 반환합니다.</p>
     *
     * @return active UI sessions. / 활성 UI 세션 목록.
     */
    @NotNull Collection<? extends UiSession> activeSessions();
}
