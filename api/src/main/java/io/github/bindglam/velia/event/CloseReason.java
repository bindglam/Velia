package io.github.bindglam.velia.event;

/**
 * Enumerates the reasons why a {@link io.github.bindglam.velia.runtime.UiSession} was closed.
 *
 * <p>{@link io.github.bindglam.velia.runtime.UiSession}이 종료된 사유를 열거합니다.</p>
 */
public enum CloseReason {
    /**
     * Closed because the player pressed sneak to exit the UI.
     *
     * <p>플레이어가 웅크리기(sneak)를 눌러 UI를 닫았습니다.</p>
     */
    SNEAK,
    /**
     * Closed explicitly by a plugin or runtime shutdown.
     *
     * <p>플러그인 호출 또는 런타임 종료에 의해 명시적으로 닫혔습니다.</p>
     */
    PLUGIN,
    /**
     * Closed because the player disconnected from the server.
     *
     * <p>플레이어가 서버에서 연결을 종료하여 닫혔습니다.</p>
     */
    DISCONNECT,
    /**
     * Closed because another UI session replaced the active one for the player.
     *
     * <p>동일한 플레이어에게 새 UI 세션이 열리면서 기존 세션이 대체되어 닫혔습니다.</p>
     */
    REPLACED,
    /**
     * Closed because the player changed worlds.
     *
     * <p>플레이어가 다른 월드로 이동하여 닫혔습니다.</p>
     */
    WORLD_CHANGE,
    /**
     * Closed because the player died.
     *
     * <p>플레이어가 사망하여 닫혔습니다.</p>
     */
    DEATH
}
