package io.github.bindglam.velia.style;

import io.github.bindglam.velia.animation.Transition;
import io.github.bindglam.velia.event.EventListenerBinding;
import io.github.bindglam.velia.event.EventPhase;
import io.github.bindglam.velia.event.UiEvent;
import io.github.bindglam.velia.event.UiEventHandler;
import io.github.bindglam.velia.geometry.Insets;
import io.github.bindglam.velia.geometry.Rgba;
import io.github.bindglam.velia.geometry.Transform2D;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Immutable, composable modifier attaching cross-element styling, state overrides,
 * transitions, interaction flags, and event listeners to UI elements.
 *
 * <p>Supports fluent chaining of cross-element properties ({@code size}, {@code margin},
 * {@code padding}, {@code absolute}, {@code flexGrow}, {@code flexShrink}, {@code zIndex},
 * {@code overflow}, {@code pointerEvents}, {@code background}, {@code border}, {@code rounded},
 * {@code shadow}, {@code opacity}, {@code transform}, {@code when}, {@code transition},
 * {@code selected}, {@code disabled}, {@code focusable}, and event listeners). Element-specific
 * properties live on their owning elements (such as {@code Text}, {@code Flex}, {@code Box}, and {@code Stack}).</p>
 *
 * <p>UI 요소에 공통 스타일, 상태별 오버라이드, 전환 애니메이션, 상호작용 플래그 및 이벤트 리스너를
 * 부착하는 불변 조합형 수정자입니다. {@code size}, {@code margin}, {@code padding}, {@code absolute},
 * {@code flexGrow}, {@code flexShrink}, {@code zIndex}, {@code overflow}, {@code pointerEvents},
 * {@code background}, {@code border}, {@code rounded}, {@code shadow}, {@code opacity}, {@code transform},
 * {@code when}, {@code transition}, {@code selected}, {@code disabled}, {@code focusable} 및 이벤트
 * 리스너의 체이닝을 지원하며, 요소별 고유 속성은 각 요소({@code Text}, {@code Flex}, {@code Box}, {@code Stack} 등)에 정의됩니다.</p>
 */
public final class Modifier {
    private static final Modifier EMPTY = new Modifier(
            Style.EMPTY,
            Map.of(),
            List.of(),
            List.of(),
            null,
            null,
            null
    );

    private final Style style;
    private final Map<InteractionState, Style> stateStyles;
    private final List<Transition> transitions;
    private final List<EventListenerBinding<?>> eventListeners;
    private final @Nullable Boolean selected;
    private final @Nullable Boolean disabled;
    private final @Nullable Boolean focusable;

    private Modifier(
            @NotNull Style style,
            @NotNull Map<InteractionState, Style> stateStyles,
            @NotNull List<Transition> transitions,
            @NotNull List<EventListenerBinding<?>> eventListeners,
            @Nullable Boolean selected,
            @Nullable Boolean disabled,
            @Nullable Boolean focusable
    ) {
        this.style = style;
        this.stateStyles = stateStyles;
        this.transitions = transitions;
        this.eventListeners = eventListeners;
        this.selected = selected;
        this.disabled = disabled;
        this.focusable = focusable;
    }

    /**
     * Returns the empty modifier with no styles, state overrides, transitions, listeners, or flags.
     *
     * <p>스타일, 상태 오버라이드, 전환, 리스너 및 플래그가 없는 빈 수정자를 반환합니다.</p>
     *
     * @return Empty modifier singleton. / 빈 수정자 싱글턴.
     */
    public static @NotNull Modifier empty() {
        return EMPTY;
    }

    /**
     * Returns a modifier configured to fill both width and height ({@link Length#fill()}).
     *
     * <p>너비와 높이를 모두 채우도록({@link Length#fill()}) 설정된 수정자를 반환합니다.</p>
     *
     * @return Modifier filling available width and height. / 사용 가능한 너비와 높이를 채우는 수정자.
     */
    public static @NotNull Modifier fill() {
        return EMPTY.fillSize();
    }

