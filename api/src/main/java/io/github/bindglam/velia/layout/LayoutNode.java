package io.github.bindglam.velia.layout;

import io.github.bindglam.velia.geometry.Rect;
import io.github.bindglam.velia.geometry.Size2D;
import io.github.bindglam.velia.style.Style;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Node contract in the Velia layout tree supporting two-pass measurement and placement.
 *
 * <p>측정(measure)과 배치(place)의 2단계 레이아웃을 지원하는 Velia 레이아웃 트리의 노드 계약입니다.</p>
 */
public interface LayoutNode {
    /**
     * Returns the resolved style associated with this layout node.
     *
     * <p>이 레이아웃 노드에 연결된 스타일을 반환합니다.</p>
     *
     * @return Node {@link Style}. / 노드의 {@link Style}.
     */
    @NotNull Style style();

    /**
     * Returns the ordered child layout nodes of this node.
     *
     * <p>이 노드의 정렬된 자식 레이아웃 노드 목록을 반환합니다.</p>
     *
     * @return Child {@link LayoutNode} list. / 자식 {@link LayoutNode} 목록.
     */
    @NotNull List<? extends LayoutNode> children();

    /**
     * Measures this node under the given {@code constraints} and returns its chosen size.
     *
     * <p>주어진 {@code constraints} 하에서 이 노드의 크기를 측정하고 결정된 크기를 반환합니다.</p>
     *
     * @param constraints Size constraints imposed by the parent. / 부모로부터 전달된 크기 제약 조건.
     * @return Measured {@link Size2D}. / 측정된 {@link Size2D}.
     */
    @NotNull Size2D measure(@NotNull BoxConstraints constraints);

    /**
     * Places this node at the specified coordinates within its parent coordinate space.
     *
     * <p>부모 좌표계 내의 지정된 위치에 이 노드를 배치합니다.</p>
     *
     * @param x Left X coordinate. / 좌측 X 좌표.
     * @param y Top Y coordinate. / 상단 Y 좌표.
     */
    void place(float x, float y);

    /**
     * Returns the size produced by the most recent measurement pass.
     *
     * <p>가장 최근 측정 단계에서 계산된 크기를 반환합니다.</p>
     *
     * @return Measured {@link Size2D}. / 측정된 {@link Size2D}.
     */
    @NotNull Size2D measuredSize();

    /**
     * Returns the laid-out bounds rectangle of this node after placement.
     *
     * <p>배치 이후 이 노드의 레이아웃 경계 사각형을 반환합니다.</p>
     *
     * @return Node bounds {@link Rect}. / 노드 경계 {@link Rect}.
     */
    @NotNull Rect bounds();
}
