package io.github.bindglam.velia.style;

/**
 * Interaction and widget states used to select conditional {@link Style} overrides on a {@link Modifier}.
 *
 * <p>{@link Modifier}에서 조건부 {@link Style} 오버라이드를 선택하는 데 사용되는 상호작용 및 위젯 상태입니다.</p>
 */
public enum InteractionState {
    /**
     * Pointer is currently hovering over the element.
     *
     * <p>포인터가 요소 위에 올라가 있는 상태입니다.</p>
     */
    HOVERED,
    /**
     * Element is actively pressed by a pointer button.
     *
     * <p>포인터 버튼으로 요소가 눌려 있는 상태입니다.</p>
     */
    PRESSED,
    /**
     * Element is marked as selected.
     *
     * <p>요소가 선택된 상태입니다.</p>
     */
    SELECTED,
    /**
     * Element currently holds input focus.
     *
     * <p>요소가 현재 입력 포커스를 가지고 있는 상태입니다.</p>
     */
    FOCUSED,
    /**
     * Element is currently being dragged.
     *
     * <p>요소가 현재 드래그되고 있는 상태입니다.</p>
     */
    DRAGGING,
    /**
     * Element is disabled and non-interactive.
     *
     * <p>요소가 비활성화되어 상호작용할 수 없는 상태입니다.</p>
     */
    DISABLED
}