    /**
     * Combines this modifier with {@code other}, merging styles and state styles and appending
     * transitions and event listeners in order.
     *
     * <p>이 수정자와 {@code other}를 결합하여 스타일 및 상태 스타일을 병합하고 전환과 이벤트 리스너를 순서대로 추가합니다.</p>
     *
     * @param other Subsequent modifier to merge after this one. / 이 수정자 뒤에 병합할 수정자.
     * @return Combined modifier instance. / 결합된 수정자 인스턴스.
     */
    public @NotNull Modifier then(@NotNull Modifier other) {
        Objects.requireNonNull(other, "other");
        if (other == EMPTY) return this;
        if (this == EMPTY) return other;

        Style mergedStyle = this.style.merge(other.style);

        EnumMap<InteractionState, Style> mergedStates = new EnumMap<>(InteractionState.class);
        mergedStates.putAll(this.stateStyles);
        for (Map.Entry<InteractionState, Style> entry : other.stateStyles.entrySet()) {
            mergedStates.merge(entry.getKey(), entry.getValue(), Style::merge);
        }

        List<Transition> mergedTransitions = new ArrayList<>(this.transitions.size() + other.transitions.size());
        mergedTransitions.addAll(this.transitions);
        mergedTransitions.addAll(other.transitions);

        List<EventListenerBinding<?>> mergedListeners = new ArrayList<>(this.eventListeners.size() + other.eventListeners.size());
        mergedListeners.addAll(this.eventListeners);
        mergedListeners.addAll(other.eventListeners);

        return new Modifier(
                mergedStyle,
                Map.copyOf(mergedStates),
                List.copyOf(mergedTransitions),
                List.copyOf(mergedListeners),
                other.selected != null ? other.selected : this.selected,
                other.disabled != null ? other.disabled : this.disabled,
                other.focusable != null ? other.focusable : this.focusable
        );
    }

    /**
     * Returns a copy of this modifier with {@code style} merged into its base style.
     *
     * <p>기본 스타일에 {@code style}을 병합한 새 수정자를 반환합니다.</p>
     *
     * @param style Style overrides to merge. / 병합할 스타일 오버라이드.
     * @return Updated modifier. / 업데이트된 수정자.
     */
    public @NotNull Modifier style(@NotNull Style style) {
        return new Modifier(this.style.merge(style), stateStyles, transitions, eventListeners, selected, disabled, focusable);
    }

    /**
     * Sets both preferred width and height.
     *
     * <p>선호 너비와 높이를 모두 설정합니다.</p>
     *
     * @param width Preferred width. / 선호 너비.
     * @param height Preferred height. / 선호 높이.
     * @return Updated modifier. / 업데이트된 수정자.
     */
    public @NotNull Modifier size(@NotNull Length width, @NotNull Length height) {
        return style(Style.builder().width(width).height(height).build());
    }

    /**
     * Sets both preferred width and height in pixels.
     *
     * <p>픽셀 단위로 선호 너비와 높이를 모두 설정합니다.</p>
     *
     * @param widthPx Width in pixels. / 픽셀 단위 너비.
     * @param heightPx Height in pixels. / 픽셀 단위 높이.
     * @return Updated modifier. / 업데이트된 수정자.
     */
    public @NotNull Modifier size(float widthPx, float heightPx) {
        return size(Length.px(widthPx), Length.px(heightPx));
    }

    /**
     * Sets the preferred width.
     *
     * <p>선호 너비를 설정합니다.</p>
     *
     * @param width Preferred width. / 선호 너비.
     * @return Updated modifier. / 업데이트된 수정자.
     */
    public @NotNull Modifier width(@NotNull Length width) {
        return style(Style.builder().width(width).build());
    }

    /**
     * Sets the preferred height.
     *
     * <p>선호 높이를 설정합니다.</p>
     *
     * @param height Preferred height. / 선호 높이.
     * @return Updated modifier. / 업데이트된 수정자.
     */
    public @NotNull Modifier height(@NotNull Length height) {
        return style(Style.builder().height(height).build());
    }

    /**
     * Sets preferred width to {@link Length#fill()}.
     *
     * <p>선호 너비를 {@link Length#fill()}로 설정합니다.</p>
     *
     * @return Updated modifier. / 업데이트된 수정자.
     */
    public @NotNull Modifier fillWidth() {
        return width(Length.fill());
    }

