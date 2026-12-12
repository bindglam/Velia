package io.github.bindglam.velia.runtime;

import io.github.bindglam.velia.event.CloseReason;
import io.github.bindglam.velia.event.EventTarget;
import io.github.bindglam.velia.geometry.Rect;
import io.github.bindglam.velia.geometry.Vec2;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Live mounted UI session bound to a single {@link Player} and {@link UiApp}.
 *
 * <p>UI ticks ({@link UiApp#onTick()}) and Netty input event callbacks execute on a serialized asynchronous UI actor
 * thread. Whenever UI logic needs to mutate Bukkit/Paper world state, player inventory, or player sound playback,
 * schedule that work via {@link #runSync(Runnable)} so it executes on the owning region or main thread.</p>
 *
 * <p>단일 {@link Player}와 {@link UiApp}에 바인딩된 활성 UI 세션입니다.
 * UI 틱({@link UiApp#onTick()})과 Netty 입력 이벤트 콜백은 직렬화된 비동기 UI 액터 스레드에서 실행됩니다.
 * Bukkit/Paper 월드 상태, 플레이어 인벤토리 또는 플레이어 사운드 재생을 변경해야 할 때는 소유 리전 또는 메인 스레드에서
 * 실행되도록 {@link #runSync(Runnable)}를 사용해야 합니다.</p>
 */
public interface UiSession {
    /**
     * Returns the unique identifier assigned to this session instance.
     *
     * <p>이 세션 인스턴스에 할당된 고유 식별자를 반환합니다.</p>
     *
     * @return session UUID. / 세션 UUID.
     */
    @NotNull UUID sessionId();

    /**
     * Returns the {@link Player} viewing this session.
     *
     * <p>이 세션을 보고 있는 {@link Player}를 반환합니다.</p>
     *
     * @return owning player. / 소유 플레이어.
     */
    @NotNull Player player();

    /**
     * Returns the {@link UiApp} definition mounted in this session.
     *
     * <p>이 세션에 마운트된 {@link UiApp} 정의를 반환합니다.</p>
     *
     * @return mounted UI application. / 마운트된 UI 애플리케이션.
     */
    @NotNull UiApp app();

    /**
     * Returns whether this session is currently open and active.
     *
     * <p>이 세션이 현재 열려 있고 활성 상태인지 여부를 반환합니다.</p>
     *
     * @return {@code true} if the session is still open. / 세션이 아직 열려 있으면 {@code true}.
     */
    boolean isOpen();

    /**
     * Returns the current virtual cursor coordinates in logical viewport space.
     *
     * <p>논리 뷰포트 공간에서의 현재 가상 커서 좌표를 반환합니다.</p>
     *
     * @return current cursor position. / 현재 커서 위치.
     */
    @NotNull Vec2 cursorPosition();

    /**
     * Returns whether a pointer drag gesture is currently active.
     *
     * <p>현재 포인터 드래그 제스처가 진행 중인지 여부를 반환합니다.</p>
     *
     * @return {@code true} if dragging is active. / 드래그 중이면 {@code true}.
     */
    boolean isDragging();

    /**
     * Returns the interactive target currently under the cursor, if any.
     *
     * <p>현재 커서 아래에 위치한 상호작용 대상이 있으면 반환합니다.</p>
     *
     * @return hovered target, or {@code null}. / 호버 중인 대상 또는 {@code null}.
     */
    @Nullable EventTarget hoveredTarget();

    /**
     * Returns the target currently holding pointer capture, if any.
     *
     * <p>현재 포인터 캡처를 보유한 대상이 있으면 반환합니다.</p>
     *
     * @return captured target, or {@code null}. / 캡처된 대상 또는 {@code null}.
     */
    @Nullable EventTarget capturedTarget();

    /**
     * Returns the last laid-out viewport bounds for an element registered with {@code elementKey}, if available.
     *
     * <p>{@code elementKey}로 등록된 엘리먼트의 마지막 레이아웃 뷰포트 영역을 반환하며, 없으면 {@code null}을 반환합니다.</p>
     *
     * @param elementKey element key identifier. / 엘리먼트 키 식별자.
     * @return computed bounds rectangle, or {@code null} if not found. / 계산된 경계 사각형(찾을 수 없으면 {@code null}).
     */
    @Nullable Rect boundsOf(@NotNull String elementKey);

    /**
     * Directs subsequent pointer events to {@code target} regardless of cursor position until released.
     *
     * <p>해제될 때까지 커서 위치와 무관하게 이후 포인터 이벤트를 {@code target}으로 전달합니다.</p>
     *
     * @param target event target acquiring pointer capture. / 포인터 캡처를 획득할 이벤트 대상.
     */
    void setPointerCapture(@NotNull EventTarget target);

    /**
     * Releases any active pointer capture held by an element.
     *
     * <p>엘리먼트가 보유한 활성 포인터 캡처를 해제합니다.</p>
     */
    void releasePointerCapture();

    /**
     * Marks the session UI tree as dirty so it is rebuilt and repainted on the UI actor.
     *
     * <p>세션 UI 트리를 dirty 상태로 표시하여 UI 액터에서 재구성 및 재렌더링되도록 요청합니다.</p>
     */
    void requestRebuild();

    /**
     * Dispatches {@code action} onto the Bukkit/Paper thread owning {@link #player()} (region scheduler on Folia
     * or main thread on Paper) for safe world, inventory, and player sound mutations.
     *
     * <p>안전한 월드, 인벤토리 및 플레이어 사운드 변경을 위해 {@link #player()}를 소유한 Bukkit/Paper 스레드
     * (Folia의 리전 스케줄러 또는 Paper의 메인 스레드)에서 {@code action}을 실행하도록 예약합니다.</p>
     *
     * @param action synchronous task to execute on the player's owning thread. / 플레이어 소유 스레드에서 실행할 동기 작업.
     */
    void runSync(@NotNull Runnable action);

    /**
     * Closes this session using {@link CloseReason#PLUGIN}.
     *
     * <p>{@link CloseReason#PLUGIN} 사유로 이 세션을 닫습니다.</p>
     */
    void close();

    /**
     * Closes this session with the specified {@link CloseReason}.
     *
     * <p>지정된 {@link CloseReason}으로 이 세션을 닫습니다.</p>
     *
     * @param reason reason describing why the session was closed. / 세션 종료 사유.
     */
    void close(@NotNull CloseReason reason);
}
