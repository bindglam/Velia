package io.github.bindglam.velia.event;

import io.github.bindglam.velia.geometry.Rect;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Represents a node in the UI tree that can be hit-tested, receive focus or pointer capture, and
 * act as an event target during {@link UiEvent} dispatch.
 *
 * <p>히트 테스트, 포커스 또는 포인터 캡처의 대상이 되며 {@link UiEvent} 전파 시 이벤트 타겟 역할을 하는
 * UI 트리 노드를 나타냅니다.</p>
 */
public interface EventTarget {
    /**
     * Returns the optional element key assigned to this target, or {@code null} if unkeyed.
     *
     * <p>이 대상에 지정된 선택적 요소 키를 반환하며, 키가 없으면 {@code null}을 반환합니다.</p>
     *
     * @return the element key, or {@code null}. / 요소 키 또는 {@code null}.
     */
    @Nullable String key();

    /**
     * Returns the computed layout bounds of this target in screen-space coordinates.
     *
     * <p>화면 공간 좌표계에서 계산된 이 대상의 레이아웃 경계를 반환합니다.</p>
     *
     * @return the layout {@link Rect}. / 레이아웃 {@link Rect}.
     */
    @NotNull Rect layoutBounds();

    /**
     * Returns whether this target currently holds pointer capture in its session.
     *
     * <p>이 대상이 현재 세션에서 포인터 캡처를 보유하고 있는지 여부를 반환합니다.</p>
     *
     * @return {@code true} if this target holds pointer capture. / 포인터 캡처를 보유 중이면 {@code true}.
     */
    boolean hasPointerCapture();
}