    /**
     * Sets preferred height to {@link Length#fill()}.
     *
     * <p>선호 높이를 {@link Length#fill()}로 설정합니다.</p>
     *
     * @return Updated modifier. / 업데이트된 수정자.
     */
    public @NotNull Modifier fillHeight() {
        return height(Length.fill());
    }

    /**
     * Sets both preferred width and height to {@link Length#fill()}.
     *
     * <p>선호 너비와 높이를 모두 {@link Length#fill()}로 설정합니다.</p>
     *
     * @return Updated modifier. / 업데이트된 수정자.
     */
    public @NotNull Modifier fillSize() {
        return size(Length.fill(), Length.fill());
    }

    /**
     * Sets outer margin insets.
     *
     * <p>외부 여백(margin) 인셋을 설정합니다.</p>
     *
     * @param margin Margin insets. / 여백 인셋.
     * @return Updated modifier. / 업데이트된 수정자.
     */
    public @NotNull Modifier margin(@NotNull Insets margin) {
        return style(Style.builder().margin(margin).build());
    }

    /**
     * Sets inner padding insets.
     *
     * <p>내부 안쪽 여백(padding) 인셋을 설정합니다.</p>
     *
     * @param padding Padding insets. / 안쪽 여백 인셋.
     * @return Updated modifier. / 업데이트된 수정자.
     */
    public @NotNull Modifier padding(@NotNull Insets padding) {
        return style(Style.builder().padding(padding).build());
    }

    /**
     * Sets uniform inner padding on all sides in pixels.
     *
     * <p>모든 방향에 동일한 픽셀 단위의 내부 안쪽 여백을 설정합니다.</p>
     *
     * @param all Uniform padding in pixels. / 모든 방향에 적용할 안쪽 여백(픽셀).
     * @return Updated modifier. / 업데이트된 수정자.
     */
    public @NotNull Modifier padding(float all) {
        return padding(Insets.all(all));
    }

    /**
     * Sets the layout positioning mode.
     *
     * <p>레이아웃 배치 모드를 설정합니다.</p>
     *
     * @param type Position type. / 배치 타입.
     * @return Updated modifier. / 업데이트된 수정자.
     */
    public @NotNull Modifier position(@NotNull PositionType type) {
        return style(Style.builder().positionType(type).build());
    }

    /**
     * Positions the element absolutely using the specified left and top offsets.
     *
     * <p>지정된 좌측 및 상단 오프셋을 사용하여 요소를 절대 위치로 배치합니다.</p>
     *
     * @param left Left offset, or {@code null} to leave unset. / 좌측 오프셋(미설정 시 {@code null}).
     * @param top Top offset, or {@code null} to leave unset. / 상단 오프셋(미설정 시 {@code null}).
     * @return Updated modifier. / 업데이트된 수정자.
     */
    public @NotNull Modifier absolute(@Nullable Length left, @Nullable Length top) {
        return style(Style.builder().positionType(PositionType.ABSOLUTE).left(left).top(top).build());
    }

    /**
     * Sets the flex grow factor.
     *
     * <p>플렉스 확장(grow) 계수를 설정합니다.</p>
     *
     * @param flexGrow Flex grow factor. / 플렉스 확장 계수.
     * @return Updated modifier. / 업데이트된 수정자.
     */
    public @NotNull Modifier flexGrow(float flexGrow) {
        return style(Style.builder().flexGrow(flexGrow).build());
    }

    /**
     * Sets the flex shrink factor.
     *
     * <p>플렉스 축소(shrink) 계수를 설정합니다.</p>
     *
     * @param flexShrink Flex shrink factor. / 플렉스 축소 계수.
     * @return Updated modifier. / 업데이트된 수정자.
     */
    public @NotNull Modifier flexShrink(float flexShrink) {
        return style(Style.builder().flexShrink(flexShrink).build());
    }

