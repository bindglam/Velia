package io.github.bindglam.velia.event;

/**
 * Dispatch phase of a {@link UiEvent} as it traverses the UI node hierarchy.
 *
 * <p>{@link UiEvent}가 UI 노드 트리를 순회할 때의 전파 단계입니다.</p>
 */
public enum EventPhase {
    /**
     * Root-to-target downward traversal before reaching {@link #TARGET}.
     *
     * <p>{@link #TARGET}에 도달하기 전 루트에서 대상 노드로 내려가는 캡처 단계입니다.</p>
     */
    CAPTURE,
    /**
     * Delivery directly at the hit target node itself.
     *
     * <p>적중한 대상 노드 자체에서 직접 처리되는 타겟 단계입니다.</p>
     */
    TARGET,
    /**
     * Target-to-root upward traversal after {@link #TARGET}.
     *
     * <p>{@link #TARGET} 이후 대상 노드에서 루트 방향으로 올라가는 버블링 단계입니다.</p>
     */
    BUBBLE
}
