package io.github.bindglam.velia.event;

import io.github.bindglam.velia.geometry.Vec2;
import io.github.bindglam.velia.geometry.Vec3;
import io.github.bindglam.velia.runtime.UiSession;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Base sealed contract for all UI events dispatched within a {@link UiSession}.
 *
 * <p>{@link UiSession} event callbacks execute on a serialized async UI actor thread; any Bukkit
 * world, inventory, or entity mutations must be scheduled via {@link UiSession#runSync(Runnable)}.</p>
 *
 * <p>{@link UiSession} 내부에서 전파되는 모든 UI 이벤트의 최상위 봉인 인터페이스입니다.</p>
 *
 * <p>{@link UiSession} 이벤트 콜백은 직렬화된 비동기 UI 액터 스레드에서 실행되므로,
 * Bukkit 월드, 인벤토리 또는 엔티티 변경은 {@link UiSession#runSync(Runnable)}을 통해 예약해야 합니다.</p>
 */
public sealed interface UiEvent permits
        UiEvent.PointerEvent,
        UiEvent.DragEvent,
        UiEvent.FocusEvent,
        UiEvent.ModelPartEvent {

    /**
     * Returns the UI session in which this event originated.
     *
     * <p>이 이벤트가 발생한 UI 세션을 반환합니다.</p>
     *
     * @return the owning {@link UiSession}. / 소속 {@link UiSession}.
     */
    @NotNull UiSession session();

    /**
     * Returns the innermost hit or focused target where the event originated.
     *
     * <p>이벤트가 최초 발생한 가장 안쪽 적중 또는 포커스 대상을 반환합니다.</p>
     *
     * @return the event {@link EventTarget}. / 이벤트 {@link EventTarget}.
     */
    @NotNull EventTarget target();

    /**
     * Returns the target whose listener is currently being invoked during dispatch.
     *
     * <p>현재 전파 단계에서 리스너가 호출되고 있는 대상을 반환합니다.</p>
     *
     * @return the current {@link EventTarget}. / 현재 {@link EventTarget}.
     */
    @NotNull EventTarget currentTarget();

    /**
     * Returns the current dispatch phase for this listener invocation.
     *
     * <p>현재 리스너 호출의 이벤트 전파 단계를 반환합니다.</p>
     *
     * @return the active {@link EventPhase}. / 현재 {@link EventPhase}.
     */
    @NotNull EventPhase phase();

    /**
     * Returns whether further propagation across remaining targets has been stopped.
     *
     * <p>남은 대상 노드로의 추가 전파가 중단되었는지 여부를 반환합니다.</p>
     *
     * @return {@code true} if propagation was stopped. / 전파가 중단되었으면 {@code true}.
     */
    boolean isPropagationStopped();

    /**
     * Stops further propagation of this event after the current target completes.
     *
     * <p>현재 대상 이후로 이 이벤트가 더 이상 전파되지 않도록 중단합니다.</p>
     */
    void stopPropagation();

    /**
     * Returns whether the default built-in behavior for this event has been prevented.
     *
     * <p>이 이벤트의 기본 내장 동작이 취소되었는지 여부를 반환합니다.</p>
     *
     * @return {@code true} if {@link #preventDefault()} was called. / {@link #preventDefault()}가 호출되었으면 {@code true}.
     */
    boolean isDefaultPrevented();

    /**
     * Marks this event to suppress default built-in handling.
     *
     * <p>이 이벤트에 대한 기본 내장 처리를 억제하도록 표시합니다.</p>
     */
    void preventDefault();

    /**
     * Base interface for cursor pointer and scroll wheel events carrying screen and local coordinates.
     *
     * <p>화면 좌표와 로컬 좌표를 포함하는 커서 포인터 및 스크롤 휠 이벤트의 기본 인터페이스입니다.</p>
     */
    sealed interface PointerEvent extends UiEvent permits
            PointerMove,
            PointerEnter,
            PointerLeave,
            PointerDown,
            PointerUp,
            Click,
            Wheel {
        /**
         * Returns the pointer position in screen-space coordinates.
         *
         * <p>화면 공간 좌표계의 포인터 위치를 반환합니다.</p>
         *
         * @return the screen-space {@link Vec2}. / 화면 공간 {@link Vec2} 좌표.
         */
        @NotNull Vec2 screenPosition();

        /**
         * Returns the pointer position relative to {@link #currentTarget()}'s bounds.
         *
         * <p>{@link #currentTarget()} 경계 기준의 상대 포인터 위치를 반환합니다.</p>
         *
         * @return the local {@link Vec2}. / 로컬 {@link Vec2} 좌표.
         */
        @NotNull Vec2 localPosition();
    }

    /**
     * Base interface for pointer drag lifecycle events ({@link DragStart}, {@link DragMove}, {@link DragEnd}).
     *
     * <p>포인터 드래그 수명 주기 이벤트({@link DragStart}, {@link DragMove}, {@link DragEnd})의 기본 인터페이스입니다.</p>
     */
    sealed interface DragEvent extends UiEvent permits
            DragStart,
            DragMove,
            DragEnd {
        /**
         * Returns the mouse button that initiated the drag gesture.
         *
         * <p>드래그 동작을 시작한 마우스 버튼을 반환합니다.</p>
         *
         * @return the {@link MouseButton}. / {@link MouseButton}.
         */
        @NotNull MouseButton button();

        /**
         * Returns the current pointer position in screen-space coordinates.
         *
         * <p>화면 공간 좌표계의 현재 포인터 위치를 반환합니다.</p>
         *
         * @return the screen-space {@link Vec2}. / 화면 공간 {@link Vec2} 좌표.
         */
        @NotNull Vec2 screenPosition();

        /**
         * Returns the current pointer position relative to {@link #currentTarget()}'s bounds.
         *
         * <p>{@link #currentTarget()} 경계 기준의 현재 상대 포인터 위치를 반환합니다.</p>
         *
         * @return the local {@link Vec2}. / 로컬 {@link Vec2} 좌표.
         */
        @NotNull Vec2 localPosition();

        /**
         * Returns the screen-space movement delta since the previous pointer sample.
         *
         * <p>이전 포인터 샘플 이후의 화면 공간 이동 변위를 반환합니다.</p>
         *
         * @return the movement delta {@link Vec2}. / 이동 변위 {@link Vec2}.
         */
        @NotNull Vec2 delta();
    }

    /**
     * Base interface for element focus transition events ({@link FocusIn} and {@link FocusOut}).
     *
     * <p>요소 포커스 전환 이벤트({@link FocusIn} 및 {@link FocusOut})의 기본 인터페이스입니다.</p>
     */
    sealed interface FocusEvent extends UiEvent permits
            FocusIn,
            FocusOut {
    }

    /**
     * Base interface for raycast hit events targeting individual parts of a 3D model element.
     *
     * <p>3D 모델 요소의 개별 파트를 대상으로 하는 레이캐스트 적중 이벤트의 기본 인터페이스입니다.</p>
     */
    sealed interface ModelPartEvent extends UiEvent permits
            PartHoverEnter,
            PartHoverExit,
            PartClick {
        /**
         * Returns the identifier of the hit 3D model part.
         *
         * <p>적중한 3D 모델 파트의 식별자를 반환합니다.</p>
         *
         * @return the model part ID. / 모델 파트 ID.
         */
        @NotNull String partId();

        /**
         * Returns the raycast hit location in the model part's local 3D coordinate space.
         *
         * <p>모델 파트의 로컬 3D 좌표 공간에서 레이캐스트가 적중한 지점을 반환합니다.</p>
         *
         * @return the local 3D hit point {@link Vec3}. / 로컬 3D 적중 지점 {@link Vec3}.
         */
        @NotNull Vec3 hitPointLocal();

        /**
         * Returns the pointer position in screen-space coordinates.
         *
         * <p>화면 공간 좌표계의 포인터 위치를 반환합니다.</p>
         *
         * @return the screen-space {@link Vec2}. / 화면 공간 {@link Vec2} 좌표.
         */
        @NotNull Vec2 screenPosition();
    }

    /**
     * Dispatched when the pointer moves within or over a target.
     *
     * <p>포인터가 대상 내부 또는 위에서 이동할 때 전파되는 이벤트입니다.</p>
     */
    non-sealed interface PointerMove extends PointerEvent {
        /**
         * Returns the screen-space movement delta since the previous pointer position.
         *
         * <p>이전 포인터 위치 이후의 화면 공간 이동 변위를 반환합니다.</p>
         *
         * @return the movement delta {@link Vec2}. / 이동 변위 {@link Vec2}.
         */
        @NotNull Vec2 delta();
    }

    /**
     * Dispatched when the pointer enters a target's hit region.
     *
     * <p>포인터가 대상의 히트 영역으로 진입할 때 전파되는 이벤트입니다.</p>
     */
    non-sealed interface PointerEnter extends PointerEvent {
    }

    /**
     * Dispatched when the pointer leaves a target's hit region.
     *
     * <p>포인터가 대상의 히트 영역을 벗어날 때 전파되는 이벤트입니다.</p>
     */
    non-sealed interface PointerLeave extends PointerEvent {
    }

    /**
     * Dispatched when a mouse button is pressed over a target.
     *
     * <p>대상 위에서 마우스 버튼을 누를 때 전파되는 이벤트입니다.</p>
     */
    non-sealed interface PointerDown extends PointerEvent {
        /**
         * Returns the mouse button that was pressed.
         *
         * <p>눌린 마우스 버튼을 반환합니다.</p>
         *
         * @return the pressed {@link MouseButton}. / 눌린 {@link MouseButton}.
         */
        @NotNull MouseButton button();
    }

    /**
     * Dispatched when a pressed mouse button is released.
     *
     * <p>누르고 있던 마우스 버튼을 뗄 때 전파되는 이벤트입니다.</p>
     */
    non-sealed interface PointerUp extends PointerEvent {
        /**
         * Returns the mouse button that was released.
         *
         * <p>떼어진 마우스 버튼을 반환합니다.</p>
         *
         * @return the released {@link MouseButton}. / 떼어진 {@link MouseButton}.
         */
        @NotNull MouseButton button();
    }

    /**
     * Dispatched when a mouse button press-and-release completes on a target.
     *
     * <p>대상 위에서 마우스 버튼을 눌렀다 떼는 클릭 동작이 완료될 때 전파되는 이벤트입니다.</p>
     */
    non-sealed interface Click extends PointerEvent {
        /**
         * Returns the mouse button used for the click.
         *
         * <p>클릭에 사용된 마우스 버튼을 반환합니다.</p>
         *
         * @return the clicked {@link MouseButton}. / 클릭된 {@link MouseButton}.
         */
        @NotNull MouseButton button();

        /**
         * Returns the consecutive click count (for example, {@code 1} for single click, {@code 2} for double click).
         *
         * <p>연속 클릭 횟수를 반환합니다(예: 단일 클릭 {@code 1}, 더블 클릭 {@code 2}).</p>
         *
         * @return the consecutive click count. / 연속 클릭 횟수.
         */
        int clickCount();
    }

    /**
     * Dispatched when the player scrolls the hotbar wheel while the UI session is open.
     *
     * <p>UI 세션이 열린 상태에서 플레이어가 핫바 마우스 휠을 스크롤할 때 전파되는 이벤트입니다.</p>
     */
    non-sealed interface Wheel extends PointerEvent {
        /**
         * Returns the horizontal scroll delta.
         *
         * <p>수평 스크롤 변화량을 반환합니다.</p>
         *
         * @return the horizontal scroll delta. / 수평 스크롤 변화량.
         */
        float deltaX();

        /**
         * Returns the vertical scroll delta.
         *
         * <p>수직 스크롤 변화량을 반환합니다.</p>
         *
         * @return the vertical scroll delta. / 수직 스크롤 변화량.
         */
        float deltaY();
    }

    /**
     * Dispatched when a pointer drag gesture exceeds the drag threshold and begins.
     *
     * <p>포인터 이동이 드래그 임계값을 넘어 드래그가 시작될 때 전파되는 이벤트입니다.</p>
     */
    non-sealed interface DragStart extends DragEvent {
        /**
         * Returns the initial screen-space position where the button press started.
         *
         * <p>버튼 누름이 시작된 초기 화면 공간 위치를 반환합니다.</p>
         *
         * @return the starting screen-space {@link Vec2}. / 시작 화면 공간 {@link Vec2} 좌표.
         */
        @NotNull Vec2 startScreenPosition();
    }

    /**
     * Dispatched continuously while an active drag gesture moves.
     *
     * <p>진행 중인 드래그 동작에서 포인터가 이동할 때 연속적으로 전파되는 이벤트입니다.</p>
     */
    non-sealed interface DragMove extends DragEvent {
        /**
         * Returns the initial screen-space position where the drag gesture started.
         *
         * <p>드래그 동작이 시작된 초기 화면 공간 위치를 반환합니다.</p>
         *
         * @return the starting screen-space {@link Vec2}. / 시작 화면 공간 {@link Vec2} 좌표.
         */
        @NotNull Vec2 startScreenPosition();
    }

    /**
     * Dispatched when an active drag gesture completes or is cancelled.
     *
     * <p>진행 중이던 드래그 동작이 완료되거나 취소될 때 전파되는 이벤트입니다.</p>
     */
    non-sealed interface DragEnd extends DragEvent {
        /**
         * Returns the initial screen-space position where the drag gesture started.
         *
         * <p>드래그 동작이 시작된 초기 화면 공간 위치를 반환합니다.</p>
         *
         * @return the starting screen-space {@link Vec2}. / 시작 화면 공간 {@link Vec2} 좌표.
         */
        @NotNull Vec2 startScreenPosition();

        /**
         * Returns whether the drag gesture ended due to cancellation rather than normal release.
         *
         * <p>드래그 동작이 정상 해제가 아니라 취소로 종료되었는지 여부를 반환합니다.</p>
         *
         * @return {@code true} if the drag was cancelled. / 드래그가 취소되었으면 {@code true}.
         */
        boolean cancelled();
    }

    /**
     * Dispatched when a target gains keyboard/input focus.
     *
     * <p>대상이 입력 포커스를 획득할 때 전파되는 이벤트입니다.</p>
     */
    non-sealed interface FocusIn extends FocusEvent {
        /**
         * Returns the target that previously held focus, or {@code null} if none.
         *
         * <p>이전에 포커스를 보유했던 대상을 반환하며, 없으면 {@code null}을 반환합니다.</p>
         *
         * @return the previous focus target, or {@code null}. / 이전 포커스 대상 또는 {@code null}.
         */
        @Nullable EventTarget previousFocus();
    }

    /**
     * Dispatched when a target loses focus.
     *
     * <p>대상이 포커스를 상실할 때 전파되는 이벤트입니다.</p>
     */
    non-sealed interface FocusOut extends FocusEvent {
        /**
         * Returns the target receiving focus next, or {@code null} if focus is cleared.
         *
         * <p>다음에 포커스를 받을 대상을 반환하며, 포커스가 해제되는 경우 {@code null}을 반환합니다.</p>
         *
         * @return the next focus target, or {@code null}. / 다음 포커스 대상 또는 {@code null}.
         */
        @Nullable EventTarget nextFocus();
    }

    /**
     * Dispatched when the pointer starts hovering over a specific 3D model part.
     *
     * <p>포인터가 특정 3D 모델 파트 위에 호버하기 시작할 때 전파되는 이벤트입니다.</p>
     */
    non-sealed interface PartHoverEnter extends ModelPartEvent {
    }

    /**
     * Dispatched when the pointer stops hovering over a specific 3D model part.
     *
     * <p>포인터가 특정 3D 모델 파트 위의 호버를 벗어날 때 전파되는 이벤트입니다.</p>
     */
    non-sealed interface PartHoverExit extends ModelPartEvent {
    }

    /**
     * Dispatched when a specific 3D model part is clicked.
     *
     * <p>특정 3D 모델 파트가 클릭되었을 때 전파되는 이벤트입니다.</p>
     */
    non-sealed interface PartClick extends ModelPartEvent {
        /**
         * Returns the mouse button used to click the model part.
         *
         * <p>모델 파트를 클릭하는 데 사용된 마우스 버튼을 반환합니다.</p>
         *
         * @return the clicked {@link MouseButton}. / 클릭된 {@link MouseButton}.
         */
        @NotNull MouseButton button();
    }
}