    /**
     * Sets the overflow handling mode.
     *
     * <p>오버플로 처리 모드를 설정합니다.</p>
     *
     * @param overflow Overflow mode. / 오버플로 모드.
     * @return Updated modifier. / 업데이트된 수정자.
     */
    public @NotNull Modifier overflow(@NotNull Overflow overflow) {
        return style(Style.builder().overflow(overflow).build());
    }

    /**
     * Sets the stacking z-index.
     *
     * <p>쌓임 순서(z-index)를 설정합니다.</p>
     *
     * @param zIndex Stacking z-index. / 쌓임 순서(z-index).
     * @return Updated modifier. / 업데이트된 수정자.
     */
    public @NotNull Modifier zIndex(int zIndex) {
        return style(Style.builder().zIndex(zIndex).build());
    }

    /**
     * Sets the pointer events hit-testing mode.
     *
     * <p>포인터 이벤트 적중 테스트 모드를 설정합니다.</p>
     *
     * @param pointerEvents Pointer events mode. / 포인터 이벤트 모드.
     * @return Updated modifier. / 업데이트된 수정자.
     */
    public @NotNull Modifier pointerEvents(@NotNull PointerEvents pointerEvents) {
        return style(Style.builder().pointerEvents(pointerEvents).build());
    }

    /**
     * Sets the background color.
     *
     * <p>배경 색상을 설정합니다.</p>
     *
     * @param background Background color. / 배경 색상.
     * @return Updated modifier. / 업데이트된 수정자.
     */
    public @NotNull Modifier background(@NotNull Rgba background) {
        return style(Style.builder().background(background).build());
    }

    /**
     * Sets the border definition.
     *
     * <p>테두리 정의를 설정합니다.</p>
     *
     * @param border Border definition. / 테두리 정의.
     * @return Updated modifier. / 업데이트된 수정자.
     */
    public @NotNull Modifier border(@NotNull Border border) {
        return style(Style.builder().border(border).build());
    }

    /**
     * Sets the corner radius definition.
     *
     * <p>모서리 반경 정의를 설정합니다.</p>
     *
     * @param radius Corner radius definition. / 모서리 반경 정의.
     * @return Updated modifier. / 업데이트된 수정자.
     */
    public @NotNull Modifier rounded(@NotNull CornerRadius radius) {
        return style(Style.builder().cornerRadius(radius).build());
    }

    /**
     * Sets a uniform corner radius on all four corners in pixels.
     *
     * <p>네 모서리 모두에 동일한 픽셀 단위 반경을 설정합니다.</p>
     *
     * @param radius Uniform corner radius in pixels. / 모든 모서리에 적용할 반경(픽셀).
     * @return Updated modifier. / 업데이트된 수정자.
     */
    public @NotNull Modifier rounded(float radius) {
        return rounded(CornerRadius.all(radius));
    }

    /**
     * Sets the drop shadow definition.
     *
     * <p>그림자 정의를 설정합니다.</p>
     *
     * @param shadow Drop shadow definition. / 그림자 정의.
     * @return Updated modifier. / 업데이트된 수정자.
     */
    public @NotNull Modifier shadow(@NotNull Shadow shadow) {
        return style(Style.builder().shadow(shadow).build());
    }

    /**
     * Sets the opacity multiplier.
     *
     * <p>불투명도 배율을 설정합니다.</p>
     *
     * @param opacity Opacity multiplier. / 불투명도 배율.
     * @return Updated modifier. / 업데이트된 수정자.
     */
    public @NotNull Modifier opacity(float opacity) {
        return style(Style.builder().opacity(opacity).build());
    }

    /**
     * Sets the 2D transform.
     *
     * <p>2D 변환을 설정합니다.</p>
     *
     * @param transform 2D transform definition. / 2D 변환 정의.
     * @return Updated modifier. / 업데이트된 수정자.
     */
    public @NotNull Modifier transform(@NotNull Transform2D transform) {
        return style(Style.builder().transform(transform).build());
    }

    /**
     * Merges a conditional {@link Style} override applied when {@code state} is active.
     *
     * <p>{@code state}가 활성화된 경우 적용되는 조건부 {@link Style} 오버라이드를 병합합니다.</p>
     *
     * @param state Interaction state trigger. / 트리거할 상호작용 상태.
     * @param override Style override to merge for that state. / 해당 상태에 병합할 스타일 오버라이드.
     * @return Updated modifier. / 업데이트된 수정자.
     */
    public @NotNull Modifier when(@NotNull InteractionState state, @NotNull Style override) {
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(override, "override");
        EnumMap<InteractionState, Style> next = new EnumMap<>(InteractionState.class);
        next.putAll(this.stateStyles);
        next.merge(state, override, Style::merge);
        return new Modifier(style, Map.copyOf(next), transitions, eventListeners, selected, disabled, focusable);
    }

    /**
     * Appends a property transition configuration.
     *
     * <p>속성 전환 애니메이션 설정을 추가합니다.</p>
     *
     * @param transition Transition specification. / 전환 애니메이션 명세.
     * @return Updated modifier. / 업데이트된 수정자.
     */
    public @NotNull Modifier transition(@NotNull Transition transition) {
        Objects.requireNonNull(transition, "transition");
        List<Transition> next = new ArrayList<>(this.transitions.size() + 1);
        next.addAll(this.transitions);
        next.add(transition);
        return new Modifier(style, stateStyles, List.copyOf(next), eventListeners, selected, disabled, focusable);
    }

    /**
     * Explicitly sets whether the element is in the {@link InteractionState#SELECTED} state.
     *
     * <p>요소가 {@link InteractionState#SELECTED} 상태인지 명시적으로 설정합니다.</p>
     *
     * @param selected Selected state flag. / 선택 상태 플래그.
     * @return Updated modifier. / 업데이트된 수정자.
     */
    public @NotNull Modifier selected(boolean selected) {
        return new Modifier(style, stateStyles, transitions, eventListeners, selected, disabled, focusable);
    }

    /**
     * Explicitly sets whether the element is in the {@link InteractionState#DISABLED} state.
     *
     * <p>요소가 {@link InteractionState#DISABLED} 상태인지 명시적으로 설정합니다.</p>
     *
     * @param disabled Disabled state flag. / 비활성화 상태 플래그.
     * @return Updated modifier. / 업데이트된 수정자.
     */
    public @NotNull Modifier disabled(boolean disabled) {
        return new Modifier(style, stateStyles, transitions, eventListeners, selected, disabled, focusable);
    }

    /**
     * Explicitly sets whether the element can receive input focus.
     *
     * <p>요소가 입력 포커스를 받을 수 있는지 명시적으로 설정합니다.</p>
     *
     * @param focusable Focusable flag. / 포커스 가능 여부 플래그.
     * @return Updated modifier. / 업데이트된 수정자.
     */
    public @NotNull Modifier focusable(boolean focusable) {
        return new Modifier(style, stateStyles, transitions, eventListeners, selected, disabled, focusable);
    }

    /**
     * Attaches an event listener for {@code eventType} during {@code phase}.
     *
     * <p>{@code phase} 단계에서 {@code eventType}에 대한 이벤트 리스너를 등록합니다.</p>
     *
     * @param <E> UI event subtype handled by the listener. / 리스너가 처리하는 UI 이벤트 하위 타입.
     * @param eventType Event class to listen for. / 수신할 이벤트 클래스.
     * @param phase Dispatch phase at which the handler runs. / 핸들러가 실행되는 이벤트 전달 단계.
     * @param handler Event handler callback. / 이벤트 핸들러 콜백.
     * @return Updated modifier. / 업데이트된 수정자.
     */
    public <E extends UiEvent> @NotNull Modifier on(
            @NotNull Class<E> eventType,
            @NotNull EventPhase phase,
            @NotNull UiEventHandler<E> handler
    ) {
        List<EventListenerBinding<?>> next = new ArrayList<>(this.eventListeners.size() + 1);
        next.addAll(this.eventListeners);
        next.add(EventListenerBinding.of(eventType, phase, handler));
        return new Modifier(style, stateStyles, transitions, List.copyOf(next), selected, disabled, focusable);
    }

    /**
     * Attaches a bubbling listener for {@link UiEvent.Click}.
     *
     * <p>{@link UiEvent.Click}에 대한 버블링 리스너를 등록합니다.</p>
     *
     * @param handler Click event handler. / 클릭 이벤트 핸들러.
     * @return Updated modifier. / 업데이트된 수정자.
     */
    public @NotNull Modifier onClick(@NotNull UiEventHandler<UiEvent.Click> handler) {
        return on(UiEvent.Click.class, EventPhase.BUBBLE, handler);
    }

    /**
     * Attaches a bubbling listener for {@link UiEvent.PointerDown}.
     *
     * <p>{@link UiEvent.PointerDown}에 대한 버블링 리스너를 등록합니다.</p>
     *
     * @param handler Pointer-down event handler. / 포인터 누름 이벤트 핸들러.
     * @return Updated modifier. / 업데이트된 수정자.
     */
    public @NotNull Modifier onPointerDown(@NotNull UiEventHandler<UiEvent.PointerDown> handler) {
        return on(UiEvent.PointerDown.class, EventPhase.BUBBLE, handler);
    }

    /**
     * Attaches a bubbling listener for {@link UiEvent.PointerUp}.
     *
     * <p>{@link UiEvent.PointerUp}에 대한 버블링 리스너를 등록합니다.</p>
     *
     * @param handler Pointer-up event handler. / 포인터 뗌 이벤트 핸들러.
     * @return Updated modifier. / 업데이트된 수정자.
     */
    public @NotNull Modifier onPointerUp(@NotNull UiEventHandler<UiEvent.PointerUp> handler) {
        return on(UiEvent.PointerUp.class, EventPhase.BUBBLE, handler);
    }

    /**
     * Attaches a bubbling listener for {@link UiEvent.PointerMove}.
     *
     * <p>{@link UiEvent.PointerMove}에 대한 버블링 리스너를 등록합니다.</p>
     *
     * @param handler Pointer-move event handler. / 포인터 이동 이벤트 핸들러.
     * @return Updated modifier. / 업데이트된 수정자.
     */
    public @NotNull Modifier onPointerMove(@NotNull UiEventHandler<UiEvent.PointerMove> handler) {
        return on(UiEvent.PointerMove.class, EventPhase.BUBBLE, handler);
    }

    /**
     * Attaches a target-phase listener for {@link UiEvent.PointerEnter}.
     *
     * <p>{@link UiEvent.PointerEnter}에 대한 타겟 단계 리스너를 등록합니다.</p>
     *
     * @param handler Pointer-enter event handler. / 포인터 진입 이벤트 핸들러.
     * @return Updated modifier. / 업데이트된 수정자.
     */
    public @NotNull Modifier onPointerEnter(@NotNull UiEventHandler<UiEvent.PointerEnter> handler) {
        return on(UiEvent.PointerEnter.class, EventPhase.TARGET, handler);
    }

    /**
     * Attaches a target-phase listener for {@link UiEvent.PointerLeave}.
     *
     * <p>{@link UiEvent.PointerLeave}에 대한 타겟 단계 리스너를 등록합니다.</p>
     *
     * @param handler Pointer-leave event handler. / 포인터 이탈 이벤트 핸들러.
     * @return Updated modifier. / 업데이트된 수정자.
     */
    public @NotNull Modifier onPointerLeave(@NotNull UiEventHandler<UiEvent.PointerLeave> handler) {
        return on(UiEvent.PointerLeave.class, EventPhase.TARGET, handler);
    }

    /**
     * Attaches a bubbling listener for {@link UiEvent.DragStart}.
     *
     * <p>{@link UiEvent.DragStart}에 대한 버블링 리스너를 등록합니다.</p>
     *
     * @param handler Drag-start event handler. / 드래그 시작 이벤트 핸들러.
     * @return Updated modifier. / 업데이트된 수정자.
     */
    public @NotNull Modifier onDragStart(@NotNull UiEventHandler<UiEvent.DragStart> handler) {
        return on(UiEvent.DragStart.class, EventPhase.BUBBLE, handler);
    }

    /**
     * Attaches a bubbling listener for {@link UiEvent.DragMove}.
     *
     * <p>{@link UiEvent.DragMove}에 대한 버블링 리스너를 등록합니다.</p>
     *
     * @param handler Drag-move event handler. / 드래그 이동 이벤트 핸들러.
     * @return Updated modifier. / 업데이트된 수정자.
     */
    public @NotNull Modifier onDragMove(@NotNull UiEventHandler<UiEvent.DragMove> handler) {
        return on(UiEvent.DragMove.class, EventPhase.BUBBLE, handler);
    }

    /**
     * Attaches a bubbling listener for {@link UiEvent.DragEnd}.
     *
     * <p>{@link UiEvent.DragEnd}에 대한 버블링 리스너를 등록합니다.</p>
     *
     * @param handler Drag-end event handler. / 드래그 종료 이벤트 핸들러.
     * @return Updated modifier. / 업데이트된 수정자.
     */
    public @NotNull Modifier onDragEnd(@NotNull UiEventHandler<UiEvent.DragEnd> handler) {
        return on(UiEvent.DragEnd.class, EventPhase.BUBBLE, handler);
    }

    /**
     * Attaches a bubbling listener for {@link UiEvent.Wheel}.
     *
     * <p>{@link UiEvent.Wheel}에 대한 버블링 리스너를 등록합니다.</p>
     *
     * @param handler Wheel event handler. / 휠 스크롤 이벤트 핸들러.
     * @return Updated modifier. / 업데이트된 수정자.
     */
    public @NotNull Modifier onWheel(@NotNull UiEventHandler<UiEvent.Wheel> handler) {
        return on(UiEvent.Wheel.class, EventPhase.BUBBLE, handler);
    }

    /**
     * Returns the base {@link Style} carried by this modifier.
     *
     * <p>이 수정자가 보유한 기본 {@link Style}을 반환합니다.</p>
     *
     * @return Base style. / 기본 스타일.
     */
    public @NotNull Style style() { return style; }

    /**
     * Returns the map of state-specific {@link Style} overrides keyed by {@link InteractionState}.
     *
     * <p>{@link InteractionState}를 키로 하는 상태별 {@link Style} 오버라이드 맵을 반환합니다.</p>
     *
     * @return Immutable state style map. / 불변 상태 스타일 맵.
     */
    public @NotNull Map<InteractionState, Style> stateStyles() { return stateStyles; }

    /**
     * Returns the ordered list of property transitions configured on this modifier.
     *
     * <p>이 수정자에 설정된 속성 전환 애니메이션의 순서 목록을 반환합니다.</p>
     *
     * @return Immutable transition list. / 불변 전환 목록.
     */
    public @NotNull List<Transition> transitions() { return transitions; }

    /**
     * Returns the ordered list of event listener bindings attached to this modifier.
     *
     * <p>이 수정자에 연결된 이벤트 리스너 바인딩의 순서 목록을 반환합니다.</p>
     *
     * @return Immutable event listener list. / 불변 이벤트 리스너 목록.
     */
    public @NotNull List<EventListenerBinding<?>> eventListeners() { return eventListeners; }

    /**
     * Returns the explicit selected flag, or {@code null} if inherited/unset.
     *
     * <p>명시적으로 설정된 선택 플래그를 반환하며, 설정되지 않았으면 {@code null}을 반환합니다.</p>
     *
     * @return Selected flag, or {@code null}. / 선택 플래그 또는 {@code null}.
     */
    public @Nullable Boolean isSelected() { return selected; }

    /**
     * Returns the explicit disabled flag, or {@code null} if inherited/unset.
     *
     * <p>명시적으로 설정된 비활성화 플래그를 반환하며, 설정되지 않았으면 {@code null}을 반환합니다.</p>
     *
     * @return Disabled flag, or {@code null}. / 비활성화 플래그 또는 {@code null}.
     */
    public @Nullable Boolean isDisabled() { return disabled; }

    /**
     * Returns the explicit focusable flag, or {@code null} if inherited/unset.
     *
     * <p>명시적으로 설정된 포커스 가능 플래그를 반환하며, 설정되지 않았으면 {@code null}을 반환합니다.</p>
     *
     * @return Focusable flag, or {@code null}. / 포커스 가능 플래그 또는 {@code null}.
     */
    public @Nullable Boolean isFocusable() { return focusable; }
}
